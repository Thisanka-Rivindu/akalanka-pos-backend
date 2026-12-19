package lk.acpt.akalanka_hotel_pos_backend.exception;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.FieldErrorDto;
import lombok.Getter;
import org.springframework.http.HttpStatus;

/** A unique value (username, phone, code, name) is already used. */
@Getter
public class DuplicateResourceException extends ApiException {

    private final String field;

    public DuplicateResourceException(String field, String message) {
        super(HttpStatus.CONFLICT, "DUPLICATE", message);
        this.field = field;
    }

    public FieldErrorDto toFieldError() {
        return new FieldErrorDto(field, getMessage());
    }
}
