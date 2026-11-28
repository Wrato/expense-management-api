package cl.rendiciones.expensemanagement.expensecategory.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateExpenseCategoryRequest(

        @NotBlank
        @Size(max = 120)
        String name,

        @Size(max = 255)
        String description

) {
}
