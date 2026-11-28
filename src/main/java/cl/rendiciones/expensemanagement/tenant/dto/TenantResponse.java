package cl.rendiciones.expensemanagement.tenant.dto;

import cl.rendiciones.expensemanagement.tenant.entity.Tenant;

import java.time.OffsetDateTime;

public record TenantResponse(
        Long id,
        String legalName,
        String tradeName,
        String taxId,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static TenantResponse from(Tenant tenant) {
        return new TenantResponse(
                tenant.getId(),
                tenant.getLegalName(),
                tenant.getTradeName(),
                tenant.getTaxId(),
                tenant.isActive(),
                tenant.getCreatedAt(),
                tenant.getUpdatedAt()
        );
    }
}
