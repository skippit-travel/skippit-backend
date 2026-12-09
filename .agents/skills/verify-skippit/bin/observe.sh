#!/usr/bin/env bash
# observe.sh <path>: save the feature's last API response and the app's state for a failed step.
set -uo pipefail
: "${VERIFY_SKILL:=$(cd "$(dirname "$0")/.." && pwd)}"
source "$VERIFY_SKILL/bin/env.sh" || exit 0
: "${VERIFY_DIR:=$VERIFY_RUN_DIR/manual}"
{
  echo "== last API response of this feature"
  cat "$VERIFY_DIR/last-response" 2> /dev/null || echo "(none)"
  echo
  echo "== app"
  if [[ "$(cat "$VERIFY_RUN_DIR/mode" 2> /dev/null)" == dev ]]; then
    pid=$(cat "$VERIFY_RUN_DIR/app.pid" 2> /dev/null)
    kill -0 "$pid" 2> /dev/null && echo "dev app pid $pid runs" || echo "dev app pid $pid is gone"
    curl -sS --max-time 5 -o /dev/null -w "health: HTTP %{http_code}\n" "http://localhost:$MANAGEMENT_PORT/actuator/health" 2>&1
  else
    docker ps -a --filter "label=com.docker.compose.project=skippit-$VERIFY_RUN_ID" --filter label=com.docker.compose.service=app --format '{{.Names}} {{.Status}}'
  fi
} > "$1"
