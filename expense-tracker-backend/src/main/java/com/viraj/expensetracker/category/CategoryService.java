package com.viraj.expensetracker.category;

import com.viraj.expensetracker.category.dto.CategoryRequest;
import com.viraj.expensetracker.category.dto.CategoryResponse;
import com.viraj.expensetracker.common.exception.BadRequestException;
import com.viraj.expensetracker.common.exception.ResourceNotFoundException;
import com.viraj.expensetracker.user.CurrentUserService;
import com.viraj.expensetracker.user.User;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository categoryRepository;
    private final CurrentUserService currentUserService;

    public CategoryService(CategoryRepository categoryRepository, CurrentUserService currentUserService) {
        this.categoryRepository = categoryRepository;
        this.currentUserService = currentUserService;
    }

    @Transactional(readOnly = true)
    public List<CategoryResponse> findAllVisible() {
        User user = currentUserService.getCurrentUser();
        return categoryRepository.findVisibleToUser(user.getId()).stream().map(this::toResponse).toList();
    }

    @Transactional
    public CategoryResponse create(CategoryRequest request) {
        User user = currentUserService.getCurrentUser();
        Category category = new Category(user, request.name().trim(), request.type(), request.color().toUpperCase());
        return toResponse(categoryRepository.save(category));
    }

    @Transactional
    public CategoryResponse update(Integer categoryId, CategoryRequest request) {
        User user = currentUserService.getCurrentUser();
        Category category = categoryRepository.findByIdAndUserId(categoryId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found for current user"));
        category.setName(request.name().trim());
        category.setType(request.type());
        category.setColor(request.color().toUpperCase());
        return toResponse(category);
    }

    @Transactional
    public void delete(Integer categoryId) {
        User user = currentUserService.getCurrentUser();
        Category category = categoryRepository.findByIdAndUserId(categoryId, user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found for current user"));
        if (category.isGlobal()) {
            throw new BadRequestException("Default categories cannot be deleted");
        }
        categoryRepository.delete(category);
    }

    @Transactional(readOnly = true)
    public Category getVisibleCategory(Integer categoryId, Integer userId) {
        return categoryRepository.findVisibleById(categoryId, userId)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
    }

    private CategoryResponse toResponse(Category category) {
        Integer userId = category.getUser() == null ? null : category.getUser().getId();
        return new CategoryResponse(category.getId(), userId, category.getName(), category.getType(), category.getColor(), category.isGlobal());
    }
}
