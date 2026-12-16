package cl.rendiciones.expensemanagement.document;

import cl.rendiciones.expensemanagement.costcenter.service.CostCenterService;
import cl.rendiciones.expensemanagement.currency.service.CurrencyService;
import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.entity.DocumentAttachment;
import cl.rendiciones.expensemanagement.document.repository.DocumentAttachmentRepository;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.document.service.ExpenseDocumentService;
import cl.rendiciones.expensemanagement.expensecategory.service.ExpenseCategoryService;
import cl.rendiciones.expensemanagement.provider.service.ProviderService;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;
import cl.rendiciones.expensemanagement.user.repository.UserRepository;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ExpenseDocumentServiceTest {
    private final ExpenseDocumentRepository documents = mock(ExpenseDocumentRepository.class);
    private final DocumentAttachmentRepository attachments = mock(DocumentAttachmentRepository.class);
    private final ExpenseDocumentService service = new ExpenseDocumentService(documents, attachments,
            mock(TenantService.class), mock(UserRepository.class), mock(ProviderService.class),
            mock(ExpenseCategoryService.class), mock(CostCenterService.class), mock(CurrencyService.class));

    private ExpenseDocument draft() {
        return ExpenseDocument.createFromWeb(1L, 2L, null, null, null, null,
                null, null, null, "CLP", null, null);
    }

    @Test
    void rejectsInvalidUrlWithoutHost() {
        when(documents.findById(3L)).thenReturn(Optional.of(draft()));
        assertThrows(IllegalArgumentException.class, () -> service.registerAttachmentUrl(3L, "https:missing-host"));
        verifyNoInteractions(attachments);
    }

    @Test
    void replacesExistingUrlInDraft() {
        when(documents.findById(3L)).thenReturn(Optional.of(draft()));
        DocumentAttachment attachment = new DocumentAttachment(1L, 3L, "https://example.com/old");
        when(attachments.findByTenantIdAndDocumentId(1L, 3L)).thenReturn(Optional.of(attachment));
        when(attachments.save(attachment)).thenReturn(attachment);
        assertEquals("https://example.com/new", service.registerAttachmentUrl(3L, "https://example.com/new").getObjectKey());
    }

    @Test
    void blocksAttachmentChangeWhenPending() {
        ExpenseDocument document = draft();
        document.changeStatus("PENDING");
        when(documents.findById(3L)).thenReturn(Optional.of(document));
        assertThrows(IllegalArgumentException.class, () -> service.registerAttachmentUrl(3L, "https://example.com/new"));
        verifyNoInteractions(attachments);
    }
}
