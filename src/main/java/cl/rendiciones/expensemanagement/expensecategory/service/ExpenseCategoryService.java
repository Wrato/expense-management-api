package cl.rendiciones.expensemanagement.expensecategory.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.expensecategory.dto.CreateExpenseCategoryRequest;
import cl.rendiciones.expensemanagement.expensecategory.dto.UpdateExpenseCategoryRequest;
import cl.rendiciones.expensemanagement.expensecategory.entity.ExpenseCategory;
import cl.rendiciones.expensemanagement.expensecategory.repository.ExpenseCategoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class ExpenseCategoryService {

    private final ExpenseCategoryRepository categoryRepository;

    public ExpenseCategoryService(
            ExpenseCategoryRepository categoryRepository
    ) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public ExpenseCategory findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Categoría de gasto no encontrada: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public ExpenseCategory findByCode(String code) {
        String normalizedCode = normalizeCode(code);

        return categoryRepository.findByCode(normalizedCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Categoría de gasto no encontrada: "
                                        + normalizedCode
                        )
                );
    }

    @Transactional(readOnly = true)
    public Page<ExpenseCategory> findAll(
            Boolean active,
            String search,
            Pageable pageable
    ) {
        Specification<ExpenseCategory> specification =
                (root, query, cb) -> cb.conjunction();

        if (active != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("active"), active)
            );
        }

        if (search != null && !search.isBlank()) {

            String pattern = "%" +
                    escapeLike(search.trim()
                            .toLowerCase(Locale.ROOT)) + "%";

            specification = specification.and(
                    (root, query, cb) -> cb.or(
                            cb.like(
                                    cb.lower(root.get("name")),
                                    pattern,
                                    '\\'
                            ),
                            cb.like(
                                    cb.lower(root.get("code")),
                                    pattern,
                                    '\\'
                            )
                    )
            );
        }

        return categoryRepository.findAll(
                specification,
                pageable
        );
    }

    @Transactional
    public ExpenseCategory create(
            CreateExpenseCategoryRequest request
    ) {
        String code = normalizeCode(request.code());
        String name = normalizeName(request.name());
        String description = normalizeOptional(
                request.description()
        );

        if (categoryRepository.existsByCode(code)) {
            throw new ResourceConflictException(
                    "Ya existe una categoría con el código: " + code
            );
        }

        if (categoryRepository.existsByNameIgnoreCase(name)) {
            throw new ResourceConflictException(
                    "Ya existe una categoría con el nombre: " + name
            );
        }

        ExpenseCategory category = new ExpenseCategory(
                code,
                name,
                description
        );

        return categoryRepository.save(category);
    }

    @Transactional
    public ExpenseCategory update(
            Long id,
            UpdateExpenseCategoryRequest request
    ) {
        ExpenseCategory category = findById(id);

        String name = normalizeName(request.name());
        String description = normalizeOptional(
                request.description()
        );

        if (categoryRepository
                .existsByNameIgnoreCaseAndIdNot(name, id)) {

            throw new ResourceConflictException(
                    "Ya existe una categoría con el nombre: " + name
            );
        }

        category.update(name, description);

        categoryRepository.flush();

        return category;
    }

    @Transactional
    public ExpenseCategory changeStatus(
            Long id,
            boolean active
    ) {
        ExpenseCategory category = findById(id);

        category.changeStatus(active);

        categoryRepository.flush();

        return category;
    }

    private String normalizeCode(String code) {
        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "El código es obligatorio"
            );
        }

        String normalized = code.trim()
                .toUpperCase(Locale.ROOT);

        if (!normalized.matches("^[A-Z0-9_]{1,40}$")) {
            throw new IllegalArgumentException(
                    "El código de categoría no es válido"
            );
        }

        return normalized;
    }

    private String normalizeName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "El nombre es obligatorio"
            );
        }

        String normalized = name.trim();

        if (normalized.length() > 120) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 120 caracteres"
            );
        }

        return normalized;
    }

    private String normalizeOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return value.trim();
    }

    private String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
