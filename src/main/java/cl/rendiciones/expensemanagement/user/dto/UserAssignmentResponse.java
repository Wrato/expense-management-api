package cl.rendiciones.expensemanagement.user.dto;

import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.entity.UserAssignment;

import java.time.OffsetDateTime;

public record UserAssignmentResponse(
        Long id,
        Long tenantId,
        Long employeeId,
        Long assignedUserId,
        AssignmentType assignmentType,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static UserAssignmentResponse from(
            UserAssignment assignment
    ) {
        return new UserAssignmentResponse(
                assignment.getId(),
                assignment.getTenantId(),
                assignment.getEmployeeId(),
                assignment.getAssignedUserId(),
                assignment.getAssignmentType(),
                assignment.isActive(),
                assignment.getCreatedAt(),
                assignment.getUpdatedAt()
        );
    }
}
