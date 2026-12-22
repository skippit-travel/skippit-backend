#!/usr/bin/env bash
# launch.sh: start or update the run's local stack (local-stack/stack --name $VERIFY_RUN_ID --stubs), and the app:
# VERIFY_APP=build runs it in the stack's container (--app), VERIFY_APP=dev runs ./mvnw spring-boot:run on the host.
set -euo pipefail
: "${VERIFY_SKILL:=$(cd "$(dirname "$0")/.." && pwd)}"
: "${VERIFY_RUN_ID:?launch.sh: VERIFY_RUN_ID is not set; use bin/verify up}"
: "${VERIFY_APP:=dev}"
root=$(cd "$VERIFY_SKILL/../../.." && pwd)
run=$VERIFY_SKILL/.cache/runs/$VERIFY_RUN_ID
mkdir -p "$run"
cd "$root"

recorded_mode=$(cat "$run/mode" 2> /dev/null || true)
if [[ -n "$recorded_mode" && "$recorded_mode" != "$VERIFY_APP" ]]; then
  echo "launch.sh: run $VERIFY_RUN_ID already runs the app as '$recorded_mode'; run 'bin/verify down' first" >&2
  exit 1
fi
echo "$VERIFY_APP" > "$run/mode"
echo "$VERIFY_RUN_ID" > "$run/stack"

export SKIPPIT_NAUSYS_SCHEDULER_ENABLED=true
export SKIPPIT_NAUSYS_RESERVATIONS_ENABLED=true
export SKIPPIT_NAUSYS_RESERVATIONS_INTERVAL=PT5S
export SKIPPIT_NAUSYS_RESERVATIONS_STALEAFTER=PT20S
export SKIPPIT_BOOKING_SUPPLIERRECOVERY_CHECKINTERVAL=PT2S
export SKIPPIT_NAUSYS_BOOKINGS_ENABLED=true
export SKIPPIT_STORAGE_DELETIONDRAIN_INITIALDELAY=PT5S
export SKIPPIT_STORAGE_DELETIONDRAIN_DELAY=PT5S
export SKIPPIT_MESSAGING_UNREADEMAIL_CHECKINTERVAL=PT1S
export SKIPPIT_MESSAGING_UNREADEMAIL_DELAY=PT5S
export SKIPPIT_BOOKING_REQUESTEXPIRY_CHECKINTERVAL=PT1S
export SKIPPIT_BOOKING_REFUND_CHECKINTERVAL=PT1S
export SKIPPIT_BOOKING_SETTLEMENT_CHECKINTERVAL=PT1S

stack_args=(up --stubs --name "$VERIFY_RUN_ID")
[[ "$VERIFY_APP" == build ]] && stack_args+=(--app)
began=$SECONDS
local-stack/stack "${stack_args[@]}"
local-stack/stack env --name "$VERIFY_RUN_ID" > "$run/stack.env.tmp"
mv "$run/stack.env.tmp" "$run/stack.env"
echo "launch.sh: stack ready after $((SECONDS - began))s"

stop_dev_app() {
  local pid
  pid=$(cat "$run/app.pid" 2> /dev/null) || return 0
  if kill -0 "$pid" 2> /dev/null && grep -qx "VERIFY_RUN_ID=$VERIFY_RUN_ID" <<< "$(tr '\0' '\n' < "/proc/$pid/environ" 2> /dev/null)"; then
    kill -TERM -- "-$pid" 2> /dev/null || true
    local until=$((SECONDS + 30))
    while kill -0 -- "-$pid" 2> /dev/null; do
      ((SECONDS < until)) || { kill -KILL -- "-$pid" 2> /dev/null || true; break; }
      sleep 0.5
    done
  fi
  rm -f "$run/app.pid"
}

dev_app_alive() {
  local pid
  pid=$(cat "$run/app.pid" 2> /dev/null) && kill -0 "$pid" 2> /dev/null
}

if [[ "$VERIFY_APP" == dev ]] && ! { [[ "${VERIFY_KEEP_APP:-}" == 1 ]] && dev_app_alive; }; then
  stop_dev_app
  (
    while IFS= read -r line; do export "$line"; done < "$run/stack.env"
    export VERIFY_RUN_ID
    exec "$VERIFY_SKILL/bin/detach" setsid ./mvnw -q spring-boot:run -Dspring-boot.run.profiles=dev \
      "-Dspring-boot.run.jvmArguments=-Xmx768m -XX:TieredStopAtLevel=1 -XX:+UseSerialGC"
  ) < /dev/null > "$run/app.log" 2>&1 &
  echo $! > "$run/app.pid"
fi

source "$VERIFY_SKILL/bin/env.sh"
deadline=$((SECONDS + 300))
until "$VERIFY_SKILL/bin/account" verify-ready > /dev/null 2> "$run/ready.err" \
  && "$VERIFY_SKILL/bin/api" --as verify-ready GET /api/settings/personal > /dev/null 2>> "$run/ready.err"; do
  if [[ "$VERIFY_APP" == dev ]] && ! kill -0 "$(cat "$run/app.pid")" 2> /dev/null; then
    echo "launch.sh: the dev app exited; last lines of $run/app.log:" >&2
    tail -n 30 "$run/app.log" >&2
    exit 1
  fi
  if ((SECONDS >= deadline)); then
    echo "launch.sh: the app did not sign in verify-ready at $SKIPPIT_API_URL within 300s:" >&2
    tail -n 5 "$run/ready.err" >&2
    exit 1
  fi
  sleep 0.5
done
if [[ -z "$("$VERIFY_SKILL/bin/db" "select id from skp_settings limit 1")" ]]; then
  "$VERIFY_SKILL/bin/account" verify-fixtures admin > /dev/null
  "$VERIFY_SKILL/bin/api" --as verify-fixtures --json '{"vat":24,"commission":10,"commissionType":"PERCENTAGE","skipPayment":false,"highSeasonDateFrom":"2027-07-01","highSeasonDateTo":"2027-08-31","lowSeasonFullRefundDays":60,"lowSeasonPartialRefundDays":30,"highSeasonFullRefundDays":90,"highSeasonPartialRefundDays":60}' \
    PUT /api/admin/settings > /dev/null
fi
"$VERIFY_SKILL/bin/yacht" nausys-sync > /dev/null
echo "launch.sh: $VERIFY_RUN_ID up ($VERIFY_APP) at $SKIPPIT_API_URL after $((SECONDS - began))s"
