package cl.rendiciones.expensemanagement.costcenter.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateCostCenterRequest(

        @NotBlank
        @Size(max = 140)
        String name

) {
}
