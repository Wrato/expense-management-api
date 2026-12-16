package cl.rendiciones.expensemanagement.rendition.dto;

import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import java.time.OffsetDateTime;

public record RenditionResponse(Long id, Long tenantId, Long employeeId, String title, String description,
        String status, int revisionRound, OffsetDateTime submittedAt, OffsetDateTime approvedAt,
        OffsetDateTime closedAt, OffsetDateTime createdAt, OffsetDateTime updatedAt) {
    public static RenditionResponse from(Rendition r) {
        return new RenditionResponse(r.getId(), r.getTenantId(), r.getEmployeeId(), r.getTitle(), r.getDescription(),
                r.getStatus(), r.getRevisionRound(), r.getSubmittedAt(), r.getApprovedAt(), r.getClosedAt(),
                r.getCreatedAt(), r.getUpdatedAt());
    }
}
