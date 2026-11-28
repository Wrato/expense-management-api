package cl.rendiciones.expensemanagement.providercategory.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeProviderCategoryStatusRequest(
        @NotNull Boolean active
) {
}
