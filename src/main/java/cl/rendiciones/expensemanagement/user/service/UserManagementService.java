package cl.rendiciones.expensemanagement.user.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.tenant.repository.TenantRepository;
import cl.rendiciones.expensemanagement.user.dto.CreateUserRequest;
import cl.rendiciones.expensemanagement.user.dto.UpdateUserRequest;
import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.repository.UserAssignmentRepository;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;

import java.util.List;
import java.util.Locale;

@Service
public class UserManagementService {

    private final UserRepository userRepository;
    private final TenantRepository tenantRepository;
    private final UserAssignmentRepository assignmentRepository;

    public UserManagementService(
            UserRepository userRepository,
            TenantRepository tenantRepository,
            UserAssignmentRepository assignmentRepository
    ) {
        this.userRepository = userRepository;
        this.tenantRepository = tenantRepository;
        this.assignmentRepository = assignmentRepository;
    }

    @Transactional(readOnly = true)
    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Usuario no encontrado: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<User> findByTenant(Long tenantId) {
        if (!tenantRepository.existsById(tenantId)) {
            throw new ResourceNotFoundException(
                    "Empresa no encontrada: " + tenantId
            );
        }

        return userRepository
                .findByTenantIdOrderByLastNameAscFirstNameAsc(tenantId);
    }

    @Transactional
    public User create(CreateUserRequest request) {
        validateTenantAndRole(request.tenantId(), request.role());

        String email = normalizeEmail(request.email());
        String username = normalizeOptional(request.username());
        String phone = normalizeOptional(request.phoneE164());

        validateUniqueFields(email, username, phone, null);

        User user = User.create(
                request.tenantId(),
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                username,
                phone,
                request.role()
        );

        return userRepository.save(user);
    }

    @Transactional
    public User update(Long id, UpdateUserRequest request) {
        User user = findById(id);

        validateRoleChange(user, request.role());

        validateTenantAndRole(user.getTenantId(), request.role());

        String email = normalizeEmail(request.email());
        String username = normalizeOptional(request.username());
        String phone = normalizeOptional(request.phoneE164());

        validateUniqueFields(email, username, phone, id);

        user.update(
                request.firstName().trim(),
                request.lastName().trim(),
                email,
                username,
                phone,
                request.role()
        );

        return user;
    }

    @Transactional
    public User changeStatus(Long id, boolean active) {
        User user = findById(id);
        user.changeStatus(active);
        return user;
    }

    private void validateTenantAndRole(
            Long tenantId,
            UserRole role
    ) {
        if (role == UserRole.BACKOFFICE) {
            if (tenantId != null) {
                throw new IllegalArgumentException(
                        "BACKOFFICE no debe pertenecer a una empresa"
                );
            }
            return;
        }

        if (tenantId == null) {
            throw new IllegalArgumentException(
                    "La empresa es obligatoria para este rol"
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
                    "No se pueden administrar usuarios de una empresa inactiva"
            );
        }
    }

    private void validateUniqueFields(
            String email,
            String username,
            String phone,
            Long currentUserId
    ) {
        if (email != null) {
            userRepository.findByEmailIgnoreCase(email)
                    .ifPresent(existing ->
                            checkDuplicate(
                                    existing,
                                    currentUserId,
                                    "El correo ya está registrado"
                            )
                    );
        }

        if (username != null) {
            userRepository.findByUsernameIgnoreCase(username)
                    .ifPresent(existing ->
                            checkDuplicate(
                                    existing,
                                    currentUserId,
                                    "El nombre de usuario ya está registrado"
                            )
                    );
        }

        if (phone != null) {
            userRepository.findByPhoneE164(phone)
                    .ifPresent(existing ->
                            checkDuplicate(
                                    existing,
                                    currentUserId,
                                    "El teléfono ya está registrado"
                            )
                    );
        }
    }

    private void checkDuplicate(
            User existing,
            Long currentUserId,
            String message
    ) {
        if (!existing.getId().equals(currentUserId)) {
            throw new ResourceConflictException(message);
        }
    }

    private String normalizeEmail(String email) {
        String normalized = normalizeOptional(email);
        return normalized == null
                ? null
                : normalized.toLowerCase(Locale.ROOT);
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }


    @Transactional(readOnly = true)
    public Page<User> findAll(
            Long tenantId,
            UserRole role,
            Boolean active,
            Pageable pageable
    ) {
        Specification<User> specification =
                (root, query, cb) -> cb.conjunction();

        if (tenantId != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("tenantId"), tenantId)
            );
        }

        if (role != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("role"), role)
            );
        }

        if (active != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("active"), active)
            );
        }

        return userRepository.findAll(specification, pageable);
    }

    private void validateRoleChange(
            User user,
            UserRole newRole
    ) {
        if (user.getRole() == newRole) {
            return;
        }

        boolean hasAssignments =
                assignmentRepository.existsByEmployeeIdAndActiveTrue(
                        user.getId()
                ) ||
                        assignmentRepository.existsByAssignedUserIdAndActiveTrue(
                                user.getId()
                        );

        if (hasAssignments) {
            throw new ResourceConflictException(
                    "No se puede cambiar el rol de un usuario " +
                            "con asignaciones activas"
            );
        }
    }

}
