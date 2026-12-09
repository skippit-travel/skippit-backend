#!/usr/bin/env bash
# server-errors.sh <epoch seconds>: print every ERROR the run's app logged since then, each with its stack trace.
set -uo pipefail
: "${VERIFY_SKILL:=$(cd "$(dirname "$0")/.." && pwd)}"
source "$VERIFY_SKILL/bin/env.sh" 2> /dev/null || exit 0
since=${1:?server-errors.sh <epoch seconds>}
if [[ "$(cat "$VERIFY_RUN_DIR/mode" 2> /dev/null)" == dev ]]; then
  log=$(cat "$VERIFY_RUN_DIR/app.log" 2> /dev/null)
else
  container=$(docker ps -aq --filter "label=com.docker.compose.project=skippit-$VERIFY_RUN_ID" --filter label=com.docker.compose.service=app | head -n 1)
  [[ -n "$container" ]] || exit 0
  log=$(docker logs --since "$since" "$container" 2>&1)
fi
python3 -I -c '
import re, sys
from datetime import datetime
since = int(sys.argv[1])
stamp = re.compile(r"^(\d{4}-\d\d-\d\dT\d\d:\d\d:\d\d(?:\.\d+)?(?:Z|[+-]\d\d:?\d\d))\s+(\w+)")
keep = False
for line in sys.stdin.read().splitlines():
    match = stamp.match(line)
    if match:
        when = datetime.fromisoformat(match.group(1).replace("Z", "+00:00")).timestamp()
        keep = match.group(2) == "ERROR" and when >= since
        if keep:
            print()
    if keep:
        print(line)
' "$since" <<< "$log" | sed '1{/^$/d}'
