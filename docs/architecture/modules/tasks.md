# tasks 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- 할 일 저장 · 상태 변경(`TaskService`)과 상태 값 검증(`todo` · `doing` · `done`). 저장소는 `static` 메모리 리스트다. — `src/main/java/tomato/tasks/TaskService.java`
- 마감일 판정(`Due`)과 목록 응답(`TaskView`). `daysLeft` · `overdue` 를 계산하고 화면은 그대로 표시한다. — `src/main/java/tomato/tasks/Due.java`, `src/main/java/tomato/tasks/TaskView.java`
- `GET/POST /api/tasks` 와 `PATCH /api/tasks/{id}/status` 를 받고 입력 오류를 400 으로 바꾼다. — `src/main/java/tomato/tasks/TasksController.java`

## 의존

```
tasks → notify — 순환
```

근거: `tasks → notify  src/main/java/tomato/tasks/TaskService.java:5`

순환: `순환 1: notify → tasks → notify` — [overview.md 「순환 의존」](../overview.md#순환-의존)

## 의존받음

```
comments → tasks
notify → tasks — 순환
```

근거:
- `comments → tasks  src/main/java/tomato/comments/CommentService.java:5`
- `notify → tasks  src/main/java/tomato/notify/NotifyController.java:12, src/main/java/tomato/notify/NotifyController.java:13, src/main/java/tomato/notify/NotifyController.java:14, src/main/java/tomato/notify/NotifyService.java:6, src/main/java/tomato/notify/NotifyService.java:7, src/main/java/tomato/notify/NotifyService.java:8`

## 규칙

- 날짜 문자열(`YYYY-MM-DD`) 변환은 `Due` 한 곳에서만 한다. 다른 패키지는 `Due.toDateString` 을 쓴다. — `docs/conventions/structure.md` 규칙 1
- 화면에 마감 관련 표시를 더하려면 `App.tsx` 에서 계산하지 말고 `TaskView` 에 필드를 더한다. — `docs/architecture.md`
- 상태는 `todo` · `doing` · `done` 3개뿐이다. — `CLAUDE.md`, `src/main/java/tomato/tasks/TaskService.java`
- 상태가 실제로 바뀔 때만 `NotifyService.notifyStatusChange` 를 부른다. — `src/main/java/tomato/tasks/TaskService.java`
- `notify` 와 순환이므로 새 import 를 더하기 전에 방향을 확인한다.
