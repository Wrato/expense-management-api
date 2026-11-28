package cl.rendiciones.expensemanagement.providercategory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateProviderCategoryRequest(

        @NotBlank
        @Size(max = 120)
        String name

) {
}
