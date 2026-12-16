package cl.rendiciones.expensemanagement.rendition.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.entity.RenditionEvent;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionEventRepository;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionRepository;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;
import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.repository.UserAssignmentRepository;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RenditionSubmissionService {
    private final RenditionRepository renditions;
    private final ExpenseDocumentRepository documents;
    private final RenditionEventRepository events;
    private final UserRepository users;
    private final UserAssignmentRepository assignments;
    private final TenantService tenants;
    public RenditionSubmissionService(RenditionRepository renditions, ExpenseDocumentRepository documents,
            RenditionEventRepository events, UserRepository users, UserAssignmentRepository assignments, TenantService tenants) {
        this.renditions = renditions; this.documents = documents; this.events = events;
        this.users = users; this.assignments = assignments; this.tenants = tenants;
    }
    @Transactional
    public Rendition submit(Long id, Long actorId) {
        Rendition rendition = renditions.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Rendición no encontrada: " + id));
        if (!"DRAFT".equals(rendition.getStatus()) && !"CORRECTION".equals(rendition.getStatus()))
            throw new ResourceConflictException("Solo se pueden enviar rendiciones en DRAFT o CORRECTION");
        if (!tenants.findById(rendition.getTenantId()).isActive()) throw new IllegalArgumentException("La empresa está inactiva");
        var actor = users.findById(actorId).orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + actorId));
        if (!actor.isActive() || !rendition.getTenantId().equals(actor.getTenantId()))
            throw new IllegalArgumentException("El usuario debe estar activo y pertenecer a la empresa");
        boolean employee = actorId.equals(rendition.getEmployeeId()) && actor.getRole() == UserRole.EMPLOYEE;
        boolean reviewer = actor.getRole() == UserRole.REVIEWER && assignments
                .existsByTenantIdAndEmployeeIdAndAssignedUserIdAndAssignmentTypeAndActiveTrue(
                        rendition.getTenantId(), rendition.getEmployeeId(), actorId, AssignmentType.REVIEWER);
        if (!employee && !reviewer) throw new IllegalArgumentException("El usuario debe ser el empleado o un revisor asignado");
        if (!assignments.hasActiveReviewer(
                rendition.getTenantId(), rendition.getEmployeeId(), AssignmentType.REVIEWER))
            throw new ResourceConflictException("La rendición requiere un revisor asignado");
        var linked = documents.findByTenantIdAndRenditionIdOrderByIdAsc(rendition.getTenantId(), id);
        if (linked.isEmpty() || linked.stream().anyMatch(d -> !"PENDING".equals(d.getStatus())))
            throw new ResourceConflictException("La rendición debe tener documentos PENDING y no tener correcciones pendientes");
        String previousStatus = rendition.getStatus();
        rendition.submit();
        events.save(new RenditionEvent(rendition.getTenantId(), id, actorId, previousStatus, "IN_REVIEW"));
        renditions.flush();
        return rendition;
    }
}
