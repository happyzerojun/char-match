package com.charmatch.quiz;

import com.charmatch.common.ApiException;

/**
 * 12개 답을 캐릭터로 바꾼다. 문항 1~4는 L/W, 5~8은 F/T, 9~12는 S/C/X 중 하나다.
 * 동점이면 앞 글자(L, F)와 S→C→X 순서를 우선한다. 같은 입력은 항상 같은 결과를 낸다.
 */
public final class AnswerJudge {
    public static final int QUESTION_COUNT = 12;

    private AnswerJudge() {}

    public static CharacterType judge(String answers) {
        validate(answers);
        char lead = count(answers, 0, 4, 'L') >= 2 ? 'L' : 'W';
        char judge = count(answers, 4, 8, 'F') >= 2 ? 'F' : 'T';
        int s = count(answers, 8, 12, 'S');
        int c = count(answers, 8, 12, 'C');
        int x = count(answers, 8, 12, 'X');
        char mood = (s >= c && s >= x) ? 'S' : (c >= x ? 'C' : 'X');
        return CharacterType.of(lead, judge, mood);
    }

    static void validate(String answers) {
        if (answers == null || answers.length() != QUESTION_COUNT) {
            throw ApiException.badRequest("INVALID_ANSWERS", "답은 12개여야 해요.");
        }
        for (int i = 0; i < QUESTION_COUNT; i++) {
            char a = answers.charAt(i);
            boolean ok = i < 4 ? (a == 'L' || a == 'W')
                    : i < 8 ? (a == 'F' || a == 'T')
                    : (a == 'S' || a == 'C' || a == 'X');
            if (!ok) {
                throw ApiException.badRequest("INVALID_ANSWERS", (i + 1) + "번 답이 올바르지 않아요.");
            }
        }
    }

    private static int count(String s, int from, int to, char target) {
        int n = 0;
        for (int i = from; i < to; i++) if (s.charAt(i) == target) n++;
        return n;
    }
}
