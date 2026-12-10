import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import urlsplit

from idtoken import Signer

SIGNER = Signer("stub-apple", {
    "iss": "https://appleid.apple.com",
    "aud": "gr.skippit.app.dev",
    "sub": "000001.stubapple.0001",
    "email": "apple.user@privaterelay.appleid.com",
    "email_verified": "true",
    "is_private_email": "true",
})


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        path = urlsplit(self.path).path
        if path == "/health":
            return self.reply(200, {"status": "OK"})
        if path == "/auth/keys":
            return self.reply(200, SIGNER.jwks())
        self.reply(404, {"error": "not_found"})

    def do_POST(self):
        body = self.rfile.read(int(self.headers.get("Content-Length", 0))).decode()
        if urlsplit(self.path).path == "/stub/id-token":
            return self.reply(200, {"idToken": SIGNER.mint(json.loads(body or "{}"))})
        self.reply(404, {"error": "not_found"})

    def reply(self, status, body):
        data = json.dumps(body).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


class Server(ThreadingHTTPServer):
    request_queue_size = 128


Server(("", 8080), Handler).serve_forever()
