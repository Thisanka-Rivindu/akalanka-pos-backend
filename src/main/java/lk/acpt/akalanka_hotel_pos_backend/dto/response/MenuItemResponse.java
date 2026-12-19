package lk.acpt.akalanka_hotel_pos_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class MenuItemResponse {
    private Long id;
    private String code;
    private String name;
    private Long categoryId;
    private String categoryName;
    /** Selling price in Rs. */
    private BigDecimal price;
    private String description;
    private String imageUrl;
    private boolean active;
    /** False means the item deducts no stock: the item list shows a "No recipe" warning (spec ITM-5). */
    private boolean hasRecipe;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
