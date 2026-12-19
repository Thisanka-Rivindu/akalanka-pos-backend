package lk.acpt.akalanka_hotel_pos_backend.repository;

import lk.acpt.akalanka_hotel_pos_backend.entity.MenuItem;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository extends JpaRepository<MenuItem, Long> {

    boolean existsByCodeIgnoreCase(String code);

    boolean existsByCodeIgnoreCaseAndIdNot(String code, Long id);

    @EntityGraph(attributePaths = "category")
    @Query("select m from MenuItem m where m.id = :id")
    Optional<MenuItem> findWithCategoryById(@Param("id") Long id);

    @EntityGraph(attributePaths = "category")
    @Query("""
            select m from MenuItem m
            where (:categoryId is null or m.category.id = :categoryId)
              and (:active is null or m.active = :active)
              and (:search is null
                   or lower(m.name) like lower(concat('%', :search, '%'))
                   or lower(m.code) like lower(concat('%', :search, '%')))
            """)
    Page<MenuItem> search(@Param("categoryId") Long categoryId,
                          @Param("search") String search,
                          @Param("active") Boolean active,
                          Pageable pageable);

    /** What the order screen shows: active items in active categories, in tab order. */
    @Query("""
            select m from MenuItem m join fetch m.category c
            where m.active = true and c.active = true
            order by c.displayOrder, c.name, m.name
            """)
    List<MenuItem> findPosItems();
}
