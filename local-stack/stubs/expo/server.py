import json
import threading
import time
import uuid
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlsplit

UNREGISTERED = "stub-unregistered"
SLOW = "stub-slow"
FAILING = "stub-error"
SLOW_SECONDS = 8
sent = []
lock = threading.Lock()


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        path = urlsplit(self.path).path
        if path == "/health":
            return self.reply(200, {"status": "OK"})
        if path == "/stub/sent":
            with lock:
                return self.reply(200, list(sent))
        self.reply(404, {"error": "not_found"})

    def do_POST(self):
        path = urlsplit(self.path).path
        body = self.read_body()
        if path == "/stub/reset":
            with lock:
                sent.clear()
            return self.reply(200, {"status": "OK"})
        if path == "/--/api/v2/push/send":
            payload = json.loads(body or b"[]")
            messages = payload if isinstance(payload, list) else [payload]
            authorization = self.headers.get("Authorization")
            with lock:
                sent.extend({"authorization": authorization, "message": message} for message in messages)
            recipients = " ".join(str(message.get("to")) for message in messages)
            if FAILING in recipients:
                return self.reply(500, {"errors": [{"code": "INTERNAL_SERVER_ERROR", "message": "stub failure"}]})
            if SLOW in recipients:
                time.sleep(SLOW_SECONDS)
            return self.reply(200, {"data": [ticket(message) for message in messages]})
        self.reply(404, {"error": "not_found"})

    def read_body(self):
        if self.headers.get("Transfer-Encoding", "").lower() != "chunked":
            return self.rfile.read(int(self.headers.get("Content-Length", 0)))
        chunks = []
        while size := int(self.rfile.readline().split(b";")[0], 16):
            chunks.append(self.rfile.read(size))
            self.rfile.readline()
        self.rfile.readline()
        return b"".join(chunks)

    def reply(self, status, body):
        data = json.dumps(body).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


def ticket(message):
    if UNREGISTERED in str(message.get("to")):
        return {
            "status": "error",
            "message": f"\"{message.get('to')}\" is not a registered push notification recipient",
            "details": {"error": "DeviceNotRegistered"},
        }
    return {"status": "ok", "id": str(uuid.uuid4())}


class Server(ThreadingHTTPServer):
    request_queue_size = 128


Server(("", 8080), Handler).serve_forever()
