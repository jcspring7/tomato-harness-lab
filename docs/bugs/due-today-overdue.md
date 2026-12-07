---
문서명: 버그 분석 기록
문서ID: BUG-due-today-overdue
단계: 구축
방법론: 객체지향(CBD)
버전: 0.1
작성일: 2026-12-07
작성자: Claude Code (bug-analysis 스킬 · debugger 에이전트 조사)
근거 문서: docs/analysis/요구사항추적표.md · docs/design/기능정의서.md(FN-004 · FN-013) · docs/architecture/overview.md · docs/architecture/graph.txt · docs/architecture/modules/tasks.md · docs/architecture/modules/notify.md · docs/analysis/총괄테스트계획서.md
---

# 버그 분석 기록 — 마감일이 오늘인 할 일이 목록에서 「기한 지남」으로 표시된다

<!-- 파일 위치: docs/bugs/<버그 이름>.md · 절 7개의 이름 · 순서를 바꾸지 않는다 -->
<!-- 순서: 증상 → 영향 범위 → 재현(실패 확인) → 원인 후보 · 기각 → 원인 → 수정(통과 확인). 원인 · 수정 절은 재현 테스트가 통과한 뒤에 채운다 -->

## 1. 증상

| 항목 | 내용 |
|---|---|
| 보고 내용 | 오늘 마감인 할 일이 목록에서 「기한 지남」으로 뜬다. |
| 처음 확인한 곳 | 목록 화면 — `web/src/App.tsx:73` 이 `GET /api/tasks` 의 `overdue` 값으로 배지를 그린다. 서버를 띄우면 시드 「배포 체크리스트 점검」(`Seed.java:18`, 마감일 오늘)에서 바로 보인다. 같은 줄에 `D-day`(`daysLeft=0`)와 「기한 지남」이 함께 나와 모순된다. |
| 기대 동작 | 마감일 **다음 날부터** 「기한 지남」이다. 마감 당일은 시각과 관계없이 표시하지 않는다(기능정의서 FN-004 「마감 당일은 표시하지 않는다」 · `Due.java:44` 주석). |

## 2. 영향 범위

<!-- 요구사항 추적표의 코드 위치 열과 현행 구조 문서(docs/architecture/)의 의존 관계를 근거로, 같은 코드를 쓰는 곳을 모두 적는다 -->

조사: `debugger` 에이전트(읽기 전용). `Due.isOverdue(` 호출 지점은 `TaskView.java:18` · `NotifyService.java:49` 2곳이며, 나머지는 이를 거치는 진입점이다. 핵심 근거(`Due.java:45-46` · `TaskView.java:18` · `NotifyService.java:49` · `App.tsx:73` · `NotifyController.java:28` · `Seed.java:18` · FN-004 · 추적표 37 · 38행)는 직접 열어 확인했다. 나머지(`docs/architecture/` 줄번호 · `openapi.yaml` · `UI설계서` 등)는 debugger 보고를 그대로 옮겼으며 **미검증**이다.

| 요구사항ID | 기능ID | 코드 위치 | 영향 | 근거 |
|---|---|---|---|---|
| REQ-F-011 | FN-002 · FN-004 | `src/main/java/tomato/tasks/Due.java:45` | **결함 본체.** `parseDate(due).isBefore(now)` 가 마감일 0시와 시각이 있는 `now` 를 비교해, 마감 당일 0시 정각이 지나면 true 가 된다. | 추적표 37행 · FN-004 |
| REQ-F-011 | FN-004 | `src/main/java/tomato/tasks/TaskView.java:18` | 있음 — `GET /api/tasks` 응답의 `overdue` 가 당일에 true 로 나간다(진입점 `TasksController.java:26` `list()` — debugger 보고, 미검증). | 추적표 37행 · `docs/architecture/modules/tasks.md:32`(미검증) |
| REQ-F-011 | FN-004 | `web/src/App.tsx:73` | 간접 — 판정 없이 `t.overdue` 를 그대로 그린다. 서버를 고치면 함께 해결되고 web 은 고치지 않는다. | 추적표 37행 |
| REQ-F-012 | FN-013 | `src/main/java/tomato/notify/NotifyService.java:44-55` (판정 49줄) `buildOverdueNotices` | 있음 — 당일 마감 건에 「[기한 지남]」 메일이 만들어진다. **추적표 REQ-F-011 · 012 어디에도 이 줄이 없다**(누락). | FN-013 「대상 판정은 FN-004 와 같다」 · 추적표 38행(`:44` 만 있음) |
| REQ-F-012 | FN-012 · FN-013 | `NotifyService.java:58-66` `runDailyNotify` · `NotifyController.java:33-36` `POST /api/notify/run` | 있음 — 당일 마감 건에 「[마감 알림]」과 잘못된 「[기한 지남]」이 같은 실행에서 2통 발송되어 outbox 에 쌓인다. | 추적표 38행 · IF-009(미검증) |
| REQ-F-012 (T-05, 기능 목록에 없음) | — | `NotifyController.java:21-30` `GET /api/notify/preview` (28줄) | 있음 — 미리 보기가 해당일 09:00 기준으로 같은 판정을 써 당일 오판이 그대로 보인다. | 추적표 T-05(53행) · `docs/architecture/mismatch.md`(미검증) |
| (개발 편의) | — | `src/main/java/tomato/server/Seed.java:18` | 수정 불필요 — 시드가 마감일 오늘(`addDaysString(now, 0)`)이라 서버를 띄우면 화면에서 증상이 바로 재현된다. | 코드 |
| REQ-F-011 | FN-004 | `daysUntilDue` · `daysUntilDueOrNull` (`Due.java:30-42`) · `TaskView.java:17` · `NotifyService.shouldRemind`(`:24-29`) | **없음** — `now` 를 날짜(0시)로 잘라 계산해 시각에 흔들리지 않는다(당일 0, 어제 -1). 마감 알림은 정상이다. | 코드 · 회귀 보호 테스트로 확인 |

