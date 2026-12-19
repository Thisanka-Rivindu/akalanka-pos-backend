package lk.acpt.akalanka_hotel_pos_backend.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

import java.util.ArrayList;
import java.util.List;

/** Base class for all custom exceptions. The global handler turns it into an ErrorResponse. */
@Getter
public abstract class ApiException extends RuntimeException {

    private final HttpStatus status;
    private final String code;
    private final List<Object> details;

    protected ApiException(HttpStatus status, String code, String message) {
        this(status, code, message, new ArrayList<>());
    }

    protected ApiException(HttpStatus status, String code, String message, List<?> details) {
        super(message);
        this.status = status;
        this.code = code;
        this.details = new ArrayList<>(details);
    }
}
