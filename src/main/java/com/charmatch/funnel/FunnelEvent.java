package com.charmatch.funnel;

import jakarta.persistence.*;
import java.time.Instant;

/** 퍼널 집계용 이벤트. 통계 쿼리가 풀스캔하지 않게 (type, created_at) 인덱스를 둔다. */
@Entity
@Table(name = "funnel_event", indexes = @Index(name = "idx_funnel_type_created", columnList = "type, created_at"))
public class FunnelEvent {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(length = 20, nullable = false)
    private EventType type;

    @Column(name = "ref_id", length = 36)
    private String refId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected FunnelEvent() {}

    public FunnelEvent(EventType type, String refId, Instant createdAt) {
        this.type = type;
        this.refId = refId;
        this.createdAt = createdAt;
    }
}
