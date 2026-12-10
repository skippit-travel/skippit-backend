import json
import re
import threading
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

TRANSACTION_ID = "stubtx01"
SALE = re.compile(r"/merchants/[^/]+/transactions")
SETTLE = re.compile(r"/merchants/[^/]+/transactions/([^/]+)/submit_for_settlement")
VOID = re.compile(r"/merchants/[^/]+/transactions/([^/]+)/void")
CLIENT_TOKEN = re.compile(r"/merchants/[^/]+/client_token")
DECLINED_NONCE = b"stub-declined-nonce"
FAILING_TRANSACTION_ID = "stubfail"
AMOUNT = re.compile(rb"<amount>([^<]*)</amount>")
NONCE = re.compile(rb"<paymentMethodNonce>([^<]*)</paymentMethodNonce>")
ORDER_ID = re.compile(rb"<orderId>([^<]*)</orderId>")
HELD_NONCE = "stub-held-"
COMMIT_FAIL_NONCE = "stub-commitfail-"
COMMIT_FAIL_TRANSACTION_ID = "stubcommitfail"
RELEASE = re.compile(r"/release/([^/]+)")
sales = []
voids = []
sales_lock = threading.Lock()
holds = {}


def hold(nonce):
    with sales_lock:
        return holds.setdefault(nonce, threading.Event())
DECLINED = """<?xml version="1.0" encoding="UTF-8"?>
<api-error-response>
  <errors><errors type="array"/></errors>
  <params/>
  <message>Declined</message>
</api-error-response>
"""


def field(pattern, request):
    match = pattern.search(request)
    return match.group(1).decode() if match else ""


def transaction(transaction_id, status, amount="10.00"):
    return f"""<?xml version="1.0" encoding="UTF-8"?>
<transaction>
  <id>{transaction_id}</id>
  <status>{status}</status>
  <type>sale</type>
  <amount>{amount}</amount>
  <currency-iso-code>EUR</currency-iso-code>
  <processor-response-code>1000</processor-response-code>
  <processor-response-text>Approved</processor-response-text>
  <created-at type="datetime">2027-01-01T12:00:00Z</created-at>
  <updated-at type="datetime">2027-01-01T12:00:00Z</updated-at>
  <disbursement-details>
    <funds-held type="boolean">false</funds-held>
    <success type="boolean" nil="true"/>
  </disbursement-details>
</transaction>
"""


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        if self.path == "/health":
            return self.reply(200, "<ok/>")
        if self.path == "/sales":
            with sales_lock:
                return self.reply(200, json.dumps(sales), "application/json")
        if self.path == "/voids":
            with sales_lock:
                return self.reply(200, json.dumps(voids), "application/json")
        self.reply(404, "<not-found/>")

    def do_POST(self):
        request = self.rfile.read(int(self.headers.get("Content-Length", 0)))
        release = RELEASE.fullmatch(self.path)
        if release:
            hold(release.group(1)).set()
            return self.reply(200, "<released/>")
        if CLIENT_TOKEN.fullmatch(self.path):
            return self.reply(201, '<?xml version="1.0" encoding="UTF-8"?>\n<client-token><value>stub-client-token</value></client-token>\n')
        if SALE.fullmatch(self.path):
            amount = field(AMOUNT, request)
            nonce = field(NONCE, request)
            with sales_lock:
                sales.append({"nonce": nonce, "amount": amount, "orderId": field(ORDER_ID, request)})
            if HELD_NONCE in nonce:
                hold(nonce).wait(20)
            if DECLINED_NONCE in request:
                return self.reply(422, DECLINED)
            transaction_id = COMMIT_FAIL_TRANSACTION_ID if COMMIT_FAIL_NONCE in nonce else TRANSACTION_ID
            return self.reply(201, transaction(transaction_id, "authorized", amount))
        self.reply(404, "<not-found/>")

    def do_PUT(self):
        self.rfile.read(int(self.headers.get("Content-Length", 0)))
        void = VOID.fullmatch(self.path)
        if void:
            with sales_lock:
                voids.append(void.group(1))
            return self.reply(200, transaction(void.group(1), "voided"))
        settle = SETTLE.fullmatch(self.path)
        if settle and settle.group(1) == FAILING_TRANSACTION_ID:
            return self.reply(422, DECLINED)
        if settle:
            return self.reply(200, transaction(settle.group(1), "submitted_for_settlement"))
        self.reply(404, "<not-found/>")

    def reply(self, status, body, content_type="application/xml"):
        data = body.encode()
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


class Server(ThreadingHTTPServer):
    request_queue_size = 128


Server(("", 8080), Handler).serve_forever()
