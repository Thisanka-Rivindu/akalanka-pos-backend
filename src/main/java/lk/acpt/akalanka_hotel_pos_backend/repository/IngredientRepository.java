package lk.acpt.akalanka_hotel_pos_backend.repository;

import jakarta.persistence.LockModeType;
import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, Long id);

    /**
     * Locks the rows (SELECT ... FOR UPDATE) until the transaction ends. Used for every stock change
     * (stock-in, adjustment, sale, cancel-return) so two requests can't read the same stock level.
     * Rows come back ordered by id, so concurrent transactions lock in the same order and don't deadlock.
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select i from Ingredient i where i.id in :ids order by i.id")
    List<Ingredient> findAllByIdForUpdate(@Param("ids") Collection<Long> ids);

    @Query("""
            select i from Ingredient i
            where (:search is null or lower(i.name) like lower(concat('%', :search, '%')))
              and (:active is null or i.active = :active)
              and (:lowStock is null
                   or (:lowStock = true and i.currentStock <= i.reorderLevel)
                   or (:lowStock = false and i.currentStock > i.reorderLevel))
            """)
    Page<Ingredient> search(@Param("search") String search,
                            @Param("active") Boolean active,
                            @Param("lowStock") Boolean lowStock,
                            Pageable pageable);
}
