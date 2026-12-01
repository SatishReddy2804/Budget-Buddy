package com.budgetbuddy.platform.expense.controller;

import com.budgetbuddy.platform.common.dto.ApiResponse;
import com.budgetbuddy.platform.common.exception.BadRequestException;
import com.budgetbuddy.platform.expense.model.ExpenseCategory;
import com.budgetbuddy.platform.expense.repository.ExpenseCategoryRepository;
import com.budgetbuddy.platform.security.UserPrincipal;
import com.budgetbuddy.platform.user.model.User;
import com.budgetbuddy.platform.user.repository.UserRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
@Tag(name = "Expense Categories", description = "Available system and custom expense categories")
public class CategoryController {

    private final ExpenseCategoryRepository categoryRepository;
    private final UserRepository userRepository;

    @GetMapping
    @Operation(summary = "Get list of available expense categories for user")
    public ResponseEntity<ApiResponse<List<ExpenseCategory>>> getCategories(@AuthenticationPrincipal UserPrincipal userPrincipal) {
        User user = null;
        if (userPrincipal != null) {
            user = userRepository.findById(userPrincipal.getId()).orElse(null);
        }
        List<ExpenseCategory> list = categoryRepository.findAvailableCategoriesForUser(user);
        return ResponseEntity.ok(ApiResponse.success(list));
    }

    @PostMapping
    @Operation(summary = "Create a custom expense category for the authenticated user")
    public ResponseEntity<ApiResponse<ExpenseCategory>> createCategory(
            @AuthenticationPrincipal UserPrincipal userPrincipal,
            @Valid @RequestBody CreateCategoryRequest request) {
        User user = userRepository.findById(userPrincipal.getId())
                .orElseThrow(() -> new BadRequestException("User not found"));

        String trimmedName = request.getName().trim();
        boolean exists = categoryRepository.findAvailableCategoriesForUser(user).stream()
                .anyMatch(c -> c.getName().equalsIgnoreCase(trimmedName));
        if (exists) {
            throw new BadRequestException("A category with this name already exists.");
        }

        ExpenseCategory category = ExpenseCategory.builder()
                .user(user)
                .name(trimmedName)
                .icon(request.getIcon() != null && !request.getIcon().isBlank() ? request.getIcon().trim() : "tag")
                .color(request.getColor() != null && !request.getColor().isBlank() ? request.getColor().trim() : "#3b82f6")
                .isDefault(false)
                .build();

        category = categoryRepository.save(category);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Custom category created", category));
    }

    @Data
    public static class CreateCategoryRequest {
        @NotBlank(message = "Category name is required")
        private String name;
        private String icon;
        private String color;
    }
}
