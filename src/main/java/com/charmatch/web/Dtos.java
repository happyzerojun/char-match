package com.charmatch.web;

import com.charmatch.match.CompatMatch;
import com.charmatch.match.Compatibility;
import com.charmatch.quiz.CharacterType;
import com.charmatch.quiz.TestResult;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

/** API 요청·응답 모양. 엔티티를 그대로 내보내지 않는다. */
public final class Dtos {
    private Dtos() {}

    public record SubmitRequest(@NotBlank @Size(min = 12, max = 12) String answers) {}

    public record MatchRequest(@NotBlank @Size(max = 36) String inviterResultId,
                               @NotBlank @Size(min = 12, max = 12) String answers) {}

    public record ConfirmRequest(@NotBlank @Size(max = 64) String paymentKey, int amount) {}

    public record CharacterView(String code, int index, String name, String tagline,
                                List<String> strengths, String weakness, List<String> styles) {
        static CharacterView of(CharacterType c) {
            return new CharacterView(c.name(), c.ordinal(), c.displayName(), c.tagline(),
                    c.strengths(), c.weakness(), c.styles());
        }
    }

    public record ResultView(String resultId, CharacterView character, CharacterView bestMatch, int bestScore) {
        static ResultView of(TestResult r) {
            CharacterType me = r.getCharacter();
            CharacterType best = me;
            int bestScore = -1;
            for (CharacterType other : CharacterType.values()) {
                if (other == me) continue;
                int s = Compatibility.score(me, other);
                if (s > bestScore) { bestScore = s; best = other; }
            }
            return new ResultView(r.getId(), CharacterView.of(me), CharacterView.of(best), bestScore);
        }
    }

    public record MatchView(String matchId, String inviteeResultId, CharacterView inviter, CharacterView invitee,
                            int score, String summary) {
        static MatchView of(CompatMatch m) {
            CharacterType a = m.getInviter().getCharacter();
            CharacterType b = m.getInvitee().getCharacter();
            return new MatchView(m.getId(), m.getInvitee().getId(), CharacterView.of(a), CharacterView.of(b),
                    m.getScore(), Compatibility.summary(a, b));
        }
    }

    public record OrderView(String orderId, String status, int amount) {}

    public record ErrorView(String code, String message) {}
}
