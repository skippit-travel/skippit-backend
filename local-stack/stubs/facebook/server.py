import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlsplit

from idtoken import Signer

PROFILE = {
    "id": "200000000000001",
    "email": "facebook.user@example.test",
    "first_name": "Fiona",
    "last_name": "Facebook",
}
NO_PROFILE_TOKEN = "stub-facebook-no-profile"
NO_EMAIL_TOKEN = "stub-facebook-no-email"
SIGNER = Signer("stub-facebook", {
    "iss": "https://www.facebook.com",
    "aud": "924575568367239",
    "sub": PROFILE["id"],
    "email": PROFILE["email"],
    "given_name": PROFILE["first_name"],
    "family_name": PROFILE["last_name"],
})


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        url = urlsplit(self.path)
        if url.path == "/health":
            return self.reply(200, {"status": "OK"})
        if url.path == "/.well-known/oauth/openid/jwks/":
            return self.reply(200, SIGNER.jwks())
        if url.path == "/me":
            query = parse_qs(url.query)
            if "access_token" not in query and not self.headers.get("Authorization", "").startswith("Bearer "):
                return self.reply(400, {"error": {"message": "An active access token must be used", "type": "OAuthException", "code": 2500}})
            token = query.get("access_token", [self.headers.get("Authorization", "").removeprefix("Bearer ")])[0]
            if token == NO_PROFILE_TOKEN:
                return self.reply(200, {})
            profile = {key: value for key, value in PROFILE.items() if not (token == NO_EMAIL_TOKEN and key == "email")}
            fields = query.get("fields", ["id"])[0].split(",")
            return self.reply(200, {field: profile[field] for field in fields if field in profile})
        self.reply(404, {"error": {"message": "Unknown path", "type": "OAuthException", "code": 803}})

    def do_POST(self):
        body = self.rfile.read(int(self.headers.get("Content-Length", 0))).decode()
        if urlsplit(self.path).path == "/stub/id-token":
            return self.reply(200, {"idToken": SIGNER.mint(json.loads(body or "{}"))})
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
