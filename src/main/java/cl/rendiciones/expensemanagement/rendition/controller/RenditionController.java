package cl.rendiciones.expensemanagement.rendition.controller;

import cl.rendiciones.expensemanagement.rendition.dto.*;
import cl.rendiciones.expensemanagement.rendition.service.RenditionService;
import cl.rendiciones.expensemanagement.rendition.service.RenditionDocumentService;
import cl.rendiciones.expensemanagement.rendition.service.RenditionSubmissionService;
import cl.rendiciones.expensemanagement.rendition.service.RenditionApprovalService;
import cl.rendiciones.expensemanagement.document.dto.ExpenseDocumentResponse;
import java.util.List;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/renditions")
public class RenditionController {
    private final RenditionService service;
    private final RenditionDocumentService documentService;
    private final RenditionSubmissionService submissionService;
    private final RenditionApprovalService approvalService;
    public RenditionController(RenditionService service, RenditionDocumentService documentService,
            RenditionSubmissionService submissionService, RenditionApprovalService approvalService) {
        this.service = service; this.documentService = documentService; this.submissionService = submissionService;
        this.approvalService = approvalService;
    }
    @PostMapping public ResponseEntity<RenditionResponse> create(@Valid @RequestBody CreateRenditionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(RenditionResponse.from(service.create(request)));
    }
    @GetMapping public Page<RenditionResponse> findAll(@RequestParam Long tenantId,
            @RequestParam(required = false) Long employeeId, @RequestParam(required = false) String status,
            @PageableDefault(size = 20, sort = {"createdAt", "id"}, direction = Sort.Direction.DESC) Pageable pageable) {
        return service.findAll(tenantId, employeeId, status, pageable).map(RenditionResponse::from);
    }
    @GetMapping("/{id}") public RenditionResponse findById(@PathVariable Long id) { return RenditionResponse.from(service.findById(id)); }
    @PutMapping("/{id}") public RenditionResponse update(@PathVariable Long id, @Valid @RequestBody UpdateRenditionRequest request) {
        return RenditionResponse.from(service.update(id, request));
    }
    @GetMapping("/{id}/documents") public List<ExpenseDocumentResponse> documents(@PathVariable Long id) {
        return documentService.list(id).stream().map(ExpenseDocumentResponse::from).toList();
    }
    @PostMapping("/{id}/documents/{documentId}") public ExpenseDocumentResponse attach(@PathVariable Long id, @PathVariable Long documentId) {
        return ExpenseDocumentResponse.from(documentService.attach(id, documentId));
    }
    @DeleteMapping("/{id}/documents/{documentId}") public ExpenseDocumentResponse detach(@PathVariable Long id, @PathVariable Long documentId) {
        return ExpenseDocumentResponse.from(documentService.detach(id, documentId));
    }
    @GetMapping("/{id}/totals") public List<RenditionCurrencyTotalResponse> totals(@PathVariable Long id) {
        return documentService.totals(id);
    }
    @PostMapping("/{id}/submit") public RenditionResponse submit(@PathVariable Long id, @Valid @RequestBody SubmitRenditionRequest request) {
        return RenditionResponse.from(submissionService.submit(id, request.actorId()));
    }
    @PostMapping("/{id}/approve") public RenditionResponse approve(@PathVariable Long id, @Valid @RequestBody ApproveRenditionRequest request) {
        return RenditionResponse.from(approvalService.approve(id, request));
    }
}
