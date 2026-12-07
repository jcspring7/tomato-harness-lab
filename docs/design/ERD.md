---
문서명: ERD(엔티티 관계도)
문서ID: DE-06
단계: 설계
방법론: 객체지향(CBD)
버전: 0.1
작성일: 2026-12-07
작성자: spec-writer
근거 문서: docs/analysis/요구사항정의서.md, docs/request/착수회의록-1203.md, docs/architecture.md, src/main/java/tomato/tasks/Task.java, src/main/java/tomato/comments/Comment.java
---

# ERD (엔티티 관계도)

![ERD](../diagrams/out/ERD.png)

원본: `docs/diagrams/ERD.mmd` — 그림은 `npm run diagrams` 로 만든다

## 엔티티

| 엔티티 | 설명 | 관련 요구사항 |
|---|---|---|
| TASKS | 할 일 하나다(id · 제목 · 마감일 · 상태). 현재 `Task` 와 같은 값에 담당자(`assignee_id`, 신규)를 더한다. | REQ-F-001, REQ-F-009, REQ-F-010, REQ-F-011, REQ-N-002, REQ-N-005 |
| EMPLOYEES(신규) | 담당자로 고를 사원 목록이다. 경영지원팀 엑셀 약 40명을 담고, id · 이름 외의 열은 미정이다(Q-05). | REQ-F-003, REQ-F-004 |
| COMMENTS(신규) | 할 일에 단 댓글이다(id · 할 일 · 작성자 · 내용 · 삭제 표시). 삭제 표시 방식은 미정이다(Q-23). | REQ-F-005, REQ-F-006, REQ-F-007, REQ-F-008, REQ-N-002 |

첨부 파일 목록과 메일 outbox 는 회의록상 데이터베이스 대상에 없어 이 그림에 넣지 않았다(Q-19).

## 관계

| 관계 | 카디널리티 | 규칙 |
|---|---|---|
| EMPLOYEES - TASKS(담당) | 1 : 0..N | 할 일의 담당자는 사원 목록의 1명을 가리킨다. 담당자가 없는 할 일을 허용할지는 미정이라 비어 있을 수 있게 그렸다(Q-17, Q-21). |
| TASKS - COMMENTS(댓글) | 1 : 0..N | 댓글은 반드시 있는 할 일에 달린다. 작성자는 사원 목록과 연결하지 않고 요청 헤더의 사용자 이름 문자열로 둔다(Q-22). |
