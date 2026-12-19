# A visitor who fails too many logins, or signs up or asks for a reset too often, is refused for a while, and nobody else is.
# touches: src/main/java/com/skippit/security/service/RateLimiter.java src/main/java/com/skippit/security/utils/ClientAddresses.java src/main/java/com/skippit/security/model/RateLimit.java src/main/java/com/skippit/security/rest/AuthenticationRest.java src/main/java/com/skippit/security/rest/RegisterRest.java src/main/java/com/skippit/security/rest/ForgotPasswordRest.java src/main/java/com/skippit/newsletter/NewsletterRest.java
# covers: job RateLimiter.removeEndedWindows
# expects: after 20 failed logins from one address every login from it is refused with 429, also one with the right password (AuthenticationRest.java: authorize; RateLimiter.java: tryAcquire, checkAddress) -> Limit failed logins
# expects: the 429 carries the CORS headers the web app needs to read it (RateLimiter.java: checkAddress) -> Limit failed logins
# expects: another address still logs in to the same account (RateLimiter.java: checkAddress) -> Limit failed logins
# expects: entries a visitor adds to X-Forwarded-For before the proxy's are ignored (ClientAddresses.java: lastEntry) -> Refuse forged address
# expects: the addresses of one IPv6 /56 network share a limit, and the next network has its own (ClientAddresses.java: networkOf) -> Refuse forged address
# expects: successful logins never count, for the address or for the email (AuthenticationRest.java: authorize; RateLimiter.java: release, releaseAddress) -> Allow successful logins
# expects: a request from a private address, with or without the header, is never limited (ClientAddresses.java: findPublic) -> Allow private addresses
# expects: after 120 failed logins for one email from many addresses, every login for it is refused with 429, whatever the email's letter case or look-alike letters, and another email still logs in (AuthenticationRest.java: authorize; RateLimiter.java: tryAcquire) -> Limit one email
# expects: logins refused by the limit of an email use up none of the address's attempts (AuthenticationRest.java: authorize) -> Limit one email
# expects: resetting the password lets the owner of a limited email log in again (ForgotPasswordRest.java: forgotPasswordChange; RateLimiter.java: reset) -> Reset lifts limit
# expects: the 21st registration in an hour from one address is refused with 429 and creates no account (RegisterRest.java: register) -> Limit registrations
# expects: the 21st password reset request in an hour from one address is refused with 429 (ForgotPasswordRest.java: forgotPassword) -> Limit password resets
# expects: one user gets at most 5 reset emails an hour, the answer stays 200 and the last emailed token stays valid (ForgotPasswordRest.java: forgotPassword) -> Limit reset emails
# expects: the 21st newsletter sign-up in an hour from one address is refused with 429 and stores nothing (NewsletterRest.java: launchNewsletter) -> Limit newsletter sign-ups
# expects: a limit ends with its period (RateLimiter.java: tryAcquire, removeEndedWindows) -> not driven: the rate limit periods timer, which PROJECT.md lists as left undriven

R=verify-auth-rate-limits-$RANDOM
cleanup() { db "delete from skp_newsletter where email like 'verify-auth-rate-limits-%'" > /dev/null || true; }

network=$(printf '2001:db8:%x:%x01' $((RANDOM + 1)) $((RANDOM % 200 + 1)))
other_network=${network%??}
other_network=${other_network%:*}:ff01
address() { printf '2001:db8:%x:%x::1' $((RANDOM + 1)) $((RANDOM + 1)); }
from() { local ip=$1 status=$2; shift 2; api --expect "$status" "$@" -H "X-Forwarded-For: $ip"; }
login_body() { jq -nc --arg u "$1" --arg p "$2" '{grant_type: "password", scope: "token", username: $u, password: $p}'; }
login() { from "$1" "$2" --json "$(login_body "$3" "$4")" POST /authentication/token; }
register_body() { echo "{\"email\":\"$1\",\"firstName\":\"Ann\",\"lastName\":\"Probe\",\"password\":\"Verify-pass-1\",\"passwordRepeat\":\"Verify-pass-1\",\"acceptTerms\":true,\"roles\":[\"role.user\"]}"; }

account $R-a user > /dev/null
account $R-b user > /dev/null
account $R-l user > /dev/null
a=$R-a@example.test
b=$R-b@example.test
locked=$R-l@example.test

step "Limit failed logins" "20 wrong passwords from one address get 403, then every login from it gets a 429 that a browser on the web app's origin can read, also with the right password; another address logs in."
for _ in {1..20}; do login "$network::1" 403 "$a" Wrong-pass-9 > /dev/null; done
from "$network::1" 429 --json "$(login_body "$a" Wrong-pass-9)" POST /authentication/token -D "$EVIDENCE/login-429.h" > "$EVIDENCE/login-429.json"
grep -qi "^Access-Control-Allow-Origin: $VERIFY_ORIGIN" "$EVIDENCE/login-429.h"
grep -qi '^Access-Control-Allow-Credentials: true' "$EVIDENCE/login-429.h"
login "$network::1" 429 "$a" Verify-pass-1 > /dev/null
login "$(address)" 200 "$a" Verify-pass-1 > /dev/null

