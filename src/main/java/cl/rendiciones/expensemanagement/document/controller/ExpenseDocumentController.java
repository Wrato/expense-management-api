package cl.rendiciones.expensemanagement.document.controller;

import cl.rendiciones.expensemanagement.document.dto.*;
import cl.rendiciones.expensemanagement.document.service.ExpenseDocumentService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/documents")
public class ExpenseDocumentController {

    private final ExpenseDocumentService documentService;

    public ExpenseDocumentController(ExpenseDocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping
    public ResponseEntity<ExpenseDocumentResponse> create(
            @Valid @RequestBody CreateExpenseDocumentRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ExpenseDocumentResponse.from(documentService.create(request)));
    }

    @GetMapping
    public ResponseEntity<Page<ExpenseDocumentResponse>> findAll(
            @RequestParam Long tenantId,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long renditionId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Long costCenterId,
            @RequestParam(required = false) LocalDate issueDateFrom,
            @RequestParam(required = false) LocalDate issueDateTo,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return ResponseEntity.ok(documentService.findAll(tenantId, employeeId, renditionId,
                status, source, categoryId, costCenterId, issueDateFrom, issueDateTo, pageable)
                .map(ExpenseDocumentResponse::from));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseDocumentResponse> findById(@PathVariable Long id) {
        return ResponseEntity.ok(ExpenseDocumentResponse.from(documentService.findById(id)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseDocumentResponse> update(@PathVariable Long id,
            @Valid @RequestBody UpdateExpenseDocumentRequest request) {
        return ResponseEntity.ok(ExpenseDocumentResponse.from(documentService.update(id, request)));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ExpenseDocumentResponse> changeStatus(@PathVariable Long id,
            @Valid @RequestBody ChangeExpenseDocumentStatusRequest request) {
        return ResponseEntity.ok(ExpenseDocumentResponse.from(documentService.changeStatusToPending(id)));
    }

    @GetMapping("/{id}/attachment")
    public ResponseEntity<DocumentAttachmentResponse> findAttachment(@PathVariable Long id) {
        return ResponseEntity.ok(DocumentAttachmentResponse.from(documentService.findAttachment(id)));
    }

    @PostMapping("/{id}/attachment")
    public ResponseEntity<DocumentAttachmentResponse> registerAttachment(@PathVariable Long id,
            @Valid @RequestBody RegisterDocumentAttachmentRequest request) {
        return ResponseEntity.ok(DocumentAttachmentResponse.from(
                documentService.registerAttachmentUrl(id, request.url())));
    }
}
