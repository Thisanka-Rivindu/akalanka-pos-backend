package lk.acpt.akalanka_hotel_pos_backend.dto.request;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

/** Create or update a menu item. The active flag changes only through PATCH /api/items/{id}/status. */
@Getter
@Setter
@NoArgsConstructor
public class MenuItemRequest {

    @NotBlank(message = "Code is required")
    @Size(max = 20, message = "Code must be at most 20 characters")
    @Pattern(regexp = "^\\s*[A-Za-z0-9-]+\\s*$", message = "Code can contain only letters, numbers and dashes, e.g. KT-001")
    private String code;

    @NotBlank(message = "Name is required")
    @Size(max = 100, message = "Name must be at most 100 characters")
    private String name;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0", inclusive = false, message = "Price must be greater than Rs. 0.00")
    @Digits(integer = 10, fraction = 2, message = "Price must be a Rs. amount with at most 2 decimal places")
    private BigDecimal price;

    @Size(max = 500, message = "Description must be at most 500 characters")
    private String description;

    @Size(max = 500, message = "Image URL must be at most 500 characters")
    @Pattern(regexp = "^\\s*$|^https?://\\S+$", message = "Image URL must start with http:// or https://")
    private String imageUrl;
}
