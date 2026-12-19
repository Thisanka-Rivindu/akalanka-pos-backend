package lk.acpt.akalanka_hotel_pos_backend.mapper;

import lk.acpt.akalanka_hotel_pos_backend.dto.response.StockMovementResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.StockMovement;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper
public interface StockMovementMapper {

    @Mapping(target = "ingredientId", source = "ingredient.id")
    @Mapping(target = "ingredientName", source = "ingredient.name")
    @Mapping(target = "unit", source = "ingredient.unit")
    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "userFullName", source = "user.fullName")
    StockMovementResponse toResponse(StockMovement movement);
}
