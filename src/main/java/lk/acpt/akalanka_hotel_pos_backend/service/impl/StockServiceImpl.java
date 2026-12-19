package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockAdjustmentRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockInRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.StockMovementResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import lk.acpt.akalanka_hotel_pos_backend.entity.StockMovement;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.StockMovementType;
import lk.acpt.akalanka_hotel_pos_backend.exception.BadRequestException;
import lk.acpt.akalanka_hotel_pos_backend.exception.InsufficientStockException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.StockMovementMapper;
import lk.acpt.akalanka_hotel_pos_backend.repository.IngredientRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.StockMovementRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.UserRepository;
import lk.acpt.akalanka_hotel_pos_backend.security.SecurityUtils;
import lk.acpt.akalanka_hotel_pos_backend.service.StockService;
import lk.acpt.akalanka_hotel_pos_backend.util.DateUtil;
import lk.acpt.akalanka_hotel_pos_backend.util.MoneyUtil;
import lk.acpt.akalanka_hotel_pos_backend.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StockServiceImpl implements StockService {

    private final IngredientRepository ingredientRepository;
    private final StockMovementRepository stockMovementRepository;
    private final UserRepository userRepository;
    private final StockMovementMapper stockMovementMapper;

    @Override
    @Transactional
    public StockMovementResponse stockIn(StockInRequest request) {
        Ingredient ingredient = lock(request.getIngredientId());
        if (!ingredient.isActive()) {
            throw new BadRequestException("'" + ingredient.getName() + "' is inactive. Activate it before adding stock");
        }
        BigDecimal quantity = MoneyUtil.qty(request.getQuantity());
        if (quantity.signum() <= 0) {
            throw new BadRequestException("Quantity must be greater than 0");
        }
        StockMovement movement = apply(ingredient, StockMovementType.STOCK_IN, quantity, request.getNote());
        if (request.getUnitCost() != null) {
            movement.setUnitCost(MoneyUtil.scale(request.getUnitCost()));
        }
        return stockMovementMapper.toResponse(stockMovementRepository.save(movement));
    }

    @Override
    @Transactional
    public StockMovementResponse adjust(StockAdjustmentRequest request) {
        // Inactive ingredients can still be adjusted, so leftover stock of a discontinued item can be written off.
        Ingredient ingredient = lock(request.getIngredientId());
        BigDecimal change = MoneyUtil.qty(request.getQuantityChange());
        if (change.signum() == 0) {
            throw new BadRequestException("Quantity change can't be 0");
        }
        BigDecimal after = ingredient.getCurrentStock().add(change);
        if (after.signum() < 0) {
            throw new InsufficientStockException(
                    "Not enough stock of " + ingredient.getName() + " to remove " + change.negate()
                            + " " + ingredient.getUnit(),
                    List.of(new InsufficientStockException.Shortage(ingredient.getName(), change.negate(),
                            ingredient.getCurrentStock(), ingredient.getUnit().name(), null)));
        }
        StockMovement movement = apply(ingredient, StockMovementType.ADJUSTMENT, change, request.getNote());
        movement.setReason(request.getReason());
        return stockMovementMapper.toResponse(stockMovementRepository.save(movement));
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StockMovementResponse> movements(Long ingredientId, StockMovementType type,
                                                         LocalDate from, LocalDate to, Pageable pageable) {
        if (from != null && to != null && from.isAfter(to)) {
            throw new BadRequestException("'From' date must be on or before 'to' date");
        }
        return PageResponse.of(stockMovementRepository.search(ingredientId, type,
                        from == null ? null : DateUtil.startOfDay(from),
                        to == null ? null : DateUtil.endOfDayExclusive(to),
                        pageable),
                stockMovementMapper::toResponse);
    }

    /** Loads the ingredient with a row lock held until the transaction ends (architecture §5.2). */
    private Ingredient lock(Long ingredientId) {
        return ingredientRepository.findAllByIdForUpdate(List.of(ingredientId)).stream()
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient", ingredientId));
    }

    /** Changes the stock level and builds the matching movement record (spec STK-5). */
    private StockMovement apply(Ingredient ingredient, StockMovementType type, BigDecimal change, String note) {
        BigDecimal after = MoneyUtil.qty(ingredient.getCurrentStock().add(change));
        ingredient.setCurrentStock(after);
        return StockMovement.builder()
                .ingredient(ingredient)
                .type(type)
                .quantityChange(change)
                .stockAfter(after)
                .note(TextUtil.blankToNull(note))
                .user(userRepository.getReferenceById(SecurityUtils.currentUserId()))
                .movementTime(DateUtil.now())
                .build();
    }
}
