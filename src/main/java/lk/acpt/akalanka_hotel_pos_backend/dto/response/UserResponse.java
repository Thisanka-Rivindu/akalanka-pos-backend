package lk.acpt.akalanka_hotel_pos_backend.dto.response;

import lk.acpt.akalanka_hotel_pos_backend.entity.enums.Role;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UserResponse {
    private Long id;
    private String fullName;
    private String username;
    private Role role;
    private boolean active;
    private boolean mustChangePassword;
    private LocalDateTime createdAt;
}
