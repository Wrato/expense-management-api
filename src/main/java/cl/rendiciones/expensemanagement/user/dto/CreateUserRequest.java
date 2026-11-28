package cl.rendiciones.expensemanagement.user.dto;

import cl.rendiciones.expensemanagement.user.entity.UserRole;
import jakarta.validation.constraints.*;

public record CreateUserRequest(

        Long tenantId,

        @NotBlank
        @Size(max = 100)
        String firstName,

        @NotBlank
        @Size(max = 100)
        String lastName,

        @Email
        @Size(max = 254)
        String email,

        @Size(max = 80)
        String username,

        @Pattern(regexp = "^\\+[1-9]\\d{7,14}$")
        String phoneE164,

        @NotNull
        UserRole role

) {
}
