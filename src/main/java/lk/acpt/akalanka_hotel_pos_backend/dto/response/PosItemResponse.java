package lk.acpt.akalanka_hotel_pos_backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/** An item on the order screen, with its availability from current stock (spec ITM-8). */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PosItemResponse {
    private Long id;
    private String code;
    private String name;
    private Long categoryId;
    private String categoryName;
    /** Selling price in Rs. */
    private BigDecimal price;
    private String imageUrl;
    private boolean hasRecipe;
    /** False when some recipe ingredient has less stock than one portion needs. */
    private boolean available;
    /** Portions that current stock can still make; null when the item has no recipe (not limited by stock). */
    private Integer portionsAvailable;
}
