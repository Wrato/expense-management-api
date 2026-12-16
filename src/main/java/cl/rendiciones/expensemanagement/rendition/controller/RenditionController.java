package cl.rendiciones.expensemanagement.rendition.controller;

import cl.rendiciones.expensemanagement.rendition.dto.*;
import cl.rendiciones.expensemanagement.rendition.service.RenditionService;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/renditions")
public class RenditionController {
    private final RenditionService service;
    public RenditionController(RenditionService service) { this.service = service; }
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
}
