package cl.rendiciones.expensemanagement.user.repository;

import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.entity.UserAssignment;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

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

    boolean existsByTenantIdAndEmployeeIdAndAssignedUserIdAndAssignmentTypeAndActiveTrue(
            Long tenantId, Long employeeId, Long assignedUserId, AssignmentType assignmentType);
    @Query("select count(a) > 0 from UserAssignment a, User u where a.tenantId = :tenantId and a.employeeId = :employeeId and a.assignedUserId = u.id and a.assignmentType = :assignmentType and a.active = true and u.active = true and u.role = cl.rendiciones.expensemanagement.user.entity.UserRole.REVIEWER and u.tenantId = :tenantId")
    boolean hasActiveReviewer(@Param("tenantId") Long tenantId, @Param("employeeId") Long employeeId,
            @Param("assignmentType") AssignmentType assignmentType);
}
