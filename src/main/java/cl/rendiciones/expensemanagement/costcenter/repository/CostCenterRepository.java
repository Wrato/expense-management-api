package cl.rendiciones.expensemanagement.costcenter.repository;

import cl.rendiciones.expensemanagement.costcenter.entity.CostCenter;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.List;

public interface CostCenterRepository extends
        JpaRepository<CostCenter, Long>,
        JpaSpecificationExecutor<CostCenter> {

    boolean existsByTenantIdAndCode(
            Long tenantId,
            String code
    );

    boolean existsByTenantIdAndParentIdAndActiveTrue(
            Long tenantId,
            Long parentId
    );

    List<CostCenter> findByTenantIdAndParentIdOrderByCodeAsc(
            Long tenantId,
            Long parentId
    );

    List<CostCenter> findByTenantIdAndParentIdAndActiveOrderByCodeAsc(
            Long tenantId,
            Long parentId,
            boolean active
    );

    List<CostCenter> findByTenantIdOrderByCodeAsc(
            Long tenantId
    );

    List<CostCenter> findByTenantIdAndActiveTrueOrderByCodeAsc(
            Long tenantId
    );
}
