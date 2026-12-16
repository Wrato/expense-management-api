package cl.rendiciones.expensemanagement.rendition.dto;

import jakarta.validation.constraints.*;

public record CreateRenditionRequest(@NotNull @Positive Long tenantId, @NotNull @Positive Long employeeId,
        @NotBlank @Size(max = 200) String title, String description) { }
