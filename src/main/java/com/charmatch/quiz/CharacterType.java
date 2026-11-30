package com.charmatch.quiz;

import java.util.Arrays;
import java.util.List;

/**
 * 캐릭터 12종 = 관계 방식(L 앞장 / W 관찰) × 판단 방식(F 감정 / T 논리) × 분위기(S 활발 / C 차분 / X 자유).
 * 순서(ordinal)는 프런트의 그림 순서와 같다. 바꾸지 않는다.
 */
public enum CharacterType {
    LFS("햇살 강아지형", "어딜 가든 분위기를 밝히는 사람", List.of("먼저 다가가는 용기", "잘 웃고 잘 챙김"), "거절을 잘 못해서 혼자 지칠 때가 있어요"),
    LFC("든든한 곰형", "조용히 앞에 서서 모두를 챙기는 사람", List.of("책임감", "믿고 기댈 수 있는 안정감"), "힘든 티를 안 내서 주변이 늦게 알아요"),
    LFX("축제 수달형", "모임을 놀이로 바꾸는 사람", List.of("아이디어와 텐션", "처음 보는 사람도 금방 친구로"), "계획이 자주 바뀌어서 주변이 따라가기 바빠요"),
    LTS("질주 치타형", "정하면 바로 움직이는 추진력", List.of("결단이 빠름", "일을 끝까지 밀어붙임"), "속도가 느린 사람에게 답답함이 드러나요"),
    LTC("냉철 독수리형", "멀리 보고 판을 짜는 사람", List.of("판단력", "위기에 흔들리지 않음"), "정답을 말하느라 공감을 건너뛸 때가 있어요"),
    LTX("모험 여우형", "새로운 길을 먼저 찾아내는 사람", List.of("재치", "문제를 다르게 푸는 감각"), "흥미가 식으면 마무리가 약해져요"),
    WFS("수줍은 햄스터형", "친해지면 누구보다 수다쟁이", List.of("세심한 관찰", "작은 것도 기억해 줌"), "처음 자리에서 오해받기 쉬워요"),
    WFC("새벽 고양이형", "혼자 충전하고, 내 사람에겐 깊게 다정한 사람", List.of("관찰력", "한번 정한 사람에게 깊은 의리"), "서운한 걸 말 안 하고 쌓아 둬요"),
    WFX("몽상 해파리형", "자기만의 세계가 또렷한 사람", List.of("감수성", "남다른 취향"), "현실 일정 관리에 약해요"),
    WTS("분석 부엉이형", "재미있는 걸 깊게 파는 사람", List.of("정보력", "핵심을 짚는 말"), "관심 없는 대화엔 티가 나요"),
    WTC("고요한 거북형", "느려 보여도 가장 정확한 사람", List.of("꾸준함", "실수가 적음"), "변화가 갑자기 오면 크게 지쳐요"),
    WTX("독립 늑대형", "혼자서도 충분히 단단한 사람", List.of("자립심", "자기 기준이 분명함"), "도움을 청하는 걸 어려워해요");

    private final String displayName;
    private final String tagline;
    private final List<String> strengths;
    private final String weakness;

    CharacterType(String displayName, String tagline, List<String> strengths, String weakness) {
        this.displayName = displayName;
        this.tagline = tagline;
        this.strengths = strengths;
        this.weakness = weakness;
    }

    public String displayName() { return displayName; }
    public String tagline() { return tagline; }
    public List<String> strengths() { return strengths; }
    public String weakness() { return weakness; }

    public char lead() { return name().charAt(0); }
    public char judge() { return name().charAt(1); }
    public char mood() { return name().charAt(2); }

    public List<String> styles() {
        return switch (mood()) {
            case 'S' -> List.of("비비드 포인트 컬러", "스트릿 캐주얼", "컬러 스니커즈");
            case 'C' -> List.of("무채색·베이지 톤", "니트와 셔츠", "미니멀 액세서리");
            default -> List.of("빈티지 믹스", "레이어드", "모자·가방으로 포인트");
        };
    }

    public static CharacterType of(char lead, char judge, char mood) {
        String code = "" + lead + judge + mood;
        return Arrays.stream(values())
                .filter(c -> c.name().equals(code))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("unknown character " + code));
    }
}
