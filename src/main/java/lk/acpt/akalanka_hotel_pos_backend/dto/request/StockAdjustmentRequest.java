package lk.acpt.akalanka_hotel_pos_backend.dto.request;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.AdjustmentReason;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Wastage, damage or a count correction (spec STK-4). Positive adds stock, negative removes it. */
@Getter
@Setter
@NoArgsConstructor
public class StockAdjustmentRequest {

    @NotNull(message = "Ingredient is required")
    private Long ingredientId;

    @NotNull(message = "Quantity change is required")
    @Digits(integer = 9, fraction = 3, message = "Quantity change can have at most 3 decimal places")
    private BigDecimal quantityChange;

    @NotNull(message = "Reason is required")
    private AdjustmentReason reason;

    @Size(max = 255, message = "Note must be at most 255 characters")
    private String note;
}
