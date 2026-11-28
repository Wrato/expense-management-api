package cl.rendiciones.expensemanagement.provider.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeProviderStatusRequest(
        @NotNull Boolean active
) {
}
