package lk.acpt.akalanka_hotel_pos_backend.repository;

import lk.acpt.akalanka_hotel_pos_backend.entity.RecipeLine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface RecipeLineRepository extends JpaRepository<RecipeLine, Long> {

    boolean existsByIngredientId(Long ingredientId);

    boolean existsByMenuItemId(Long menuItemId);

    @Query("""
            select r from RecipeLine r join fetch r.ingredient i
            where r.menuItem.id = :menuItemId
            order by i.name
            """)
    List<RecipeLine> findByMenuItemIdWithIngredient(@Param("menuItemId") Long menuItemId);

    @Query("select r from RecipeLine r join fetch r.ingredient where r.menuItem.id in :menuItemIds")
    List<RecipeLine> findByMenuItemIdsWithIngredient(@Param("menuItemIds") Collection<Long> menuItemIds);

    /** Which of the given items have at least one recipe line (for the "No recipe" warning, spec ITM-5). */
    @Query("select distinct r.menuItem.id from RecipeLine r where r.menuItem.id in :menuItemIds")
    List<Long> findMenuItemIdsWithRecipe(@Param("menuItemIds") Collection<Long> menuItemIds);

    @Modifying
    @Query("delete from RecipeLine r where r.menuItem.id = :menuItemId")
    int deleteByMenuItemId(@Param("menuItemId") Long menuItemId);
}
