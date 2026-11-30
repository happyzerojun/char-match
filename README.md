# char-match: 관계 캐릭터 궁합 테스트

20대가 12문항으로 "사람들 사이에서의 내 캐릭터"를 받고, 링크로 친구를 불러 궁합을 보는 웹 서비스 MVP.
기획 문서는 [docs/PRD.md](docs/PRD.md).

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
