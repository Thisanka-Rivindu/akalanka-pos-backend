package lk.acpt.akalanka_hotel_pos_backend.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lk.acpt.akalanka_hotel_pos_backend.dto.common.PageResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.MenuItemRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.RecipeLineRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.request.StatusRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.MenuItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.PosItemResponse;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.RecipeLineResponse;
import lk.acpt.akalanka_hotel_pos_backend.service.MenuItemService;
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

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemService menuItemService;

    @GetMapping
    public ResponseEntity<PageResponse<MenuItemResponse>> list(
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(size = 20, sort = "name", direction = Sort.Direction.ASC) Pageable pageable) {
        return ResponseEntity.ok(menuItemService.list(categoryId, search, active, pageable));
    }

    /** The order screen's item grid. Not paged: the POS filters by category and search on the client. */
    @GetMapping("/pos")
    public ResponseEntity<List<PosItemResponse>> posItems() {
        return ResponseEntity.ok(menuItemService.posItems());
    }

    @GetMapping("/{id}")
    public ResponseEntity<MenuItemResponse> get(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.get(id));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MenuItemResponse> create(@Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(menuItemService.create(request));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MenuItemResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody MenuItemRequest request) {
        return ResponseEntity.ok(menuItemService.update(id, request));
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<MenuItemResponse> setStatus(@PathVariable Long id,
                                                      @Valid @RequestBody StatusRequest request) {
        return ResponseEntity.ok(menuItemService.setActive(id, request.getActive()));
    }

    @GetMapping("/{id}/recipe")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecipeLineResponse>> getRecipe(@PathVariable Long id) {
        return ResponseEntity.ok(menuItemService.getRecipe(id));
    }

    /** Body is the whole new recipe, e.g. {@code [{"ingredientId": 1, "quantity": 150}]}; {@code []} removes it. */
    @PutMapping("/{id}/recipe")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<RecipeLineResponse>> replaceRecipe(
            @PathVariable Long id,
            @RequestBody @NotNull(message = "Recipe is required")
            @Size(max = 50, message = "A recipe can have at most 50 ingredients")
            List<@Valid @NotNull(message = "Recipe line is required") RecipeLineRequest> lines) {
        return ResponseEntity.ok(menuItemService.replaceRecipe(id, lines));
    }
}
