# 아키텍처 구성도

> `bash .claude/skills/arch-map/scripts/graph.sh --save` 출력 근거로 만든 문서(2026-12-07). 직접 고치지 말고 `/arch-map` 을 다시 실행한다. 원본 출력은 `docs/architecture/graph.txt` 에 있다.

## 모듈 목록

모듈은 `src/main/java/tomato/` 아래 패키지이고, 조립 패키지 `server` 는 뺀다.

| 모듈 | 명세서 | 맡는 일(요약) |
|---|---|---|
| comments | [modules/comments.md](modules/comments.md) | 할 일에 단 댓글 저장 · 조회 |
| files | [modules/files.md](modules/files.md) | 할 일 첨부파일 저장 · 조회 |
| notify | [modules/notify.md](modules/notify.md) | 마감 · 기한 지남 · 상태 변경 메일 |
| tasks | [modules/tasks.md](modules/tasks.md) | 할 일 저장 · 상태 변경 · 마감일 판정 |

## 구성도 (의존 방향)

```
comments → tasks
files → (없음)
notify → tasks
tasks → notify
```

`A → B` 는 A 가 B 를 import 한다는 뜻이다. 근거(import 줄 위치)는 각 모듈 명세서와 `graph.txt` 에 있다.

## 순환 의존

**순환 1: notify → tasks → notify**

| 방향 | 근거 (import 문 위치 — 파일:줄) |
|---|---|
| notify → tasks | `src/main/java/tomato/notify/NotifyController.java:12`, `src/main/java/tomato/notify/NotifyController.java:13`, `src/main/java/tomato/notify/NotifyController.java:14`, `src/main/java/tomato/notify/NotifyService.java:6`, `src/main/java/tomato/notify/NotifyService.java:7`, `src/main/java/tomato/notify/NotifyService.java:8` |
| tasks → notify | `src/main/java/tomato/tasks/TaskService.java:5` |

- 순환에 든 모듈은 `notify` 와 `tasks` 둘이다. `comments` 와 `files` 는 순환에 들지 않는다.
- `tasks → notify` 는 `TaskService.updateStatus` 가 상태 변경 메일을 보내려고 `NotifyService.notifyStatusChange` 를 부르는 한 곳이다(`docs/notify.md`).
- 이 문서는 순환을 표시만 한다. 끊는 방법은 정하지 않았다.
