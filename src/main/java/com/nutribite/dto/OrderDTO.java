package com.nutribite.dto;

import com.nutribite.model.Order;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * DTO for Order data transfer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderDTO {
    private Long id;
    private Long userId;
    private List<OrderItemDTO> items;
    private BigDecimal totalPrice;
    private String status;
    private String deliveryAddress;
    private LocalDateTime createdAt;

    public static OrderDTO fromEntity(Order order) {
        return new OrderDTO(
            order.getId(),
            order.getUser().getId(),
            order.getItems().stream()
                .map(OrderItemDTO::fromEntity)
                .collect(Collectors.toList()),
            order.getTotalPrice(),
            order.getStatus().toString(),
            order.getDeliveryAddress(),
            order.getCreatedAt()
        );
    }
}

