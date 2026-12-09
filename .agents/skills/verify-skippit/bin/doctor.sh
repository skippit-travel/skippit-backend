#!/usr/bin/env bash
# doctor.sh: read-only check that run $VERIFY_RUN_ID's stack and app are this checkout's, up, and sign verify-ready in.
set -uo pipefail
: "${VERIFY_SKILL:=$(cd "$(dirname "$0")/.." && pwd)}"
source "$VERIFY_SKILL/bin/env.sh" || exit 1
project=skippit-$VERIFY_RUN_ID
mode=$(cat "$VERIFY_RUN_DIR/mode" 2> /dev/null) || { echo "doctor: run $VERIFY_RUN_ID has no record in $VERIFY_RUN_DIR"; exit 1; }
stack_dir=$VERIFY_ROOT/local-stack

retry() {
  local what=$1 until=$((SECONDS + 30))
  shift
  until "$@"; do
    ((SECONDS < until)) || { echo "doctor: $what"; return 1; }
    sleep 1
  done
}

services() {
  docker ps --filter "label=com.docker.compose.project=$project" --filter "label=com.docker.compose.project.working_dir=$stack_dir" \
    --format '{{.Label "com.docker.compose.service"}}'
}
running_services() {
  local up
  up=$(services)
  for service in postgres minio mailpit "$@"; do grep -qx "$service" <<< "$up" || return 1; done
}

dev_app_owned() {
  local pid listener
  pid=$(cat "$VERIFY_RUN_DIR/app.pid" 2> /dev/null) || return 1
  kill -0 "$pid" 2> /dev/null || return 1
  grep -qx "VERIFY_RUN_ID=$VERIFY_RUN_ID" <<< "$(tr '\0' '\n' < "/proc/$pid/environ" 2> /dev/null)" || return 1
  listener=$(ss -ltnpH "sport = :${SKIPPIT_API_URL##*:}" 2> /dev/null | grep -o 'pid=[0-9]*' | head -n 1)
  listener=${listener#pid=}
  [[ -n "$listener" ]] && [[ "$(ps -o pgid= -p "$listener" | tr -d ' ')" == "$pid" ]]
}

signs_in() {
  "$VERIFY_SKILL/bin/api" --as verify-ready GET /api/settings/personal > /dev/null
}

if [[ "$mode" == build ]]; then
  retry "containers postgres, minio, mailpit and app of $project in $stack_dir are not all running" running_services app || exit 1
else
  retry "containers postgres, minio and mailpit of $project in $stack_dir are not all running" running_services || exit 1
  retry "the dev app of $VERIFY_RUN_ID (pid $(cat "$VERIFY_RUN_DIR/app.pid" 2> /dev/null)) is not running or does not hold ${SKIPPIT_API_URL##*:}" dev_app_owned || exit 1
fi
retry "verify-ready does not sign in at $SKIPPIT_API_URL" signs_in || exit 1
echo "doctor: $VERIFY_RUN_ID ($mode) healthy at $SKIPPIT_API_URL"
