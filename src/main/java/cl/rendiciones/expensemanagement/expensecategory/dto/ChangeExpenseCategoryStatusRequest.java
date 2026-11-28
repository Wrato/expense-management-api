package cl.rendiciones.expensemanagement.expensecategory.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeExpenseCategoryStatusRequest(
        @NotNull Boolean active
) {
}
