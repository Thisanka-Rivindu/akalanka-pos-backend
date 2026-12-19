package lk.acpt.akalanka_hotel_pos_backend.exception;

import org.springframework.http.HttpStatus;

import java.math.BigDecimal;
import java.util.List;

public class InsufficientStockException extends ApiException {

    public record Shortage(String ingredient, BigDecimal required, BigDecimal available, String unit, String item) {
    }

    public InsufficientStockException(String message, List<Shortage> shortages) {
        super(HttpStatus.CONFLICT, "INSUFFICIENT_STOCK", message, shortages);
    }
}
