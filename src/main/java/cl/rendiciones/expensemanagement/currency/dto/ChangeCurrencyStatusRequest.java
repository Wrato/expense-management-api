
package cl.rendiciones.expensemanagement.currency.dto;

import jakarta.validation.constraints.NotNull;

public record ChangeCurrencyStatusRequest(
        @NotNull Boolean active
) {
}
