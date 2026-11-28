package cl.rendiciones.expensemanagement.tenant.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeTenantStatusRequest(
        @NotNull Boolean active
) {
}
