package cl.rendiciones.expensemanagement.expensecategory.dto;

import cl.rendiciones.expensemanagement.expensecategory.entity.ExpenseCategory;

import java.time.OffsetDateTime;

public record ExpenseCategoryResponse(
        Long id,
        String code,
        String name,
        String description,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static ExpenseCategoryResponse from(
            ExpenseCategory category
    ) {
        return new ExpenseCategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.getDescription(),
                category.isActive(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
