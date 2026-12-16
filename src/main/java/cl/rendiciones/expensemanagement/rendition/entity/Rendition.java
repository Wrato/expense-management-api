package cl.rendiciones.expensemanagement.rendition.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "renditions")
public class Rendition {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(name = "tenant_id", nullable = false) private Long tenantId;
    @Column(name = "employee_id", nullable = false) private Long employeeId;
    @Column(nullable = false, length = 200) private String title;
    @Column(columnDefinition = "TEXT") private String description;
    @Column(nullable = false, length = 25) private String status = "DRAFT";
    @Column(name = "revision_round", nullable = false) private int revisionRound;
    @Column(name = "submitted_at") private OffsetDateTime submittedAt;
    @Column(name = "approved_at") private OffsetDateTime approvedAt;
    @Column(name = "closed_at") private OffsetDateTime closedAt;
    @Column(name = "created_at", nullable = false, updatable = false) private OffsetDateTime createdAt;
    @Column(name = "updated_at", nullable = false) private OffsetDateTime updatedAt;

    protected Rendition() { }
    public Rendition(Long tenantId, Long employeeId, String title, String description) {
        this.tenantId = tenantId; this.employeeId = employeeId;
        this.title = title; this.description = description;
    }
    public void update(String title, String description) { this.title = title; this.description = description; }
    public void submit() {
        this.status = "IN_REVIEW";
        this.revisionRound++;
        this.submittedAt = OffsetDateTime.now();
    }
    public void approve() {
        this.status = "APPROVED";
        this.approvedAt = OffsetDateTime.now();
    }
    @PrePersist protected void onCreate() { createdAt = OffsetDateTime.now(); updatedAt = createdAt; }
    @PreUpdate protected void onUpdate() { updatedAt = OffsetDateTime.now(); }
    public Long getId() { return id; }
    public Long getTenantId() { return tenantId; }
    public Long getEmployeeId() { return employeeId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public int getRevisionRound() { return revisionRound; }
    public OffsetDateTime getSubmittedAt() { return submittedAt; }
    public OffsetDateTime getApprovedAt() { return approvedAt; }
    public OffsetDateTime getClosedAt() { return closedAt; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
    public OffsetDateTime getUpdatedAt() { return updatedAt; }
}