- 의존 방향: `notify → tasks`(`Due` 를 가져다 쓴다). `graph.txt:7` 에는 `notify → tasks → notify` 순환도 있다(debugger 보고, 미검증). `comments` · `files` 는 `Due` 를 쓰지 않는다. web 은 HTTP 로만 연결된다.
- 문서 · 코드 불일치: ① 추적표 REQ-F-011 코드 위치에 `NotifyService.java:44-55` · `NotifyController` preview 가 없고, REQ-F-012 에는 `Due.java:45` 가 없다(수정 뒤 추적표 갱신 필요). ② 추적표 REQ-F-011 의 테스트 열이 비어 있다. ③ `docs/architecture/dependencies.md` 는 외부 패키지 명세서이고 모듈 의존은 `graph.txt` · `overview.md` 에 있다.
- 이 버그와 **별개**(수정 범위에 섞지 않는다): `NotifyService.java:12` 주석 「하루 전」과 동작(당일만)의 차이 — 요구사항정의서 Q-11 미결. `Due.isOverdue` 가 날짜가 아닌 마감일에 예외를 던지는 점(`daysUntilDueOrNull` 과 달리 막지 않음, 추정 · 미실행). 「기한 지남」 메일이 REQ-F-011 인지 012 인지 — Q-07 · Q-12 미결.

## 3. 재현

<!-- 재현 테스트는 수정 전에 쓰고 실패를 확인한다. 경곗값(바로 전 · 같은 값 · 바로 다음)을 함께 넣는다 -->

2026-12-07, `./gradlew test` 수정 전 실행: 전체 24건 중 실패 10건 · 오류 0건(컴파일 오류 없이 모두 판정 불일치로 실패). 실패 사유는 모두 `기대 false/0 → 실제 true/1·2` 이다.

