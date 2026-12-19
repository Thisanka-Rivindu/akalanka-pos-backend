package lk.acpt.akalanka_hotel_pos_backend.dto.response;

import lk.acpt.akalanka_hotel_pos_backend.entity.enums.IngredientUnit;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RecipeLineResponse {
    private Long id;
    private Long ingredientId;
    private String ingredientName;
    private IngredientUnit unit;
    /** Amount per portion, in {@link #unit}. */
    private BigDecimal quantity;
    private BigDecimal currentStock;
    private boolean ingredientActive;
}
