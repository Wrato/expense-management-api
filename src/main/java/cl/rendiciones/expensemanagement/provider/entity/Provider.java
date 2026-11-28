package cl.rendiciones.expensemanagement.provider.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "providers")
public class Provider {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tax_id", length = 20)
    private String taxId;

    @Column(name = "legal_name", nullable = false, length = 200)
    private String legalName;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "active", nullable = false)
    private boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected Provider() {
    }

    public Provider(
            String taxId,
            String legalName,
            Long categoryId
    ) {
        this.taxId = taxId;
        this.legalName = legalName;
        this.categoryId = categoryId;
        this.active = true;
    }

    public void update(
            String taxId,
            String legalName,
            Long categoryId
    ) {
        this.taxId = taxId;
        this.legalName = legalName;
        this.categoryId = categoryId;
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

    public String getTaxId() {
        return taxId;
    }

    public String getLegalName() {
        return legalName;
    }

    public Long getCategoryId() {
        return categoryId;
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
