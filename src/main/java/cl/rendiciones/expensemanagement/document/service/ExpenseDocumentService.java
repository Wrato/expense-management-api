
package cl.rendiciones.expensemanagement.document.service;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.repository.ExpenseDocumentRepository;
import cl.rendiciones.expensemanagement.integration.whatsapp.dto.WhatsAppDocumentRequest;
import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ExpenseDocumentService {

    private final ExpenseDocumentRepository documentRepository;

    public ExpenseDocumentService(
            ExpenseDocumentRepository documentRepository
    ) {
        this.documentRepository = documentRepository;
    }

    @Transactional
    public ExpenseDocument createFromWhatsApp(
            User user,
            WhatsAppDocumentRequest request
    ) {
        if (user.getRole() != UserRole.EMPLOYEE) {
            throw new IllegalArgumentException(
                    "El usuario no tiene el rol EMPLOYEE"
            );
        }

        if (user.getTenantId() == null) {
            throw new IllegalArgumentException(
                    "El usuario no está asociado a una empresa"
            );
        }

        String externalReference =
                request.externalReference().trim();

        var existingDocument = documentRepository
                .findByTenantIdAndSourceAndExternalReference(
                        user.getTenantId(),
                        "WHATSAPP",
                        externalReference
                );

        if (existingDocument.isPresent()) {
            ExpenseDocument existing = existingDocument.get();

            if (!existing.getEmployeeId().equals(user.getId())) {
                throw new DuplicateExternalReferenceException(
                        "La referencia externa ya está asociada a otro usuario"
                );
            }

            return existing;
        }

        ExpenseDocument document =
                ExpenseDocument.createFromWhatsApp(
                        user.getTenantId(),
                        user.getId(),
                        request.providerId(),
                        request.categoryId(),
                        request.costCenterId(),
                        request.folio(),
                        request.issueDate(),
                        request.totalAmount(),
                        request.vatAmount(),
                        request.currencyCode(),
                        request.description(),
                        externalReference
                );

        return documentRepository.save(document);
    }
}
