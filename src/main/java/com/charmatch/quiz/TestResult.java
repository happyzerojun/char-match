package com.charmatch.quiz;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/** 테스트 결과 1건. 이름·사진·IP 같은 개인정보는 저장하지 않는다. */
@Entity
@Table(name = "test_result")
public class TestResult {
    @Id
    @Column(length = 36)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "character_code", length = 3, nullable = false)
    private CharacterType character;

    @Column(length = 12, nullable = false)
    private String answers;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected TestResult() {}

    public TestResult(String answers, CharacterType character, Instant now) {
        this.id = UUID.randomUUID().toString();
        this.answers = answers;
        this.character = character;
        this.createdAt = now;
    }

    public String getId() { return id; }
    public CharacterType getCharacter() { return character; }
    public String getAnswers() { return answers; }
    public Instant getCreatedAt() { return createdAt; }
}
