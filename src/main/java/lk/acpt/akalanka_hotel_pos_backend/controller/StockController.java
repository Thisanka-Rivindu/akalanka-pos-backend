package lk.acpt.akalanka_hotel_pos_backend.controller;

import jakarta.validation.Valid;
import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockAdjustmentRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StockInRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.StockMovementResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.enums.StockMovementType;
import lk.acpt.akalanka_hotel_pos_backend.service.StockService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.web.SortDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/stock")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class StockController {

    private final StockService stockService;

    @PostMapping("/in")
    public ResponseEntity<StockMovementResponse> stockIn(@Valid @RequestBody StockInRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockService.stockIn(request));
    }

    @PostMapping("/adjustments")
    public ResponseEntity<StockMovementResponse> adjust(@Valid @RequestBody StockAdjustmentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(stockService.adjust(request));
    }

    /** Newest first by default. {@code from} and {@code to} are inclusive dates, e.g. {@code 2026-12-19}. */
    @GetMapping("/movements")
    public ResponseEntity<PageResponse<StockMovementResponse>> movements(
            @RequestParam(required = false) Long ingredientId,
            @RequestParam(required = false) StockMovementType type,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate from,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate to,
            @PageableDefault(size = 20)
            @SortDefault.SortDefaults({
                    @SortDefault(sort = "movementTime", direction = Sort.Direction.DESC),
                    @SortDefault(sort = "id", direction = Sort.Direction.DESC)
            }) Pageable pageable) {
        return ResponseEntity.ok(stockService.movements(ingredientId, type, from, to, pageable));
    }
}