| 재현 테스트 | 입력 | 기대 | 수정 전 결과 |
|---|---|---|---|
| `DueTest.todayIsNotOverdueInMorning` (영향: `Due.isOverdue`) | `isOverdue("2026-12-07", 12/7 09:00)` | false | **실패** — expected false but was true |
| `DueTest.todayIsNotOverdueJustAfterMidnight` | `isOverdue("2026-12-07", 12/7 00:01)` | false | **실패** — expected false but was true |
| `DueTest.todayIsNotOverdueAtEndOfDay` | `isOverdue("2026-12-07", 12/7 23:59)` | false | **실패** — expected false but was true |
| `DueTest.todayIsNotOverdueAtMidnight` (경곗값: 같은 값) | `isOverdue("2026-12-07", 12/7 00:00)` | false | 통과 — `isBefore` 가 같은 값이면 false |
| `DueTest.overdueFromNextDayMidnight` (경곗값: 바로 다음) | `isOverdue("2026-12-07", 12/8 00:00)` | true | 통과 |
| `DueTest.overdueOnNextDayMorning` | `isOverdue("2026-12-07", 12/8 09:00)` | true | 통과 |
| `DueTest.yesterdayIsOverdue` · `tomorrowIsNotOverdue` (기존, 바로 전 · 바로 다음 날) | 마감 12/6 · 12/8, 현재 12/7 09:00 | true · false | 통과 |
| `TaskViewTest.dueTodayIsNotOverdue` (영향: `TaskView.java:18`) | 마감 12/7 인 할 일, 12/7 09:00 | `daysLeft=0` · `overdue=false` | **실패** — expected false but was true |
| `TaskViewTest.onlyYesterdayIsOverdue` | 마감 12/6 · 12/7 · 12/8 세 건 | 12/6 만 true | **실패** — 12/7 이 true |
| `TaskViewTest.doneTaskIsNeverOverdue` | 마감 12/6 · 상태 done | false | 통과(회귀 보호) |
| `NotifyTest.noOverdueMailOnDueDay` (영향: `buildOverdueNotices`) | 마감 12/7 한 건, 12/7 09:00 | 메일 0통 | **실패** — expected 0 but was 1 |
| `NotifyTest.onlyYesterdayGetsOverdueMail` | 마감 12/6 · 12/7 · 12/8 | 12/6 한 통 | **실패** — expected 1 but was 2 |
| `NotifyTest.dailyNotifySendsOnlyReminderOnDueDay` (영향: `runDailyNotify`) | 마감 12/7 한 건, outbox 비운 뒤 `runDailyNotify(12/7 09:00)` | 「[마감 알림]」 1통만 | **실패** — expected 1 but was 2 |
| `NotifyTest.reminderIsForDueDay` (영향 없음 확인: `shouldRemind`) | 마감 12/7 · 12/8, 12/7 09:00 | 12/7 만 알림 | 통과 |
| `DueTest.daysUntilDueIsZeroOnDueDay` (영향 없음 확인: `daysUntilDue`) | `daysUntilDue("2026-12-07", 12/7 09:00)` | 0 | 통과 |
| `ApiTest.dueTodayIsNotOverdueInList` (영향: `GET /api/tasks` → 화면) | 마감일을 오늘 날짜로 만든 할 일 | `overdue=false` | **실패** — `$[?(@.title=='오늘 마감')].overdue` 가 `false` 를 포함해야 하는데 true |
| `ApiTest.previewHasNoOverdueMailOnDueDay` (영향: `GET /api/notify/preview`) | 마감 12/7 한 건, `?date=2026-12-07` | `reminders` 1건 · `overdue` 0건 | **실패** — `$.overdue` 가 비어야 하는데 1건 |

- 화면 `web/src/App.tsx:73`: web 에 테스트 러너가 없어 자동 재현 테스트는 없다(추정). 서버 수정 뒤 시드 「배포 체크리스트 점검」에 배지가 사라지는지 눈으로 확인한다.
- `ApiTest.dueTodayIsNotOverdueInList` 는 `GET /api/tasks` 가 현재 시각(`LocalDateTime.now()`, `TasksController.java:25`)을 쓰므로 시각을 고정할 수 없다. 자정 직전에 실행하면 흔들릴 수 있어, 같은 판정을 고정 시각으로 확인하는 `TaskViewTest` 가 주 재현이다.

## 4. 원인 후보

<!-- 후보마다 1가지만 바꿔 재현 테스트로 판정한다 -->

후보는 코드를 읽어 세웠고, 가능성이 높은 ① 부터 1가지만 바꿔 재현 테스트로 판정했다.

| 후보 | 확인 방법 | 결과 | 판정 |
|---|---|---|---|
| ① `Due.isOverdue` 가 마감일 0시(`parseDate`)와 시각이 있는 `now` 를 `isBefore` 로 비교한다(`Due.java:46`). 같은 파일의 `daysUntilDue` 는 날짜로 잘라 비교해 당일이 0 이다. 가능성 높음. | `Due.java:46` 한 곳만 날짜 단위 비교(`daysUntilDue(due, now) < 0`)로 바꾸고 `./gradlew test` 실행. 다른 파일은 건드리지 않았다. | 재현 테스트 10건이 모두 통과했고 전체 24건 통과(실패 0 · 오류 0). 호출부(`TaskView` · `NotifyService` · `NotifyController`)를 고치지 않아도 목록 · 메일 · 일일 발송 · 미리 보기가 모두 바로잡혔다. | 채택 |
| ② 호출부(`TaskView:18` · `NotifyService:49`)가 시각이 다른 `now` 를 넘긴다. 가능성 낮음 — `TasksController.java:25` 가 정상 `LocalDateTime.now()` 를 넘기고, 같은 입력의 `Due.isOverdue` 단위 테스트가 이미 실패한다. | 호출부만 바꿔 보는 확인은 하지 않았다. ① 하나로 10건이 모두 통과해 필요가 없어졌다. | 변경해 보지 않음. `Due.isOverdue` 만 고쳐서 호출부 3곳이 함께 바로잡힌 것이 근거다. | 기각 |
| ③ 자정 직후 · 시간대 문제. 가능성 낮음(추정) — 서버 로컬 시간대 기준이고, 00:01 · 09:00 · 23:59 모두 실패해 시각 경계가 아니라 당일 전체의 문제다. | 시간대를 바꿔 보는 확인은 하지 않았다. ① 로 통과해 필요가 없어졌다. | 변경해 보지 않음. 시간대와 무관하게 고정 시각 테스트가 통과한 것이 근거다. | 기각 |

