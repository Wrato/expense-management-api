package cl.rendiciones.expensemanagement.providercategory.dto;

import cl.rendiciones.expensemanagement.providercategory.entity.ProviderCategory;

public record ProviderCategoryResponse(
        Long id,
        String code,
        String name,
        boolean active
) {

    public static ProviderCategoryResponse from(
            ProviderCategory category
    ) {
        return new ProviderCategoryResponse(
                category.getId(),
                category.getCode(),
                category.getName(),
                category.isActive()
        );
    }
}
