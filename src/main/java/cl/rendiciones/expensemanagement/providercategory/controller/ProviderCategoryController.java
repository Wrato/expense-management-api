package cl.rendiciones.expensemanagement.providercategory.controller;

import cl.rendiciones.expensemanagement.providercategory.dto.*;
import cl.rendiciones.expensemanagement.providercategory.service.ProviderCategoryService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/provider-categories")
public class ProviderCategoryController {

    private final ProviderCategoryService categoryService;

    public ProviderCategoryController(
            ProviderCategoryService categoryService
    ) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<ProviderCategoryResponse> create(
            @Valid @RequestBody CreateProviderCategoryRequest request
    ) {
        var category = categoryService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ProviderCategoryResponse.from(category));
    }

    @GetMapping
    public ResponseEntity<Page<ProviderCategoryResponse>> findAll(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size = 20,
                    sort = {"name", "id"},
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        var categories = categoryService.findAll(
                active,
                search,
                pageable
        ).map(ProviderCategoryResponse::from);

        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProviderCategoryResponse> findById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                ProviderCategoryResponse.from(
                        categoryService.findById(id)
                )
        );
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ProviderCategoryResponse> findByCode(
            @PathVariable String code
    ) {
        return ResponseEntity.ok(
                ProviderCategoryResponse.from(
                        categoryService.findByCode(code)
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProviderCategoryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProviderCategoryRequest request
    ) {
        var category = categoryService.update(id, request);

        return ResponseEntity.ok(
                ProviderCategoryResponse.from(category)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ProviderCategoryResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeProviderCategoryStatusRequest request
    ) {
        var category = categoryService.changeStatus(
                id,
                request.active()
        );

        return ResponseEntity.ok(
                ProviderCategoryResponse.from(category)
        );
    }
}
