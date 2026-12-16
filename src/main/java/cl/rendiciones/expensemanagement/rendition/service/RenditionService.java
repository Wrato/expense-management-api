package cl.rendiciones.expensemanagement.rendition.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.rendition.dto.*;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionRepository;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RenditionService {
    private final RenditionRepository repository;
    private final TenantService tenants;
    private final UserRepository users;
    public RenditionService(RenditionRepository repository, TenantService tenants, UserRepository users) {
        this.repository = repository; this.tenants = tenants; this.users = users;
    }
    @Transactional(readOnly = true)
    public Rendition findById(Long id) {
        return repository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Rendición no encontrada: " + id));
    }
    @Transactional(readOnly = true)
    public Page<Rendition> findAll(Long tenantId, Long employeeId, String status, Pageable pageable) {
        tenants.findById(tenantId);
        Specification<Rendition> spec = (root, query, cb) -> cb.equal(root.get("tenantId"), tenantId);
        if (employeeId != null) spec = spec.and((root, query, cb) -> cb.equal(root.get("employeeId"), employeeId));
        if (status != null && !status.isBlank()) spec = spec.and((root, query, cb) -> cb.equal(root.get("status"), status));
        return repository.findAll(spec, pageable);
    }
    @Transactional
    public Rendition create(CreateRenditionRequest request) {
        validateEmployee(request.tenantId(), request.employeeId());
        return repository.save(new Rendition(request.tenantId(), request.employeeId(), normalizeTitle(request.title()), normalizeDescription(request.description())));
    }
    @Transactional
    public Rendition update(Long id, UpdateRenditionRequest request) {
        Rendition rendition = findById(id);
        if (!"DRAFT".equals(rendition.getStatus()) && !"CORRECTION".equals(rendition.getStatus()))
            throw new ResourceConflictException("Solo se pueden editar rendiciones en DRAFT o CORRECTION");
        validateEmployee(rendition.getTenantId(), rendition.getEmployeeId());
        rendition.update(normalizeTitle(request.title()), normalizeDescription(request.description()));
        repository.flush();
        return rendition;
    }
    private void validateEmployee(Long tenantId, Long employeeId) {
        if (!tenants.findById(tenantId).isActive()) throw new IllegalArgumentException("La empresa está inactiva");
        var user = users.findById(employeeId).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + employeeId));
        if (!tenantId.equals(user.getTenantId()) || user.getRole() != UserRole.EMPLOYEE || !user.isActive())
            throw new IllegalArgumentException("El empleado debe estar activo y pertenecer a la empresa indicada");
    }
    private String normalizeTitle(String title) {
        if (title == null || title.isBlank() || title.trim().length() > 200) throw new IllegalArgumentException("El título es obligatorio y admite hasta 200 caracteres");
        return title.trim();
    }
    private String normalizeDescription(String description) { return description == null || description.isBlank() ? null : description.trim(); }
}
