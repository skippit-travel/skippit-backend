import base64
import json
import os
import re
import ssl
import threading
from datetime import datetime, timezone
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlsplit

TRANSACTION_ID = "stubtx01"
SALE = re.compile(r"/merchants/[^/]+/transactions")
SETTLE = re.compile(r"/merchants/[^/]+/transactions/([^/]+)/submit_for_settlement")
VOID = re.compile(r"/merchants/[^/]+/transactions/([^/]+)/void")
FIND = re.compile(r"/merchants/[^/]+/transactions/([^/]+)")
REFUND_PAYMENT = re.compile(r"/merchants/[^/]+/transactions/([^/]+)/refund")
SEARCH_IDS = re.compile(r"/merchants/[^/]+/transactions/advanced_search_ids")
SEARCH = re.compile(r"/merchants/[^/]+/transactions/advanced_search")
REFUND = re.compile(r"/refund/([^/]+)")
SEARCHED_ORDER_ID = re.compile(rb"<order_id><is>([^<]*)</is></order_id>")
CHOSEN_ID = re.compile(rb"stub-tx-([A-Za-z0-9-]+)")
SUBMIT_FOR_SETTLEMENT = re.compile(rb"<submitForSettlement>true</submitForSettlement>")
CLIENT_TOKEN = re.compile(r"/merchants/([^/]+)/client_token")
DECLINED_NONCE = b"stub-declined-nonce"
FAILING_TRANSACTION_ID = "stubfail"
UNSETTLED_TRANSACTION_ID = "stubnosettle"
FLAKY_TRANSACTION_ID = "stubflaky"
LOST_SETTLE_TRANSACTION_ID = "stublostsettle"
HELD_SETTLE_TRANSACTION_ID = "stubheldsettle"
AMOUNT = re.compile(rb"<amount>([^<]*)</amount>")
NONCE = re.compile(rb"<paymentMethodNonce>([^<]*)</paymentMethodNonce>")
ORDER_ID = re.compile(rb"<orderId>([^<]*)</orderId>")
HELD_NONCE = "stub-held-"
COMMIT_FAIL_NONCE = "stub-commitfail-"
COMMIT_FAIL_TRANSACTION_ID = "stubcommitfail"
LOST_NONCE = "stub-lost-"
PROCESSING_NONCE = "stub-lost-processing-"
SETTLED = re.compile(r"/settled/([^/]+)")
SETTLEMENT_DECLINED = re.compile(r"/declined/([^/]+)")
RELEASE = re.compile(r"/release/([^/]+)")
CONFIGURATION = re.compile(r"/merchants/([^/]+)/client_api/v1/configuration")
TOKENIZE_CARD = re.compile(r"/merchants/[^/]+/client_api/v1/payment_methods/credit_cards")
CLIENT_API_URL = os.environ.get("CLIENT_API_URL", "https://stub.braintreegateway.com:8443")
DECLINED_CARD = "4000111111111115"
CARD_TYPES = {"3": "American Express", "4": "Visa", "5": "MasterCard", "6": "Discover"}
sales = []
cards = []
settles = []
flaky_settles = set()
voids = []
refunds = []
transactions = []
sales_lock = threading.Lock()
holds = {}


def hold(nonce):
    with sales_lock:
        return holds.setdefault(nonce, threading.Event())
XML = '<?xml version="1.0" encoding="UTF-8"?>\n'
DECLINED = XML + """<api-error-response>
  <errors><errors type="array"/></errors>
  <params/>
  <message>Declined</message>
</api-error-response>
"""


def client_token(merchant_id):
    token = {
        "version": 2,
        "authorizationFingerprint": "stub-authorization-fingerprint",
        "configUrl": f"{CLIENT_API_URL}/merchants/{merchant_id}/client_api/v1/configuration",
        "environment": "sandbox",
        "merchantId": merchant_id,
    }
    return base64.b64encode(json.dumps(token).encode()).decode()


def configuration(merchant_id):
    return {
        "environment": "sandbox",
        "merchantId": merchant_id,
        "clientApiUrl": f"{CLIENT_API_URL}/merchants/{merchant_id}/client_api",
        "assetsUrl": "https://assets.braintreegateway.com",
        "analytics": {"url": f"{CLIENT_API_URL}/analytics"},
        "challenges": ["cvv"],
        "creditCards": {"supportedCardTypes": list(CARD_TYPES.values())},
        "paypalEnabled": False,
        "threeDSecureEnabled": False,
    }


