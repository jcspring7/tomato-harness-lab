# files 모듈 명세서

> graph.sh 출력 근거로 만든 문서. 직접 고치지 말고 `/arch-map` 을 다시 실행한다.

## 맡는 일

- base64 JSON 본문을 받아 `data/uploads/` 에 파일로 쓰고(`UploadService.saveAttachment`), 할 일별 첨부 목록을 조회한다. — `src/main/java/tomato/files/UploadService.java`
- `FilesController` 가 `/api/tasks/{id}/files` 로 POST · GET 을 받는다. tasks 와 같은 접두사를 쓴다. — `src/main/java/tomato/files/FilesController.java`

## 의존

```
files → (없음)
```

## 의존받음

graph.sh 출력에 `… → files` 줄이 없다(없음).

## 규칙

- 다른 모듈은 `import tomato.<패키지>.<클래스>;` 줄로 가져오고 와일드카드(`.*`)나 전체 이름 직접 호출을 쓰지 않는다. — `docs/conventions/structure.md` 규칙 2
- 파일 이름은 경로를 뺀 이름만 쓴다(`basename`). — `src/main/java/tomato/files/UploadService.java`
