package com.charmatch.match;

import com.charmatch.common.ApiException;
import com.charmatch.funnel.EventType;
import com.charmatch.funnel.FunnelService;
import com.charmatch.quiz.AnswerJudge;
import com.charmatch.quiz.CharacterType;
import com.charmatch.quiz.TestResult;
import com.charmatch.quiz.TestResultRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MatchService {
    private final TestResultRepository results;
    private final CompatMatchRepository matches;
    private final FunnelService funnel;
    private final Clock clock;

    public MatchService(TestResultRepository results, CompatMatchRepository matches, FunnelService funnel, Clock clock) {
        this.results = results;
        this.matches = matches;
        this.funnel = funnel;
        this.clock = clock;
    }

    /**
     * 친구 결과 저장 + 궁합 저장 + 이벤트 2건을 한 트랜잭션으로 묶는다.
     * 중간에 실패하면 친구 결과도 롤백돼 궁합 없는 결과가 남지 않는다.
     */
    @Transactional
    public CompatMatch create(String inviterResultId, String inviteeAnswers) {
        TestResult inviter = results.findById(inviterResultId)
                .orElseThrow(() -> ApiException.notFound("RESULT_NOT_FOUND", "초대한 사람의 결과를 찾을 수 없어요."));
        CharacterType mine = AnswerJudge.judge(inviteeAnswers);
        Instant now = Instant.now(clock);
        TestResult invitee = results.save(new TestResult(inviteeAnswers, mine, now));
        int score = Compatibility.score(inviter.getCharacter(), mine);
        CompatMatch match = matches.save(new CompatMatch(inviter, invitee, score, now));
        funnel.record(EventType.TEST_COMPLETED, invitee.getId());
        funnel.record(EventType.MATCH_COMPLETED, match.getId());
        return match;
    }

    @Transactional(readOnly = true)
    public CompatMatch get(String id) {
        return matches.findWithResultsById(id)
                .orElseThrow(() -> ApiException.notFound("MATCH_NOT_FOUND", "궁합을 찾을 수 없어요."));
    }
}
