package lk.acpt.akalanka_hotel_pos_backend.service;

import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.IngredientRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.IngredientResponse;
import org.springframework.data.domain.Pageable;

public interface IngredientService {

    /** All filters are optional. {@code lowStock=true} returns only ingredients at or below their reorder level. */
    PageResponse<IngredientResponse> list(String search, Boolean active, Boolean lowStock, Pageable pageable);

    IngredientResponse get(Long id);

    IngredientResponse create(IngredientRequest request);

    IngredientResponse update(Long id, IngredientRequest request);

    IngredientResponse setActive(Long id, boolean active);
}
