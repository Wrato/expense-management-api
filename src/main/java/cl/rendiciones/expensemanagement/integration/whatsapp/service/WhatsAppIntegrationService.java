
package cl.rendiciones.expensemanagement.integration.whatsapp.service;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.document.service.ExpenseDocumentService;
import cl.rendiciones.expensemanagement.integration.whatsapp.dto.WhatsAppDocumentRequest;
import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.entity.UserRole;
import cl.rendiciones.expensemanagement.user.service.UserService;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WhatsAppIntegrationService {

    private final UserService userService;
    private final ExpenseDocumentService documentService;

    public WhatsAppIntegrationService(
            UserService userService,
            ExpenseDocumentService documentService
    ) {
        this.userService = userService;
        this.documentService = documentService;
    }

    @Transactional
    public ExpenseDocument createDocument(
            WhatsAppDocumentRequest request
    ) {
        User user = userService.getActiveUserByPhone(
                request.phone()
        );

        if (user.getRole() != UserRole.EMPLOYEE) {
            throw new IllegalArgumentException(
                    "El usuario no tiene permisos para registrar documentos"
            );
        }

        return documentService.createFromWhatsApp(user, request);
    }
}
