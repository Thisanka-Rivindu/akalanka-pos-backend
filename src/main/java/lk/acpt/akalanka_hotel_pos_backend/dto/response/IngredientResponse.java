package lk.acpt.akalanka_hotel_pos_backend.dto.response;

import lk.acpt.akalanka_hotel_pos_backend.entity.enums.IngredientUnit;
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
public class IngredientResponse {
    private Long id;
    private String name;
    private IngredientUnit unit;
    private BigDecimal currentStock;
    private BigDecimal reorderLevel;
    /** Rs. per unit, may be null. */
    private BigDecimal costPerUnit;
    private boolean active;
    /** Current stock is at or below the reorder level (spec STK-7). */
    private boolean lowStock;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
