package lk.acpt.akalanka_hotel_pos_backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.IngredientUnit;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/**
 * Create or update an ingredient. Current stock is not set here: it only changes through
 * stock-in, adjustments and sales, so every change has a stock movement record.
 */
@Getter
@Setter
@NoArgsConstructor
public class IngredientRequest {

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @NotNull(message = "Unit is required")
    private IngredientUnit unit;

    @NotNull(message = "Reorder level is required")
    @DecimalMin(value = "0", message = "Reorder level cannot be negative")
    @Digits(integer = 9, fraction = 3, message = "Reorder level can have at most 3 decimal places")
    private BigDecimal reorderLevel;

    @DecimalMin(value = "0", message = "Cost per unit cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Cost per unit must be a Rs. amount with at most 2 decimal places")
    private BigDecimal costPerUnit;
}
