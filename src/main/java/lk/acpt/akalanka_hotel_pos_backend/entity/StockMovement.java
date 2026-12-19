package lk.acpt.akalanka_hotel_pos_backend.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.AdjustmentReason;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.StockMovementType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Every change to an ingredient's stock. Never updated or deleted. */
@Entity
@Table(name = "stock_movements", indexes = {
        @Index(name = "idx_movements_ingredient_time", columnList = "ingredient_id, movement_time"),
        @Index(name = "idx_movements_order", columnList = "order_id")
})
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StockMovement extends BaseEntity {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ingredient_id", nullable = false)
    private Ingredient ingredient;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private StockMovementType type;

    /** Positive adds stock, negative removes it. */
    @Column(name = "quantity_change", nullable = false, precision = 12, scale = 3)
    private BigDecimal quantityChange;

    @Column(name = "stock_after", nullable = false, precision = 12, scale = 3)
    private BigDecimal stockAfter;

    @Column(name = "unit_cost", precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private AdjustmentReason reason;

    @Column(length = 255)
    private String note;

    /** The order that caused a SALE or CANCEL_RETURN movement. */
    @Column(name = "order_id")
    private Long orderId;

    /** Human-readable reference, e.g. the bill number. */
    @Column(length = 30)
    private String reference;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "movement_time", nullable = false)
    private LocalDateTime movementTime;
}
