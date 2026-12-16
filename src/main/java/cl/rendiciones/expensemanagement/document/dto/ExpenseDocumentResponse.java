package cl.rendiciones.expensemanagement.document.dto;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

public record ExpenseDocumentResponse(
        Long id, Long tenantId, Long employeeId, Long renditionId, Long providerId,
        Long categoryId, Long costCenterId, String folio, LocalDate issueDate,
        BigDecimal totalAmount, BigDecimal vatAmount, String currencyCode,
        String description, String documentType, String status, String source,
        String externalReference, OffsetDateTime createdAt, OffsetDateTime updatedAt
) {
    public static ExpenseDocumentResponse from(ExpenseDocument document) {
        return new ExpenseDocumentResponse(document.getId(), document.getTenantId(),
                document.getEmployeeId(), document.getRenditionId(), document.getProviderId(),
                document.getCategoryId(), document.getCostCenterId(), document.getFolio(),
                document.getIssueDate(), document.getTotalAmount(), document.getVatAmount(),
                document.getCurrencyCode(), document.getDescription(), document.getDocumentType(),
                document.getStatus(), document.getSource(), document.getExternalReference(),
                document.getCreatedAt(), document.getUpdatedAt());
    }
}
