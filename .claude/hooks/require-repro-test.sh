#!/usr/bin/env bash
# 재현 테스트 강제 훅 (Stop)
#
#   start-4 태그 이후 바뀐 파일(커밋 · 미커밋 · 새 파일)에 앱 코드(src/main/java/tomato/ 의 tasks · notify)만 있고
#   src/test/ 변경이 없으면 「재현 테스트를 먼저 추가」를 stderr 에 쓰고 exit 2.
#   그 밖에는 exit 0 — 앱 코드 변경이 없다 · 테스트도 함께 바뀌었다 · start-4 태그가 없다.
#   입력(stdin JSON)의 stop_hook_active 가 true 면 — 이 훅 때문에 이미 한 번 이어진 응답이면 — 다시 막지 않는다.
#
# 직접 실행해 보기:
#   echo '{}' | bash .claude/hooks/require-repro-test.sh; echo $?
set -u
BASE="start-4"

HERE="$(cd "$(dirname "$0")" && pwd)"
ROOT="${CLAUDE_PROJECT_DIR:-$(git -C "$HERE" rev-parse --show-toplevel 2>/dev/null || pwd)}"
cd "$ROOT" || exit 0

# 이 훅 때문에 이미 이어진 응답이면 다시 막지 않는다 (무한 반복 방지)
ACTIVE="$(node -e 'let s="";process.stdin.on("data",d=>s+=d).on("end",()=>{try{process.stdout.write(String(!!JSON.parse(s).stop_hook_active))}catch{process.stdout.write("false")}})' 2>/dev/null)"
[ "$ACTIVE" = "true" ] && exit 0

git rev-parse -q --verify "$BASE^{commit}" >/dev/null 2>&1 || exit 0

# 커밋 · 미커밋(스테이징 포함) = BASE 대비 작업 트리 diff, 새 파일 = 추적되지 않는 파일
CHANGED="$( {
  git -c core.quotePath=false diff --name-only "$BASE" --
  git -c core.quotePath=false ls-files --others --exclude-standard
} | sort -u )"

APP="$(printf '%s\n' "$CHANGED" | grep -E '^src/main/java/tomato/(tasks|notify)/' || true)"
TESTS="$(printf '%s\n' "$CHANGED" | grep -E '^src/test/' || true)"

if [ -n "$APP" ] && [ -z "$TESTS" ]; then
  {
    echo "재현 테스트를 먼저 추가: $BASE 이후 앱 코드만 바뀌었고 src/test/ 변경이 없습니다."
    echo "바뀐 앱 코드:"
    printf '%s\n' "$APP" | sed 's/^/  /'
    echo "버그를 재현하는(수정 전에는 실패하는) 테스트를 src/test/ 에 추가하세요."
  } >&2
  exit 2
fi
exit 0
