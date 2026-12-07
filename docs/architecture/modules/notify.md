# notify 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- 마감 알림 · 기한 지남 · 상태 변경 메일을 만들어 보낸다(`NotifyService`). 메일은 실제로 보내지 않고 메모리 outbox 에 쌓는다(`Mailer`). — `src/main/java/tomato/notify/NotifyService.java`, `src/main/java/tomato/notify/Mailer.java`
- `POST /api/notify/run`(지금 보내기)과 `GET /api/notify/preview`(미리 보기)를 받는다. — `src/main/java/tomato/notify/NotifyController.java`

## 의존

```
notify → tasks — 순환
```

근거: `notify → tasks  src/main/java/tomato/notify/NotifyController.java:12, src/main/java/tomato/notify/NotifyController.java:13, src/main/java/tomato/notify/NotifyController.java:14, src/main/java/tomato/notify/NotifyService.java:6, src/main/java/tomato/notify/NotifyService.java:7, src/main/java/tomato/notify/NotifyService.java:8`

순환: `순환 1: notify → tasks → notify` — [overview.md 「순환 의존」](../overview.md#순환-의존)

## 의존받음

```
tasks → notify — 순환
```

근거: `tasks → notify  src/main/java/tomato/tasks/TaskService.java:5`

## 규칙

- 「기한 지남」 판정은 `tasks/Due` 를 쓴다. 화면 표시와 같은 판정이라 바꾸면 메일과 화면이 함께 바뀐다. — `docs/architecture.md`
- 다른 모듈은 `import tomato.<패키지>.<클래스>;` 줄로 가져오고 와일드카드(`.*`)나 전체 이름 직접 호출을 쓰지 않는다. — `docs/conventions/structure.md` 규칙 2
- `.env` 의 `NOTIFY_ENABLED=false` 면 일일 알림과 상태 변경 알림이 모두 꺼진다. — `docs/notify.md`
- `tasks` 와 순환이므로 새 import 를 더하기 전에 방향을 확인한다.
