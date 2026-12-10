import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, urlencode, urlsplit

from idtoken import Signer

PROFILE = {
    "id": "100000000000000000001",
    "email": "google.user@example.test",
    "verified_email": True,
    "name": "Gina Google",
    "given_name": "Gina",
    "family_name": "Google",
}
REFUSED_CODE = "stub-google-refused"
SIGNER = Signer("stub-google", {
    "iss": "https://accounts.google.com",
    "aud": "skippit-dev-ios",
    "sub": PROFILE["id"],
    "email": PROFILE["email"],
    "email_verified": True,
    "given_name": PROFILE["given_name"],
    "family_name": PROFILE["family_name"],
})


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        url = urlsplit(self.path)
        if url.path == "/health":
            return self.reply(200, {"status": "OK"})
        if url.path == "/o/oauth2/v2/auth":
            query = parse_qs(url.query)
            redirect = query["redirect_uri"][0]
            params = {"code": "stub-google-code", **({"state": query["state"][0]} if "state" in query else {})}
            self.send_response(302)
            self.send_header("Location", f"{redirect}?{urlencode(params)}")
            self.send_header("Content-Length", "0")
            return self.end_headers()
        if url.path == "/oauth2/v3/certs":
            return self.reply(200, SIGNER.jwks())
        if url.path == "/oauth2/v2/userinfo":
            authorization = self.headers.get("Authorization", "")
            if not authorization.startswith("Bearer ") or authorization == f"Bearer {REFUSED_CODE}":
                return self.reply(401, {"error": {"code": 401, "message": "Invalid access token"}})
            return self.reply(200, PROFILE)
        self.reply(404, {"error": "not_found"})

    def do_POST(self):
        body = self.rfile.read(int(self.headers.get("Content-Length", 0))).decode()
        if urlsplit(self.path).path == "/stub/id-token":
            return self.reply(200, {"idToken": SIGNER.mint(json.loads(body or "{}"))})
        form = parse_qs(body)
        if urlsplit(self.path).path == "/token":
            refused = form.get("code") == [REFUSED_CODE]
            return self.reply(200, {
                "access_token": REFUSED_CODE if refused else "stub-google-access-token",
                "token_type": "Bearer",
                "expires_in": 3599,
                "scope": "profile email",
            })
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
