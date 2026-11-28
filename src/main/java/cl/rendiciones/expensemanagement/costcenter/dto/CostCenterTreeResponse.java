package cl.rendiciones.expensemanagement.costcenter.dto;

import cl.rendiciones.expensemanagement.costcenter.entity.CostCenter;

import java.util.List;

public record CostCenterTreeResponse(
        Long id,
        Long tenantId,
        Long parentId,
        String code,
        String name,
        short level,
        boolean active,
        List<CostCenterTreeResponse> children
) {

    public static CostCenterTreeResponse from(
            CostCenter costCenter,
            List<CostCenterTreeResponse> children
    ) {
        return new CostCenterTreeResponse(
                costCenter.getId(),
                costCenter.getTenantId(),
                costCenter.getParentId(),
                costCenter.getCode(),
                costCenter.getName(),
                costCenter.getLevel(),
                costCenter.isActive(),
                children
        );
    }
}
