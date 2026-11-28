
package cl.rendiciones.expensemanagement.integration.whatsapp.dto;

import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;

public record WhatsAppUserResponse(
        Long id,
        Long tenantId,
        String firstName,
        String lastName,
        String phone,
        UserRole role,
        boolean active
) {

    public static WhatsAppUserResponse from(User user) {
        return new WhatsAppUserResponse(
                user.getId(),
                user.getTenantId(),
                user.getFirstName(),
                user.getLastName(),
                user.getPhoneE164(),
                user.getRole(),
                user.isActive()
        );
    }
}
