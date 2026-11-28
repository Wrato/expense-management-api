package cl.rendiciones.expensemanagement.user.dto;

import cl.rendiciones.expensemanagement.user.entity.AssignmentType;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateUserAssignmentRequest(

        @NotNull
        @Positive
        Long employeeId,

        @NotNull
        @Positive
        Long assignedUserId,

        @NotNull
        AssignmentType assignmentType

) {
}
