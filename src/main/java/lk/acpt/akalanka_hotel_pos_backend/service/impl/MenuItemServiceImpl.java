package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.MenuItemRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.RecipeLineRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.MenuItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.PosItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.RecipeLineResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Category;
import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import lk.acpt.akalanka_hotel_pos_backend.entity.MenuItem;
import lk.acpt.akalanka_hotel_pos_backend.entity.RecipeLine;
import lk.acpt.akalanka_hotel_pos_backend.exception.BadRequestException;
import lk.acpt.akalanka_hotel_pos_backend.exception.DuplicateResourceException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.MenuItemMapper;
import lk.acpt.akalanka_hotel_pos_backend.repository.CategoryRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.IngredientRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.MenuItemRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.RecipeLineRepository;
import lk.acpt.akalanka_hotel_pos_backend.service.MenuItemService;
import lk.acpt.akalanka_hotel_pos_backend.util.MoneyUtil;
import lk.acpt.akalanka_hotel_pos_backend.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class MenuItemServiceImpl implements MenuItemService {

    private final MenuItemRepository menuItemRepository;
    private final CategoryRepository categoryRepository;
    private final RecipeLineRepository recipeLineRepository;
    private final IngredientRepository ingredientRepository;
    private final MenuItemMapper menuItemMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<MenuItemResponse> list(Long categoryId, String search, Boolean active, Pageable pageable) {
        Page<MenuItem> page = menuItemRepository.search(categoryId, TextUtil.blankToNull(search), active, pageable);
        Set<Long> withRecipe = page.isEmpty() ? Set.of()
                : new HashSet<>(recipeLineRepository.findMenuItemIdsWithRecipe(
                        page.getContent().stream().map(MenuItem::getId).toList()));
        return PageResponse.of(page, item -> {
            MenuItemResponse response = menuItemMapper.toResponse(item);
            response.setHasRecipe(withRecipe.contains(item.getId()));
            return response;
        });
    }

    @Override
    @Transactional(readOnly = true)
    public MenuItemResponse get(Long id) {
        return toResponse(findWithCategory(id));
    }

    @Override
    @Transactional
    public MenuItemResponse create(MenuItemRequest request) {
        normalize(request);
        if (menuItemRepository.existsByCodeIgnoreCase(request.getCode())) {
            throw duplicateCode();
        }
        MenuItem item = menuItemMapper.toEntity(request);
        item.setCategory(findCategory(request.getCategoryId()));
        return toResponse(menuItemRepository.save(item));
    }

    @Override
    @Transactional
    public MenuItemResponse update(Long id, MenuItemRequest request) {
        MenuItem item = findWithCategory(id);
        normalize(request);
        if (menuItemRepository.existsByCodeIgnoreCaseAndIdNot(request.getCode(), id)) {
            throw duplicateCode();
        }
        menuItemMapper.update(request, item);
        if (!item.getCategory().getId().equals(request.getCategoryId())) {
            item.setCategory(findCategory(request.getCategoryId()));
        }
        return toResponse(item);
    }

    @Override
    @Transactional
    public MenuItemResponse setActive(Long id, boolean active) {
        MenuItem item = findWithCategory(id);
        item.setActive(active);
        return toResponse(item);
    }

    @Override
    @Transactional(readOnly = true)
    public List<PosItemResponse> posItems() {
        List<MenuItem> items = menuItemRepository.findPosItems();
        if (items.isEmpty()) {
            return List.of();
        }
        Map<Long, List<RecipeLine>> recipes = recipeLineRepository
                .findByMenuItemIdsWithIngredient(items.stream().map(MenuItem::getId).toList())
                .stream()
                .collect(Collectors.groupingBy(line -> line.getMenuItem().getId()));
        return items.stream().map(item -> {
            List<RecipeLine> recipe = recipes.getOrDefault(item.getId(), List.of());
            Integer portions = RecipeAvailability.portions(recipe);
            PosItemResponse response = menuItemMapper.toPosResponse(item);
            response.setHasRecipe(!recipe.isEmpty());
            response.setPortionsAvailable(portions);
            response.setAvailable(RecipeAvailability.isAvailable(portions));
            return response;
        }).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<RecipeLineResponse> getRecipe(Long itemId) {
        ensureItemExists(itemId);
        return recipeLineRepository.findByMenuItemIdWithIngredient(itemId).stream()
                .map(menuItemMapper::toRecipeLineResponse)
                .toList();
    }

    @Override
    @Transactional
    public List<RecipeLineResponse> replaceRecipe(Long itemId, List<RecipeLineRequest> lines) {
        MenuItem item = menuItemRepository.findById(itemId)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item", itemId));

        Set<Long> ids = new HashSet<>();
        for (RecipeLineRequest line : lines) {
            if (!ids.add(line.getIngredientId())) {
                throw new BadRequestException("Each ingredient can appear only once in a recipe");
            }
        }
        Map<Long, Ingredient> ingredients = ingredientRepository.findAllById(ids).stream()
                .collect(Collectors.toMap(Ingredient::getId, Function.identity()));
        Set<Long> alreadyInRecipe = recipeLineRepository.findByMenuItemIdWithIngredient(itemId).stream()
                .map(line -> line.getIngredient().getId())
                .collect(Collectors.toSet());
        for (Long ingredientId : ids) {
            Ingredient ingredient = ingredients.get(ingredientId);
            if (ingredient == null) {
                throw new ResourceNotFoundException("Ingredient", ingredientId);
            }
            // An ingredient that was deactivated after it was added may stay, so the rest of the recipe can still be edited.
            if (!ingredient.isActive() && !alreadyInRecipe.contains(ingredientId)) {
                throw new BadRequestException("'" + ingredient.getName() + "' is inactive and can't be added to a recipe");
            }
        }

        recipeLineRepository.deleteByMenuItemId(itemId);
        List<RecipeLine> saved = recipeLineRepository.saveAll(lines.stream()
                .map(line -> RecipeLine.builder()
                        .menuItem(item)
                        .ingredient(ingredients.get(line.getIngredientId()))
                        .quantity(MoneyUtil.qty(line.getQuantity()))
                        .build())
                .toList());
        return saved.stream()
                .sorted(Comparator.comparing(line -> line.getIngredient().getName(), String.CASE_INSENSITIVE_ORDER))
                .map(menuItemMapper::toRecipeLineResponse)
                .toList();
    }

    private MenuItemResponse toResponse(MenuItem item) {
        MenuItemResponse response = menuItemMapper.toResponse(item);
        response.setHasRecipe(recipeLineRepository.existsByMenuItemId(item.getId()));
        return response;
    }

    private MenuItem findWithCategory(Long id) {
        return menuItemRepository.findWithCategoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Menu item", id));
    }

    private void ensureItemExists(Long id) {
        if (!menuItemRepository.existsById(id)) {
            throw new ResourceNotFoundException("Menu item", id);
        }
    }

    private Category findCategory(Long id) {
        return categoryRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Category", id));
    }

    private void normalize(MenuItemRequest request) {
        request.setCode(request.getCode().trim().toUpperCase(Locale.ROOT));
        request.setName(request.getName().trim());
        request.setPrice(MoneyUtil.scale(request.getPrice()));
        request.setDescription(TextUtil.blankToNull(request.getDescription()));
        request.setImageUrl(TextUtil.blankToNull(request.getImageUrl()));
    }

    private static DuplicateResourceException duplicateCode() {
        return new DuplicateResourceException("code", "A menu item with this code already exists");
    }
}
