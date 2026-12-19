package lk.acpt.akalanka_hotel_pos_backend.mapper;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.IngredientRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.IngredientResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Ingredient;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper
public interface IngredientMapper {

    IngredientResponse toResponse(Ingredient ingredient);

    /** Stock starts at 0 and the ingredient starts active (builder defaults). */
    @Mapping(target = "currentStock", ignore = true)
    @Mapping(target = "active", ignore = true)
    Ingredient toEntity(IngredientRequest request);

    /** Never touches stock or the active flag: those change only through their own endpoints. */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "currentStock", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(IngredientRequest request, @MappingTarget Ingredient ingredient);
}
