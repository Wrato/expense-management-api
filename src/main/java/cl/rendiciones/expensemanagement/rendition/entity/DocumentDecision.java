package cl.rendiciones.expensemanagement.rendition.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "document_decisions")
public class DocumentDecision {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "tenant_id", nullable = false) private Long tenantId;
    @Column(name = "document_id", nullable = false) private Long documentId;
    @Column(name = "rendition_id", nullable = false) private Long renditionId;
    @Column(name = "actor_id", nullable = false) private Long actorId;
    @Column(nullable = false, length = 20) private String stage;
    @Column(nullable = false, length = 20) private String decision;
    @Column(columnDefinition = "TEXT") private String reason;
    @Column(name = "decided_at", nullable = false, updatable = false) private OffsetDateTime decidedAt;

    protected DocumentDecision() { }
    public DocumentDecision(Long tenantId, Long documentId, Long renditionId, Long actorId,
            String stage, String decision, String reason) {
        this.tenantId = tenantId; this.documentId = documentId; this.renditionId = renditionId;
        this.actorId = actorId; this.stage = stage; this.decision = decision; this.reason = reason;
    }
    @PrePersist protected void onCreate() { decidedAt = OffsetDateTime.now(); }
}
