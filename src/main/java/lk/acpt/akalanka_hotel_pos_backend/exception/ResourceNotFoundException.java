package lk.acpt.akalanka_hotel_pos_backend.exception;

import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {

    public ResourceNotFoundException(String message) {
        super(HttpStatus.NOT_FOUND, "NOT_FOUND", message);
    }

    public ResourceNotFoundException(String resource, Object id) {
        this(resource + " not found with id " + id);
    }
}
