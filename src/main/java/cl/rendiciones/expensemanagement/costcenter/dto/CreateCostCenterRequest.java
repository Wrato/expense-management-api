package cl.rendiciones.expensemanagement.costcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record CreateCostCenterRequest(

        @NotNull
        @Positive
        Long tenantId,

        @Positive
        Long parentId,

        @NotBlank
        @Size(max = 32)
        @Pattern(
                regexp = "^[A-Za-z0-9_-]+$",
                message = "El código solo permite letras, números, guiones y guiones bajos"
        )
        String code,

        @NotBlank
        @Size(max = 140)
        String name

) {
}
