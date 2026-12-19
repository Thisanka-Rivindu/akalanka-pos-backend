package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import lk.acpt.akalanka_hotel_pos_backend.entity.RecipeLine;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.IngredientUnit;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class RecipeAvailabilityTest {

    @Test
    void noRecipeMeansUnlimitedAndAvailable() {
        assertThat(RecipeAvailability.portions(List.of())).isNull();
        assertThat(RecipeAvailability.isAvailable(null)).isTrue();
    }

    @Test
    void lowestIngredientLimitsPortions() {
        // Chicken Kottu (Regular): roti 2 pcs, chicken 150 g, oil 30 ml
        List<RecipeLine> recipe = List.of(
                line("Godamba roti", IngredientUnit.PCS, "40", "2"),     // 20 portions
                line("Chicken", IngredientUnit.G, "1000", "150"),       // 6.67 -> 6 portions
                line("Oil", IngredientUnit.ML, "5000", "30"));          // 166 portions

        assertThat(RecipeAvailability.portions(recipe)).isEqualTo(6);
        assertThat(RecipeAvailability.isAvailable(6)).isTrue();
    }

    @Test
    void lessThanOnePortionIsUnavailable() {
        List<RecipeLine> recipe = List.of(
                line("Chicken", IngredientUnit.G, "149.999", "150"),
                line("Egg", IngredientUnit.PCS, "30", "1"));

        assertThat(RecipeAvailability.portions(recipe)).isZero();
        assertThat(RecipeAvailability.isAvailable(0)).isFalse();
    }

    @Test
    void exactStockMakesWholePortions() {
        assertThat(RecipeAvailability.portions(List.of(line("Chicken", IngredientUnit.G, "450", "150"))))
                .isEqualTo(3);
    }

    @Test
    void fractionalQuantitiesAreHandled() {
        assertThat(RecipeAvailability.portions(List.of(line("Rice", IngredientUnit.KG, "1.000", "0.250"))))
                .isEqualTo(4);
    }

    @Test
    void negativeStockCountsAsZero() {
        assertThat(RecipeAvailability.portions(List.of(line("Chicken", IngredientUnit.G, "-10", "150"))))
                .isZero();
    }

    private static RecipeLine line(String name, IngredientUnit unit, String stock, String perPortion) {
        Ingredient ingredient = Ingredient.builder()
                .name(name)
                .unit(unit)
                .currentStock(new BigDecimal(stock))
                .build();
        return RecipeLine.builder().ingredient(ingredient).quantity(new BigDecimal(perPortion)).build();
    }
}
