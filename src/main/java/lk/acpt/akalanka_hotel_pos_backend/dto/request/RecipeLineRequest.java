package lk.acpt.akalanka_hotel_pos_backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** One line of a recipe: how much of an ingredient one portion uses, in the ingredient's own unit. */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class RecipeLineRequest {

    @NotNull(message = "Ingredient is required")
    private Long ingredientId;

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0", inclusive = false, message = "Quantity must be greater than 0")
    @Digits(integer = 9, fraction = 3, message = "Quantity can have at most 3 decimal places")
    private BigDecimal quantity;
}
