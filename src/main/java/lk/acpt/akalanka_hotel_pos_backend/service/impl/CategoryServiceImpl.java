package lk.acpt.akalanka_hotel_pos_backend.service.impl;

import lk.acpt.akalanka_hotel_pos_backend.dto.request.CategoryRequest;
import lk.acpt.akalanka_hotel_pos_backend.dto.response.CategoryResponse;
import lk.acpt.akalanka_hotel_pos_backend.entity.Category;
import lk.acpt.akalanka_hotel_pos_backend.exception.DuplicateResourceException;
import lk.acpt.akalanka_hotel_pos_backend.exception.ResourceNotFoundException;
import lk.acpt.akalanka_hotel_pos_backend.mapper.CategoryMapper;
import lk.acpt.akalanka_hotel_pos_backend.repository.CategoryRepository;
import lk.acpt.akalanka_hotel_pos_backend.security.SecurityUtils;
import lk.acpt.akalanka_hotel_pos_backend.service.CategoryService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryRepository categoryRepository;
    private final CategoryMapper categoryMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CategoryResponse> list(Boolean active) {
        Boolean filter = SecurityUtils.isAdmin() ? active : Boolean.TRUE;
        return categoryRepository.findAllOrdered(filter).stream().map(categoryMapper::toResponse).toList();
    }

    @Override
    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        request.setName(request.getName().trim());
        if (categoryRepository.existsByNameIgnoreCase(request.getName())) {
            throw duplicateName();
        }
        Category category = categoryMapper.toEntity(request);
        category.setActive(request.getActive() == null || request.getActive());
        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    @Transactional
    public CategoryResponse update(Long id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category", id));
        request.setName(request.getName().trim());
        if (categoryRepository.existsByNameIgnoreCaseAndIdNot(request.getName(), id)) {
            throw duplicateName();
        }
        categoryMapper.update(request, category);
        if (request.getActive() != null) {
            category.setActive(request.getActive());
        }
        return categoryMapper.toResponse(category);
    }

    private static DuplicateResourceException duplicateName() {
        return new DuplicateResourceException("name", "A category with this name already exists");
    }
}
