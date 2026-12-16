package cl.rendiciones.expensemanagement.document.entity;

import jakarta.persistence.*;

import java.time.OffsetDateTime;

@Entity
@Table(name = "document_attachments")
public class DocumentAttachment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;

    @Column(name = "document_id", nullable = false)
    private Long documentId;

    @Column(name = "object_key", nullable = false, length = 500)
    private String objectKey;

    @Column(name = "original_filename", length = 255)
    private String originalFilename;

    @Column(name = "mime_type", length = 120)
    private String mimeType;

    @Column(name = "byte_size")
    private Long byteSize;

    @Column(name = "created_at", nullable = false, updatable = false)
    private OffsetDateTime createdAt;

    protected DocumentAttachment() {
    }

    public DocumentAttachment(Long tenantId, Long documentId, String objectKey) {
        this.tenantId = tenantId;
        this.documentId = documentId;
        this.objectKey = objectKey;
    }

    public void replaceUrl(String objectKey) {
        this.objectKey = objectKey;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = OffsetDateTime.now();
    }

    public Long getId() { return id; }
    public Long getTenantId() { return tenantId; }
    public Long getDocumentId() { return documentId; }
    public String getObjectKey() { return objectKey; }
    public String getOriginalFilename() { return originalFilename; }
    public String getMimeType() { return mimeType; }
    public Long getByteSize() { return byteSize; }
    public OffsetDateTime getCreatedAt() { return createdAt; }
}
