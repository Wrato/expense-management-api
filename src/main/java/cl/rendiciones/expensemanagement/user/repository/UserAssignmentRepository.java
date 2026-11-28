package cl.rendiciones.expensemanagement.user.repository;

import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.entity.UserAssignment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

public interface UserAssignmentRepository extends
        JpaRepository<UserAssignment, Long>,
        JpaSpecificationExecutor<UserAssignment> {

    boolean existsByTenantIdAndEmployeeIdAndAssignedUserIdAndAssignmentType(
            Long tenantId,
            Long employeeId,
            Long assignedUserId,
            AssignmentType assignmentType
    );

    boolean existsByEmployeeIdAndActiveTrue(Long employeeId);

    boolean existsByAssignedUserIdAndActiveTrue(Long assignedUserId);
}
