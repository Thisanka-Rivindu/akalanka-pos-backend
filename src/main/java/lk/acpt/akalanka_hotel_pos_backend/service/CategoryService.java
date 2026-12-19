package lk.acpt.akalanka_hotel_pos_backend.service;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.CategoryRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.CategoryResponse;

import java.util.List;

public interface CategoryService {

    /** Ordered by display order, then name. Cashiers always get active categories only. */
    List<CategoryResponse> list(Boolean active);

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Long id, CategoryRequest request);
}
