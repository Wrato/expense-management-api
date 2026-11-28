package cl.rendiciones.expensemanagement.provider.controller;

import cl.rendiciones.expensemanagement.provider.dto.*;
import cl.rendiciones.expensemanagement.provider.service.ProviderService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/providers")
public class ProviderController {

    private final ProviderService providerService;

    public ProviderController(
            ProviderService providerService
    ) {
        this.providerService = providerService;
    }

    @PostMapping
    public ResponseEntity<ProviderResponse> create(
            @Valid @RequestBody CreateProviderRequest request
    ) {
        var provider = providerService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ProviderResponse.from(provider));
    }

    @GetMapping
    public ResponseEntity<Page<ProviderResponse>> findAll(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size = 20,
                    sort = {"legalName", "id"},
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        var providers = providerService.findAll(
                active,
                categoryId,
                search,
                pageable
        ).map(ProviderResponse::from);

        return ResponseEntity.ok(providers);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProviderResponse> findById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                ProviderResponse.from(
                        providerService.findById(id)
                )
        );
    }

    @GetMapping("/by-tax-id")
    public ResponseEntity<ProviderResponse> findByTaxId(
            @RequestParam String taxId
    ) {
        return ResponseEntity.ok(
                ProviderResponse.from(
                        providerService.findByTaxId(taxId)
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProviderResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProviderRequest request
    ) {
        var provider = providerService.update(id, request);

        return ResponseEntity.ok(
                ProviderResponse.from(provider)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProviderResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeProviderStatusRequest request
    ) {
        var provider = providerService.changeStatus(
                id,
                request.active()
        );

        return ResponseEntity.ok(
                ProviderResponse.from(provider)
        );
    }
}
