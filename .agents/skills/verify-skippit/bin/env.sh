# env.sh: sourced by bin/verify before each recipe, and by every helper. Exports the run's addresses from its stack file.
: "${VERIFY_SKILL:=$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)}"
: "${VERIFY_RUN_ID:=$(cat "$VERIFY_SKILL/.cache/run-id" 2> /dev/null || true)}"
[[ -n "$VERIFY_RUN_ID" ]] || { echo "env.sh: no run; run 'bin/verify up' first" >&2; return 1 2> /dev/null || exit 1; }
export VERIFY_SKILL VERIFY_RUN_ID
export VERIFY_ROOT=${VERIFY_ROOT:-$(cd "$VERIFY_SKILL/../../.." && pwd)}
export VERIFY_RUN_DIR=$VERIFY_SKILL/.cache/runs/$VERIFY_RUN_ID
export VERIFY_ORIGIN=http://localhost:3000
if [[ -f "$VERIFY_RUN_DIR/stack.env" ]]; then
  while IFS='=' read -r key value; do
    case $key in
      SKIPPIT_API_URL | SKIPPIT_MAIL_UI_URL | SKIPPIT_MEDIA_URL | DB_PORT | STORAGE_PORT | MANAGEMENT_PORT | LOCAL_STACK_PROJECT | *_STUB_PORT | BRAINTREE_STUB_CLIENT_API_PORT) export "$key=$value" ;;
    esac
  done < "$VERIFY_RUN_DIR/stack.env"
fi
