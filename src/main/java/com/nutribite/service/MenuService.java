package com.nutribite.service;

import com.nutribite.dto.MenuItemDTO;
import com.nutribite.model.MenuItem;
import com.nutribite.repository.MenuItemRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * Service for menu-related operations.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class MenuService {

    private final MenuItemRepository menuItemRepository;

    /**
     * Get all available menu items.
     */
    public List<MenuItemDTO> getAllAvailableItems() {
        return menuItemRepository.findByAvailableTrue()
            .stream()
            .map(MenuItemDTO::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Get menu items by category.
     */
    public List<MenuItemDTO> getItemsByCategory(String category) {
        return menuItemRepository.findByCategoryAndAvailableTrue(category)
            .stream()
            .map(MenuItemDTO::fromEntity)
            .collect(Collectors.toList());
    }

    /**
     * Get menu item by ID.
     */
    public Optional<MenuItemDTO> getItemById(Long id) {
        return menuItemRepository.findById(id)
            .map(MenuItemDTO::fromEntity);
    }

    /**
     * Get all categories.
     */
    public List<String> getAllCategories() {
        return menuItemRepository.findAll()
            .stream()
            .map(MenuItem::getCategory)
            .distinct()
            .collect(Collectors.toList());
    }

    /**
     * Add new menu item (admin only).
     */
    public MenuItemDTO addMenuItem(String name, String description, BigDecimal price, String category,
                                   Integer calories, Integer protein, Integer carbs, Integer fat, String imageUrl) {
        MenuItem item = new MenuItem();
        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setCategory(category);
        item.setCalories(calories);
        item.setProtein(protein);
        item.setCarbs(carbs);
        item.setFat(fat);
        item.setAvailable(true);
        item.setImageUrl(imageUrl);

        MenuItem savedItem = menuItemRepository.save(item);
        return MenuItemDTO.fromEntity(savedItem);
    }

    /**
     * Update menu item (admin only).
     */
    public MenuItemDTO updateMenuItem(Long id, String name, String description, BigDecimal price,
                                      String category, Integer calories, Integer protein, Integer carbs,
                                      Integer fat, Boolean available, String imageUrl) {
        MenuItem item = menuItemRepository.findById(id)
            .orElseThrow(() -> new IllegalArgumentException("Menu item not found"));

        item.setName(name);
        item.setDescription(description);
        item.setPrice(price);
        item.setCategory(category);
        item.setCalories(calories);
        item.setProtein(protein);
        item.setCarbs(carbs);
        item.setFat(fat);
        item.setAvailable(available);
        item.setImageUrl(imageUrl);

        MenuItem updatedItem = menuItemRepository.save(item);
        return MenuItemDTO.fromEntity(updatedItem);
    }

    /**
     * Delete menu item (admin only).
     */
    public void deleteMenuItem(Long id) {
        menuItemRepository.deleteById(id);
    }
}

