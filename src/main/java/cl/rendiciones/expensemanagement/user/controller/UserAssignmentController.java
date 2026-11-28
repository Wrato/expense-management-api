package cl.rendiciones.expensemanagement.user.controller;

import cl.rendiciones.expensemanagement.user.dto.*;
import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.service.UserAssignmentService;

import jakarta.validation.Valid;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user-assignments")
public class UserAssignmentController {

    private final UserAssignmentService assignmentService;

    public UserAssignmentController(
            UserAssignmentService assignmentService
    ) {
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<UserAssignmentResponse> create(
            @Valid @RequestBody CreateUserAssignmentRequest request
    ) {
        var assignment = assignmentService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserAssignmentResponse.from(assignment));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserAssignmentResponse> findById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                UserAssignmentResponse.from(
                        assignmentService.findById(id)
                )
        );
    }

    @GetMapping
    public ResponseEntity<Page<UserAssignmentResponse>> findAll(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) Long employeeId,
            @RequestParam(required = false) Long assignedUserId,
            @RequestParam(required = false) AssignmentType assignmentType,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(
                    size = 20,
                    sort = "id",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        var assignments = assignmentService.findAll(
                tenantId,
                employeeId,
                assignedUserId,
                assignmentType,
                active,
                pageable
        ).map(UserAssignmentResponse::from);

        return ResponseEntity.ok(assignments);
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserAssignmentResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeAssignmentStatusRequest request
    ) {
        var assignment = assignmentService.changeStatus(
                id,
                request.active()
        );

        return ResponseEntity.ok(
                UserAssignmentResponse.from(assignment)
        );
    }
}
