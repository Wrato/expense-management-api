package cl.rendiciones.expensemanagement.rendition.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;

@Entity
@Table(name = "rendition_events")
public class RenditionEvent {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(name = "tenant_id", nullable = false) private Long tenantId;
    @Column(name = "rendition_id", nullable = false) private Long renditionId;
    @Column(name = "actor_id") private Long actorId;
    @Column(name = "from_status", length = 25) private String fromStatus;
    @Column(name = "to_status", nullable = false, length = 25) private String toStatus;
    @Column(name = "reason", columnDefinition = "TEXT") private String reason;
    @Column(name = "happened_at", nullable = false, updatable = false) private OffsetDateTime happenedAt;
    protected RenditionEvent() { }
    public RenditionEvent(Long tenantId, Long renditionId, Long actorId, String fromStatus, String toStatus) {
        this.tenantId = tenantId; this.renditionId = renditionId; this.actorId = actorId;
        this.fromStatus = fromStatus; this.toStatus = toStatus;
    }
    @PrePersist protected void onCreate() { happenedAt = OffsetDateTime.now(); }
}
