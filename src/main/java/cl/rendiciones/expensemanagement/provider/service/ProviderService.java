package cl.rendiciones.expensemanagement.provider.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.provider.dto.CreateProviderRequest;
import cl.rendiciones.expensemanagement.provider.dto.UpdateProviderRequest;
import cl.rendiciones.expensemanagement.provider.entity.Provider;
import cl.rendiciones.expensemanagement.provider.repository.ProviderRepository;
import cl.rendiciones.expensemanagement.providercategory.service.ProviderCategoryService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;
import java.util.Objects;

@Service
public class ProviderService {

    private final ProviderRepository providerRepository;
    private final ProviderCategoryService categoryService;

    public ProviderService(
            ProviderRepository providerRepository,
            ProviderCategoryService categoryService
    ) {
        this.providerRepository = providerRepository;
        this.categoryService = categoryService;
    }

    @Transactional(readOnly = true)
    public Provider findById(Long id) {
        return providerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Proveedor no encontrado: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public Provider findByTaxId(String taxId) {
        String normalizedTaxId = normalizeTaxId(taxId);

        if (normalizedTaxId == null) {
            throw new IllegalArgumentException(
                    "El identificador tributario es obligatorio"
            );
        }

        return providerRepository.findByTaxId(normalizedTaxId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Proveedor no encontrado con identificador: "
                                        + normalizedTaxId
                        )
                );
    }

    @Transactional(readOnly = true)
    public Page<Provider> findAll(
            Boolean active,
            Long categoryId,
            String search,
            Pageable pageable
    ) {
        Specification<Provider> specification =
                (root, query, cb) -> cb.conjunction();

        if (active != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("active"), active)
            );
        }

        if (categoryId != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("categoryId"),
                                    categoryId
                            )
            );
        }

        if (search != null && !search.isBlank()) {

            String pattern = "%" +
                    escapeLike(search.trim()
                            .toLowerCase(Locale.ROOT)) + "%";

            String taxIdPattern = "%" +
                    escapeLike(
                            normalizeTaxId(search)
                                    .toLowerCase(Locale.ROOT)
                    ) + "%";

            specification = specification.and(
                    (root, query, cb) -> cb.or(
                            cb.like(
                                    cb.lower(root.get("legalName")),
                                    pattern,
                                    '\\'
                            ),
                            cb.like(
                                    cb.lower(root.get("taxId")),
                                    taxIdPattern,
                                    '\\'
                            )
                    )
            );
        }

        return providerRepository.findAll(
                specification,
                pageable
        );
    }

    @Transactional
    public Provider create(CreateProviderRequest request) {

        String taxId = normalizeTaxId(request.taxId());
        String legalName = normalizeLegalName(
                request.legalName()
        );

        validateUniqueTaxId(taxId, null);
        validateCategory(request.categoryId());

        Provider provider = new Provider(
                taxId,
                legalName,
                request.categoryId()
        );

        return providerRepository.save(provider);
    }

    @Transactional
    public Provider update(
            Long id,
            UpdateProviderRequest request
    ) {
        Provider provider = findById(id);

        String taxId = normalizeTaxId(request.taxId());
        String legalName = normalizeLegalName(
                request.legalName()
        );

        validateUniqueTaxId(taxId, id);

        if (!Objects.equals(
                provider.getCategoryId(),
                request.categoryId()
        )) {
            validateCategory(request.categoryId());
        }

        provider.update(
                taxId,
                legalName,
                request.categoryId()
        );

        providerRepository.flush();

        return provider;
    }

    @Transactional
    public Provider changeStatus(
            Long id,
            boolean active
    ) {
        Provider provider = findById(id);

        provider.changeStatus(active);

        providerRepository.flush();

        return provider;
    }

    private void validateUniqueTaxId(
            String taxId,
            Long currentId
    ) {
        if (taxId == null) {
            return;
        }

        boolean exists;

        if (currentId == null) {
            exists = providerRepository.existsByTaxId(taxId);
        } else {
            exists = providerRepository
                    .existsByTaxIdAndIdNot(taxId, currentId);
        }

        if (exists) {
            throw new ResourceConflictException(
                    "Ya existe un proveedor con el identificador: "
                            + taxId
            );
        }
    }

    private void validateCategory(Long categoryId) {

        if (categoryId == null) {
            return;
        }

        var category = categoryService.findById(categoryId);

        if (!category.isActive()) {
            throw new IllegalArgumentException(
                    "La categoría de proveedor está inactiva: "
                            + categoryId
            );
        }
    }

    private String normalizeTaxId(String taxId) {

        if (taxId == null || taxId.isBlank()) {
            return null;
        }

        String normalized = taxId.trim()
                .toUpperCase(Locale.ROOT);

        // Normalizar el formato habitual del RUT chileno.
        if (normalized.matches(
                "^[0-9.]+-[0-9K]$"
        )) {
            normalized = normalized.replace(".", "");
        }

        if (normalized.length() > 20) {
            throw new IllegalArgumentException(
                    "El identificador tributario no puede "
                            + "superar los 20 caracteres"
            );
        }

        return normalized;
    }

    private String normalizeLegalName(String legalName) {

        if (legalName == null || legalName.isBlank()) {
            throw new IllegalArgumentException(
                    "La razón social es obligatoria"
            );
        }

        String normalized = legalName.trim();

        if (normalized.length() > 200) {
            throw new IllegalArgumentException(
                    "La razón social no puede superar "
                            + "los 200 caracteres"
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
