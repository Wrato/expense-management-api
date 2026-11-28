
package cl.rendiciones.expensemanagement.tenant.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateTenantRequest(

        @NotBlank
        @Size(max = 180)
        String legalName,

        @Size(max = 180)
        String tradeName,

        @Size(max = 20)
        String taxId

) {
}
