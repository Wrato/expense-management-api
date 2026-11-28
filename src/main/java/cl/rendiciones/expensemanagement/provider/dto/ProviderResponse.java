package cl.rendiciones.expensemanagement.provider.dto;

import cl.rendiciones.expensemanagement.provider.entity.Provider;

import java.time.OffsetDateTime;

public record ProviderResponse(
        Long id,
        String taxId,
        String legalName,
        Long categoryId,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static ProviderResponse from(Provider provider) {
        return new ProviderResponse(
                provider.getId(),
                provider.getTaxId(),
                provider.getLegalName(),
                provider.getCategoryId(),
                provider.isActive(),
                provider.getCreatedAt(),
                provider.getUpdatedAt()
        );
    }
}