def tokenize(request):
    card = json.loads(request or b"{}").get("creditCard", {})
    number = re.sub(r"\D", "", card.get("number", ""))
    with sales_lock:
        nonce = f"{'stub-declined-nonce' if number == DECLINED_CARD else 'stub-card-nonce'}-{len(cards) + 1}"
        cards.append({"nonce": nonce, "lastFour": number[-4:], "cardholderName": card.get("cardholderName", "")})
    return {"creditCards": [{
        "type": "CreditCard",
        "nonce": nonce,
        "description": f"ending in {number[-2:]}",
        "consumed": False,
        "details": {"cardType": CARD_TYPES.get(number[:1], "Unknown"), "lastTwo": number[-2:], "lastFour": number[-4:], "bin": number[:6]},
        "binData": {},
    }]}


def field(pattern, request):
    match = pattern.search(request)
    return match.group(1).decode() if match else ""


def record(transaction_id, order_id, status, amount):
    sale = {"id": transaction_id, "orderId": order_id, "status": status, "amount": amount, "refundIds": [],
            "createdAt": datetime.now(timezone.utc).strftime("%Y-%m-%dT%H:%M:%SZ")}
    with sales_lock:
        transactions.append(sale)
    return sale


def update(transaction_id, **changes):
    with sales_lock:
        for sale in transactions:
            if sale["id"] == transaction_id:
                sale.update(changes)


def refund_sale(transaction_id, amount):
    sale = found(transaction_id)
    if not sale:
        return
    refund_id = f"{transaction_id}r{len(sale['refundIds']) + 1}"
    record(refund_id, "", "submitted_for_settlement", amount or sale["amount"])
    update(transaction_id, refundIds=[*sale["refundIds"], refund_id])


def found(transaction_id):
    with sales_lock:
        return next((dict(sale) for sale in transactions if sale["id"] == transaction_id), None)


def searched(request):
    order_id = field(SEARCHED_ORDER_ID, request)
    with sales_lock:
        return [dict(sale) for sale in transactions if sale["orderId"] == order_id]


def search_ids(request):
    ids = "".join(f"<item>{sale['id']}</item>" for sale in searched(request))
    return XML + f'<search-results><page-size type="integer">50</page-size><ids type="array">{ids}</ids></search-results>'


def search(request):
    return XML + f"<credit-card-transactions>{''.join(map(transaction, searched(request)))}</credit-card-transactions>"


