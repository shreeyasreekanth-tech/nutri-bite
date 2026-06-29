package com.nutribite.service;

import com.nutribite.dto.OrderDTO;
import com.nutribite.model.Order;
import com.nutribite.model.OrderItem;
import com.nutribite.model.User;
import com.nutribite.repository.OrderRepository;
import com.nutribite.repository.UserRepository;
import com.nutribite.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for order-related operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class OrderService {

    private final OrderRepository orderRepository;
    private final UserRepository userRepository;
    private final MenuItemRepository menuItemRepository;

    /**
     * Create a new order.
     */
    public OrderDTO createOrder(Long userId, Map<Long, Integer> items, String deliveryAddress) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Order order = new Order();
        order.setUser(user);
        order.setDeliveryAddress(deliveryAddress);
        order.setStatus(Order.OrderStatus.PENDING);

        BigDecimal totalPrice = BigDecimal.ZERO;
        List<OrderItem> orderItems = new java.util.ArrayList<>();

        for (Map.Entry<Long, Integer> entry : items.entrySet()) {
            Long menuItemId = entry.getKey();
            Integer quantity = entry.getValue();

            var menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new IllegalArgumentException("Menu item not found: " + menuItemId));

            OrderItem orderItem = new OrderItem();
            orderItem.setOrder(order);
            orderItem.setMenuItem(menuItem);
            orderItem.setQuantity(quantity);
            orderItem.setPrice(menuItem.getPrice());

            orderItems.add(orderItem);
            totalPrice = totalPrice.add(menuItem.getPrice().multiply(new BigDecimal(quantity)));
        }

        order.setItems(orderItems);
        order.setTotalPrice(totalPrice);

        Order savedOrder = orderRepository.save(order);
        return OrderDTO.fromEntity(savedOrder);
    }

    /**
     * Get order by ID.
     */
    public Optional<OrderDTO> getOrderById(Long id) {
        return orderRepository.findById(id)
            .map(OrderDTO::fromEntity);
    }

    /**
     * Get all orders for a user.
     */
    public List<OrderDTO> getUserOrders(Long userId) {
        User user = userRepository.findById(userId)
            .orElseThrow(() -> new IllegalArgumentException("User not found"));

        return orderRepository.findByUserOrderByCreatedAtDesc(user)
            .stream()
            .map(OrderDTO::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Update order status.
     */
    public OrderDTO updateOrderStatus(Long id, String status) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        order.setStatus(Order.OrderStatus.valueOf(status));
        Order updatedOrder = orderRepository.save(order);
        return OrderDTO.fromEntity(updatedOrder);
    }

    /**
     * Cancel order.
     */
    public OrderDTO cancelOrder(Long id) {
        Order order = orderRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Order not found"));

        if (order.getStatus() != Order.OrderStatus.PENDING) {
            throw new IllegalArgumentException("Can only cancel pending orders");
        }

        order.setStatus(Order.OrderStatus.CANCELLED);
        Order updatedOrder = orderRepository.save(order);
        return OrderDTO.fromEntity(updatedOrder);
    }
}

