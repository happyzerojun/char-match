package com.charmatch;

import static org.assertj.core.api.Assertions.*;

import com.charmatch.common.ApiException;
import com.charmatch.match.Compatibility;
import com.charmatch.quiz.AnswerJudge;
import com.charmatch.quiz.CharacterType;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class AnswerJudgeTest {

    @Test
    void 다수결로_캐릭터를_정한다() {
        assertThat(AnswerJudge.judge("WWLWFFTFCCSX")).isEqualTo(CharacterType.WFC);
        assertThat(AnswerJudge.judge("LLLLTTTTSSSS")).isEqualTo(CharacterType.LTS);
    }

    @Test
    void 동점이면_L_F_S_순으로_우선한다() {
        assertThat(AnswerJudge.judge("LLWWFFTTSCXS")).isEqualTo(CharacterType.LFS);
        assertThat(AnswerJudge.judge("LLWWFFTTCXCX")).isEqualTo(CharacterType.LFC);
    }

    @ParameterizedTest
    @ValueSource(strings = {"", "LLLL", "LLLLFFFFSSSSS", "FFFFFFFFSSSS", "LLLLFFFFSSSL"})
    void 잘못된_답은_INVALID_ANSWERS(String answers) {
        assertThatThrownBy(() -> AnswerJudge.judge(answers))
                .isInstanceOf(ApiException.class)
                .extracting("code").isEqualTo("INVALID_ANSWERS");
    }

    @Test
    void 궁합_점수는_대칭이고_60에서_98_사이다() {
        for (CharacterType a : CharacterType.values()) {
            for (CharacterType b : CharacterType.values()) {
                int s = Compatibility.score(a, b);
                assertThat(s).isBetween(60, 98).isEqualTo(Compatibility.score(b, a));
            }
        }
    }
}
