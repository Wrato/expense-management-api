package cl.rendiciones.expensemanagement.currency.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCurrencyRequest(

        @NotBlank
        @Size(max = 80)
        String name

) {
}
