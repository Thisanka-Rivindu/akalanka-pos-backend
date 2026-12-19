package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockAdjustmentRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockInRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.StockMovementResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import lk.acpt.akalanka_hotel_pos_backend.entity.StockMovement;
import lk.acpt.akalanka_hotel_pos_backend.entity.User;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.AdjustmentReason;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.IngredientUnit;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.Role;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.StockMovementType;
import lk.acpt.akalanka_hotel_pos_backend.exception.BadRequestException;
import lk.acpt.akalanka_hotel_pos_backend.exception.InsufficientStockException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.StockMovementMapperImpl;
import lk.acpt.akalanka_hotel_pos_backend.repository.IngredientRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.StockMovementRepository;
import lk.acpt.akalanka_hotel_pos_backend.repository.UserRepository;
import lk.acpt.akalanka_hotel_pos_backend.security.AuthUserPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StockServiceImplTest {

    private IngredientRepository ingredientRepository;
    private StockMovementRepository stockMovementRepository;
    private StockServiceImpl service;
    private User admin;

    @BeforeEach
    void setUp() {
        ingredientRepository = mock(IngredientRepository.class);
        stockMovementRepository = mock(StockMovementRepository.class);
        UserRepository userRepository = mock(UserRepository.class);
        service = new StockServiceImpl(ingredientRepository, stockMovementRepository, userRepository,
                new StockMovementMapperImpl());

        admin = User.builder().fullName("System Admin").username("admin").passwordHash("x").role(Role.ADMIN).build();
        admin.setId(1L);
        AuthUserPrincipal principal = new AuthUserPrincipal(admin);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null, principal.getAuthorities()));
        when(userRepository.getReferenceById(1L)).thenReturn(admin);
        when(stockMovementRepository.save(any(StockMovement.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void stockInIncreasesStockAndRecordsMovement() {
        Ingredient chicken = ingredient("Chicken", "1000.000", true);
        StockInRequest request = new StockInRequest();
        request.setIngredientId(10L);
        request.setQuantity(new BigDecimal("2500"));
        request.setUnitCost(new BigDecimal("1.5"));
        request.setNote("  Weekly purchase  ");

        StockMovementResponse response = service.stockIn(request);

        assertThat(chicken.getCurrentStock()).isEqualByComparingTo("3500");
        assertThat(response.getType()).isEqualTo(StockMovementType.STOCK_IN);
        assertThat(response.getQuantityChange()).isEqualByComparingTo("2500");
        assertThat(response.getStockAfter()).isEqualByComparingTo("3500");
        assertThat(response.getUnitCost()).isEqualByComparingTo("1.50");
        assertThat(response.getNote()).isEqualTo("Weekly purchase");
        assertThat(response.getIngredientName()).isEqualTo("Chicken");
        assertThat(response.getUnit()).isEqualTo(IngredientUnit.G);
        assertThat(response.getUserFullName()).isEqualTo("System Admin");
        assertThat(response.getMovementTime()).isNotNull();
    }

    @Test
    void stockInIsRejectedForInactiveIngredient() {
        ingredient("Chicken", "0", false);
        StockInRequest request = new StockInRequest();
        request.setIngredientId(10L);
        request.setQuantity(BigDecimal.ONE);

        assertThatThrownBy(() -> service.stockIn(request)).isInstanceOf(BadRequestException.class);
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    void negativeAdjustmentReducesStock() {
        Ingredient chicken = ingredient("Chicken", "1000.000", true);

        StockMovementResponse response = service.adjust(adjustment("-250.5", AdjustmentReason.WASTAGE));

        assertThat(chicken.getCurrentStock()).isEqualByComparingTo("749.5");
        assertThat(response.getType()).isEqualTo(StockMovementType.ADJUSTMENT);
        assertThat(response.getQuantityChange()).isEqualByComparingTo("-250.5");
        assertThat(response.getStockAfter()).isEqualByComparingTo("749.5");
        assertThat(response.getReason()).isEqualTo(AdjustmentReason.WASTAGE);
    }

    @Test
    void adjustmentMayBringStockExactlyToZero() {
        Ingredient chicken = ingredient("Chicken", "300", true);

        service.adjust(adjustment("-300", AdjustmentReason.COUNT_CORRECTION));

        assertThat(chicken.getCurrentStock()).isEqualByComparingTo("0");
    }

    @Test
    void adjustmentCannotMakeStockNegative() {
        Ingredient chicken = ingredient("Chicken", "300", true);

        assertThatThrownBy(() -> service.adjust(adjustment("-450", AdjustmentReason.DAMAGE)))
                .isInstanceOf(InsufficientStockException.class)
                .satisfies(ex -> {
                    var shortage = (InsufficientStockException.Shortage)
                            ((InsufficientStockException) ex).getDetails().get(0);
                    assertThat(shortage.required()).isEqualByComparingTo("450");
                    assertThat(shortage.available()).isEqualByComparingTo("300");
                    assertThat(shortage.unit()).isEqualTo("G");
                });
        assertThat(chicken.getCurrentStock()).isEqualByComparingTo("300");
        verify(stockMovementRepository, never()).save(any());
    }

    @Test
    void zeroAdjustmentIsRejected() {
        ingredient("Chicken", "300", true);

        assertThatThrownBy(() -> service.adjust(adjustment("0", AdjustmentReason.OTHER)))
                .isInstanceOf(BadRequestException.class);
    }

    @Test
    void inactiveIngredientCanStillBeWrittenOff() {
        Ingredient chicken = ingredient("Chicken", "300", false);

        service.adjust(adjustment("-300", AdjustmentReason.WASTAGE));

        assertThat(chicken.getCurrentStock()).isEqualByComparingTo("0");
    }

    @Test
    void unknownIngredientIsNotFound() {
        when(ingredientRepository.findAllByIdForUpdate(List.of(99L))).thenReturn(List.of());
        StockAdjustmentRequest request = adjustment("1", AdjustmentReason.OTHER);
        request.setIngredientId(99L);

        assertThatThrownBy(() -> service.adjust(request)).isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void movementsRejectReversedDateRange() {
        assertThatThrownBy(() -> service.movements(null, null,
                LocalDate.of(2026, 12, 20), LocalDate.of(2026, 12, 19), null))
                .isInstanceOf(BadRequestException.class);
    }

    private Ingredient ingredient(String name, String stock, boolean active) {
        Ingredient ingredient = Ingredient.builder()
                .name(name)
                .unit(IngredientUnit.G)
                .currentStock(new BigDecimal(stock))
                .reorderLevel(new BigDecimal("500"))
                .active(active)
                .build();
        ingredient.setId(10L);
        when(ingredientRepository.findAllByIdForUpdate(List.of(10L))).thenReturn(List.of(ingredient));
        return ingredient;
    }

    private static StockAdjustmentRequest adjustment(String change, AdjustmentReason reason) {
        StockAdjustmentRequest request = new StockAdjustmentRequest();
        request.setIngredientId(10L);
        request.setQuantityChange(new BigDecimal(change));
        request.setReason(reason);
        return request;
    }
}
