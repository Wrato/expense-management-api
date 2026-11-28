
package cl.rendiciones.expensemanagement.tenant.controller;

import cl.rendiciones.expensemanagement.tenant.dto.*;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tenants")
public class TenantController {

    private final TenantService tenantService;

    public TenantController(TenantService tenantService) {
        this.tenantService = tenantService;
    }

    @PostMapping
    public ResponseEntity<TenantResponse> create(
            @Valid @RequestBody CreateTenantRequest request
    ) {
        var tenant = tenantService.create(
                request.legalName(),
                request.tradeName(),
                request.taxId()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(TenantResponse.from(tenant));
    }

    @GetMapping
    public ResponseEntity<List<TenantResponse>> findAll() {
        var tenants = tenantService.findActive()
                .stream()
                .map(TenantResponse::from)
                .toList();

        return ResponseEntity.ok(tenants);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TenantResponse> findById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                TenantResponse.from(tenantService.findById(id))
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<TenantResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateTenantRequest request
    ) {
        var tenant = tenantService.update(id, request);

        return ResponseEntity.ok(
                TenantResponse.from(tenant)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<TenantResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeTenantStatusRequest request
    ) {
        var tenant = tenantService.changeStatus(
                id,
                request.active()
        );

        return ResponseEntity.ok(
                TenantResponse.from(tenant)
        );
    }
}
