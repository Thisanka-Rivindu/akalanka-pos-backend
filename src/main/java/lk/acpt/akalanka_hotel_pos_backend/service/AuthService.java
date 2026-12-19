package lk.acpt.akalanka_hotel_pos_backend.service;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.ChangePasswordRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.LoginRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.LoginResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.UserResponse;

public interface AuthService {

    LoginResponse login(LoginRequest request);

    UserResponse me();

    void changePassword(ChangePasswordRequest request);
}
