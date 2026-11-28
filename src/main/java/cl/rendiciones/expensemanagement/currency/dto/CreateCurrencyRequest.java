package cl.rendiciones.expensemanagement.currency.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateCurrencyRequest(

        @NotBlank
        @Pattern(
                regexp = "^[A-Za-z]{2,3}$",
                message = "El código debe contener entre 2 y 3 letras"
        )
        String code,

        @NotBlank
        @Size(max = 80)
        String name

) {
}
