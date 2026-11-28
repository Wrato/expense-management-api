
package cl.rendiciones.expensemanagement.user.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.tenant.repository.TenantRepository;
import cl.rendiciones.expensemanagement.user.dto.CreateUserAssignmentRequest;
import cl.rendiciones.expensemanagement.user.entity.*;
import cl.rendiciones.expensemanagement.user.repository.UserAssignmentRepository;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserAssignmentService {

    private final UserAssignmentRepository assignmentRepository;
    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;

    public UserAssignmentService(
            UserAssignmentRepository assignmentRepository,
            UserRepository userRepository,
            TenantRepository tenantRepository
    ) {
        this.assignmentRepository = assignmentRepository;
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public UserAssignment findById(Long id) {
        return assignmentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Asignación no encontrada: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public Page<UserAssignment> findAll(
            Long tenantId,
            Long employeeId,
            Long assignedUserId,
            AssignmentType assignmentType,
            Boolean active,
            Pageable pageable
    ) {
        Specification<UserAssignment> specification =
                (root, query, cb) -> cb.conjunction();

        if (tenantId != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("tenantId"), tenantId)
            );
        }

        if (employeeId != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("employeeId"), employeeId)
            );
        }

        if (assignedUserId != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("assignedUserId"),
                                    assignedUserId
                            )
            );
        }

        if (assignmentType != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("assignmentType"),
                                    assignmentType
                            )
            );
        }

        if (active != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("active"), active)
            );
        }

        return assignmentRepository.findAll(
                specification,
                pageable
        );
    }

    @Transactional
    public UserAssignment create(
            CreateUserAssignmentRequest request
    ) {
        Long tenantId = validateAssignment(
                request.employeeId(),
                request.assignedUserId(),
                request.assignmentType()
        );

        boolean exists = assignmentRepository
                .existsByTenantIdAndEmployeeIdAndAssignedUserIdAndAssignmentType(
                        tenantId,
                        request.employeeId(),
                        request.assignedUserId(),
                        request.assignmentType()
                );

        if (exists) {
            throw new ResourceConflictException(
                    "La asignación ya existe. " +
                            "Si está inactiva, puede reactivarla."
            );
        }

        UserAssignment assignment = UserAssignment.create(
                tenantId,
                request.employeeId(),
                request.assignedUserId(),
                request.assignmentType()
        );

        return assignmentRepository.save(assignment);
    }

    @Transactional
    public UserAssignment changeStatus(
            Long id,
            boolean active
    ) {
        UserAssignment assignment = findById(id);

        if (active) {
            validateAssignment(
                    assignment.getEmployeeId(),
                    assignment.getAssignedUserId(),
                    assignment.getAssignmentType()
            );
        }

        assignment.changeStatus(active);

        return assignment;
    }

    private Long validateAssignment(
            Long employeeId,
            Long assignedUserId,
            AssignmentType assignmentType
    ) {
        if (employeeId.equals(assignedUserId)) {
            throw new IllegalArgumentException(
                    "Un usuario no puede asignarse a sí mismo"
            );
        }

        User employee = findUser(employeeId);
        User assignedUser = findUser(assignedUserId);

        if (!employee.isActive() || !assignedUser.isActive()) {
            throw new IllegalArgumentException(
                    "Ambos usuarios deben estar activos"
            );
        }

        if (employee.getRole() != UserRole.EMPLOYEE) {
            throw new IllegalArgumentException(
                    "El usuario debe tener rol EMPLOYEE"
            );
        }

        UserRole expectedRole = switch (assignmentType) {
            case REVIEWER -> UserRole.REVIEWER;
            case APPROVER -> UserRole.APPROVER;
        };

        if (assignedUser.getRole() != expectedRole) {
            throw new IllegalArgumentException(
                    "El responsable debe tener rol " + expectedRole
            );
        }

        Long tenantId = employee.getTenantId();

        if (tenantId == null ||
                !tenantId.equals(assignedUser.getTenantId())) {
            throw new IllegalArgumentException(
                    "Los usuarios deben pertenecer a la misma empresa"
            );
        }

        var tenant = tenantRepository.findById(tenantId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Empresa no encontrada: " + tenantId
                        )
                );

        if (!tenant.isActive()) {
            throw new IllegalArgumentException(
                    "La empresa se encuentra inactiva"
            );
        }

        return tenantId;
    }

    private User findUser(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado: " + id
                        )
                );
    }
}
