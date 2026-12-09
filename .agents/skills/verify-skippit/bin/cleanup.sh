#!/usr/bin/env bash
# cleanup.sh: remove only what run $VERIFY_RUN_ID created (its dev app process and its local stack), then check none of it remains.
set -uo pipefail
: "${VERIFY_SKILL:=$(cd "$(dirname "$0")/.." && pwd)}"
: "${VERIFY_RUN_ID:=$(cat "$VERIFY_SKILL/.cache/run-id" 2> /dev/null || true)}"
[[ -n "$VERIFY_RUN_ID" ]] || exit 0
root=$(cd "$VERIFY_SKILL/../../.." && pwd)
run=$VERIFY_SKILL/.cache/runs/$VERIFY_RUN_ID
project=skippit-$VERIFY_RUN_ID
failed=0
cd "$root"

pid=$(cat "$run/app.pid" 2> /dev/null || true)
if [[ -n "$pid" ]] && kill -0 "$pid" 2> /dev/null && grep -qx "VERIFY_RUN_ID=$VERIFY_RUN_ID" <<< "$(tr '\0' '\n' < "/proc/$pid/environ" 2> /dev/null)"; then
  kill -TERM -- "-$pid" 2> /dev/null
  until=$((SECONDS + 30))
  while kill -0 -- "-$pid" 2> /dev/null; do
    ((SECONDS < until)) || { kill -KILL -- "-$pid" 2> /dev/null; break; }
    sleep 0.5
  done
fi

if [[ -f "local-stack/.stack-$VERIFY_RUN_ID.json" ]] || [[ -n "$(docker ps -aq --filter "label=com.docker.compose.project=$project")" ]]; then
  local-stack/stack destroy --name "$VERIFY_RUN_ID" > "$VERIFY_SKILL/.cache/cleanup-$VERIFY_RUN_ID.log" 2>&1 || {
    echo "cleanup.sh: local-stack/stack destroy --name $VERIFY_RUN_ID failed, see $VERIFY_SKILL/.cache/cleanup-$VERIFY_RUN_ID.log" >&2
    failed=1
  }
fi

if [[ -n "$pid" ]] && kill -0 -- "-$pid" 2> /dev/null; then
  echo "cleanup.sh: the dev app's process group $pid still runs" >&2
  failed=1
fi
left=$(docker ps -aq --filter "label=com.docker.compose.project=$project")
[[ -z "$left" ]] || { echo "cleanup.sh: containers of $project remain: $left" >&2; failed=1; }
left=$(docker volume ls -q --filter "label=com.docker.compose.project=$project")
[[ -z "$left" ]] || { echo "cleanup.sh: volumes of $project remain: $left" >&2; failed=1; }
left=$(docker network ls -q --filter "label=com.docker.compose.project=$project")
[[ -z "$left" ]] || { echo "cleanup.sh: networks of $project remain: $left" >&2; failed=1; }
for file in "local-stack/.stack-$VERIFY_RUN_ID.json" "local-stack/.stack-$VERIFY_RUN_ID.lock" "local-stack/.stack-$VERIFY_RUN_ID.env"; do
  [[ ! -e "$file" ]] || { echo "cleanup.sh: $file remains" >&2; failed=1; }
done

((failed)) && exit 1
rm -rf "$run" "$VERIFY_SKILL/.cache/cleanup-$VERIFY_RUN_ID.log"
exit 0
