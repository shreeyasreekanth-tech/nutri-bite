package com.nutribite.dto;

import com.nutribite.model.MenuItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;

/**
 * DTO for MenuItem data transfer.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemDTO {
    private Long id;
    private String name;
    private String description;
    private BigDecimal price;
    private String category;
    private Integer calories;
    private Integer protein;
    private Integer carbs;
    private Integer fat;
    private Boolean available;
    private String imageUrl;

    public static MenuItemDTO fromEntity(MenuItem item) {
        return new MenuItemDTO(
            item.getId(),
            item.getName(),
            item.getDescription(),
            item.getPrice(),
            item.getCategory(),
            item.getCalories(),
            item.getProtein(),
            item.getCarbs(),
            item.getFat(),
            item.getAvailable(),
            item.getImageUrl()
        );
    }
}

