# 문서 ↔ 코드 불일치 목록

> 2026-12-07 대조. 코드와 설계 문서는 고치지 않았다. 「기준」 칸은 사용자에게 인터뷰해 어느 쪽이 맞는지 받은 답이다(문서 · 코드 · 미정). 「조치」 칸은 그 답에 따른 할 일이며 아직 실행하지 않았다.

## 대조 범위

| 문서 | 대조한 곳 |
|---|---|
| `docs/design/아키텍처설계서.md` | 「1. 현행 구조」 · 「3. 모듈 · 계층」 · 「4. 기술 결정」 |
| `docs/design/기능정의서.md` | 「2. 기능 목록」 FN-001~014 |
| `README.md` | 「의존 방향」 절(54~60줄) |
| `docs/conventions/structure.md` | 규칙 1 · 2 |
| `docs/architecture/` | `overview.md` · `modules/*.md` · `graph.txt` (같은 코드에서 뽑은 현행 구조 기록) |
| 코드 | `src/main/java/tomato/` 전체 · `web/src/App.tsx` · `build.gradle` |

## 1. 불일치

유형: 문서에만 있음 · 코드에만 있음 · 내용이 다름 · 규칙 위반

| 번호 | 유형 | 문서 근거 | 코드 근거(파일:줄) | 기준 | 조치 |
|---|---|---|---|---|---|
| M-01 | 문서에만 있음 | `README.md:58` — 「comments → notify (댓글 알림)」 | `src/main/java/tomato/comments/CommentService.java:5` 가 import 하는 `tomato` 클래스는 `TaskService` 뿐이다. `graph.txt` 에 `comments → notify` 가 없다. | 미정 | 기준 미정 — 댓글 알림이 필요한지 정한 뒤 결정 |
| M-02 | 내용이 다름 | `README.md:60` — 「notify 는 tasks 를 import 하지 않는다」 | `src/main/java/tomato/notify/NotifyController.java:12`, `:13`, `:14` · `src/main/java/tomato/notify/NotifyService.java:6`, `:7`, `:8` 이 `tomato.tasks` 를 import 한다. `graph.txt` 는 `순환 1: notify → tasks → notify` 이고, `docs/design/아키텍처설계서.md:33` 은 `notify` 의 의존에 `tasks` 를 적었다. | 코드 | README 60줄 문장을 코드에 맞게 고친다(순환은 현행 유지) |
| M-03 | 내용이 다름 | `README.md:60` — 「알림에 필요한 할 일 정보는 tasks 가 넘겨준다」 | 상태 변경 메일만 `tasks` 가 넘긴다(`src/main/java/tomato/tasks/TaskService.java:40`). 매일 알림은 `notify` 가 `TaskService.listTasks()` 를 직접 부른다(`src/main/java/tomato/notify/NotifyService.java:60`, `src/main/java/tomato/notify/NotifyController.java:25`). | 코드 | README 60줄 문장을 코드에 맞게 고친다 |
| M-04 | 코드에만 있음 | `docs/design/아키텍처설계서.md:30`~`:36` 「3. 모듈 · 계층」 표에 `files` 행이 없다(같은 문서 `:16` 현행 구조에는 `files` 가 있다). `README.md:44`~`:50` 의 모듈 3개에도 없다. | `src/main/java/tomato/files/FilesController.java:17`, `src/main/java/tomato/files/UploadService.java:11` | 코드 | 아키텍처설계서 「모듈 · 계층」 표와 README 모듈 표에 `files` 를 올린다 |
| M-05 | 코드에만 있음 | `docs/design/기능정의서.md:24`~`:37` 에 첨부 파일 기능이 없다(`docs/analysis/요구사항추적표.md` T-05 에도 같은 지적이 있다). | `src/main/java/tomato/files/FilesController.java:21`(POST `/api/tasks/{id}/files`), `:33`(GET) | 코드 | 기능정의서에 첨부 파일 기능을 더한다 |
| M-06 | 코드에만 있음 | `docs/design/기능정의서.md:35`~`:37` FN-012~014 에 알림 미리 보기가 없다. | `src/main/java/tomato/notify/NotifyController.java:22`(GET `/api/notify/preview`) | 코드 | 기능정의서에 알림 미리 보기를 더한다 |
| M-07 | 규칙 위반 | `docs/conventions/structure.md:7` 규칙 1 — 날짜 문자열 변환은 `tomato.tasks.Due` 한 곳에서만 하고, `server` 도 `Due.toDateString` 을 쓴다. | `src/main/java/tomato/server/Dates.java:13` 이 `String.format("%04d-%02d-%02d", …)` 로 직접 만든다. 쓰는 곳은 `src/main/java/tomato/server/Seed.java:14`, `:16`, `:17`, `:18`, `:19`. 같은 형식 코드가 `src/main/java/tomato/tasks/Due.java:17` 에도 있다. | 문서 | `Dates` 가 `Due.toDateString` 을 쓰도록 코드를 고친다 |
| M-08 | 규칙 위반 | `docs/conventions/structure.md:7` 규칙 1 (날짜 문자열 `YYYY-MM-DD`). 로그 시각이 이 규칙의 대상인지는 규칙에 적혀 있지 않다. | `src/main/java/tomato/server/ServerLog.java:19`~`:20` 이 `uuuu-MM-dd'T'HH:mm:ss.SSS'Z'` 형식으로 로그 시각을 만든다. 마감일이 아니라 UTC 로그 시각이다. | 코드 | `docs/conventions/structure.md` 「예외」에 로그 시각은 대상이 아니라고 적었다(완료) |

