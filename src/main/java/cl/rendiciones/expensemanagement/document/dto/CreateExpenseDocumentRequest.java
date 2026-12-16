package cl.rendiciones.expensemanagement.document.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateExpenseDocumentRequest(
        @NotNull Long tenantId,
        @NotNull Long employeeId,
        Long providerId,
        Long categoryId,
        Long costCenterId,
        @Size(max = 50) String folio,
        LocalDate issueDate,
        @DecimalMin("0.00") @Digits(integer = 16, fraction = 2) BigDecimal totalAmount,
        @DecimalMin("0.00") @Digits(integer = 16, fraction = 2) BigDecimal vatAmount,
        @Pattern(regexp = "[A-Za-z]{2,3}") String currencyCode,
        String description,
        @Size(max = 30) String documentType
) { }
