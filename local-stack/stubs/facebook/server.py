import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlsplit

PROFILE = {
    "id": "200000000000001",
    "email": "facebook.user@example.test",
    "first_name": "Fiona",
    "last_name": "Facebook",
}


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        url = urlsplit(self.path)
        if url.path == "/health":
            return self.reply(200, {"status": "OK"})
        if url.path == "/me":
            query = parse_qs(url.query)
            if "access_token" not in query and not self.headers.get("Authorization", "").startswith("Bearer "):
                return self.reply(400, {"error": {"message": "An active access token must be used", "type": "OAuthException", "code": 2500}})
            fields = query.get("fields", ["id"])[0].split(",")
            return self.reply(200, {field: PROFILE[field] for field in fields if field in PROFILE})
        self.reply(404, {"error": {"message": "Unknown path", "type": "OAuthException", "code": 803}})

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
