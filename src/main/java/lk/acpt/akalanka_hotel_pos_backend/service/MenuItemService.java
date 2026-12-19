package lk.acpt.akalanka_hotel_pos_backend.service;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.MenuItemRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.RecipeLineRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.MenuItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.PosItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.RecipeLineResponse;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface MenuItemService {

    /** All filters are optional. Search matches the name or the code. */
    PageResponse<MenuItemResponse> list(Long categoryId, String search, Boolean active, Pageable pageable);

    MenuItemResponse get(Long id);

    MenuItemResponse create(MenuItemRequest request);

    MenuItemResponse update(Long id, MenuItemRequest request);

    MenuItemResponse setActive(Long id, boolean active);

    /** Active items in active categories, with availability from current stock (spec ITM-8). */
    List<PosItemResponse> posItems();

    List<RecipeLineResponse> getRecipe(Long itemId);

    /** Replaces the whole recipe. An empty list removes it, so the item deducts no stock (spec ITM-5). */
    List<RecipeLineResponse> replaceRecipe(Long itemId, List<RecipeLineRequest> lines);
}
