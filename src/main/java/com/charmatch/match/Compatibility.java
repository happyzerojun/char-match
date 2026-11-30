package com.charmatch.match;

import com.charmatch.quiz.CharacterType;
import java.util.List;

/**
 * 두 캐릭터의 궁합 계산. 순서와 무관하게 같은 점수가 나온다(A×B == B×A).
 * 점수 = 55 + 관계 방식(다르면 15, 같으면 5) + 판단 방식(같으면 15, 다르면 5) + 분위기(같으면 10, 다르면 3) + 보정(-2~+2)
 */
public final class Compatibility {
    private Compatibility() {}

    public static int score(CharacterType a, CharacterType b) {
        int s = 55;
        s += a.lead() != b.lead() ? 15 : 5;
        s += a.judge() == b.judge() ? 15 : 5;
        s += a.mood() == b.mood() ? 10 : 3;
        int lo = Math.min(a.ordinal(), b.ordinal());
        int hi = Math.max(a.ordinal(), b.ordinal());
        s += ((lo * 7 + hi * 5 + lo * hi) % 5) - 2;
        return Math.min(98, Math.max(60, s));
    }

    public static String summary(CharacterType a, CharacterType b) {
        String lead = a.lead() != b.lead() ? "한 명이 끌고 한 명이 받쳐 주는 조합"
                : a.lead() == 'L' ? "둘 다 앞장서서 추진력은 최고, 주도권 다툼은 주의"
                : "둘 다 관찰형이라 편하지만 결정이 느린 조합";
        String judge = a.judge() != b.judge() ? "한쪽은 공감, 한쪽은 해결. 표현 방식 차이만 알면 최강이에요."
                : a.judge() == 'F' ? "감정 코드가 맞아서 서운할 일이 적어요."
                : "말은 잘 통하지만 다정한 표현이 부족할 수 있어요.";
        return lead + ". " + judge;
    }

    /** 결제 후에만 공개되는 상세 4항목. */
    public static List<Section> detail(CharacterType a, CharacterType b) {
        String clash = a.lead() == b.lead()
                ? (a.lead() == 'L' ? "약속 장소·일정을 누가 정할지로 부딪쳐요. 번갈아 정하는 규칙을 만들어 보세요."
                                   : "둘 다 먼저 말을 안 꺼내서 서운함이 쌓여요. '오늘 하나만 말하기'를 정해 보세요.")
                : "끄는 쪽이 지치면 '왜 나만 해?'가 터져요. 받쳐 주는 쪽이 가끔 먼저 제안해 주세요.";
        String talk = a.judge() != b.judge()
                ? "감정형에게는 해결책보다 '그랬구나'가 먼저예요. 논리형에게는 돌려 말하지 말고 원하는 걸 짧게 말해요."
                : a.judge() == 'F' ? "둘 다 감정이 커지기 쉬워요. 다툰 날은 결론 내지 말고 다음 날 이야기해요."
                : "둘 다 맞는 말을 하다 상처를 줘요. 말 끝에 고마운 점 하나를 붙여 보세요.";
        String activity = switch ("" + a.mood() + b.mood()) {
            case "SS" -> "페스티벌, 방탈출, 새로 생긴 핫플 투어";
            case "CC" -> "집에서 영화 정주행, 조용한 카페 투어, 보드게임";
            case "XX" -> "목적지 없는 당일치기, 처음 가는 동네 산책";
            default -> "한 명이 고른 활동과 다른 한 명이 고른 활동을 번갈아 하기";
        };
        String style = "둘이 맞추기 좋은 조합: " + a.styles().get(0) + " × " + b.styles().get(0);
        return List.of(
                new Section("자주 부딪치는 지점", clash),
                new Section("서운할 때 대화법", talk),
                new Section("같이 하면 좋은 활동", activity),
                new Section("맞춰 입기 좋은 스타일", style));
    }

    public record Section(String title, String body) {}
}
