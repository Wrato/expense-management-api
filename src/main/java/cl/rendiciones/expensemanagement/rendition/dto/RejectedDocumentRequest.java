package cl.rendiciones.expensemanagement.rendition.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record RejectedDocumentRequest(@NotNull @Positive Long documentId, String reason) { }
