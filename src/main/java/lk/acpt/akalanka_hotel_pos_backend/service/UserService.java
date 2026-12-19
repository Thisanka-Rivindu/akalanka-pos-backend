package lk.acpt.akalanka_hotel_pos_backend.service;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.ResetPasswordRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.UserRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.UserResponse;
import org.springframework.data.domain.Pageable;

public interface UserService {

    PageResponse<UserResponse> list(String search, Pageable pageable);

    UserResponse get(Long id);

    UserResponse create(UserRequest request);

    UserResponse update(Long id, UserRequest request);

    UserResponse setActive(Long id, boolean active);

    void resetPassword(Long id, ResetPasswordRequest request);
}
