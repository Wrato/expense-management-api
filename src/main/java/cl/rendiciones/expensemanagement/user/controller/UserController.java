
package cl.rendiciones.expensemanagement.user.controller;

import cl.rendiciones.expensemanagement.user.dto.*;
import cl.rendiciones.expensemanagement.user.entity.AssignmentType;
import cl.rendiciones.expensemanagement.user.service.UserAssignmentService;
import cl.rendiciones.expensemanagement.user.service.UserManagementService;

import cl.rendiciones.expensemanagement.user.entity.UserRole;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserManagementService userService;
    private final UserAssignmentService assignmentService;

    public UserController(
            UserManagementService userService,
            UserAssignmentService assignmentService
    ) {
        this.userService = userService;
        this.assignmentService = assignmentService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> create(
            @Valid @RequestBody CreateUserRequest request
    ) {
        var user = userService.create(request);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(UserResponse.from(user));
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> findById(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                UserResponse.from(userService.findById(id))
        );
    }


    @GetMapping
    public ResponseEntity<Page<UserResponse>> findAll(
            @RequestParam(required = false) Long tenantId,
            @RequestParam(required = false) UserRole role,
            @RequestParam(required = false) Boolean active,
            @PageableDefault(
                    size = 20,
                    sort = "lastName",
                    direction = Sort.Direction.ASC
            ) Pageable pageable
    ) {
        Page<UserResponse> users = userService.findAll(
                tenantId,
                role,
                active,
                pageable
        ).map(UserResponse::from);

        return ResponseEntity.ok(users);
    }


    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserRequest request
    ) {
        var user = userService.update(id, request);

        return ResponseEntity.ok(UserResponse.from(user));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<UserResponse> changeStatus(
            @PathVariable Long id,
            @Valid @RequestBody ChangeUserStatusRequest request
    ) {
        var user = userService.changeStatus(
                id,
                request.active()
        );

        return ResponseEntity.ok(UserResponse.from(user));
    }


    @GetMapping("/{id}/assignments")
    public ResponseEntity<Page<UserAssignmentResponse>> findAssignments(
            @PathVariable Long id,
            @RequestParam(required = false) AssignmentType assignmentType,
            @RequestParam(defaultValue = "true") Boolean active,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        userService.findById(id);

        var assignments = assignmentService.findAll(
                null,
                id,
                null,
                assignmentType,
                active,
                pageable
        ).map(UserAssignmentResponse::from);

        return ResponseEntity.ok(assignments);
    }

    @GetMapping("/{id}/employees")
    public ResponseEntity<Page<UserAssignmentResponse>> findEmployees(
            @PathVariable Long id,
            @RequestParam(defaultValue = "true") Boolean active,
            @PageableDefault(size = 20, sort = "id") Pageable pageable
    ) {
        userService.findById(id);

        var assignments = assignmentService.findAll(
                null,
                null,
                id,
                null,
                active,
                pageable
        ).map(UserAssignmentResponse::from);

        return ResponseEntity.ok(assignments);
    }

}
