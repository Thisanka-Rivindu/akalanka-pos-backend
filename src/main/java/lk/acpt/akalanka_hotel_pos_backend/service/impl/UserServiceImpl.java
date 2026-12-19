package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.ResetPasswordRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.UserRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.UserResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.User;
import lk.acpt.akalanka_hotel_pos_backend.exception.BadRequestException;
import lk.acpt.akalanka_hotel_pos_backend.exception.DuplicateResourceException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.UserMapper;
import lk.acpt.akalanka_hotel_pos_backend.repository.UserRepository;
import lk.acpt.akalanka_hotel_pos_backend.security.SecurityUtils;
import lk.acpt.akalanka_hotel_pos_backend.service.UserService;
import lk.acpt.akalanka_hotel_pos_backend.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<UserResponse> list(String search, Pageable pageable) {
        return PageResponse.of(userRepository.search(TextUtil.blankToNull(search), pageable), userMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse get(Long id) {
        return userMapper.toResponse(find(id));
    }

    @Override
    @Transactional
    public UserResponse create(UserRequest request) {
        String username = request.getUsername().trim();
        if (userRepository.existsByUsername(username)) {
            throw new DuplicateResourceException("username", "Username '" + username + "' is already taken");
        }
        if (!StringUtils.hasText(request.getPassword())) {
            throw new BadRequestException("Password is required for a new user");
        }
        User user = User.builder()
                .fullName(request.getFullName().trim())
                .username(username)
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole())
                .active(request.getActive() == null || request.getActive())
                .mustChangePassword(true)
                .build();
        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UserRequest request) {
        User user = find(id);
        String username = request.getUsername().trim();
        if (userRepository.existsByUsernameAndIdNot(username, id)) {
            throw new DuplicateResourceException("username", "Username '" + username + "' is already taken");
        }
        boolean self = id.equals(SecurityUtils.currentUserId());
        if (self && request.getRole() != user.getRole()) {
            throw new BadRequestException("You cannot change your own role");
        }
        if (self && Boolean.FALSE.equals(request.getActive())) {
            throw new BadRequestException("You cannot deactivate your own account");
        }
        user.setFullName(request.getFullName().trim());
        user.setUsername(username);
        user.setRole(request.getRole());
        if (request.getActive() != null) {
            user.setActive(request.getActive());
        }
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public UserResponse setActive(Long id, boolean active) {
        User user = find(id);
        if (!active && id.equals(SecurityUtils.currentUserId())) {
            throw new BadRequestException("You cannot deactivate your own account");
        }
        user.setActive(active);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional
    public void resetPassword(Long id, ResetPasswordRequest request) {
        User user = find(id);
        user.setPasswordHash(passwordEncoder.encode(request.getNewPassword()));
        user.setMustChangePassword(true);
    }

    private User find(Long id) {
        return userRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("User", id));
    }
}
