<div align="center">
  <h1>🐶 char-match: 관계 캐릭터 궁합 테스트</h1>
  <p><a href="https://github.com/happyzerojun/char-match/actions/workflows/ci.yml"><img src="https://github.com/happyzerojun/char-match/actions/workflows/ci.yml/badge.svg?branch=main" alt="CI"></a></p>
  <p><strong>12문항으로 "사람들 사이에서의 내 캐릭터"를 받고, 링크로 친구를 불러 궁합을 보는 웹 서비스 MVP</strong></p>
  <p>🧪 <b>테스트</b> 13개 &nbsp;·&nbsp; 💳 결제는 목업(실제 돈이 나가지 않음) &nbsp;·&nbsp; 기획 문서 <a href="docs/PRD.md">docs/PRD.md</a></p>
</div>

## 🎯 한눈에 보기

| 문제 | 해결 | 증거 (테스트) |
|---|---|---|
| 화면에서 **결제 금액을 바꿔 보내면** 싸게 살 수 있다 | 가격은 서버 설정(`app.payment.amount`)만 믿고, 요청 금액이 다르면 거절 | `금액이_다르면_거절하고_PENDING_유지` |
| 결제 승인 버튼이 **동시에 여러 번** 눌린다 | 주문 낙관적 락(충돌은 409) + `markPaid`가 처음 한 번만 PAID 이벤트 기록 | `같은_주문을_동시에_승인해도_PAID_이벤트는_한_번` (스레드 4개) |
| 없는 초대 링크로 들어오면 **고아 데이터**가 남는다 | 초대자 결과 확인과 친구 결과 저장을 한 트랜잭션으로 | `없는_초대자_결과면_404이고_친구_결과도_남지_않는다` |
| A↔B 궁합 점수가 **보는 사람마다 다르다** | 두 캐릭터 순서와 무관한 대칭 점수(60~98) | `궁합_점수는_대칭이고_60에서_98_사이다` |

## 💻 Tech Stack

| 구분 | 기술 |
|---|---|
| **Backend** | ![Java 17](https://img.shields.io/badge/Java_17-007396?style=flat&logo=openjdk&logoColor=white) ![Spring Boot 3.4](https://img.shields.io/badge/Spring_Boot_3.4-6DB33F?style=flat&logo=springboot&logoColor=white) ![Spring Data JPA](https://img.shields.io/badge/Spring_Data_JPA-6DB33F?style=flat&logo=spring&logoColor=white) ![Gradle](https://img.shields.io/badge/Gradle-02303A?style=flat&logo=gradle&logoColor=white) |
| **Database** | ![H2](https://img.shields.io/badge/H2_파일_DB-09476B?style=flat&logo=h2database&logoColor=white) |
| **Frontend** | ![HTML_CSS_JS](https://img.shields.io/badge/HTML_CSS_JS-E34F26?style=flat&logo=html5&logoColor=white) (단일 페이지, 캐릭터 그림은 직접 그린 SVG) |
| **Test / CI** | ![JUnit5](https://img.shields.io/badge/JUnit5-25A162?style=flat&logo=junit5&logoColor=white) ![GitHub Actions](https://img.shields.io/badge/GitHub_Actions-2088FF?style=flat&logo=githubactions&logoColor=white) |

## ✨ 화면

**▶ 내레이션 시연 영상 (65초, 목소리·배경음 포함)**

https://github.com/user-attachments/assets/ce659963-df52-41ee-8dc6-772d30ecbc7b

<sub>재생이 안 되면 [영상 파일](docs/demo/narrated.mp4)을 열어 주세요.</sub>

**GIF**

`./gradlew bootRun`으로 띄운 앱을 자동으로 조작해 녹화했어요. 12문항 답하기 → 결과 → 친구 초대 링크 → 친구가 답하기 → 궁합 → 목업 결제 → 상세 궁합 순서예요. 영상: [docs/demo/demo.mp4](docs/demo/demo.mp4)

<img src="docs/demo/demo.gif" width="360" alt="char-match 시연"/>

## 실행 (맥·윈도우 공통, JDK 17 이상)
```bash
./gradlew bootRun        # 윈도우: gradlew.bat bootRun
```
- 브라우저에서 http://localhost:8080
- 힙 256MB, H2 파일 DB(`./data`)라 8GB 노트북에서도 돈다. Docker·외부 DB·유료 API 없음.

## 테스트
```bash
./gradlew test
```
- 캐릭터 판정, 궁합 점수 대칭, 전체 API 흐름, 금액 위변조 거절, 트랜잭션 롤백, 동시 결제 승인 멱등성(스레드 4개).

## 설정 (`application.yml`)
| 키 | 기본값 | 설명 |
|---|---|---|
| `app.payment.mode` | `MOCK` | `MOCK`: 목업 결제 승인 / `FAKE_DOOR`: 결제 버튼 클릭만 기록 |
| `app.payment.amount` | `1900` | 상세 궁합 가격. 서버만 정한다 |
| `ADMIN_TOKEN` 환경 변수 | `change-me` | `GET /api/admin/stats`의 `X-Admin-Token` 헤더 |

## 구조
```
quiz/    답 검증·캐릭터 판정(AnswerJudge), 결과 저장
match/   궁합 점수·요약·상세(Compatibility), 궁합 저장
order/   상세 궁합 주문, 결제 승인(PaymentGateway → MockPaymentGateway)
funnel/  퍼널 이벤트와 통계
web/     REST API, 오류 응답
static/  index.html (화면, 캐릭터 그림은 직접 그린 SVG)
```

## 하지 않는 것 (의도)
- 실결제: 사업자등록 전이라 목업만. 이후 토스페이먼츠 테스트 키로 `PaymentGateway` 구현체를 바꾼다.
- 사진·얼굴 분석, 실존 연예인: 생체정보·퍼블리시티권 위험으로 제외.
- 개인정보 수집: 이름·연락처·IP를 저장하지 않는다.
