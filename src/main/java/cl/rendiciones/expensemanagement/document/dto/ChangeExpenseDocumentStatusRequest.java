package cl.rendiciones.expensemanagement.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record ChangeExpenseDocumentStatusRequest(
        @NotBlank
        @Pattern(regexp = "PENDING")
        String status
) { }
