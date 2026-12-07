# comments 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- 할 일에 댓글을 달고(`addComment`) 할 일별로 조회한다(`listComments`). 저장소는 `static` 메모리 리스트다. — `src/main/java/tomato/comments/CommentService.java`
- 컨트롤러가 없어 HTTP 로 노출되지 않는다. — `docs/architecture.md`

## 의존

```
comments → tasks
```

근거: `comments → tasks  src/main/java/tomato/comments/CommentService.java:5`

## 의존받음

graph.sh 출력에 `… → comments` 줄이 없다(없음).

## 규칙

- 다른 모듈은 `import tomato.<패키지>.<클래스>;` 줄로 가져오고 와일드카드(`.*`)나 전체 이름 직접 호출을 쓰지 않는다. — `docs/conventions/structure.md` 규칙 2
- 날짜 문자열 변환은 `tomato.tasks.Due` 에서만 한다. — `docs/conventions/structure.md` 규칙 1
- 테스트에서 댓글 상태는 `resetComments()` 로 비운다. — `src/main/java/tomato/comments/CommentService.java`
