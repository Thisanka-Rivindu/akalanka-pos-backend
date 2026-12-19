package lk.acpt.akalanka_hotel_pos_backend.service;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockAdjustmentRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockInRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.StockMovementResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.StockMovementType;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;

public interface StockService {

    StockMovementResponse stockIn(StockInRequest request);

    StockMovementResponse adjust(StockAdjustmentRequest request);

    /** All filters are optional. {@code from} and {@code to} are inclusive business dates (Asia/Colombo). */
    PageResponse<StockMovementResponse> movements(Long ingredientId, StockMovementType type,
                                                  LocalDate from, LocalDate to, Pageable pageable);
}
