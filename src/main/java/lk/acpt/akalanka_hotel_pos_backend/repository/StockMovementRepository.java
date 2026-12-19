package lk.acpt.akalanka_hotel_pos_backend.repository;

import lk.acpt.akalanka_hotel_pos_backend.entity.StockMovement;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.StockMovementType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    boolean existsByIngredientId(Long ingredientId);

    /** {@code from} is inclusive and {@code to} exclusive; any filter may be null. */
    @EntityGraph(attributePaths = {"ingredient", "user"})
    @Query("""
            select m from StockMovement m
            where (:ingredientId is null or m.ingredient.id = :ingredientId)
              and (:type is null or m.type = :type)
              and (:from is null or m.movementTime >= :from)
              and (:to is null or m.movementTime < :to)
            """)
    Page<StockMovement> search(@Param("ingredientId") Long ingredientId,
                               @Param("type") StockMovementType type,
                               @Param("from") LocalDateTime from,
                               @Param("to") LocalDateTime to,
                               Pageable pageable);
}
