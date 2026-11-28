package cl.rendiciones.expensemanagement.costcenter.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeCostCenterStatusRequest(
        @NotNull Boolean active
) {
}
