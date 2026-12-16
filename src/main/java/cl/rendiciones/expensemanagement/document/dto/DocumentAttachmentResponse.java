package cl.rendiciones.expensemanagement.document.dto;

import cl.rendiciones.expensemanagement.document.entity.DocumentAttachment;
import java.time.OffsetDateTime;

public record DocumentAttachmentResponse(
        Long id, String url, OffsetDateTime createdAt
) {
    public static DocumentAttachmentResponse from(DocumentAttachment attachment) {
        return new DocumentAttachmentResponse(
                attachment.getId(), attachment.getObjectKey(), attachment.getCreatedAt());
    }
}
