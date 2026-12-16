
package cl.rendiciones.expensemanagement.document.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;

@Entity
@Table(name = "documents")
public class ExpenseDocument {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "employee_id", nullable = false)
    private Long employeeId;

    @Column(name = "rendition_id")
    private Long renditionId;

    @Column(name = "provider_id")
    private Long providerId;

    @Column(name = "category_id")
    private Long categoryId;

    @Column(name = "cost_center_id")
    private Long costCenterId;

    @Column(name = "folio", length = 50)
    private String folio;

    @Column(name = "issue_date")
    private LocalDate issueDate;

    @Column(name = "total_amount", precision = 18, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "vat_amount", precision = 18, scale = 2)
    private BigDecimal vatAmount;

    @Column(name = "currency_code", nullable = false, length = 3)
    private String currencyCode = "CLP";

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "document_type", length = 30)
    private String documentType;

    @Column(nullable = false, length = 20)
    private String status = "DRAFT";

    @Column(nullable = false, length = 20)
    private String source = "WEB";

    @Column(name = "external_reference", length = 150)
    private String externalReference;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected ExpenseDocument() {
    }

    public static ExpenseDocument createFromWhatsApp(
            Long tenantId,
            Long employeeId,
            Long providerId,
            Long categoryId,
            Long costCenterId,
            String folio,
            LocalDate issueDate,
            BigDecimal totalAmount,
            BigDecimal vatAmount,
            String currencyCode,
            String description,
            String documentType,
            String externalReference
    ) {
        ExpenseDocument document = new ExpenseDocument();

        document.tenantId = tenantId;
        document.employeeId = employeeId;
        document.providerId = providerId;
        document.categoryId = categoryId;
        document.costCenterId = costCenterId;
        document.folio = folio;
        document.issueDate = issueDate;
        document.totalAmount = totalAmount;
        document.vatAmount = vatAmount;
        document.currencyCode =
                currencyCode == null ? "CLP" : currencyCode;
        document.description = description;
        document.documentType = documentType;
        document.externalReference = externalReference;

        // El documento puede quedar incompleto tras la
        // extraccion automatica desde WhatsApp.
        document.status = "DRAFT";
        document.source = "WHATSAPP";

        return document;
    }

    public static ExpenseDocument createFromWeb(
            Long tenantId,
            Long employeeId,
            Long providerId,
            Long categoryId,
            Long costCenterId,
            String folio,
            LocalDate issueDate,
            BigDecimal totalAmount,
            BigDecimal vatAmount,
            String currencyCode,
            String description,
            String documentType
    ) {
        ExpenseDocument document = new ExpenseDocument();
        document.tenantId = tenantId;
        document.employeeId = employeeId;
        document.providerId = providerId;
        document.categoryId = categoryId;
        document.costCenterId = costCenterId;
        document.folio = folio;
        document.issueDate = issueDate;
        document.totalAmount = totalAmount;
        document.vatAmount = vatAmount;
        document.currencyCode = currencyCode;
        document.description = description;
        document.documentType = documentType;
        document.status = "DRAFT";
        document.source = "WEB";
        return document;
    }

    public void update(
            Long providerId,
            Long categoryId,
            Long costCenterId,
            String folio,
            LocalDate issueDate,
            BigDecimal totalAmount,
            BigDecimal vatAmount,
            String currencyCode,
            String description,
            String documentType
    ) {
        this.providerId = providerId;
        this.categoryId = categoryId;
        this.costCenterId = costCenterId;
        this.folio = folio;
        this.issueDate = issueDate;
        this.totalAmount = totalAmount;
        this.vatAmount = vatAmount;
        this.currencyCode = currencyCode;
        this.description = description;
        this.documentType = documentType;
    }

    public void changeStatus(String status) {
        this.status = status;
    }

    public void assignRendition(Long renditionId) {
        this.renditionId = renditionId;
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

    public Long getRenditionId() {
        return renditionId;
    }

    public Long getProviderId() {
        return providerId;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public Long getCostCenterId() {
        return costCenterId;
    }

    public String getFolio() {
        return folio;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public BigDecimal getVatAmount() {
        return vatAmount;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getDescription() {
        return description;
    }

    public String getDocumentType() {
        return documentType;
    }

    public String getStatus() {
        return status;
    }

    public String getSource() {
        return source;
    }

    public String getExternalReference() {
        return externalReference;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public OffsetDateTime getUpdatedAt() {
        return updatedAt;
    }
}
