package lk.acpt.akalanka_hotel_pos_backend.mapper;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.CategoryRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.CategoryResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/** The optional active flag is applied by the service, since a null Boolean has a different meaning on create and update. */
@Mapper
public interface CategoryMapper {

    CategoryResponse toResponse(Category category);

    @Mapping(target = "active", ignore = true)
    Category toEntity(CategoryRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(CategoryRequest request, @MappingTarget Category category);
}
