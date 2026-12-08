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
HEAD and OPTIONS needs `X-Skippit-Request: 1` and an allowed Origin. Anything
else gets 403 before a cookie or token changes. Command-line clients send both explicitly:

```bash
curl -i -X POST http://localhost:3000/authentication/token \
  -H 'Content-Type: application/json' -H 'X-Skippit-Request: 1' \
  -H 'Origin: http://localhost:3000' \
  -d '{"username":"user@example.test","password":"...","grant_type":"password","scope":"token"}'
```

`/api/**` accepts only the bearer token; the refresh cookie alone never
authenticates. Chat requires the bearer token in the STOMP CONNECT frame, and
users can subscribe only to their own conversations.

**Edge (reverse proxy) contract.** On a public backend address, forward only
`/api`, `/authentication`, `/oauth` and `/chat` and their `/...` sub-paths;
deny everything else, including `/actuator`, `/management`, `/v3/api-docs`,
`/swagger-ui` and `/error`. Keep Spring's own port private. Preserve paths,
queries, bodies, Origin, Referer, Cookie, Set-Cookie, Authorization, Timezone
and X-Skippit-Request. Support WebSocket upgrade and unbuffered SockJS polling
on `/chat`. Keep the total request body limit at 10 MiB (`client_max_body_size
10M`). Aliases should redirect with 301 to the canonical origin, preserving
path and query; social login started on an alias cannot return to it.
Spring ignores `Host`/`Forwarded` headers (`server.request.header.forwarded.strategy=none`);
links and callbacks always come from configuration.

**Provider registrations.** Callbacks stay on the canonical frontend origin in
both arrangements; nothing is registered on the API address.

- Google web client, authorized redirect URIs:
  `https://skippit.gr/auth/login/google` and `https://skippit.gr/auth/link/google`.
- X/Twitter OAuth 1.0a app callbacks: `https://skippit.gr/auth/login/twitter`
  and `https://skippit.gr/auth/link/twitter`.
- Facebook: the same app ID in frontend and backend, with `https://skippit.gr`
  as the website/domain for the JavaScript SDK popup.

Use the approved test hostname instead of `skippit.gr` for test registrations.
