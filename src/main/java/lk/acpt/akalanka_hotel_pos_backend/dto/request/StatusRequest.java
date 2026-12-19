package lk.acpt.akalanka_hotel_pos_backend.dto.request;

import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Body for PATCH .../status endpoints (activate / deactivate). */
@Getter
@Setter
@NoArgsConstructor
public class StatusRequest {

    @NotNull(message = "Active flag is required")
    private Boolean active;
}
