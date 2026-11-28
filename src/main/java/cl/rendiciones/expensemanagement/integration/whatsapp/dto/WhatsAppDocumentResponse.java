
package cl.rendiciones.expensemanagement.integration.whatsapp.dto;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WhatsAppDocumentResponse(
        Long id,
        Long tenantId,
        Long employeeId,
        String folio,
        LocalDate issueDate,
        BigDecimal totalAmount,
        BigDecimal vatAmount,
        String currencyCode,
        String description,
        String status,
        String source
) {

    public static WhatsAppDocumentResponse from(
            ExpenseDocument document
    ) {
        return new WhatsAppDocumentResponse(
                document.getId(),
                document.getTenantId(),
                document.getEmployeeId(),
                document.getFolio(),
                document.getIssueDate(),
                document.getTotalAmount(),
                document.getVatAmount(),
                document.getCurrencyCode(),
                document.getDescription(),
                document.getStatus(),
                document.getSource()
        );
    }
}
