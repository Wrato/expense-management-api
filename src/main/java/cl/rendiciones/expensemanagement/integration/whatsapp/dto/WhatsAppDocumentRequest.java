
package cl.rendiciones.expensemanagement.integration.whatsapp.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record WhatsAppDocumentRequest(

        @NotBlank
        String phone,

        @Size(max = 50)
        String folio,

        LocalDate issueDate,

        @DecimalMin(value = "0.01")
        @Digits(integer = 16, fraction = 2)
        BigDecimal totalAmount,

        @DecimalMin(value = "0.00")
        @Digits(integer = 16, fraction = 2)
        BigDecimal vatAmount,

        @Pattern(regexp = "[A-Z]{3}")
        String currencyCode,

        String description,

        Long providerId,

        Long categoryId,

        Long costCenterId,

        @Size(max = 30)
        String documentType,

        @NotBlank
        @Size(max = 150)
        String externalReference

) {
}
