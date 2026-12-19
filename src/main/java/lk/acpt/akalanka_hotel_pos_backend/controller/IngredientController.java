package lk.acpt.akalanka_hotel_pos_backend.controller;

import jakarta.validation.Valid;
import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.IngredientRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StatusRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.IngredientResponse;
import lk.acpt.akalanka_hotel_pos_backend.service.IngredientService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class IngredientController {

    private final IngredientService ingredientService;

    /** {@code ?lowStock=true} doubles as the admin menu's low-stock badge count (use {@code totalElements}). */
    @GetMapping
    public ResponseEntity<PageResponse<IngredientResponse>> list(
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Boolean lowStock,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(ingredientService.list(search, active, lowStock, pageable));
    }

    @GetMapping("/{id}")
    public ResponseEntity<IngredientResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(ingredientService.get(id));
    }

    @PostMapping
    public ResponseEntity<IngredientResponse> create(@Valid @RequestBody IngredientRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ingredientService.create(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<IngredientResponse> update(@PathVariable Long id,
                                                     @Valid @RequestBody IngredientRequest request) {
        return ResponseEntity.ok(ingredientService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<IngredientResponse> setStatus(@PathVariable Long id,
                                                        @Valid @RequestBody StatusRequest request) {
        return ResponseEntity.ok(ingredientService.setActive(id, request.getActive()));
    }
}