## 5. 기각한 후보

<!-- 기각한 후보도 지우지 않는다 — 다음에 같은 증상이 오면 이미 확인한 근거가 된다 -->

- **② 호출부가 시각이 다른 `now` 를 넘긴다** — 기각. 호출부를 고쳐 보지는 않았다. 근거: `TasksController.java:25` · `NotifyController.java` 가 정상 `LocalDateTime.now()` / 해당일 09:00 을 넘기고, 호출부 3곳(`TaskView` · `NotifyService` · `NotifyController` preview)이 모두 `Due.isOverdue` 하나를 거치므로 그 한 곳을 고치니 전부 바로잡혔다. 호출부 코드는 수정 전후 그대로다.
- **③ 자정 직후 · 시간대 문제** — 기각. 시간대를 바꿔 보지는 않았다. 근거: 수정 전에 00:01 · 09:00 · 23:59 가 모두 실패했고(시각 경계가 아니라 당일 전체), 수정 뒤에는 같은 고정 시각 입력이 모두 통과했다.
- 두 후보를 **직접 변경해 확인하지는 않았다** — ① 하나로 재현 테스트가 모두 통과해 추가 확인이 필요 없었다. 같은 증상이 다시 오면 이 기각이 추정에 기댄 것임을 감안한다.

## 6. 원인

- `Due.isOverdue` 가 마감일을 그날 0시(`parseDate(due)`)로 바꾼 뒤 시각이 포함된 현재 시각 `now` 와 `isBefore` 로 비교했다(`Due.java:46`). 마감 당일은 0시 정각을 지나는 순간부터(자정 정각 제외) 「마감일이 now 보다 앞」이 되어 true 가 됐다. 기능정의서 FN-004 · `Due.java:44` 주석은 「마감일 **다음 날**부터」인데 구현은 시각 단위 비교였다.
- 같은 파일의 `daysUntilDue` 는 `now` 를 날짜(0시)로 잘라 비교해 당일을 0 으로 계산했다. 그래서 같은 당일 건에 `D-day`(`daysLeft=0`)와 「기한 지남」이 한 줄에 함께 나왔다.
- 목록(`TaskView`) · 「기한 지남」 메일 · 매일 아침 발송 · 알림 미리 보기가 모두 `Due.isOverdue` 하나를 공유해 한 곳의 결함이 전부에 번졌다.
- 기존 `DueTest` 는 어제와 내일만 검증해 당일을 잡지 못했다(총괄테스트계획서의 REQ-F-011 경곗값 「어제 · 오늘 · 내일」 중 오늘이 빠져 있었다).

## 7. 수정

| 항목 | 내용 |
|---|---|
| 수정한 코드 | `src/main/java/tomato/tasks/Due.java:46` 1줄 — `parseDate(due).isBefore(now)` → `daysUntilDue(due, now) < 0`(시각이 아니라 날짜로 비교). 호출부(`TaskView` · `NotifyService` · `NotifyController`)와 `web/` 은 수정하지 않았다. 날짜가 아닌 마감일이면 예외를 던지는 동작은 수정 전과 같다(별개 이슈로 남김). |
| 재현 테스트 결과(수정 후) | 수정 전 실패한 10건(`DueTest` 3 · `TaskViewTest` 2 · `NotifyTest` 3 · `ApiTest` 2)이 모두 통과. 경곗값 보호 테스트(자정 정각 · 다음 날 0시 · 다음 날 09:00 · 완료 건 · `daysUntilDue` · `shouldRemind`)도 그대로 통과. |
| 전체 테스트 결과 | `./gradlew test` 2026-12-07 — 24건 중 통과 24 · 실패 0 · 오류 0(`BUILD SUCCESSFUL`). 화면 `web/src/App.tsx:73` 은 자동 테스트가 없어 서버 응답(`overdue=false`)으로만 확인했고, 시드 「배포 체크리스트 점검」의 배지 소멸은 눈으로 확인하지 못했다. |
| 커밋 | 재현 테스트 커밋 `15fc399` · 수정 커밋 — 이 문서를 함께 담은 `fix:` 커밋(git log 로 확인) |
