package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.RecipeLineRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.PosItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.RecipeLineResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Category;
import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import lk.acpt.akalanka_hotel_pos_backend.entity.MenuItem;
import lk.acpt.akalanka_hotel_pos_backend.entity.RecipeLine;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.IngredientUnit;
import lk.acpt.akalanka_hotel_pos_backend.exception.BadRequestException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.MenuItemMapperImpl;
import lk.acpt.akalanka_hotel_pos_backend.repository.CategoryRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.IngredientRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.MenuItemRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.RecipeLineRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyCollection;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class MenuItemServiceImplTest {

    private MenuItemRepository menuItemRepository;
    private RecipeLineRepository recipeLineRepository;
    private IngredientRepository ingredientRepository;
    private MenuItemServiceImpl service;
    private MenuItem kottu;

    @BeforeEach
    void setUp() {
        menuItemRepository = mock(MenuItemRepository.class);
        recipeLineRepository = mock(RecipeLineRepository.class);
        ingredientRepository = mock(IngredientRepository.class);
        service = new MenuItemServiceImpl(menuItemRepository, mock(CategoryRepository.class), recipeLineRepository,
                ingredientRepository, new MenuItemMapperImpl());

        Category category = Category.builder().name("Kottu").build();
        category.setId(1L);
        kottu = MenuItem.builder().code("KT-001").name("Chicken Kottu (Regular)").category(category)
                .price(new BigDecimal("1250.00")).build();
        kottu.setId(5L);
        when(menuItemRepository.findById(5L)).thenReturn(Optional.of(kottu));
        when(recipeLineRepository.findByMenuItemIdWithIngredient(5L)).thenReturn(List.of());
        when(recipeLineRepository.saveAll(anyList())).thenAnswer(inv -> inv.getArgument(0));
    }

    @Test
    void replaceRecipeSavesLinesSortedByIngredientName() {
        Ingredient chicken = ingredient(10L, "Chicken", IngredientUnit.G, true);
        Ingredient egg = ingredient(11L, "Egg", IngredientUnit.PCS, true);
        givenIngredients(chicken, egg);

        List<RecipeLineResponse> result = service.replaceRecipe(5L, List.of(
                new RecipeLineRequest(11L, new BigDecimal("1")),
                new RecipeLineRequest(10L, new BigDecimal("150"))));

        verify(recipeLineRepository).deleteByMenuItemId(5L);
        assertThat(result).extracting(RecipeLineResponse::getIngredientName).containsExactly("Chicken", "Egg");
        assertThat(result.get(0).getQuantity()).isEqualByComparingTo("150");
        assertThat(result.get(0).getQuantity().scale()).isEqualTo(3);
        assertThat(result.get(0).getUnit()).isEqualTo(IngredientUnit.G);
    }

    @Test
    void emptyRecipeClearsIt() {
        givenIngredients();

        assertThat(service.replaceRecipe(5L, List.of())).isEmpty();
        verify(recipeLineRepository).deleteByMenuItemId(5L);
    }

    @Test
    void duplicateIngredientIsRejected() {
        assertThatThrownBy(() -> service.replaceRecipe(5L, List.of(
                new RecipeLineRequest(10L, BigDecimal.ONE),
                new RecipeLineRequest(10L, BigDecimal.TEN))))
                .isInstanceOf(BadRequestException.class);
        verify(recipeLineRepository, never()).deleteByMenuItemId(anyLong());
    }

    @Test
    void unknownIngredientIsNotFound() {
        givenIngredients();

        assertThatThrownBy(() -> service.replaceRecipe(5L, List.of(new RecipeLineRequest(99L, BigDecimal.ONE))))
                .isInstanceOf(ResourceNotFoundException.class);
        verify(recipeLineRepository, never()).deleteByMenuItemId(anyLong());
    }

    @Test
    void inactiveIngredientCannotBeAdded() {
        givenIngredients(ingredient(10L, "Chicken", IngredientUnit.G, false));

        assertThatThrownBy(() -> service.replaceRecipe(5L, List.of(new RecipeLineRequest(10L, BigDecimal.ONE))))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("inactive");
    }

    @Test
    void inactiveIngredientAlreadyInRecipeMayStay() {
        Ingredient chicken = ingredient(10L, "Chicken", IngredientUnit.G, false);
        givenIngredients(chicken);
        when(recipeLineRepository.findByMenuItemIdWithIngredient(5L)).thenReturn(List.of(
                RecipeLine.builder().menuItem(kottu).ingredient(chicken).quantity(BigDecimal.ONE).build()));

        assertThat(service.replaceRecipe(5L, List.of(new RecipeLineRequest(10L, new BigDecimal("200")))))
                .hasSize(1);
    }

    @Test
    void unknownItemIsNotFound() {
        when(menuItemRepository.findById(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.replaceRecipe(404L, List.of()))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void posItemsReportAvailabilityFromStock() {
        MenuItem tea = MenuItem.builder().code("BV-001").name("Plain Tea").category(kottu.getCategory())
                .price(new BigDecimal("100.00")).build();
        tea.setId(6L);
        when(menuItemRepository.findPosItems()).thenReturn(List.of(kottu, tea));
        Ingredient chicken = ingredient(10L, "Chicken", IngredientUnit.G, true);
        chicken.setCurrentStock(new BigDecimal("100"));
        when(recipeLineRepository.findByMenuItemIdsWithIngredient(anyCollection())).thenReturn(List.of(
                RecipeLine.builder().menuItem(kottu).ingredient(chicken).quantity(new BigDecimal("150")).build()));

        List<PosItemResponse> items = service.posItems();

        assertThat(items.get(0).isHasRecipe()).isTrue();
        assertThat(items.get(0).getPortionsAvailable()).isZero();
        assertThat(items.get(0).isAvailable()).isFalse();
        assertThat(items.get(0).getCategoryName()).isEqualTo("Kottu");
        assertThat(items.get(1).isHasRecipe()).isFalse();
        assertThat(items.get(1).getPortionsAvailable()).isNull();
        assertThat(items.get(1).isAvailable()).isTrue();
    }

    private void givenIngredients(Ingredient... ingredients) {
        when(ingredientRepository.findAllById(any())).thenAnswer(inv -> {
            Collection<Long> ids = inv.getArgument(0);
            return List.of(ingredients).stream().filter(i -> ids.contains(i.getId())).toList();
        });
    }

    private static Ingredient ingredient(Long id, String name, IngredientUnit unit, boolean active) {
        Ingredient ingredient = Ingredient.builder().name(name).unit(unit)
                .currentStock(new BigDecimal("1000")).active(active).build();
        ingredient.setId(id);
        return ingredient;
    }
}
