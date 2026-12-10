import base64
import hashlib
import json
import math
import secrets
import time

SHA256_DIGEST_INFO = bytes.fromhex("3031300d060960864801650304020105000420")
SMALL_PRIMES = [p for p in range(3, 2000) if all(p % d for d in range(2, int(p ** 0.5) + 1))]


def b64url(data):
    return base64.urlsafe_b64encode(data).rstrip(b"=").decode()


def int_b64url(number):
    return b64url(number.to_bytes((number.bit_length() + 7) // 8, "big"))


def probably_prime(n):
    if any(n % p == 0 for p in SMALL_PRIMES):
        return False
    d, r = n - 1, 0
    while d % 2 == 0:
        d, r = d // 2, r + 1
    for _ in range(40):
        x = pow(secrets.randbelow(n - 3) + 2, d, n)
        if x in (1, n - 1):
            continue
        for _ in range(r - 1):
            x = pow(x, 2, n)
            if x == n - 1:
                break
        else:
            return False
    return True


def prime(bits):
    while True:
        candidate = secrets.randbits(bits) | (3 << (bits - 2)) | 1
        if probably_prime(candidate):
            return candidate


# plain Python RSA, so the stub images need no packages from PyPI
class Signer:

    def __init__(self, kid, defaults):
        e = 65537
        while True:
            p, q = prime(1024), prime(1024)
            phi = (p - 1) * (q - 1)
            if p != q and math.gcd(e, phi) == 1:
                break
        self.n, self.e, self.d, self.kid, self.defaults = p * q, e, pow(e, -1, phi), kid, defaults

    def jwks(self):
        return {"keys": [{"kty": "RSA", "alg": "RS256", "use": "sig", "kid": self.kid, "n": int_b64url(self.n), "e": int_b64url(self.e)}]}

    def mint(self, overrides):
        now = int(time.time())
        claims = {**self.defaults, "iat": now, "exp": now + 600, **overrides}
        header = {"alg": "RS256", "kid": self.kid, "typ": "JWT"}
        signing_input = f"{b64url(json.dumps(header).encode())}.{b64url(json.dumps(claims).encode())}"
        digest = SHA256_DIGEST_INFO + hashlib.sha256(signing_input.encode()).digest()
        size = (self.n.bit_length() + 7) // 8
        padded = b"\x00\x01" + b"\xff" * (size - len(digest) - 3) + b"\x00" + digest
        signature = pow(int.from_bytes(padded, "big"), self.d, self.n).to_bytes(size, "big")
        return f"{signing_input}.{b64url(signature)}"
