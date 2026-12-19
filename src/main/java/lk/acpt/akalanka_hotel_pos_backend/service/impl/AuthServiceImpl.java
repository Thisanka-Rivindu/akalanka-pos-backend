package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.ChangePasswordRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.LoginRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.LoginResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.UserResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.User;
import lk.acpt.akalanka_hotel_pos_backend.exception.BadRequestException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.UserMapper;
import lk.acpt.akalanka_hotel_pos_backend.repository.UserRepository;
import lk.acpt.akalanka_hotel_pos_backend.security.AuthUserPrincipal;
import lk.acpt.akalanka_hotel_pos_backend.security.JwtUtil;
import lk.acpt.akalanka_hotel_pos_backend.security.SecurityUtils;
import lk.acpt.akalanka_hotel_pos_backend.service.AuthService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername().trim(), request.getPassword()));
        AuthUserPrincipal principal = (AuthUserPrincipal) auth.getPrincipal();
        User user = findUser(principal.getId());
        log.info("User '{}' logged in", user.getUsername());
        return new LoginResponse(jwtUtil.generateToken(principal), jwtUtil.getExpirationMs(),
                userMapper.toResponse(user));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse me() {
        return userMapper.toResponse(findUser(SecurityUtils.currentUserId()));
    }

    @Override
    @Transactional
    public void changePassword(ChangePasswordRequest request) {
        User user = findUser(SecurityUtils.currentUserId());
        if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPasswordHash())) {
            throw new BadRequestException("Current password is incorrect");
        }
        if (request.getCurrentPassword().equals(request.getNewPassword())) {
            throw new BadRequestException("New password must be different from the current password");
        }
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(false);
    }

    private User findUser(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
