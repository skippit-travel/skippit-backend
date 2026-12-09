#!/usr/bin/env bash
# actions.sh: every handler method behind an entry point (REST, STOMP, scheduled job), as <method><TAB><file>.
set -euo pipefail
: "${VERIFY_SKILL:=$(cd "$(dirname "$0")/.." && pwd)}"
cd "$VERIFY_SKILL/../../.."
exec python3 -I - src/main/java <<'EOF'
import re, sys
from pathlib import Path

HANDLER = re.compile(r'@(?:(?:Get|Post|Put|Patch|Delete|Request|Message)Mapping|Scheduled)\b(?:\s*\((?:[^()]|\([^()]*\))*\))?'
                     r'(?:\s*@\w+(?:\s*\((?:[^()]|\([^()]*\))*\))?)*'
                     r'\s*public\s+[\w<>\[\], ?]+?\s+(\w+)\s*\(')

for file in sorted(Path(sys.argv[1]).rglob("*.java")):
    text = file.read_text()
    _, _, body = text.partition(" class ")
    for name in dict.fromkeys(HANDLER.findall(body)):
        print(f"{name}\t{file}")
    if "registerStompEndpoints" in body:
        for name in ("preSend", "authenticate", "userId"):
            if re.search(rf'\b{name}\s*\(', body):
                print(f"{name}\t{file}")
EOF
