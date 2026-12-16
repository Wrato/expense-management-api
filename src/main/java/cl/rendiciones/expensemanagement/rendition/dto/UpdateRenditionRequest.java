package cl.rendiciones.expensemanagement.rendition.dto;

import jakarta.validation.constraints.*;

public record UpdateRenditionRequest(@NotBlank @Size(max = 200) String title, String description) { }
