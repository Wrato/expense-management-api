package cl.rendiciones.expensemanagement.rendition.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.rendition.dto.ApproveRenditionRequest;
import cl.rendiciones.expensemanagement.rendition.entity.DocumentDecision;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.entity.RenditionDocumentEvent;
import cl.rendiciones.expensemanagement.rendition.entity.RenditionEvent;
import cl.rendiciones.expensemanagement.rendition.repository.DocumentDecisionRepository;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionDocumentEventRepository;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionEventRepository;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionRepository;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;
import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.repository.UserAssignmentRepository;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

@Service
public class RenditionApprovalService {
    private final RenditionRepository renditions;
    private final ExpenseDocumentRepository documents;
    private final DocumentDecisionRepository decisions;
    private final RenditionDocumentEventRepository documentEvents;
    private final RenditionEventRepository renditionEvents;
    private final UserRepository users;
    private final UserAssignmentRepository assignments;
    private final TenantService tenants;

    public RenditionApprovalService(RenditionRepository renditions, ExpenseDocumentRepository documents,
            DocumentDecisionRepository decisions, RenditionDocumentEventRepository documentEvents,
            RenditionEventRepository renditionEvents, UserRepository users,
            UserAssignmentRepository assignments, TenantService tenants) {
        this.renditions = renditions; this.documents = documents; this.decisions = decisions;
        this.documentEvents = documentEvents; this.renditionEvents = renditionEvents;
        this.users = users; this.assignments = assignments; this.tenants = tenants;
    }

    @Transactional
    public Rendition approve(Long renditionId, ApproveRenditionRequest request) {
        Rendition rendition = renditions.findByIdForUpdate(renditionId)
                .orElseThrow(() -> new ResourceNotFoundException("Rendición no encontrada: " + renditionId));
        if (!"IN_REVIEW".equals(rendition.getStatus()))
            throw new ResourceConflictException("La rendición debe estar en IN_REVIEW");
        if (!tenants.findById(rendition.getTenantId()).isActive())
            throw new IllegalArgumentException("La empresa está inactiva");
        var actor = users.findById(request.actorId())
                .orElseThrow(() -> new ResourceNotFoundException("Usuario no encontrado: " + request.actorId()));
        if (!actor.isActive() || actor.getRole() != UserRole.APPROVER ||
                !rendition.getTenantId().equals(actor.getTenantId()) ||
                !assignments.existsByTenantIdAndEmployeeIdAndAssignedUserIdAndAssignmentTypeAndActiveTrue(
                        rendition.getTenantId(), rendition.getEmployeeId(), request.actorId(), AssignmentType.APPROVER))
            throw new IllegalArgumentException("El usuario debe ser un aprobador activo asignado al empleado");

        var linked = documents.findByTenantIdAndRenditionIdOrderByIdAsc(rendition.getTenantId(), renditionId).stream()
                .map(document -> documents.findByIdForUpdate(document.getId())
                        .orElseThrow(() -> new ResourceNotFoundException("Documento no encontrado: " + document.getId())))
                .toList();
        Map<Long, String> rejected = new HashMap<>();
        for (var item : request.rejectedDocuments()) {
            if (rejected.containsKey(item.documentId())) throw new IllegalArgumentException("Documento rechazado duplicado: " + item.documentId());
            rejected.put(item.documentId(), item.reason() == null || item.reason().isBlank() ? null : item.reason().trim());
        }
        Set<Long> linkedIds = new HashSet<>();
        for (ExpenseDocument document : linked) {
            linkedIds.add(document.getId());
            if (!renditionId.equals(document.getRenditionId()) || !"PENDING".equals(document.getStatus()))
                throw new ResourceConflictException("Todos los documentos asociados deben estar en PENDING");
        }
        if (!linkedIds.containsAll(rejected.keySet()))
            throw new IllegalArgumentException("Los documentos rechazados deben pertenecer a la rendición");
        if (linked.isEmpty() || rejected.size() == linked.size())
            throw new ResourceConflictException("No se puede aprobar una rendición sin documentos aprobados");

        for (ExpenseDocument document : linked) {
            boolean isRejected = rejected.containsKey(document.getId());
            document.changeStatus(isRejected ? "REJECTED" : "APPROVED");
            decisions.save(new DocumentDecision(rendition.getTenantId(), document.getId(), renditionId,
                    request.actorId(), "APPROVAL", isRejected ? "REJECT" : "ACCEPT", rejected.get(document.getId())));
            if (isRejected) {
                document.assignRendition(null);
                documentEvents.save(new RenditionDocumentEvent(rendition.getTenantId(), renditionId,
                        document.getId(), request.actorId(), "DETACHED"));
            }
        }
        rendition.approve();
        renditionEvents.save(new RenditionEvent(rendition.getTenantId(), renditionId,
                request.actorId(), "IN_REVIEW", "APPROVED"));
        documents.flush();
        renditions.flush();
        return rendition;
    }
}
