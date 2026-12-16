package cl.rendiciones.expensemanagement.rendition.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "rendition_document_events")
public class RenditionDocumentEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "tenant_id", nullable = false) private Long tenantId;
    @Column(name = "rendition_id", nullable = false) private Long renditionId;
    @Column(name = "document_id", nullable = false) private Long documentId;
    @Column(name = "actor_id") private Long actorId;
    @Column(name = "event_type", nullable = false, length = 20) private String eventType;
    @Column(name = "happened_at", nullable = false, updatable = false) private OffsetDateTime happenedAt;
    protected RenditionDocumentEvent() { }
    public RenditionDocumentEvent(Long tenantId, Long renditionId, Long documentId, String eventType) {
        this.tenantId = tenantId; this.renditionId = renditionId; this.documentId = documentId; this.eventType = eventType;
    }
    public RenditionDocumentEvent(Long tenantId, Long renditionId, Long documentId, Long actorId, String eventType) {
        this(tenantId, renditionId, documentId, eventType);
        this.actorId = actorId;
    }
    @PrePersist protected void onCreate() { happenedAt = OffsetDateTime.now(); }
}
