package cl.rendiciones.expensemanagement.document.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterDocumentAttachmentRequest(
        @NotBlank @Size(max = 500) String url
) { }
