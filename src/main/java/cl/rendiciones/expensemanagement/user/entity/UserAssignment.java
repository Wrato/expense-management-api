package cl.rendiciones.expensemanagement.user.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "user_assignments")
public class UserAssignment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "assigned_user_id", nullable = false)
    private Long assignedUserId;

    @Enumerated(EnumType.STRING)
    @Column(name = "assignment_type", nullable = false, length = 20)
    private AssignmentType assignmentType;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected UserAssignment() {
    }

    public static UserAssignment create(
            Long tenantId,
            Long employeeId,
            Long assignedUserId,
            AssignmentType assignmentType
    ) {
        UserAssignment assignment = new UserAssignment();

        assignment.tenantId = tenantId;
        assignment.employeeId = employeeId;
        assignment.assignedUserId = assignedUserId;
        assignment.assignmentType = assignmentType;
        assignment.active = true;

        return assignment;
    }

    public void changeStatus(boolean active) {
        this.active = active;
    }

    @PrePersist
    protected void onCreate() {
        OffsetDateTime now = OffsetDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = OffsetDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getTenantId() {
        return tenantId;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public Long getAssignedUserId() {
        return assignedUserId;
    }

    public AssignmentType getAssignmentType() {
        return assignmentType;
    }

    public boolean isActive() {
        return active;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
