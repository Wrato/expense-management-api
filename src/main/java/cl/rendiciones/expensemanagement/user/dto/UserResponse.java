package cl.rendiciones.expensemanagement.user.dto;

import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;

import java.time.OffsetDateTime;

public record UserResponse(
        Long id,
        Long tenantId,
        String firstName,
        String lastName,
        String email,
        String username,
        String phoneE164,
        UserRole role,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {
    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getTenantId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getUsername(),
                user.getPhoneE164(),
                user.getRole(),
                user.isActive(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
