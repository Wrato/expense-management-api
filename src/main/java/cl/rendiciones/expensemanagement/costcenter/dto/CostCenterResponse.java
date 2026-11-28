package cl.rendiciones.expensemanagement.costcenter.dto;

import cl.rendiciones.expensemanagement.costcenter.entity.CostCenter;

import java.time.OffsetDateTime;

public record CostCenterResponse(
        Long id,
        Long tenantId,
        Long parentId,
        String code,
        String name,
        short level,
        boolean active,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt
) {

    public static CostCenterResponse from(
            CostCenter costCenter
    ) {
        return new CostCenterResponse(
                costCenter.getId(),
                costCenter.getTenantId(),
                costCenter.getParentId(),
                costCenter.getCode(),
                costCenter.getName(),
                costCenter.getLevel(),
                costCenter.isActive(),
                costCenter.getCreatedAt(),
                costCenter.getUpdatedAt()
        );
    }
}
