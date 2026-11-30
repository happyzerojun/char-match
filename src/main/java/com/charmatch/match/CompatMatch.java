package com.charmatch.match;

import com.charmatch.quiz.TestResult;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "compat_match", indexes = @Index(name = "idx_match_inviter", columnList = "inviter_result_id"))
public class CompatMatch {
    @Id
    @Column(length = 36)
    private String id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "inviter_result_id", nullable = false)
    private TestResult inviter;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "invitee_result_id", nullable = false)
    private TestResult invitee;

    @Column(nullable = false)
    private int score;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected CompatMatch() {}

    public CompatMatch(TestResult inviter, TestResult invitee, int score, Instant now) {
        this.id = UUID.randomUUID().toString();
        this.inviter = inviter;
        this.invitee = invitee;
        this.score = score;
        this.createdAt = now;
    }

    public String getId() { return id; }
    public TestResult getInviter() { return inviter; }
    public TestResult getInvitee() { return invitee; }
    public int getScore() { return score; }
}
