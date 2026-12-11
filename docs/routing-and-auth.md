# Routing and authentication

The frontend is served from one canonical origin per environment
(`https://skippit.gr`, staging `https://stg.skippit.gr`). Spring is reached
either through that origin or at its own HTTPS address under the same domain
(for example `https://api.skippit.gr`). Frontend settings for each case are in
the frontend README.

**Allowed origins.** `skippit.security.cors.allowed-origins` lists exact
frontend origins, comma separated; chat uses the same list by default. New
deployments list only their canonical origin. `prod` and `stag` also keep their
historical aliases (`www`, `skippitravel.*`) until the edge redirects them.

**Refresh cookie.** The `refresh_token` cookie is HttpOnly with path `/`.

| Configuration | Domain | SameSite | Secure |
| --- | --- | --- | --- |
| Default (new deployments) | omitted (host-only) | Lax | true |
| `dev` (HTTP localhost) | omitted | Lax | false |
| `prod` | `skippit.gr` | omitted | true |
| `stag` | `stg.skippit.gr` | omitted | true |

`prod` and `stag` keep their current cookie; `Domain=skippit.gr` also reaches
`api.skippit.gr`, so it works with a separate API host too. Their env files must
not set `SKIPPIT_SECURITY_AUTHENTICATION_JWT_REFRESHTOKENCOOKIE_*`.

**Request protection.** Every `/authentication/**` request other than GET,
HEAD and OPTIONS needs `X-Skippit-Request: 1` and an allowed Origin (native
clients without cookies: see below). Anything else gets 403 before a cookie or
token changes. Command-line clients send both explicitly:

```bash
curl -i -X POST http://localhost:3000/authentication/token \
  -H 'Content-Type: application/json' -H 'X-Skippit-Request: 1' \
  -H 'Origin: http://localhost:3000' \
  -d '{"username":"user@example.test","password":"...","grant_type":"password","scope":"token"}'
```

**Native clients.** The mobile app sends `X-Skippit-Client: native` without an
`Origin` header and keeps the refresh token itself. A request with an `Origin`
header is always handled as a web request, even with the native header:
browsers always send `Origin` on writes and script cannot remove it, so script
on an allowed page can never get a refresh token in a response body. In native
mode:

- Every response that issues tokens (`/authentication/token`, every social
  login, register, confirm, and the personal settings name, email and password
  changes) returns it in the body as `refresh_token` and sets no cookie.
- `POST /authentication/refresh` reads `refresh_token` from the JSON body and
  never the cookie; without it the answer is 400 `REFRESH_TOKEN_NOT_PRESENT`.
- `POST /authentication/revoke` takes `{"refresh_token": "..."}` (400 without
  it), deletes that token and sets no cookie.
- The guard lets a native request without a `Cookie` header through without an
  Origin; `X-Skippit-Request: 1` is still required. A native request that sends
  a cookie needs an allowed Origin, which makes it a web request, so a native
  request never uses a cookie. Forgery needs the victim's cookies, so a request
  that neither sends nor receives cookies gains nothing from a browser session.
  The app therefore sends no cookies at all (for example `credentials: 'omit'`).
- Push devices: the app registers its Expo push token with `POST /api/push-devices`
  after every sign-in and after a password change (which deletes all the user's
  devices), and calls `DELETE /api/push-devices` before revoking on sign-out.

```bash
curl -i -X POST https://api.example.com/authentication/token \
  -H 'Content-Type: application/json' -H 'X-Skippit-Request: 1' -H 'X-Skippit-Client: native' \
  -d '{"username":"user@example.test","password":"...","grant_type":"password","scope":"token idtoken"}'
curl -i -X POST https://api.example.com/authentication/refresh \
  -H 'Content-Type: application/json' -H 'X-Skippit-Request: 1' -H 'X-Skippit-Client: native' \
  -d '{"grant_type":"refresh_token","scope":"token idtoken","refresh_token":"..."}'
```

`/api/**` accepts only the bearer token; the refresh cookie alone never
authenticates. Chat requires the bearer token in the STOMP CONNECT frame, and
users can subscribe only to their own conversations.

**Chat for native clients.** `/chat` (raw WebSocket and SockJS) accepts only
allowed origins. React Native's WebSocket sends an Origin built from the target
URL (for example `https://api.skippit.gr`), which `/chat` refuses with 403, so
the app connects to the raw STOMP endpoint `/chat/native`, which accepts any
Origin. That is safe because chat never uses cookies: the session is the bearer
token in CONNECT. The app sends `CONNECT` with `Authorization:Bearer <access
token>`, subscribes to `/topic/conversations/<id>/messages` and sends to
`/app/chat/<id>` with `{"content", "uuid"}`, as the web app does.

**Edge (reverse proxy) contract.** On a public backend address, forward only
`/api`, `/authentication`, `/oauth` and `/chat` and their `/...` sub-paths;
deny everything else, including `/actuator`, `/management`, `/v3/api-docs`,
`/swagger-ui` and `/error`. Keep Spring's own port private. Preserve paths,
queries, bodies, Origin, Referer, Cookie, Set-Cookie, Authorization, Timezone,
X-Skippit-Request and X-Skippit-Client. Set X-Forwarded-For to the visitor's address, or append it
as the last entry (see Rate limits). Support WebSocket upgrade on `/chat` and `/chat/native`
and unbuffered SockJS polling on `/chat`. Keep the total request body limit at 10 MiB (`client_max_body_size
10M`). Aliases should redirect with 301 to the canonical origin, preserving
path and query; social login started on an alias cannot return to it.
Spring ignores `Host`/`Forwarded` headers (`server.request.header.forwarded.strategy=none`);
links and callbacks always come from configuration.

**Rate limits.** Over a limit the answer is 429. Counts live in memory, so a restart clears them.

| Request | Limit |
| --- | --- |
| `POST /authentication/token` that fails | 20 in 15 minutes per address, 120 an hour per email |
| `POST /authentication/register` | 20 an hour per address |
| `POST /authentication/forgot` | 20 an hour per address; 5 emails an hour per user, and more requests still answer 200 |
| `POST /api/newsletter` | 20 an hour per address |

An IPv6 address counts by its /56, the network a home usually gets. Someone with many addresses
can still use up the limit of another person's email; a password reset clears it. Behind a proxy
every connection comes from the proxy, so `skippit.security.client-address-header` names the
header with the visitor's address (`X-Forwarded-For` in `yeet/compose.yml`). Only its last entry
counts, which the proxy wrote: a visitor cannot forge it. Set it only where the proxy always
writes it. The limits per address skip loopback and private addresses, such as a proxy's own:
without the header a deployment behind a proxy has no limits per address, and local and
verification runs never reach one.

**Provider registrations.** Callbacks stay on the canonical frontend origin in
both arrangements; nothing is registered on the API address.

- Google web client, authorized redirect URIs:
  `https://skippit.gr/auth/login/google` and `https://skippit.gr/auth/link/google`.
- X/Twitter OAuth 1.0a app callbacks: `https://skippit.gr/auth/login/twitter`
  and `https://skippit.gr/auth/link/twitter`.
- Facebook: the same app ID in frontend and backend, with `https://skippit.gr`
  as the website/domain for the JavaScript SDK popup.

Use the approved test hostname instead of `skippit.gr` for test registrations.
