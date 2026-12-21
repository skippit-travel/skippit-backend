# The Braintree fake serves the browser Drop-in: a client token whose configuration and card tokenization answer on a Braintree host name over TLS, so a payment form can be driven against the local stack.
# shares: marketplace: reads the site-wide pricing and payment settings
# touches: local-stack/stubs/braintree/server.py local-stack/stubs/braintree/Dockerfile local-stack/compose.yaml local-stack/stack.json
# covers: GET /api/payments/braintree/client_token, POST /api/payments/braintree/checkout
# expects: the client token names the configuration on https://stub.braintreegateway.com at the stub's client API port (server.py: client_token, CLIENT_API_URL) -> Client token
# expects: the configuration gives the Drop-in its client API and analytics on that host, Braintree's assets, the card types and the CVV challenge, with PayPal and 3-D Secure off, over TLS (server.py: configuration, do_GET, tls, get_request, setup) -> Configuration
# expects: the client API answers a browser's preflight, and its replies allow any origin (server.py: do_OPTIONS, reply) -> Configuration
# expects: tokenizing a card answers a card nonce with the card's type and last digits, the decline test card a declined nonce, and the fake lists the cards it tokenized (server.py: tokenize, DECLINED_CARD) -> Tokenize cards
# expects: a checkout with the card nonce pays the booking's total (the fixture yacht skips approval, so it settles at once), and one with the declined nonce answers 402 (server.py: do_POST) -> Pay with the nonces

prefix=verify-payment-braintree-dropin
cleanup() {
  local yachts
  db "delete from skp_booking where user_fk in (select id from skp_user where email like '$prefix-%')" > /dev/null || true
  yachts=$(yacht named "$prefix-yacht")
  [[ -z "$yachts" ]] || search-product --delete $yachts || true
}

cleanup
customer=$prefix-cu
account $customer user > /dev/null
host=stub.braintreegateway.com
client_api() { curl -sfk --resolve "$host:$BRAINTREE_STUB_CLIENT_API_PORT:127.0.0.1" "$@"; }
yacht=$(search-product yacht $prefix-yacht --days 2027-06-01..2027-06-30:100 --instant)
create() { api --as $customer --expect 201 --json "{\"product\":$yacht,\"from\":\"$1\",\"to\":\"$2\",\"guests\":2,\"quote\":\"$(yacht quote $customer $yacht "$1" "$2" 2)\"}" POST /api/bookings | jq -r .bookingId; }
tokenize() {
  client_api -X POST -H 'Content-Type: application/json' "$api_url/v1/payment_methods/credit_cards" \
    --data "{\"creditCard\":{\"number\":\"$1\",\"expirationDate\":\"12/30\",\"cvv\":\"123\",\"cardholderName\":\"Ann Lee\"}}"
}

step "Client token" "A signed-in user's client token names the fake's configuration on the Braintree host name at the client API port."
token=$(api --as $customer GET /api/payments/braintree/client_token | base64 -d | tee "$EVIDENCE/client-token.json")
config_url=$(jq -er .configUrl <<< "$token")
[[ $config_url == "https://$host:$BRAINTREE_STUB_CLIENT_API_PORT/merchants/"*"/client_api/v1/configuration" ]]

step "Configuration" "The configuration answers over TLS on that host, with the client API and analytics there, Braintree's assets, the card types and the CVV challenge; a preflight answers 204 and replies allow any origin."
headers=$(client_api -D - -o "$EVIDENCE/configuration.json" -H 'Origin: http://localhost:3000' "$config_url")
grep -qi '^access-control-allow-origin: \*' <<< "$headers"
api_url=$(jq -er .clientApiUrl "$EVIDENCE/configuration.json")
jq -e --arg base "https://$host:$BRAINTREE_STUB_CLIENT_API_PORT" '
  (.clientApiUrl | startswith($base + "/merchants/")) and .analytics.url == $base + "/analytics" and .assetsUrl == "https://assets.braintreegateway.com"
  and .challenges == ["cvv"] and (.creditCards.supportedCardTypes | index("Visa") != null) and .paypalEnabled == false and .threeDSecureEnabled == false' \
  "$EVIDENCE/configuration.json" > /dev/null
test "$(client_api -o /dev/null -w '%{http_code}' -X OPTIONS -H 'Origin: http://localhost:3000' -H 'Access-Control-Request-Method: POST' "$api_url/v1/payment_methods/credit_cards")" = 204

step "Tokenize cards" "Tokenizing a Visa card answers a card nonce with its type and last digits, the decline test card a declined nonce, and the fake lists both cards."
good=$(tokenize 4111111111111111 | tee "$EVIDENCE/tokenized.json" | jq -er '.creditCards[0] | select(.details.cardType == "Visa" and .details.lastFour == "1111") | .nonce')
declined=$(tokenize 4000111111111115 | jq -er .creditCards[0].nonce)
[[ $good == stub-card-nonce-* && $declined == stub-declined-nonce-* ]]
curl -sf "localhost:$BRAINTREE_STUB_PORT/cards" | jq -e --arg g "$good" --arg d "$declined" \
  'any(.[]; .nonce == $g and .lastFour == "1111" and .cardholderName == "Ann Lee") and any(.[]; .nonce == $d and .lastFour == "1115")' > /dev/null

step "Pay with the nonces" "Checkout with the card nonce pays the booking's total; checkout with the declined nonce answers 402 and stores no transaction."
paid=$(create 2027-06-10 2027-06-12)
declined_booking=$(create 2027-06-14 2027-06-16)
api --as $customer --expect 402 POST "/api/payments/braintree/checkout?bookingId=$declined_booking&nonce=$declined" > /dev/null
api --as $customer POST "/api/payments/braintree/checkout?bookingId=$paid&nonce=$good" > /dev/null
total=$(db "select total from skp_booking where id = $paid" | awk '{ printf "%.2f", $1 / 100 }')
curl -sf "localhost:$BRAINTREE_STUB_PORT/sales" | tee "$EVIDENCE/sales.json" | jq -e --arg n "$good" --arg t "$total" --arg b "$paid" \
  '[.[] | select(.nonce == $n)] == [{nonce: $n, amount: $t, orderId: $b}]' > /dev/null
test "$(db "select coalesce(braintree_id, '') || ' ' || payment_status from skp_booking where id = $paid")" = "stubtx01 PAYMENT_CONFIRMED"
test "$(db "select coalesce(braintree_id, 'none') from skp_booking where id = $declined_booking")" = none