step "Refuse forged address" "The limited address is still refused with invented X-Forwarded-For entries before its own and with another address of its /56 network; the next network logs in."
login "203.0.113.7, 198.51.100.8, $network::1" 429 "$a" Verify-pass-1 > /dev/null
api --expect 429 --json "$(login_body "$a" Verify-pass-1)" POST /authentication/token -H 'X-Forwarded-For: 203.0.113.9' -H "X-Forwarded-For: $network::1" > /dev/null
login "${network%??}ee:aaaa:bbbb:cccc:dddd" 429 "$a" Verify-pass-1 > /dev/null
login "$other_network::1" 200 "$a" Verify-pass-1 > /dev/null

step "Allow successful logins" "25 right passwords from one fresh address all log in, and 20 wrong ones after them are still answered 403."
ip=$(address)
for _ in {1..25}; do login "$ip" 200 "$b" Verify-pass-1 > /dev/null; done
for _ in {1..20}; do login "$ip" 403 "$R-nobody@example.test" Wrong-pass-9 > /dev/null; done
login "$ip" 429 "$b" Verify-pass-1 > /dev/null

step "Allow private addresses" "25 wrong passwords from a private address, and 25 without the header, all get 403."
for _ in {1..25}; do
  login 10.1.2.3 403 "$R-private@example.test" Wrong-pass-9 > /dev/null
  api --expect 403 --json "$(login_body "$R-private@example.test" Wrong-pass-9)" POST /authentication/token > /dev/null
done

step "Limit one email" "120 failed logins for one email from twelve addresses all get 403; then every login for it gets 429 from a fresh address, in any letter case, or spelled with a letter the database takes for another; refusing it 25 times uses up none of that address's attempts, so another email logs in from it."
for _ in {1..12}; do
  ip=$(address)
  for _ in {1..10}; do login "$ip" 403 "$locked" Wrong-pass-9 > /dev/null; done
done
ip=$(address)
login "$ip" 429 "$locked" Verify-pass-1 > "$EVIDENCE/email-429.json"
login "$ip" 429 "${locked^^}" Verify-pass-1 > /dev/null
login "$ip" 429 "${locked/limits/limitſ}" Verify-pass-1 > /dev/null
for _ in {1..25}; do login "$ip" 429 "$locked" Verify-pass-1 > /dev/null; done
login "$ip" 200 "$b" Verify-pass-1 > /dev/null

step "Reset lifts limit" "The owner of the limited email resets the password from the emailed link's token; the new password logs in."
from "$(address)" 200 --json "$locked" POST /authentication/forgot > /dev/null
token=$(db "select forgot_password_token from skp_user where email = '$locked'")
from "$(address)" 200 --json "{\"token\":\"$token\",\"passwordNew\":\"Newpass-123\",\"passwordRepeat\":\"Newpass-123\"}" PUT /authentication/forgot > /dev/null
login "$(address)" 200 "$locked" Newpass-123 > /dev/null

step "Limit registrations" "One address registers once and gets 409 for 19 repeats; its next registration gets 429 and stores no account, and another address registers."
ip=$(address)
from "$ip" 201 --json "$(register_body $R-c@example.test)" POST /authentication/register > /dev/null
for _ in {1..19}; do from "$ip" 409 --json "$(register_body $R-c@example.test)" POST /authentication/register > /dev/null; done
from "$ip" 429 --json "$(register_body $R-d@example.test)" POST /authentication/register > "$EVIDENCE/register-429.json"
test "$(db "select count(*) from skp_user where email = '$R-d@example.test'")" = 0
from "$(address)" 201 --json "$(register_body $R-d@example.test)" POST /authentication/register > /dev/null

step "Limit password resets" "One address asks for 20 resets of an unknown email and gets 200; the 21st gets 429, and another address still gets 200."
ip=$(address)
for _ in {1..20}; do from "$ip" 200 --json "$R-nobody@example.test" POST /authentication/forgot > /dev/null; done
from "$ip" 429 --json "$R-nobody@example.test" POST /authentication/forgot > "$EVIDENCE/forgot-429.json"
from "$(address)" 200 --json "$R-nobody@example.test" POST /authentication/forgot > /dev/null

step "Limit reset emails" "Seven reset requests for one account from seven addresses all get 200, five emails arrive, and the token stored with the fifth is kept."
reset_mails() { curl -sS --max-time 10 -G "$SKIPPIT_MAIL_UI_URL/api/v1/search" --data-urlencode "query=to:\"$b\" subject:\"Forgot Password\"" | jq .messages_count; }
five_mails() { test "$(reset_mails)" = 5; }
for _ in {1..5}; do from "$(address)" 200 --json "$b" POST /authentication/forgot > /dev/null; done
wait_for 20 five_mails
token=$(db "select forgot_password_token from skp_user where email = '$b'")
for _ in 1 2; do from "$(address)" 200 --json "$b" POST /authentication/forgot > /dev/null; done
test -n "$token"
test "$(db "select forgot_password_token from skp_user where email = '$b'")" = "$token"
five_mails

step "Limit newsletter sign-ups" "One address signs up once and repeats the unconfirmed sign-up 19 times, each answered 200 with the same id; its next sign-up gets 429 and stores nothing, and another address signs up."
ip=$(address)
newsletter() { from "$1" "$2" --json "{\"email\":\"$R-$3@example.test\",\"crewTypes\":[\"OTHER\"]}" POST /api/newsletter; }
first=$(newsletter "$ip" 200 n1)
for _ in {1..19}; do test "$(newsletter "$ip" 200 n1)" = "$first"; done
newsletter "$ip" 429 n2 > "$EVIDENCE/newsletter-429.json"
test "$(db "select count(*) from skp_newsletter where email = '$R-n2@example.test'")" = 0
newsletter "$(address)" 200 n2 > /dev/null
