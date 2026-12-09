#!/usr/bin/env bash
# entrypoints.sh: every REST route, STOMP destination and scheduled job of the backend, as <entry point><TAB><file>.
set -euo pipefail
: "${VERIFY_SKILL:=$(cd "$(dirname "$0")/.." && pwd)}"
cd "$VERIFY_SKILL/../../.."
exec python3 -I - src/main/java <<'EOF'
import re, sys
from pathlib import Path

MAPPING = re.compile(r'@(Request|Get|Post|Put|Patch|Delete)Mapping\s*(\((?:[^()]|\([^()]*\))*\))?')
METHOD = re.compile(r'RequestMethod\.(\w+)')
VERB = {"Get": "GET", "Post": "POST", "Put": "PUT", "Patch": "PATCH", "Delete": "DELETE"}

def paths(arguments):
    if not arguments:
        return [""]
    inner = arguments[1:-1]
    inner = re.sub(r'\b(params|headers|consumes|produces)\s*=\s*(\{[^}]*\}|"[^"]*")', "", inner)
    found = re.findall(r'"([^"]*)"', inner)
    return found or [""]

for file in sorted(Path(sys.argv[1]).rglob("*.java")):
    text = file.read_text()
    if "Mapping" not in text and "@Scheduled" not in text and "registerStompEndpoints" not in text:
        continue
    head, _, body = text.partition(" class ")
    prefixes = [""]
    for match in MAPPING.finditer(head):
        if match.group(1) == "Request":
            prefixes = paths(match.group(2))
    for match in MAPPING.finditer(body):
        kind, arguments = match.group(1), match.group(2)
        if kind == "Request":
            verbs = METHOD.findall(arguments or "") or ["GET"]
        else:
            verbs = [VERB[kind]]
        for prefix in prefixes:
            for path in paths(arguments):
                route = (prefix + path) or "/"
                for verb in verbs:
                    print(f"{verb} {route}\t{file}")
    for match in re.finditer(r'@MessageMapping\("([^"]*)"\)', body):
        print(f"STOMP SEND /app{match.group(1)}\t{file}")
    if "registerStompEndpoints" in body:
        for endpoint in sorted(set(re.findall(r'addEndpoint\("([^"]*)"\)', body))):
            print(f"STOMP CONNECT {endpoint}\t{file}")
        if "CONVERSATION_TOPIC" in body:
            print(f"STOMP SUBSCRIBE /topic/conversations/{{conversationId}}/messages\t{file}")
            print(f"STOMP SUBSCRIBE /topic/conversations/{{conversationId}}/messages/updates\t{file}")
    for match in re.finditer(r'@Scheduled\([^)]*\)\s*public\s+\w+\s+(\w+)', body):
        print(f"job {file.stem}.{match.group(1)}\t{file}")
EOF
