package cl.rendiciones.expensemanagement.tenant.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.tenant.dto.UpdateTenantRequest;
import cl.rendiciones.expensemanagement.tenant.entity.Tenant;
import cl.rendiciones.expensemanagement.tenant.repository.TenantRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TenantService {

    private final TenantRepository tenantRepository;

    public TenantService(TenantRepository tenantRepository) {
        this.tenantRepository = tenantRepository;
    }

    @Transactional(readOnly = true)
    public Tenant findById(Long id) {
        return tenantRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Empresa no encontrada: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<Tenant> findActive() {
        return tenantRepository
                .findByActiveTrueOrderByLegalNameAsc();
    }

    @Transactional
    public Tenant create(
            String legalName,
            String tradeName,
            String taxId
    ) {
        String normalizedName = normalizeRequiredName(legalName);
        String normalizedTradeName = normalizeOptional(tradeName);
        String normalizedTaxId = normalizeTaxId(taxId);

        validateUniqueTaxId(normalizedTaxId, null);

        Tenant tenant = new Tenant(
                normalizedName,
                normalizedTradeName,
                normalizedTaxId
        );

        return tenantRepository.save(tenant);
    }

    @Transactional
    public Tenant update(Long id, UpdateTenantRequest request) {
        Tenant tenant = findById(id);

        String normalizedName =
                normalizeRequiredName(request.legalName());

        String normalizedTradeName =
                normalizeOptional(request.tradeName());

        String normalizedTaxId =
                normalizeTaxId(request.taxId());

        validateUniqueTaxId(normalizedTaxId, id);

        tenant.update(
                normalizedName,
                normalizedTradeName,
                normalizedTaxId
        );

        // Hibernate detecta los cambios al finalizar
        // la transacción y ejecuta el UPDATE.
        return tenant;
    }

    @Transactional
    public Tenant changeStatus(Long id, boolean active) {
        Tenant tenant = findById(id);

        if (active) {
            tenant.activate();
        } else {
            tenant.deactivate();
        }

        return tenant;
    }

    private void validateUniqueTaxId(
            String taxId,
            Long currentTenantId
    ) {
        if (taxId == null) {
            return;
        }

        tenantRepository.findByTaxId(taxId)
                .ifPresent(existing -> {
                    if (!existing.getId().equals(currentTenantId)) {
                        throw new ResourceConflictException(
                                "Ya existe una empresa con el RUT: " + taxId
                        );
                    }
                });
    }

    private String normalizeRequiredName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "La razón social es obligatoria"
            );
        }

        return name.trim();
    }

    private String normalizeOptional(String value) {
        return value == null || value.isBlank()
                ? null
                : value.trim();
    }

    private String normalizeTaxId(String taxId) {
        String normalized = normalizeOptional(taxId);

        return normalized == null
                ? null
                : normalized.toUpperCase();
    }
}