### 확인했으나 불일치가 없는 것

- `docs/conventions/structure.md:8` 규칙 2: `src/main/java` · `src/test/java` 에 `import tomato.<패키지>.*` 와 타입 이름을 풀어 쓴 호출이 없다.
- `README.md:56` `tasks → notify`, `README.md:57` `comments → tasks`: `graph.txt` 와 같다(`TaskService.java:5`, `CommentService.java:5`).
- `docs/design/아키텍처설계서.md` 「3. 모듈 · 계층」의 `server → tasks · notify`: `Seed.java:4`~`:5`, `TomatoApplication.java:7` 이 import 한다. `graph.sh` 는 `server` 를 빼므로 `graph.txt` 에는 없다.
- `docs/design/기능정의서.md` FN-001 · FN-003 · FN-004 · FN-012 · FN-013 · FN-014: 처리 규칙이 코드와 같다(`TaskService.java:20`~`:23`, `:30`~`:41`, `TaskView.java:18`, `Due.java:45`, `NotifyService.java:24`~`:70`).
- `docs/design/기능정의서.md` FN-009 · FN-010 의 「지금은 메서드만 있고 API · 화면이 없다」: `CommentService.java:15`, `:24` 만 있고 컨트롤러가 없다.

## 2. 미구현 (신규 계획)

`(신규)` 표시가 붙은 2차 계획 중 코드에 아직 없는 것이다. 코드 확인은 `assignee|employee|sqlite|jdbc|jpa|datasource|deleted|X-User|@RequestHeader|DeleteMapping` 검색(`src/main` · `build.gradle` · `web/src`)에서 나온 결과가 없음을 근거로 한다.

| 번호 | 항목 | 문서 근거 | 코드 확인 | 관련 요구사항 |
|---|---|---|---|---|
| U-01 | 담당자 지정 | `docs/design/기능정의서.md:28` FN-005 | `src/main/java/tomato/tasks/Task.java:10`~`:14` 필드가 id · title · due · status 뿐이다. | REQ-F-001, REQ-F-003 |
| U-02 | 담당자별 목록 거르기 | `docs/design/기능정의서.md:29` FN-006 | `src/main/java/tomato/tasks/TasksController.java:22` `list()` 가 조건 인자를 받지 않는다. | REQ-F-002 |
| U-03 | 사원 목록 조회 | `docs/design/기능정의서.md:30` FN-007 | 사원 목록 코드 · API 가 없다. | REQ-F-003 |
| U-04 | 사원 목록 등록 | `docs/design/기능정의서.md:31` FN-008 | 사원 목록 코드 · 엑셀 적재 코드가 없다. | REQ-F-004 |
| U-05 | 댓글 작성 API · 화면 | `docs/design/기능정의서.md:32` FN-009 | `src/main/java/tomato/comments/CommentService.java:15` 메서드만 있고 컨트롤러 · 화면이 없다. 쓴 사람을 요청 헤더에서 읽는 코드가 없다. | REQ-F-005, REQ-N-005 |
| U-06 | 댓글 조회 API · 화면 | `docs/design/기능정의서.md:33` FN-010 | `src/main/java/tomato/comments/CommentService.java:24` 메서드만 있고 컨트롤러 · 화면이 없다. | REQ-F-006 |
| U-07 | 댓글 삭제(삭제 표시) | `docs/design/기능정의서.md:34` FN-011 | `src/main/java/tomato/comments/Comment.java:7` 에 삭제 표시 필드가 없고 `CommentService` 에 삭제 메서드가 없다. | REQ-F-007, REQ-F-008, REQ-N-005 |
| U-08 | 사원 목록 모듈 | `docs/design/아키텍처설계서.md:35` | `src/main/java/tomato/` 아래에 해당 패키지가 없다. | REQ-F-003, REQ-F-004 |
| U-09 | 데이터베이스 접근 모듈(SQLite) · 영속 저장 | `docs/design/아키텍처설계서.md:36`, `:32`, `:34` | `build.gradle` 의 직접 의존이 3개(`spring-boot-starter-webmvc` · `-webmvc-test` · `junit-platform-launcher`)뿐이다. 저장은 `static` 메모리 목록이다(`TaskService.java:12`, `CommentService.java:9`). | REQ-N-001, REQ-N-002, REQ-N-003 |
| U-10 | 화면의 담당자 선택 · 거르기 · 댓글 | `docs/design/아키텍처설계서.md:30` `web/` | `web/src/App.tsx` 에 담당자 · 댓글 항목이 없다(입력은 제목 · 마감일, 선택은 상태뿐). | REQ-F-001, REQ-F-002, REQ-F-005, REQ-F-006, REQ-F-007 |
