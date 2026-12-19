package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.entity.RecipeLine;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Collection;

/** How many portions of an item current stock can make (spec ITM-8). Pure calculation, no database access. */
public final class RecipeAvailability {

    private RecipeAvailability() {
    }

    /**
     * The lowest of {@code ingredient stock ÷ recipe quantity}, rounded down, over all recipe lines.
     * Returns null when there is no recipe: such an item deducts no stock, so stock doesn't limit it.
     */
    public static Integer portions(Collection<RecipeLine> recipe) {
        if (recipe == null || recipe.isEmpty()) {
            return null;
        }
        long min = Long.MAX_VALUE;
        for (RecipeLine line : recipe) {
            BigDecimal stock = line.getIngredient().getCurrentStock().max(BigDecimal.ZERO);
            long portions = stock.divide(line.getQuantity(), 0, RoundingMode.FLOOR).longValue();
            min = Math.min(min, portions);
        }
        return (int) Math.min(min, Integer.MAX_VALUE);
    }

    /** Available when there is no recipe, or when stock covers at least one portion. */
    public static boolean isAvailable(Integer portions) {
        return portions == null || portions > 0;
    }
}
