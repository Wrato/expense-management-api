package cl.rendiciones.expensemanagement.providercategory.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.providercategory.dto.CreateProviderCategoryRequest;
import cl.rendiciones.expensemanagement.providercategory.dto.UpdateProviderCategoryRequest;
import cl.rendiciones.expensemanagement.providercategory.entity.ProviderCategory;
import cl.rendiciones.expensemanagement.providercategory.repository.ProviderCategoryRepository;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class ProviderCategoryService {

    private final ProviderCategoryRepository categoryRepository;

    public ProviderCategoryService(
            ProviderCategoryRepository categoryRepository
    ) {
        this.categoryRepository = categoryRepository;
    }

    @Transactional(readOnly = true)
    public ProviderCategory findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Categoría de proveedor no encontrada: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public ProviderCategory findByCode(String code) {
        String normalizedCode = normalizeCode(code);

        return categoryRepository.findByCode(normalizedCode)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Categoría de proveedor no encontrada: "
                                        + normalizedCode
                        )
                );
    }

    @Transactional(readOnly = true)
    public Page<ProviderCategory> findAll(
            Boolean active,
            String search,
            Pageable pageable
    ) {
        Specification<ProviderCategory> specification =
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
    public ProviderCategory create(
            CreateProviderCategoryRequest request
    ) {
        String code = normalizeCode(request.code());
        String name = normalizeName(request.name());

        if (categoryRepository.existsByCode(code)) {
            throw new ResourceConflictException(
                    "Ya existe una categoría de proveedor "
                            + "con el código: " + code
            );
        }

        ProviderCategory category = new ProviderCategory(
                code,
                name
        );

        return categoryRepository.save(category);
    }

    @Transactional
    public ProviderCategory update(
            Long id,
            UpdateProviderCategoryRequest request
    ) {
        ProviderCategory category = findById(id);

        category.update(
                normalizeName(request.name())
        );

        return category;
    }

    @Transactional
    public ProviderCategory changeStatus(
            Long id,
            boolean active
    ) {
        ProviderCategory category = findById(id);

        category.changeStatus(active);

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

    private String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}
