package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.IngredientRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.IngredientResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import lk.acpt.akalanka_hotel_pos_backend.exception.BadRequestException;
import lk.acpt.akalanka_hotel_pos_backend.exception.DuplicateResourceException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.IngredientMapper;
import lk.acpt.akalanka_hotel_pos_backend.repository.IngredientRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.RecipeLineRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.StockMovementRepository;
import lk.acpt.akalanka_hotel_pos_backend.service.IngredientService;
import lk.acpt.akalanka_hotel_pos_backend.util.MoneyUtil;
import lk.acpt.akalanka_hotel_pos_backend.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class IngredientServiceImpl implements IngredientService {

    private final IngredientRepository ingredientRepository;
    private final StockMovementRepository stockMovementRepository;
    private final RecipeLineRepository recipeLineRepository;
    private final IngredientMapper ingredientMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<IngredientResponse> list(String search, Boolean active, Boolean lowStock, Pageable pageable) {
        return PageResponse.of(ingredientRepository.search(TextUtil.blankToNull(search), active, lowStock, pageable),
                ingredientMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public IngredientResponse get(Long id) {
        return ingredientMapper.toResponse(find(id));
    }

    @Override
    @Transactional
    public IngredientResponse create(IngredientRequest request) {
        normalize(request);
        if (ingredientRepository.existsByNameIgnoreCase(request.getName())) {
            throw duplicateName();
        }
        return ingredientMapper.toResponse(ingredientRepository.save(ingredientMapper.toEntity(request)));
    }

    @Override
    @Transactional
    public IngredientResponse update(Long id, IngredientRequest request) {
        Ingredient ingredient = find(id);
        normalize(request);
        if (ingredientRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
            throw duplicateName();
        }
        // Past movements and recipes are stored in the old unit, so switching it would change their meaning.
        if (request.getUnit() != ingredient.getUnit()) {
            if (stockMovementRepository.existsByIngredientId(id)) {
                throw new BadRequestException(
                        "The unit can't be changed after stock has been recorded for this ingredient");
            }
            if (recipeLineRepository.existsByIngredientId(id)) {
                throw new BadRequestException(
                        "The unit can't be changed while this ingredient is used in a recipe");
            }
        }
        ingredientMapper.update(request, ingredient);
        return ingredientMapper.toResponse(ingredient);
    }

    @Override
    @Transactional
    public IngredientResponse setActive(Long id, boolean active) {
        Ingredient ingredient = find(id);
        ingredient.setActive(active);
        return ingredientMapper.toResponse(ingredient);
    }

    private Ingredient find(Long id) {
        return ingredientRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Ingredient", id));
    }

    private void normalize(IngredientRequest request) {
        request.setName(request.getName().trim());
        request.setReorderLevel(MoneyUtil.qty(request.getReorderLevel()));
        if (request.getCostPerUnit() != null) {
            request.setCostPerUnit(MoneyUtil.scale(request.getCostPerUnit()));
        }
    }

    private static DuplicateResourceException duplicateName() {
        return new DuplicateResourceException("name", "An ingredient with this name already exists");
    }
}