def transaction(sale):
    refund_ids = "".join(f"<item>{refund_id}</item>" for refund_id in sale.get("refundIds", []))
    created_at = sale.get("createdAt", "2027-01-01T12:00:00Z")
    return f"""<transaction>
  <id>{sale["id"]}</id>
  <status>{sale["status"]}</status>
  <type>sale</type>
  <amount>{sale.get("amount", "10.00")}</amount>
  <currency-iso-code>EUR</currency-iso-code>
  <order-id>{sale.get("orderId", "")}</order-id>
  <refund-ids type="array">{refund_ids}</refund-ids>
  <processor-response-code>1000</processor-response-code>
  <processor-response-text>Approved</processor-response-text>
  <created-at type="datetime">{created_at}</created-at>
  <updated-at type="datetime">{created_at}</updated-at>
  <disbursement-details>
    <funds-held type="boolean">false</funds-held>
    <success type="boolean" nil="true"/>
  </disbursement-details>
</transaction>
"""


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def setup(self):
        if isinstance(self.request, ssl.SSLSocket):
            self.request.do_handshake()
        super().setup()

    def do_OPTIONS(self):
        self.reply(204, "")

    def do_GET(self):
        configuration_path = CONFIGURATION.fullmatch(urlsplit(self.path).path)
        if configuration_path:
            return self.reply(200, json.dumps(configuration(configuration_path.group(1))), "application/json")
        if self.path == "/cards":
            with sales_lock:
                return self.reply(200, json.dumps(cards), "application/json")
        if self.path == "/health":
            return self.reply(200, "<ok/>")
        if self.path == "/sales":
            with sales_lock:
                return self.reply(200, json.dumps(sales), "application/json")
        if self.path == "/settles":
            with sales_lock:
                return self.reply(200, json.dumps(settles), "application/json")
        if self.path == "/transactions":
            with sales_lock:
                return self.reply(200, json.dumps(transactions), "application/json")
        if self.path == "/voids":
            with sales_lock:
                return self.reply(200, json.dumps(voids), "application/json")
        if self.path == "/refunds":
            with sales_lock:
                return self.reply(200, json.dumps(refunds), "application/json")
        find = FIND.fullmatch(self.path)
        sale = find and found(find.group(1))
        if sale:
            return self.reply(200, XML + transaction(sale))
        self.reply(404, "<not-found/>")

    def do_POST(self):
        request = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        release = RELEASE.fullmatch(self.path)
        if release:
            hold(release.group(1)).set()
            return self.reply(200, "<released/>")
        refund = REFUND.fullmatch(self.path)
        if refund:
            refund_sale(refund.group(1), field(AMOUNT, request))
            return self.reply(200, "<refunded/>")
        settled = SETTLED.fullmatch(self.path)
        if settled:
            update(settled.group(1), status="settled")
            return self.reply(200, "<settled/>")
        settlement_declined = SETTLEMENT_DECLINED.fullmatch(self.path)
        if settlement_declined:
            update(settlement_declined.group(1), status="settlement_declined")
            return self.reply(200, "<declined/>")
        refund_payment = REFUND_PAYMENT.fullmatch(self.path)
        if refund_payment:
            transaction_id = refund_payment.group(1)
            with sales_lock:
                refunds.append({"id": transaction_id, "amount": field(AMOUNT, request)})
            if transaction_id.startswith(FAILING_TRANSACTION_ID):
                return self.reply(422, DECLINED)
            refund_sale(transaction_id, field(AMOUNT, request))
            return self.reply(201, XML + transaction({"id": f"{transaction_id}r", "status": "submitted_for_settlement"}))
        if SEARCH_IDS.fullmatch(self.path):
            return self.reply(200, search_ids(request))
        if SEARCH.fullmatch(self.path):
            return self.reply(200, search(request))
        client_token_path = CLIENT_TOKEN.fullmatch(self.path)
        if client_token_path:
            value = client_token(client_token_path.group(1))
            return self.reply(201, f'<?xml version="1.0" encoding="UTF-8"?>\n<client-token><value>{value}</value></client-token>\n')
        if self.path == "/analytics":
            return self.reply(200, "{}", "application/json")
        if TOKENIZE_CARD.fullmatch(urlsplit(self.path).path):
            return self.reply(201, json.dumps(tokenize(request)), "application/json")
        if SALE.fullmatch(self.path):
            amount = field(AMOUNT, request)
            nonce = field(NONCE, request)
            with sales_lock:
                sales.append({"nonce": nonce, "amount": amount, "orderId": field(ORDER_ID, request)})
            if HELD_NONCE in nonce:
                hold(nonce).wait(20)
            if DECLINED_NONCE in request:
                return self.reply(422, DECLINED)
            chosen = CHOSEN_ID.search(request)
            transaction_id = COMMIT_FAIL_TRANSACTION_ID if COMMIT_FAIL_NONCE in nonce else chosen.group(1).decode() if chosen else TRANSACTION_ID
            status = "submitted_for_settlement" if SUBMIT_FOR_SETTLEMENT.search(request) else "authorized"
            if PROCESSING_NONCE in nonce:
                status = "authorizing"
            sale = record(transaction_id, field(ORDER_ID, request), status, amount)
            if LOST_NONCE in nonce:
                return self.reply(504, "")
            return self.reply(201, XML + transaction(sale))
        self.reply(404, "<not-found/>")

    def do_PUT(self):
        self.rfile.read(int(self.headers.get("Content-Length", 0)))
        settle = SETTLE.fullmatch(self.path)
        void = VOID.fullmatch(self.path)
        target = settle or void
        if not target:
            return self.reply(404, "<not-found/>")
        transaction_id = target.group(1)
        with sales_lock:
            (settles if settle else voids).append(transaction_id)
        if transaction_id.startswith(FAILING_TRANSACTION_ID) or settle and transaction_id.startswith(UNSETTLED_TRANSACTION_ID):
            return self.reply(422, DECLINED)
        if settle and transaction_id.startswith(HELD_SETTLE_TRANSACTION_ID):
            hold(transaction_id).wait(20)
        if settle and transaction_id.startswith(FLAKY_TRANSACTION_ID) and transaction_id not in flaky_settles:
            flaky_settles.add(transaction_id)
            return self.reply(500, "")
        status = "submitted_for_settlement" if settle else "voided"
        update(transaction_id, status=status)
        if settle and transaction_id.startswith(LOST_SETTLE_TRANSACTION_ID):
            return self.reply(500, "")
        self.reply(200, XML + transaction({"id": transaction_id, "status": status}))

    def reply(self, status, body, content_type="application/xml"):
        data = body.encode()
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Access-Control-Allow-Origin", "*")
        self.send_header("Access-Control-Allow-Methods", "GET, POST, OPTIONS")
        self.send_header("Access-Control-Allow-Headers", self.headers.get("Access-Control-Request-Headers", "*"))
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


class Server(ThreadingHTTPServer):
    request_queue_size = 128


class TlsServer(Server):
    tls = ssl.SSLContext(ssl.PROTOCOL_TLS_SERVER)
    tls.load_cert_chain("/stub/cert.pem", "/stub/key.pem")

    def get_request(self):
        connection, address = super().get_request()
        return self.tls.wrap_socket(connection, server_side=True, do_handshake_on_connect=False), address


threading.Thread(target=TlsServer(("", 8443), Handler).serve_forever, daemon=True).start()
Server(("", 8080), Handler).serve_forever()
