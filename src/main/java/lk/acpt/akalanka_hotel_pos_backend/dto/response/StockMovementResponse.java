package lk.acpt.akalanka_hotel_pos_backend.dto.response;

import lk.acpt.akalanka_hotel_pos_backend.entity.enums.AdjustmentReason;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.IngredientUnit;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.StockMovementType;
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
public class StockMovementResponse {
    private Long id;
    private Long ingredientId;
    private String ingredientName;
    private IngredientUnit unit;
    private StockMovementType type;
    /** Positive adds stock, negative removes it. */
    private BigDecimal quantityChange;
    private BigDecimal stockAfter;
    /** Rs. per unit (stock-in only), may be null. */
    private BigDecimal unitCost;
    private AdjustmentReason reason;
    private String note;
    private Long orderId;
    private String reference;
    private Long userId;
    private String userFullName;
    private LocalDateTime movementTime;
}
