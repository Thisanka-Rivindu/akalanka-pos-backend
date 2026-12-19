package lk.acpt.akalanka_hotel_pos_backend.exception;

import org.springframework.http.HttpStatus;

public class DiscountLimitExceededException extends ApiException {

    public DiscountLimitExceededException(String message) {
        super(HttpStatus.FORBIDDEN, "DISCOUNT_LIMIT_EXCEEDED", message);
    }
}
