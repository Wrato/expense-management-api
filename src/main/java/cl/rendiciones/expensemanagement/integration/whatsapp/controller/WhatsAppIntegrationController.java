package cl.rendiciones.expensemanagement.integration.whatsapp.controller;

import cl.rendiciones.expensemanagement.document.entity.ExpenseDocument;
import cl.rendiciones.expensemanagement.integration.whatsapp.dto.WhatsAppDocumentRequest;
import cl.rendiciones.expensemanagement.integration.whatsapp.dto.WhatsAppDocumentResponse;
import cl.rendiciones.expensemanagement.integration.whatsapp.dto.WhatsAppUserResponse;
import cl.rendiciones.expensemanagement.integration.whatsapp.service.WhatsAppIntegrationService;
import cl.rendiciones.expensemanagement.user.entity.User;
import cl.rendiciones.expensemanagement.user.service.UserService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/integrations/whatsapp")
public class WhatsAppIntegrationController {

    private final UserService userService;
    private final WhatsAppIntegrationService whatsappService;

    public WhatsAppIntegrationController(
            UserService userService,
            WhatsAppIntegrationService whatsappService
    ) {
        this.userService = userService;
        this.whatsappService = whatsappService;
    }

    @GetMapping("/users/by-phone")
    public ResponseEntity<WhatsAppUserResponse> getUserByPhone(
            @RequestParam String phone
    ) {
        User user = userService.getActiveUserByPhone(phone);

        return ResponseEntity.ok(
                WhatsAppUserResponse.from(user)
        );
    }

    @PostMapping("/documents")
    public ResponseEntity<WhatsAppDocumentResponse> createDocument(
            @Valid @RequestBody WhatsAppDocumentRequest request
    ) {
        ExpenseDocument document =
                whatsappService.createDocument(request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(WhatsAppDocumentResponse.from(document));
    }
}