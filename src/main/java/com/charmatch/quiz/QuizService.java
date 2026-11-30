package com.charmatch.quiz;

import com.charmatch.common.ApiException;
import com.charmatch.funnel.EventType;
import com.charmatch.funnel.FunnelService;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class QuizService {
    private final TestResultRepository results;
    private final FunnelService funnel;
    private final Clock clock;

    public QuizService(TestResultRepository results, FunnelService funnel, Clock clock) {
        this.results = results;
        this.funnel = funnel;
        this.clock = clock;
    }

    /** 결과 저장과 완료 이벤트 기록을 한 트랜잭션으로 묶는다. */
    @Transactional
    public TestResult submit(String answers) {
        CharacterType type = AnswerJudge.judge(answers);
        TestResult saved = results.save(new TestResult(answers, type, Instant.now(clock)));
        funnel.record(EventType.TEST_COMPLETED, saved.getId());
        return saved;
    }

    @Transactional(readOnly = true)
    public TestResult get(String id) {
        return results.findById(id)
                .orElseThrow(() -> ApiException.notFound("RESULT_NOT_FOUND", "결과를 찾을 수 없어요."));
    }
}
