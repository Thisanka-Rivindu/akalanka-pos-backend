package lk.acpt.akalanka_hotel_pos_backend.mapper;

import lk.acpt.akalanka_hotel_pos_backend.dto.response.UserResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.User;
import org.mapstruct.Mapper;

@Mapper
public interface UserMapper {

    UserResponse toResponse(User user);
}
