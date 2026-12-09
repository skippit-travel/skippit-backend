import base64
import json
import re
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer
from urllib.parse import parse_qs, unquote, urlencode, urlsplit

PROFILE = {"id": 300000000000000001, "id_str": "300000000000000001", "name": "Xavier Ex", "screen_name": "xavier_ex", "email": "x.user@example.test"}
CALLBACK = re.compile(r'oauth_callback="([^"]*)"')
VERIFIER = re.compile(r'oauth_verifier="([^"]*)"')
ACCESS_TOKEN = re.compile(r'oauth_token="([^"]*)"')
NO_PROFILE = "stub-x-no-profile"
NO_EMAIL = "stub-x-no-email"


def encode_callback(callback):
    return base64.urlsafe_b64encode(callback.encode()).decode().rstrip("=")


def decode_callback(token):
    return base64.urlsafe_b64decode(token + "=" * (-len(token) % 4)).decode()


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        url = urlsplit(self.path)
        if url.path == "/health":
            return self.reply(200, "application/json", json.dumps({"status": "OK"}))
        if url.path == "/oauth/authorize":
            token = parse_qs(url.query)["oauth_token"][0]
            self.send_response(302)
            self.send_header("Location", f"{decode_callback(token)}?{urlencode({'oauth_token': token, 'oauth_verifier': 'stub-x-verifier'})}")
            self.send_header("Content-Length", "0")
            return self.end_headers()
        if url.path == "/1.1/account/verify_credentials.json":
            authorization = self.headers.get("Authorization", "")
            if not authorization.startswith("OAuth "):
                return self.reply(401, "application/json", json.dumps({"errors": [{"code": 215, "message": "Bad Authentication data."}]}))
            token = ACCESS_TOKEN.search(authorization)
            token = unquote(token.group(1)) if token else ""
            if token == NO_PROFILE:
                return self.reply(200, "application/json", json.dumps({}))
            profile = {key: value for key, value in PROFILE.items() if not (token == NO_EMAIL and key == "email")}
            return self.reply(200, "application/json", json.dumps(profile))
        self.reply(404, "application/json", json.dumps({"errors": [{"code": 34, "message": "Sorry, that page does not exist."}]}))

    def do_POST(self):
        self.rfile.read(int(self.headers.get("Content-Length", 0)))
        path = urlsplit(self.path).path
        if path == "/oauth/request_token":
            callback = CALLBACK.search(self.headers.get("Authorization", ""))
            token = encode_callback(unquote(callback.group(1)) if callback else "oob")
            return self.reply(200, "text/html", urlencode({"oauth_token": token, "oauth_token_secret": "stub-x-request-secret", "oauth_callback_confirmed": "true"}))
        if path == "/oauth/access_token":
            verifier = VERIFIER.search(self.headers.get("Authorization", ""))
            verifier = unquote(verifier.group(1)) if verifier else ""
            access_token = verifier if verifier in (NO_PROFILE, NO_EMAIL) else "stub-x-access-token"
            return self.reply(200, "text/html", urlencode({"oauth_token": access_token, "oauth_token_secret": "stub-x-access-secret", "user_id": PROFILE["id_str"], "screen_name": PROFILE["screen_name"]}))
        self.reply(404, "application/json", json.dumps({"errors": [{"code": 34, "message": "Sorry, that page does not exist."}]}))

    def reply(self, status, content_type, body):
        data = body.encode()
        self.send_response(status)
        self.send_header("Content-Type", content_type)
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


class Server(ThreadingHTTPServer):
    request_queue_size = 128


Server(("", 8080), Handler).serve_forever()
