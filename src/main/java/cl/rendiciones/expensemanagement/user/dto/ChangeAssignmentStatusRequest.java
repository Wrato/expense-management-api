package cl.rendiciones.expensemanagement.user.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeAssignmentStatusRequest(
        @NotNull Boolean active
) {
}
