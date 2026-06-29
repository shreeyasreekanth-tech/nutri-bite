package com.nutribite.controller;

import com.nutribite.dto.MenuItemDTO;
import com.nutribite.service.MenuService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * REST Controller for menu endpoints.
 */
@RestController
@RequestMapping("/menu")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MenuController {

    private final MenuService menuService;

    /**
     * Get all available menu items.
     */
    @GetMapping("/items")
    public ResponseEntity<List<MenuItemDTO>> getAllItems() {
        return ResponseEntity.ok(menuService.getAllAvailableItems());
    }

    /**
     * Get menu items by category.
     */
    @GetMapping("/category/{category}")
    public ResponseEntity<List<MenuItemDTO>> getByCategory(@PathVariable String category) {
        return ResponseEntity.ok(menuService.getItemsByCategory(category));
    }

    /**
     * Get menu item by ID.
     */
    @GetMapping("/item/{id}")
    public ResponseEntity<?> getItemById(@PathVariable Long id) {
        var item = menuService.getItemById(id);
        if (item.isPresent()) {
            return ResponseEntity.ok(item.get());
        }
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(Map.of("error", "Menu item not found"));
    }

    /**
     * Get all categories.
     */
    @GetMapping("/categories")
    public ResponseEntity<List<String>> getCategories() {
        return ResponseEntity.ok(menuService.getAllCategories());
    }

    /**
     * Add new menu item (admin only).
     */
    @PostMapping("/item")
    public ResponseEntity<?> addItem(@RequestBody Map<String, Object> request) {
        try {
            MenuItemDTO item = menuService.addMenuItem(
                (String) request.get("name"),
                (String) request.get("description"),
                new BigDecimal(request.get("price").toString()),
                (String) request.get("category"),
                ((Number) request.get("calories")).intValue(),
                ((Number) request.get("protein")).intValue(),
                ((Number) request.get("carbs")).intValue(),
                ((Number) request.get("fat")).intValue(),
                (String) request.get("imageUrl")
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(item);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Update menu item (admin only).
     */
    @PutMapping("/item/{id}")
    public ResponseEntity<?> updateItem(@PathVariable Long id, @RequestBody Map<String, Object> request) {
        try {
            MenuItemDTO item = menuService.updateMenuItem(
                id,
                (String) request.get("name"),
                (String) request.get("description"),
                new BigDecimal(request.get("price").toString()),
                (String) request.get("category"),
                ((Number) request.get("calories")).intValue(),
                ((Number) request.get("protein")).intValue(),
                ((Number) request.get("carbs")).intValue(),
                ((Number) request.get("fat")).intValue(),
                (Boolean) request.get("available"),
                (String) request.get("imageUrl")
            );
            return ResponseEntity.ok(item);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }

    /**
     * Delete menu item (admin only).
     */
    @DeleteMapping("/item/{id}")
    public ResponseEntity<?> deleteItem(@PathVariable Long id) {
        try {
            menuService.deleteMenuItem(id);
            return ResponseEntity.ok(Map.of("message", "Menu item deleted successfully"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(Map.of("error", e.getMessage()));
        }
    }
}

