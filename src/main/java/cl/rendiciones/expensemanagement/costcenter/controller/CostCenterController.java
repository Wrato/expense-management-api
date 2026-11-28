package cl.rendiciones.expensemanagement.costcenter.controller;

import cl.rendiciones.expensemanagement.costcenter.dto.*;
import cl.rendiciones.expensemanagement.costcenter.service.CostCenterService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/cost-centers")
public class CostCenterController {

    private final CostCenterService costCenterService;

    public CostCenterController(
            CostCenterService costCenterService
    ) {
        this.costCenterService = costCenterService;
    }

    @PostMapping
    public ResponseEntity<CostCenterResponse> create(
            @Valid @RequestBody CreateCostCenterRequest request
    ) {

        var costCenter = costCenterService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(CostCenterResponse.from(costCenter));
    }

    @GetMapping
    public ResponseEntity<Page<CostCenterResponse>> findAll(
            @RequestParam Long tenantId,
            @RequestParam(required = false) Long parentId,
            @RequestParam(required = false) Short level,
            @RequestParam(required = false) Boolean active,
            @RequestParam(required = false) String search,
            @PageableDefault(
                    size = 20,
                    sort = {"code", "id"},
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {

        var costCenters = costCenterService.findAll(
                tenantId,
                parentId,
                level,
                active,
                search,
                pageable
        ).map(CostCenterResponse::from);

        return ResponseEntity.ok(costCenters);
    }

    @GetMapping("/{id}")
    public ResponseEntity<CostCenterResponse> findById(
            @PathVariable Long id
    ) {

        return ResponseEntity.ok(
                CostCenterResponse.from(
                        costCenterService.findById(id)
                )
        );
    }

    @GetMapping("/{id}/children")
    public ResponseEntity<List<CostCenterResponse>> findChildren(
            @PathVariable Long id,
            @RequestParam(required = false) Boolean active
    ) {

        var children = costCenterService.findChildren(
                        id,
                        active
                ).stream()
                .map(CostCenterResponse::from)
                .toList();

        return ResponseEntity.ok(children);
    }

    @GetMapping("/tree")
    public ResponseEntity<List<CostCenterTreeResponse>> findTree(
            @RequestParam Long tenantId,
            @RequestParam(defaultValue = "true") boolean activeOnly
    ) {

        return ResponseEntity.ok(
                costCenterService.findTree(
                        tenantId,
                        activeOnly
                )
        );
    }

    @PutMapping("/{id}")
    public ResponseEntity<CostCenterResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateCostCenterRequest request
    ) {

        var costCenter = costCenterService.update(
                id,
                request
        );

        return ResponseEntity.ok(
                CostCenterResponse.from(costCenter)
        );
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<CostCenterResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeCostCenterStatusRequest request
    ) {

        var costCenter = costCenterService.changeStatus(
                id,
                request.active()
        );

        return ResponseEntity.ok(
                CostCenterResponse.from(costCenter)
        );
    }
}
