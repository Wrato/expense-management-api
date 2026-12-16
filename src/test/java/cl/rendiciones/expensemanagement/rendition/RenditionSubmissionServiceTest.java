package cl.rendiciones.expensemanagement.rendition;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionEventRepository;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionRepository;
import cl.rendiciones.expensemanagement.rendition.service.RenditionSubmissionService;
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

class RenditionSubmissionServiceTest {
    private final RenditionRepository renditions = mock(RenditionRepository.class);
    private final ExpenseDocumentRepository documents = mock(ExpenseDocumentRepository.class);
    private final RenditionEventRepository events = mock(RenditionEventRepository.class);
    private final UserRepository users = mock(UserRepository.class);
    private final UserAssignmentRepository assignments = mock(UserAssignmentRepository.class);
    private final TenantService tenants = mock(TenantService.class);
    private final RenditionSubmissionService service = new RenditionSubmissionService(renditions, documents, events, users, assignments, tenants);

    private Rendition prepare() {
        Rendition rendition = new Rendition(1L, 2L, "Viaje", null);
        Tenant tenant = mock(Tenant.class);
        User employee = mock(User.class);
        when(renditions.findByIdForUpdate(3L)).thenReturn(Optional.of(rendition));
        when(tenants.findById(1L)).thenReturn(tenant);
        when(tenant.isActive()).thenReturn(true);
        when(users.findById(2L)).thenReturn(Optional.of(employee));
        when(employee.isActive()).thenReturn(true);
        when(employee.getTenantId()).thenReturn(1L);
        when(employee.getRole()).thenReturn(UserRole.EMPLOYEE);
        return rendition;
    }
    @Test void rejectsSubmissionWithoutReviewer() {
        prepare();
        assertThrows(ResourceConflictException.class, () -> service.submit(3L, 2L));
        verifyNoInteractions(events);
    }
    @Test void submitsWithReviewerAndPendingDocument() {
        Rendition rendition = prepare();
        when(assignments.hasActiveReviewer(1L, 2L, AssignmentType.REVIEWER)).thenReturn(true);
        ExpenseDocument document = mock(ExpenseDocument.class);
        when(document.getStatus()).thenReturn("PENDING");
        when(documents.findByTenantIdAndRenditionIdOrderByIdAsc(1L, 3L)).thenReturn(List.of(document));
        service.submit(3L, 2L);
        assertEquals("IN_REVIEW", rendition.getStatus());
        assertEquals(1, rendition.getRevisionRound());
        verify(events).save(any());
    }
    @Test void rejectsReviewerWithoutActiveAssignment() {
        prepare();
        User reviewer = mock(User.class);
        when(users.findById(7L)).thenReturn(Optional.of(reviewer));
        when(reviewer.isActive()).thenReturn(true);
        when(reviewer.getTenantId()).thenReturn(1L);
        when(reviewer.getRole()).thenReturn(UserRole.REVIEWER);
        assertThrows(IllegalArgumentException.class, () -> service.submit(3L, 7L));
        verifyNoInteractions(events);
    }
}
