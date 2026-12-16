package cl.rendiciones.expensemanagement.rendition;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.rendition.entity.Rendition;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionDocumentEventRepository;
import cl.rendiciones.expensemanagement.rendition.repository.RenditionRepository;
import cl.rendiciones.expensemanagement.rendition.service.RenditionDocumentService;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RenditionDocumentServiceTest {
    private final RenditionRepository renditions = mock(RenditionRepository.class);
    private final ExpenseDocumentRepository documents = mock(ExpenseDocumentRepository.class);
    private final RenditionDocumentEventRepository events = mock(RenditionDocumentEventRepository.class);
    private final RenditionDocumentService service = new RenditionDocumentService(renditions, documents, events);

    private ExpenseDocument document(Long tenantId, Long employeeId, String currency, String amount) {
        return ExpenseDocument.createFromWeb(tenantId, employeeId, null, null, null, null, null,
                new BigDecimal(amount), null, currency, null, null);
    }
    @Test void attachesPendingDocumentAndRecordsEvent() {
        Rendition rendition = new Rendition(1L, 2L, "Viaje", null);
        ExpenseDocument document = document(1L, 2L, "CLP", "1000");
        document.changeStatus("PENDING");
        when(renditions.findByIdForUpdate(3L)).thenReturn(Optional.of(rendition));
        when(documents.findByIdForUpdate(4L)).thenReturn(Optional.of(document));
        assertEquals(3L, service.attach(3L, 4L).getRenditionId());
        verify(events).save(any());
    }
    @Test void rejectsOtherEmployeeAndDraftDocument() {
        when(renditions.findByIdForUpdate(3L)).thenReturn(Optional.of(new Rendition(1L, 2L, "Viaje", null)));
        when(documents.findByIdForUpdate(4L)).thenReturn(Optional.of(document(1L, 5L, "CLP", "100")));
        assertThrows(IllegalArgumentException.class, () -> service.attach(3L, 4L));
        when(documents.findByIdForUpdate(4L)).thenReturn(Optional.of(document(1L, 2L, "CLP", "100")));
        assertThrows(ResourceConflictException.class, () -> service.attach(3L, 4L));
        verifyNoInteractions(events);
    }
    @Test void totalsAreSeparatedByCurrency() {
        when(renditions.findById(3L)).thenReturn(Optional.of(new Rendition(1L, 2L, "Viaje", null)));
        when(documents.findByTenantIdAndRenditionIdOrderByIdAsc(1L, 3L)).thenReturn(List.of(
                document(1L, 2L, "USD", "10"), document(1L, 2L, "CLP", "500"), document(1L, 2L, "USD", "5")));
        var totals = service.totals(3L);
        assertEquals(2, totals.size());
        assertEquals("CLP", totals.get(0).currencyCode());
        assertEquals(new BigDecimal("15"), totals.get(1).totalAmount());
        assertEquals(2, totals.get(1).documentCount());
    }
}
