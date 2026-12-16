package cl.rendiciones.expensemanagement.rendition;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.rendition.dto.ApproveRenditionRequest;
import cl.rendiciones.expensemanagement.rendition.dto.RejectedDocumentRequest;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.repository.*;
import cl.rendiciones.expensemanagement.rendition.service.RenditionApprovalService;
import cl.rendiciones.expensemanagement.tenant.entity.Tenant;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;
import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.repository.UserAssignmentRepository;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RenditionApprovalServiceTest {
    private final RenditionRepository renditions = mock(RenditionRepository.class);
    private final ExpenseDocumentRepository documents = mock(ExpenseDocumentRepository.class);
    private final DocumentDecisionRepository decisions = mock(DocumentDecisionRepository.class);
    private final RenditionDocumentEventRepository documentEvents = mock(RenditionDocumentEventRepository.class);
    private final RenditionEventRepository renditionEvents = mock(RenditionEventRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final UserAssignmentRepository assignments = mock(UserAssignmentRepository.class);
    private final TenantService tenants = mock(TenantService.class);
    private final RenditionApprovalService service = new RenditionApprovalService(renditions, documents, decisions,
            documentEvents, renditionEvents, users, assignments, tenants);

    private Rendition setup() {
        Rendition rendition = new Rendition(1L, 2L, "Viaje", null);
        rendition.submit();
        when(renditions.findByIdForUpdate(3L)).thenReturn(Optional.of(rendition));
        Tenant tenant = mock(Tenant.class); when(tenant.isActive()).thenReturn(true); when(tenants.findById(1L)).thenReturn(tenant);
        User actor = mock(User.class); when(actor.isActive()).thenReturn(true); when(actor.getTenantId()).thenReturn(1L);
        when(actor.getRole()).thenReturn(UserRole.APPROVER); when(users.findById(7L)).thenReturn(Optional.of(actor));
        when(assignments.existsByTenantIdAndEmployeeIdAndAssignedUserIdAndAssignmentTypeAndActiveTrue(1L, 2L, 7L, AssignmentType.APPROVER)).thenReturn(true);
        return rendition;
    }
    private ExpenseDocument document(Long id) {
        ExpenseDocument document = mock(ExpenseDocument.class);
        when(document.getId()).thenReturn(id); when(document.getStatus()).thenReturn("PENDING");
        when(document.getRenditionId()).thenReturn(3L);
        when(documents.findByIdForUpdate(id)).thenReturn(Optional.of(document));
        return document;
    }
    @Test void cannotApproveIfAllDocumentsRejected() {
        setup();
        ExpenseDocument pending = document(4L);
        when(documents.findByTenantIdAndRenditionIdOrderByIdAsc(1L, 3L)).thenReturn(List.of(pending));
        assertThrows(ResourceConflictException.class, () -> service.approve(3L,
                new ApproveRenditionRequest(7L, List.of(new RejectedDocumentRequest(4L, null)))));
        verifyNoInteractions(decisions, documentEvents, renditionEvents);
    }
    @Test void acceptsUnmarkedAndDetachesRejectedDocuments() {
        Rendition rendition = setup();
        ExpenseDocument accepted = document(4L), rejected = document(5L);
        when(documents.findByTenantIdAndRenditionIdOrderByIdAsc(1L, 3L)).thenReturn(List.of(accepted, rejected));
        service.approve(3L, new ApproveRenditionRequest(7L, List.of(new RejectedDocumentRequest(5L, "Fuera de política"))));
        assertEquals("APPROVED", rendition.getStatus());
        verify(accepted).changeStatus("APPROVED");
        verify(rejected).changeStatus("REJECTED");
        verify(rejected).assignRendition(null);
        verify(decisions, times(2)).save(any());
        verify(documentEvents).save(any());
    }
}
