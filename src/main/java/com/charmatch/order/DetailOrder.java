package com.charmatch.order;

import com.charmatch.common.ApiException;
import com.charmatch.match.CompatMatch;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;
import org.springframework.http.HttpStatus;

/**
 * 상세 궁합 주문. 금액은 서버 설정값으로만 정한다.
 * 동시 승인(더블 클릭·PG 재시도)은 @Version 낙관적 락과 payment_key UNIQUE로 막는다.
 */
@Entity
@Table(name = "detail_order",
        indexes = @Index(name = "idx_order_match", columnList = "match_id"),
        uniqueConstraints = @UniqueConstraint(name = "uk_order_payment_key", columnNames = "payment_key"))
public class DetailOrder {
    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "match_id", nullable = false)
    private CompatMatch match;

    @Column(nullable = false)
    private int amount;

    @Enumerated(EnumType.STRING)
    @Column(length = 10, nullable = false)
    private OrderStatus status;

    @Column(name = "payment_key", length = 64)
    private String paymentKey;

    @Version
    private long version;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "paid_at")
    private Instant paidAt;

    protected DetailOrder() {}

    public DetailOrder(CompatMatch match, int amount, Instant now) {
        this.id = UUID.randomUUID().toString();
        this.match = match;
        this.amount = amount;
        this.status = OrderStatus.PENDING;
        this.createdAt = now;
    }

    /**
     * 승인 처리. 이미 같은 결제키로 승인됐으면 아무것도 바꾸지 않는다(멱등).
     * @return 이번 호출로 처음 PAID가 됐으면 true
     */
    public boolean markPaid(String key, int requestedAmount, Instant now) {
        if (requestedAmount != amount) {
            throw ApiException.badRequest("AMOUNT_MISMATCH", "결제 금액이 주문 금액과 달라요.");
        }
        if (status == OrderStatus.PAID) {
            if (key.equals(paymentKey)) return false;
            throw new ApiException(HttpStatus.CONFLICT, "ALREADY_PAID", "이미 다른 결제로 승인된 주문이에요.");
        }
        this.paymentKey = key;
        this.status = OrderStatus.PAID;
        this.paidAt = now;
        return true;
    }

    public String getId() { return id; }
    public CompatMatch getMatch() { return match; }
    public int getAmount() { return amount; }
    public OrderStatus getStatus() { return status; }
    public boolean isPaid() { return status == OrderStatus.PAID; }
}
