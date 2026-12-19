package lk.acpt.akalanka_hotel_pos_backend.mapper;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.MenuItemRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.MenuItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.PosItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.RecipeLineResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.MenuItem;
import lk.acpt.akalanka_hotel_pos_backend.entity.RecipeLine;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

/** Fields that need recipe data (hasRecipe, available, portionsAvailable) are filled in by the service. */
@Mapper
public interface MenuItemMapper {

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "hasRecipe", ignore = true)
    MenuItemResponse toResponse(MenuItem item);

    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
    @Mapping(target = "hasRecipe", ignore = true)
    @Mapping(target = "available", ignore = true)
    @Mapping(target = "portionsAvailable", ignore = true)
    PosItemResponse toPosResponse(MenuItem item);

    /** The category is set by the service; new items start active. */
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "active", ignore = true)
    MenuItem toEntity(MenuItemRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "category", ignore = true)
    @Mapping(target = "active", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void update(MenuItemRequest request, @MappingTarget MenuItem item);

    @Mapping(target = "ingredientId", source = "ingredient.id")
    @Mapping(target = "ingredientName", source = "ingredient.name")
    @Mapping(target = "unit", source = "ingredient.unit")
    @Mapping(target = "currentStock", source = "ingredient.currentStock")
    @Mapping(target = "ingredientActive", source = "ingredient.active")
    RecipeLineResponse toRecipeLineResponse(RecipeLine line);
}
