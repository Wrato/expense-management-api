package cl.rendiciones.expensemanagement.provider.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateProviderRequest(

        @Size(max = 20)
        String taxId,

        @NotBlank
        @Size(max = 200)
        String legalName,

        @Positive
        Long categoryId

) {
}
