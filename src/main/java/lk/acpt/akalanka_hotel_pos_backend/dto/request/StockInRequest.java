package lk.acpt.akalanka_hotel_pos_backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** A purchase or receipt of stock (spec STK-3). Increases the ingredient's stock. */
@Getter
@Setter
@NoArgsConstructor
public class StockInRequest {

    @NotNull(message = "Ingredient is required")
    private Long ingredientId;

    @NotNull(message = "Quantity is required")
    @DecimalMin(value = "0", inclusive = false, message = "Quantity must be greater than 0")
    @Digits(integer = 9, fraction = 3, message = "Quantity can have at most 3 decimal places")
    private BigDecimal quantity;

    @DecimalMin(value = "0", message = "Unit cost cannot be negative")
    @Digits(integer = 10, fraction = 2, message = "Unit cost must be a Rs. amount with at most 2 decimal places")
    private BigDecimal unitCost;

    @Size(max = 255, message = "Note must be at most 255 characters")
    private String note;
}
