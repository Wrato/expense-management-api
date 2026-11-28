package cl.rendiciones.expensemanagement.costcenter.service;

import cl.rendiciones.expensemanagement.common.exception.ResourceConflictException;
import cl.rendiciones.expensemanagement.common.exception.ResourceNotFoundException;
import cl.rendiciones.expensemanagement.costcenter.dto.CostCenterTreeResponse;
import cl.rendiciones.expensemanagement.costcenter.dto.CreateCostCenterRequest;
import cl.rendiciones.expensemanagement.costcenter.dto.UpdateCostCenterRequest;
import cl.rendiciones.expensemanagement.costcenter.entity.CostCenter;
import cl.rendiciones.expensemanagement.costcenter.repository.CostCenterRepository;
import cl.rendiciones.expensemanagement.tenant.service.TenantService;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class CostCenterService {

    private static final short MAX_LEVEL = 3;

    private final CostCenterRepository costCenterRepository;
    private final TenantService tenantService;

    public CostCenterService(
            CostCenterRepository costCenterRepository,
            TenantService tenantService
    ) {
        this.costCenterRepository = costCenterRepository;
        this.tenantService = tenantService;
    }

    @Transactional(readOnly = true)
    public CostCenter findById(Long id) {

        return costCenterRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Centro de costo no encontrado: " + id
                        )
                );
    }

    @Transactional(readOnly = true)
    public Page<CostCenter> findAll(
            Long tenantId,
            Long parentId,
            Short level,
            Boolean active,
            String search,
            Pageable pageable
    ) {

        tenantService.findById(tenantId);

        validateLevel(level);

        Specification<CostCenter> specification =
                (root, query, cb) ->
                        cb.equal(
                                root.get("tenantId"),
                                tenantId
                        );

        if (parentId != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(
                                    root.get("parentId"),
                                    parentId
                            )
            );
        }

        if (level != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("level"), level)
            );
        }

        if (active != null) {
            specification = specification.and(
                    (root, query, cb) ->
                            cb.equal(root.get("active"), active)
            );
        }

        if (search != null && !search.isBlank()) {

            String pattern = "%" +
                    escapeLike(
                            search.trim()
                                    .toLowerCase(Locale.ROOT)
                    ) + "%";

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

        return costCenterRepository.findAll(
                specification,
                pageable
        );
    }

    @Transactional
    public CostCenter create(
            CreateCostCenterRequest request
    ) {

        validateActiveTenant(request.tenantId());

        String code = normalizeCode(request.code());
        String name = normalizeName(request.name());

        if (costCenterRepository.existsByTenantIdAndCode(
                request.tenantId(),
                code
        )) {
            throw new ResourceConflictException(
                    "Ya existe un centro de costo con el código: "
                            + code
            );
        }

        short level = calculateLevel(
                request.tenantId(),
                request.parentId()
        );

        CostCenter costCenter = new CostCenter(
                request.tenantId(),
                request.parentId(),
                code,
                name,
                level
        );

        return costCenterRepository.save(costCenter);
    }

    @Transactional
    public CostCenter update(
            Long id,
            UpdateCostCenterRequest request
    ) {

        CostCenter costCenter = findById(id);

        validateActiveTenant(costCenter.getTenantId());

        costCenter.update(
                normalizeName(request.name())
        );

        costCenterRepository.flush();

        return costCenter;
    }

    @Transactional
    public CostCenter changeStatus(
            Long id,
            boolean active
    ) {

        CostCenter costCenter = findById(id);

        if (costCenter.isActive() == active) {
            return costCenter;
        }

        if (active) {

            validateActiveTenant(costCenter.getTenantId());

            if (costCenter.getParentId() != null) {

                CostCenter parent = findById(
                        costCenter.getParentId()
                );

                if (!parent.isActive()) {
                    throw new IllegalArgumentException(
                            "No se puede activar un centro de costo "
                                    + "cuyo padre está inactivo"
                    );
                }
            }

        } else {

            boolean hasActiveChildren =
                    costCenterRepository
                            .existsByTenantIdAndParentIdAndActiveTrue(
                                    costCenter.getTenantId(),
                                    costCenter.getId()
                            );

            if (hasActiveChildren) {
                throw new ResourceConflictException(
                        "No se puede desactivar un centro de costo "
                                + "que tiene hijos activos"
                );
            }
        }

        costCenter.changeStatus(active);

        costCenterRepository.flush();

        return costCenter;
    }

    @Transactional(readOnly = true)
    public List<CostCenter> findChildren(
            Long id,
            Boolean active
    ) {

        CostCenter parent = findById(id);

        if (active == null) {
            return costCenterRepository
                    .findByTenantIdAndParentIdOrderByCodeAsc(
                            parent.getTenantId(),
                            parent.getId()
                    );
        }

        return costCenterRepository
                .findByTenantIdAndParentIdAndActiveOrderByCodeAsc(
                        parent.getTenantId(),
                        parent.getId(),
                        active
                );
    }

    @Transactional(readOnly = true)
    public List<CostCenterTreeResponse> findTree(
            Long tenantId,
            boolean activeOnly
    ) {

        tenantService.findById(tenantId);

        List<CostCenter> costCenters;

        if (activeOnly) {
            costCenters = costCenterRepository
                    .findByTenantIdAndActiveTrueOrderByCodeAsc(
                            tenantId
                    );
        } else {
            costCenters = costCenterRepository
                    .findByTenantIdOrderByCodeAsc(
                            tenantId
                    );
        }

        Map<Long, List<CostCenter>> childrenByParent =
                new HashMap<>();

        List<CostCenter> roots = new ArrayList<>();

        for (CostCenter costCenter : costCenters) {

            if (costCenter.getParentId() == null) {
                roots.add(costCenter);
            } else {
                childrenByParent
                        .computeIfAbsent(
                                costCenter.getParentId(),
                                key -> new ArrayList<>()
                        )
                        .add(costCenter);
            }
        }

        return roots.stream()
                .map(root ->
                        buildTree(root, childrenByParent)
                )
                .toList();
    }

    private CostCenterTreeResponse buildTree(
            CostCenter costCenter,
            Map<Long, List<CostCenter>> childrenByParent
    ) {

        List<CostCenterTreeResponse> children =
                childrenByParent
                        .getOrDefault(
                                costCenter.getId(),
                                List.of()
                        )
                        .stream()
                        .map(child ->
                                buildTree(
                                        child,
                                        childrenByParent
                                )
                        )
                        .toList();

        return CostCenterTreeResponse.from(
                costCenter,
                children
        );
    }

    private short calculateLevel(
            Long tenantId,
            Long parentId
    ) {

        if (parentId == null) {
            return 1;
        }

        CostCenter parent = findById(parentId);

        if (!tenantId.equals(parent.getTenantId())) {
            throw new IllegalArgumentException(
                    "El centro de costo padre pertenece "
                            + "a otra empresa"
            );
        }

        if (!parent.isActive()) {
            throw new IllegalArgumentException(
                    "El centro de costo padre está inactivo"
            );
        }

        if (parent.getLevel() >= MAX_LEVEL) {
            throw new IllegalArgumentException(
                    "La jerarquía de centros de costo "
                            + "permite un máximo de tres niveles"
            );
        }

        return (short) (parent.getLevel() + 1);
    }

    private void validateActiveTenant(Long tenantId) {

        var tenant = tenantService.findById(tenantId);

        if (!tenant.isActive()) {
            throw new IllegalArgumentException(
                    "La empresa está inactiva: " + tenantId
            );
        }
    }

    private void validateLevel(Short level) {

        if (level != null &&
                (level < 1 || level > MAX_LEVEL)) {

            throw new IllegalArgumentException(
                    "El nivel debe estar entre 1 y 3"
            );
        }
    }

    private String normalizeCode(String code) {

        if (code == null || code.isBlank()) {
            throw new IllegalArgumentException(
                    "El código es obligatorio"
            );
        }

        String normalized = code.trim()
                .toUpperCase(Locale.ROOT);

        if (!normalized.matches("^[A-Z0-9_-]{1,32}$")) {
            throw new IllegalArgumentException(
                    "El código del centro de costo no es válido"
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

        if (normalized.length() > 140) {
            throw new IllegalArgumentException(
                    "El nombre no puede superar los 140 caracteres"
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
