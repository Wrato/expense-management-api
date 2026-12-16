package cl.rendiciones.expensemanagement.rendition.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.util.List;

public record ApproveRenditionRequest(@NotNull @Positive Long actorId,
        @NotNull List<@NotNull @Valid RejectedDocumentRequest> rejectedDocuments) { }
