package cl.rendiciones.expensemanagement.expensecategory.controller;

import cl.rendiciones.expensemanagement.expensecategory.dto.*;
import cl.rendiciones.expensemanagement.expensecategory.service.ExpenseCategoryService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/expense-categories")
public class ExpenseCategoryController {

    private final ExpenseCategoryService categoryService;

    public ExpenseCategoryController(
            ExpenseCategoryService categoryService
    ) {
        this.categoryService = categoryService;
    }

    @PostMapping
    public ResponseEntity<ExpenseCategoryResponse> create(
            @Valid @RequestBody CreateExpenseCategoryRequest request
    ) {
        var category = categoryService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ExpenseCategoryResponse.from(category));
    }

    @GetMapping
    public ResponseEntity<Page<ExpenseCategoryResponse>> findAll(
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size = 20,
                    sort = "name",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        var categories = categoryService.findAll(
                active,
                search,
                pageable
        ).map(ExpenseCategoryResponse::from);

        return ResponseEntity.ok(categories);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ExpenseCategoryResponse> findById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                ExpenseCategoryResponse.from(
                        categoryService.findById(id)
                )
        );
    }

    @GetMapping("/code/{code}")
    public ResponseEntity<ExpenseCategoryResponse> findByCode(
            @PathVariable String code
    ) {
        return ResponseEntity.ok(
                ExpenseCategoryResponse.from(
                        categoryService.findByCode(code)
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<ExpenseCategoryResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateExpenseCategoryRequest request
    ) {
        var category = categoryService.update(id, request);

        return ResponseEntity.ok(
                ExpenseCategoryResponse.from(category)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<ExpenseCategoryResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeExpenseCategoryStatusRequest request
    ) {
        var category = categoryService.changeStatus(
                id,
                request.active()
        );

        return ResponseEntity.ok(
                ExpenseCategoryResponse.from(category)
        );
    }
}
