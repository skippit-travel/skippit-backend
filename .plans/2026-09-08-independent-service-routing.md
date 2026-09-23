# Independent service routing and authentication

Status: done on 2026-09-23 ([backend PR #9](https://github.com/skippit-travel/skippit-backend/pull/9), [frontend PR #39](https://github.com/skippit-travel/skippit-web/pull/39)), squash-merged into `refactor/deployment-portability`. Real provider flows and iOS Safari are verified in phase 6. Implementation branch: `refactor/independent-service-routing`.

[Umbrella plan](2026-09-08-deployment-portability.md) · [Frontend counterpart](../../skippit-web/.plans/2026-09-08-portable-frontend-services.md)

## Objective and agreed scope

Support both one public origin and separate frontend/backend origins under one controlled domain. An origin is the scheme, hostname, and port of an address. The agreed separate-address example is `https://skippit.gr` for Next and `https://api.skippit.gr` for Spring. They may run on different hosting companies. Each chosen hosting plan must support the required custom hostname, HTTPS, long-lived WebSocket connections, SockJS HTTP polling, and the ingress contract below; provider selection and free-tier suitability are later work.

Database and object storage may be hosted independently. Their addresses do not determine browser login behavior. Unrelated frontend/backend provider domains, multiple Spring instances, a shared chat broker, new authentication frameworks, and production cutover are outside this phase. Each environment has exactly one canonical frontend origin. Historical aliases redirect before Next serves the application; they are not additional allowed application origins.

Preparation settles the technical approach below. It does not authorize implementation, DNS changes, provider-console edits, or deployment.

## Existing baseline and code findings

Reuse [phase 3a](2026-09-22-http-local-development.md). Next already proxies local `/api`, `/authentication`, `/oauth`, and `/chat` over HTTP. Spring already registers CORS (browser permissions for requests between origins) for API/authentication/OAuth routes. Cookie domain, Secure, HttpOnly, and SameSite attributes are configurable; creation and clearing both use path `/`. Local callbacks and verification/reset links retain scheme and port.

Phase 3a verified local authentication, media, WebSocket and SockJS HTTP fallback. Its backend-restart check used a separate STOMP test client, not the application's `useChat` hook. The real UI uses a client with reconnection disabled and a single SockJS object. Do not present the harness result as proof of UI reconnection. Real social-provider login/linking and production HTTPS remain unverified.

Inspected baseline: backend parent `e178b96`, frontend parent `3fe6599`, Spring Boot 3.3.1. Relevant files are `SecurityConfig`, `AccessTokenUtils`, `AuthenticationRest`, `SocialProviderConfig`, the three social REST controllers, `WebSocketConfig`, and the frontend files listed in its counterpart.

- Only refresh and revoke read the refresh cookie. Protected API requests use an explicit bearer access token; keep that separation.
- Production currently derives the cookie domain from the frontend hostname and leaves SameSite unspecified. Change the shared defaults and explicitly pin the existing profiles according to the release table below; examples alone are insufficient.
- No active controller uses `skippit.rest.oauth-url`. Retain `/oauth` forwarding compatibility; do not invent a new OAuth callback there.
- Google frontend linking calls the login action, and Google/Twitter backend link handlers use their login service instead of their link service. Correct these narrowly scoped callback-routing mistakes to satisfy the existing linking acceptance requirement.
- Google currently has no checked callback `state`; Twitter does not compare the returned request token in its browser landing hook. Add the bounded callback correlation described below, without replacing the provider integrations.

## Shared address contract

| Setting or route | Same public origin | Separate public origins |
| --- | --- | --- |
| Browser frontend | `https://skippit.gr` | `https://skippit.gr` |
| `SKIPPIT_PUBLIC_API_URL` | empty | `https://api.skippit.gr` |
| `SKIPPIT_PUBLIC_CHAT_URL` | empty | `https://api.skippit.gr` |
| `/api/**`, `/authentication/**`, `/oauth/**` | Frontend edge forwards unchanged to Spring | Browser calls Spring's public origin directly |
| `/chat`, `/chat/**` | Edge forwards HTTP and WebSocket upgrade to Spring | Browser calls Spring's public origin directly |
| `/auth/**`, other pages and Next assets | Next | Next |
| Image and document URLs | Absolute URLs returned by Spring | Same |

The two frontend settings are origins, not endpoint URLs: no path prefix, query, fragment, credentials, or `ws:` scheme. Append existing paths at request time. Empty chat means the page origin, not inheritance from the API setting; configure both for a separate backend. Reject invalid values when reading runtime configuration. Production addresses use HTTPS; HTTP localhost remains the development exception. Do not add an authentication-origin setting or change the media contract.

`skippit.web.protocol` and `skippit.web.domain` continue to identify the frontend, including the local port. They own email links and social landing destinations, not the backend's public address. Service moves within this contract need configuration changes only. Next's existing build-time image-host allowlist remains the explicitly agreed phase-3 constraint.

## Canonical hostnames and public ingress

The production frontend is `https://skippit.gr`; staging is `https://stg.skippit.gr`. The edge should return 301 for GET/HEAD page navigation from every alias to the canonical HTTPS origin, preserving path and query, and must not reflect an incoming Host into the redirect target. Unknown hosts must not serve the application. The known aliases are `www.skippit.gr`, `skippitravel.com`, `www.skippitravel.com`, `skippitravel.gr` and `www.skippitravel.gr`; staging has `stg.skippitravel.com` and `stg.skippitravel.gr`.

The `prod` and `stag` origin lists keep these aliases (decided 2026-09-23 after review), so the first deployment does not depend on live alias redirects and certificates. They are still exact origins. A social login started on an alias cannot return to it, because callbacks and per-tab attempts live on the canonical origin; that limitation exists today too and disappears once the edge redirects aliases. New deployments list only their canonical origin. Local dev keeps exactly `http://localhost:3000`. Origin patterns stop startup, because the request guard needs exact origins; the README documents removing the old `https://*.githubpreview.dev` pattern from a private `application-local.yml`.

On every public API ingress, allow only the exact roots `/api`, `/authentication`, `/oauth`, `/chat` and their slash-delimited descendants; do not use loose prefix matches such as `/apix`. Deny all other Spring paths, including `/actuator`, `/management`, `/v3/api-docs`, `/swagger-ui` and `/error`, regardless of whether the caller has a bearer token. The same-origin edge only routes these backend paths to Spring and routes application pages to Next. Keep health/management access private to the host or container network. Spring must have no separately reachable public port/provider URL that bypasses this restriction; a provider that cannot enforce the ingress boundary is not an accepted phase-4 destination. No application management endpoint redesign is needed.

All accepted ingresses preserve paths, queries, bodies, Origin, Referer, cookies, Set-Cookie, Authorization, Timezone and client-supplied `X-Skippit-Request`. Support OPTIONS, WebSocket upgrade for `/chat` and its descendants, and SockJS XHR polling without buffering/timeouts that break delivery. Retain the existing 10 MiB total request-body limit (`client_max_body_size 10M`), aligned with Spring's `10240KB` multipart limits; payload files must leave room for multipart overhead. Do not claim a full 10 MiB file fits a 10 MiB request. The API hostname needs its own HTTPS virtual host and certificate when this edge serves the split arrangement. It must not redirect API calls to the frontend. It is optional in a deployment using only one public origin.

Next owns no public `/api` namespace in either supported arrangement; remove the unused `src/pages/api/hello.js` sample in the frontend implementation. The rule is identical in local development, where `/api` belongs to Spring.

## Cookie and browser-request protection

Keep the existing access-token/refresh-token model and cookie name `refresh_token`. Change shared `application.yml` defaults to an empty cookie domain (omit Domain), SameSite=Lax, Secure=true and HttpOnly=true, retaining path `/`. Local HTTP retains Secure=false. Pin the current `prod` and `stag` cookie settings explicitly instead of inheriting the changed portable defaults:

| Configuration | Domain | SameSite | Secure / HttpOnly |
| --- | --- | --- | --- |
| Shared portable default / new HTTPS destination | omitted | Lax | true / true |
| `dev` HTTP localhost | omitted | Lax | false / true |
| Existing `prod` on first parent deployment | `skippit.gr` | omitted (explicit empty setting) | true / true |
| Existing `stag` on first parent deployment | `stg.skippit.gr` | omitted (explicit empty setting) | true / true |

Use literal legacy domains in the two profiles, not `${skippit.web.domain}`. Both retain the existing seven-day refresh lifetime. Their operator-owned env files must either leave cookie overrides absent so these profile values apply, or explicitly match this table; audit precedence before merging the parent into `develop`/`master`. A changed shared default must not silently migrate existing deployments. New deployments must select the portable configuration rather than repurpose a legacy profile unchanged. All examples must say which case they represent.

Creation and clearing must use matching attributes. A host-only cookie belongs to whichever public host answered the authentication request: `skippit.gr` behind the shared edge or `api.skippit.gr` for direct API access. It need not be shared with JavaScript or sibling hosts. Keep the domain override for explicitly configured legacy deployments; do not derive new examples' cookie domain from `skippit.web.domain`.

Both HTTPS addresses are within the same site for SameSite cookies, while being different origins for CORS. Credentialed browser requests are still necessary. This follows [MDN's cookie rules](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Set-Cookie); SameSite alone does not establish that a sibling origin is trusted.

Use an explicit request guard for non-safe methods on `/authentication/**` (anything except GET, HEAD, OPTIONS). Require `X-Skippit-Request: 1` and an Origin header from the exact CORS origin list; browsers send Origin on every such request. Reject everything else with 403 before any cookie/token mutation. Apply this to login, registration, provider URL requests, social login/linking, confirm/reset, refresh, and revoke. OPTIONS is exempt so CORS preflight can run. Command-line authentication clients must supply the marker and an allowed Origin explicitly.

This is the [OWASP custom-header plus origin-check approach](https://cheatsheetseries.owasp.org/cheatsheets/Cross-Site_Request_Forgery_Prevention_Cheat_Sheet.html#employing-custom-request-headers-for-ajaxapi). The marker is not a secret; ordinary HTML forms cannot add it. Spring's session-based CSRF token mechanism remains disabled deliberately; the new guard protects these browser authentication endpoints without introducing a server session or CSRF-token bootstrap. `/api/**` retains bearer authorization; a refresh cookie alone must not authenticate API mutations. SockJS transport requests are not subject to this authentication-route guard.

Run CORS before the request guard and JWT processing. Use exact frontend origins and credentials=true; explicitly allow the marker, Content-Type, Authorization, Timezone, and the methods the clients use (GET, HEAD, POST, PUT, PATCH, DELETE, OPTIONS). Preserve existing exposed response headers. Requests must reach neither controllers nor cookie mutation on guard failure, even when Spring regards a request as same-origin and its CORS filter would otherwise skip it. Enforce the public ingress allowlist above to preserve management/documentation isolation. `Timezone` is required by `useUserBookings.js` and the availability-dates save; test their real split-origin preflights and requests.

## Callbacks, email links, and proxy trust

Google and Twitter return to Next's existing `/auth/login/{provider}` and `/auth/link/{provider}` pages. The browser then calls Spring's `/authentication/{provider}/login` or `/link` with credentials and the request marker. Linking also requires the current bearer token. Use each provider's link service for link exchanges and login service for login exchanges. Facebook keeps its SDK popup and existing backend exchange; preserve login/link context in its client calls.

Bind a Google redirect to its initiating browser tab: generate 32 cryptographically random bytes in the browser, send the encoded `state` with the `/google/url` request, and have Spring include it through the existing provider library. Store the attempt in sessionStorage with provider, login/link context, roles, safe local return path, creation time, and state. On return, require a matching unconsumed attempt no older than ten minutes before exchanging the code. Reject missing/mismatched/expired attempts and consume the attempt once on success or provider cancellation. Twitter stores its existing request token/secret in the same per-tab attempt and requires returned `oauth_token` to match before exchange. Do not add database state or replace the provider SDKs. Callback handling runs after router readiness and browser initialization, not during server rendering; consume once despite React rerenders. Apply the same local-return-path policy through the shared frontend redirect helper to password login, Facebook success, Google/Twitter attempts and callback/error destinations; validating only stored social attempts is insufficient. Remove the old social localStorage keys during browser initialization as specified in the frontend plan.

Use the existing configured frontend origin for `/auth/verify` and `/auth/forgot/change`. Keep provider callbacks on that same canonical frontend origin so browser attempt storage remains available. No API-host callback registration is required by this design.

Required operator configuration, documented but not changed in this phase:

- Google web client: register `https://skippit.gr/auth/login/google` and `https://skippit.gr/auth/link/google` as exact authorized redirect URIs; substitute the approved isolated frontend hostname for testing. Match the corresponding backend callback properties. See [Google's redirect and state contract](https://developers.google.com/identity/protocols/oauth2/web-server).
- X/Twitter OAuth 1.0a app: register the corresponding `/auth/login/twitter` and `/auth/link/twitter` callback URLs and retain the existing request-token flow. See [X's OAuth 1.0a flow](https://docs.x.com/fundamentals/authentication/oauth-1-0a/obtaining-user-access-tokens).
- Facebook: use the same app ID in frontend/backend, configure the canonical frontend website/domain and JavaScript SDK login permissions for the existing popup flow. Exact current console labels and provider acceptance remain an external verification item; the public Meta documentation could not be retrieved during preparation. Do not invent callback routes or declare this provider verified.

Set `server.forward-headers-strategy=NONE` explicitly for the baseline: application links and trust decisions use configuration, not user-supplied Host/Forwarded headers. The edge preserves route, query, body, Origin, cookies and Set-Cookie, forwards WebSocket upgrade, and provides HTTPS. It must not manufacture the request marker, rewrite cookie domains, or supply authentication behavior. A future deployment that needs forwarded-header interpretation must separately configure a known trusted proxy and prevent direct bypass; do not enable blanket trust now. See [Spring Boot 3.3 proxy handling](https://docs.spring.io/spring-boot/3.3/how-to/webserver.html).

Reference Nginx and legacy filesystem media-fallback removal remain owned by the [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md). Phase 4 owns a disposable test-edge configuration covering this complete ingress contract in `.plans/scratch/`, plus reproducible setup commands in its verification record. Do not copy the incomplete checked-in Nginx template unchanged or wait for the hosting follow-up. Permanent VM provisioning remains with hosting; this test fixture changes no live Nginx.

## Chat contract

Keep one Spring web instance and bearer authentication in STOMP CONNECT (the first chat protocol message) and its `STOMP` alias. Validate missing, malformed, expired and invalid tokens explicitly; do not rely on Java assertions. SEND requires an authenticated session; SUBSCRIBE is allowed only to `/topic/conversations/{id}/messages` and `/messages/updates` of a conversation the user takes part in. HTTP cookies do not authorize chat. Keep exact allowed frontend origins on WebSocket and SockJS, with Spring's SockJS service owning fallback CORS rather than overlapping servlet CORS configuration. The accepted fallback is XHR polling; legacy iframe/JSONP transports are not required. See [Spring token authentication](https://docs.spring.io/spring-framework/reference/web/websocket/stomp/authentication-token-based.html).

The frontend must wait for initial login restoration to finish before deciding whether authentication is available, create a new SockJS connection for each reconnect, refresh the bearer token before every attempt, and restore subscriptions once. Observe shared authentication state to stop connections/retries on local logout, cross-tab logout, authentication loss and unmount. A pending refresh must never reactivate a logged-out client. Test the actual UI hook through backend restart. Preserve existing message destinations.

## Implementation steps

1. Add supported configuration examples and validation, cookie settings, and the authentication request guard with focused tests. Keep the phase-3a HTTP setup working.
2. Coordinate the frontend client change; record paired commits/versions before verification. Old clients lack the marker, so these are a coordinated release, not independently deployable changes.
3. Correct provider context/service selection, add callback correlation, and test callbacks with provider-service doubles. These tests establish application wiring, not provider approval.
4. Harden chat CONNECT rejection and verify the paired UI's fresh connections, token refresh, fallback, and cleanup.
5. Document configuration, route ownership, operator callback settings, and the verification results in both plans and READMEs. No dependency upgrade, schema change, data migration, or permanent hosting implementation is required. The isolated test edge and the release prerequisites below are part of verification.

## Acceptance and evidence

Use isolated data and three configurations: existing HTTP localhost through Next; HTTPS `app.phase4.example.com` with a same-origin edge; and HTTPS `app.phase4.example.com` plus `api.phase4.example.com` with direct browser API/chat requests. Test hostnames must sit under a public suffix: WebKit drops the API cookie for `.test`/`.localhost` names. Use trusted test certificates and local-only name resolution in the disposable browser. Do not alter personal trust stores, production DNS, or normal HTTP developer setup. Obtain authorization before starting app servers; reuse existing suitable servers. Build the paired images once and run those same digests for the two HTTPS arrangements. Image publication is outside scope.

- Focused tests cover shared/dev/prod/stag effective cookie configuration and profile/env precedence, cookie creation/clearing, the guard's accepted/rejected source/header combinations, preflight, actual route coverage, callback correlation, link-service selection, and invalid chat CONNECT tokens. Check API mutations reject cookie-only authentication.
- In real browsers exercise registration, login, reload restoration, expired-token refresh including concurrent requests, logout followed by reload, email verification/reset, upload and all image variants, and direct document delivery. Check cookies and network destinations, not just HTTP response status. Compare the existing UI appearance. Use Chromium, Firefox and Playwright WebKit for cookie/CORS and chat checks. Record browser versions; WebKit engine coverage is not a claim of testing shipped iOS Safari. Add real iOS Safari verification when an approved device is available, otherwise record it as unverified. [Playwright documents that distinction](https://playwright.dev/docs/browsers).
- Verify the test edge's alias redirects preserve path/query. Public management/documentation requests fail even with a valid bearer token and no direct backend address bypasses ingress. Exercise both Timezone callers, a multipart request below the 10 MiB total limit, and rejection above it.
- Test a hostile unrelated origin and an unlisted sibling origin, forged form posts, missing/invalid source headers and missing marker. Assert rejected auth requests cause no token rotation/revocation or Set-Cookie. Spoofed Host/Forwarded headers must not change configured callbacks or trust decisions.
- Exercise the real two-user chat UI over WebSocket and forced XHR polling, restart Spring, allow the access token to expire before reconnect, and verify resumed message delivery without duplicate subscriptions. Delay initial refresh while mounting chat, then verify one connection after restoration. Local and cross-tab logout/unmount must stop reconnects even if a refresh is in flight. Reject untrusted handshake origins and invalid CONNECT tokens.
- Real Google/Twitter/Facebook login and linking require approved isolated registrations and credentials. Run them when available; record each unavailable flow as unverified. Provider doubles and URL inspection are not substitutes for real provider acceptance. No production-readiness claim while required provider checks are outstanding.
- Run focused Maven tests, frontend type/lint checks on changed files, configuration checks, and `git diff --check`. Record exact commands and results at implementation time; no application checks were run during this preparation.

## Release gate

This section is the single source for the release rules; the umbrella, frontend, verification and hosting plans link here.

- The first deployment of the parent branch keeps the current `prod`/`stag` cookie (table above) and their alias origin lists. Their env files must not set `SKIPPIT_SECURITY_AUTHENTICATION_JWT_REFRESHTOKENCOOKIE_*`.
- Frontend and backend deploy together: the backend refuses authentication requests without the marker. Old tabs need a reload; in-progress social logins restart.
- The edge routes `/api`, `/authentication`, `/oauth` and `/chat` (with WebSocket upgrade) to Spring, keeps the 10 MiB body limit, and keeps management paths private, as described above.
- No cookie cutover is planned. `Domain=skippit.gr` already reaches `api.skippit.gr`, so production can use a separate API host without changing the cookie.
- Rollback restores the previous matching images and configuration.

## Preparation verification

On 2026-09-23, read the above source paths, installed STOMP compatibility client, phase-3a records and reconnect harness, and primary documentation linked here. Reviewed the route inventory and both plans together; rendered both plans and checked Markdown links and the Git diff. The independent reviews were incorporated on 2026-09-23 after checking profile defaults, Timezone callers, authentication initialization/logout, the Next sample route and checked-in Nginx. [WebKit describes conditional seven-day cookie caps](https://webkit.org/tracking-prevention/); this is not a blanket rule for every different IP, and local tests do not certify hosted tracking-prevention behavior. Keep the existing seven-day refresh lifetime and verify actual destinations during phase 6. This is design/source verification only. No runtime behavior, real provider flow, or hosting compatibility has been newly exercised.

## Implementation and verification (2026-09-23)

Implemented as specified, with these decisions made during implementation:

- `skippit.security.cors.allowed-origin-patterns` now stops startup: the guard needs exact origins. Developers must remove the value from private `application-local.yml` (README, Configurations step 3).
- Google `/url` requires a 43-character base64url `state`.
- The shared default and both current profiles use explicit CORS methods and headers (`Authorization, Content-Type, Timezone, X-Skippit-Request`).

Found and fixed during verification (frontend): a refresh that fails because Spring is unreachable (network error or proxy 5xx) no longer logs the user out, so chat survives a backend restart; logout drops a pending refresh so private pages redirect instead of waiting on it.

Paired versions: backend `72667d2`, frontend `334afb9`. Images built once from `git archive` of those commits: backend `sha256:9164238c2fa5…`, frontend `sha256:c4fb865f87c7…`. Both HTTPS arrangements ran these same digests; only runtime env changed.

**Unit/slice tests.** `./mvnw -o clean test -Dtest='AuthenticationRequestGuardTest,AuthenticationRoutingTest,RefreshCookieProfileTest,SocialCallbackTest,ChatConnectTest,LocalOriginTest,AccessTokenUtilsTest,MediaProcessorTest,EmailFacadeTest'`: 92 passed.

**Environment.** Disposable Compose project `skippit-phase4` (PostgreSQL 18 on 127.0.0.1:55434, MinIO on 9000), a local SMTP capture, Spring bound to 127.0.0.1:8080, and the test edge `.plans/scratch/phase4/edge.conf` (Nginx 1.27, host network, port 443, a throwaway CA). Access tokens lasted 20 s to exercise expiry. Browser scripts are in skippit-web `.plans/scratch/phase4/` (local only). HTTPS runs used Playwright 1.57's container image with container-only host entries. No personal trust store, hosts file, private configuration, DNS or remote service was changed. Everything was stopped afterwards; the Compose volumes remain (`docker compose -p skippit-phase4 -f .plans/scratch/phase4/compose.yml down -v` removes them).

| Configuration | Frontend | Browser calls | Result |
| --- | --- | --- | --- |
| HTTP localhost | `yarn dev` on :3000, `dev` profile | same origin via Next rewrites | Chromium 143, Firefox 144, WebKit 26: all passed |
| HTTPS same origin | web image behind the edge (`app.phase4.localhost`, host browsers) | same origin via the edge | all three browsers passed |
| HTTPS split | web image, `SKIPPIT_PUBLIC_API_URL=https://api.phase4.example.com` | `api.phase4.example.com` directly | all three browsers passed |

Checked in every row:

- **Accounts:** registration through the UI, verification email link, password-reset email link and change.
- **Session:** reload restoration; the expired token triggers one refresh shared by concurrent requests, which then carry the bearer token; logout revokes the cookie; reload after logout stays logged out; cross-tab logout.
- **Cookie:** host-only on the host that answered, `Secure` on HTTPS only, `SameSite=Lax`, `HttpOnly`.
- **Request protection:** the marker header is present; every backend request goes to the configured origin; a hostile page's credentialed fetches and forged form post are blocked or rejected (403) without affecting the session.
- **Media and headers:** multipart upload and all five image variants; the `Timezone` header on the trips page.
- **Redirects and storage:** external and protocol-relative `redirect` values are rejected, local ones kept; legacy localStorage keys are removed.
- **Aliases (HTTPS rows):** alias GET gets 301 with path and query; alias POST gets 405.

Chat, with two real users through the `useChat` UI hook, checked in every row:

- Delivery both ways over WebSocket and over forced SockJS XHR polling, with one connection and two subscriptions.
- Spring restart with the token expired before reconnect: reconnects with a refreshed token, delivers once, subscribes once per connection.
- A delayed initial refresh: the chat connection opens only after restoration, exactly once.
- Local logout: the socket closes with no retries.
- A refresh released after a cross-tab logout (the server answered 200): the result is discarded and there is no reconnect.
- An untrusted handshake origin gets 403; CONNECT without a token or with an invalid one is refused.

Firefox in the split row passed fully once. Two further runs failed in the forced-polling round: SockJS's ~600 ms transport timeout expired while Playwright request interception (used to block the other transports) delayed the polling open frame, which was correct with correct CORS headers. With only WebSocket blocked, Firefox fell back to XHR streaming and passed every scenario. Real users are not affected by the interception.

Ingress, with a valid bearer token, on both HTTPS rows:

- `/actuator`, `/actuator/health`, `/management`, `/v3/api-docs`, `/swagger-ui/index.html`, `/error`, `/apix` and `/chatroom` return 404 without a Spring body, on both hosts.
- A 9.7 MB multipart upload is accepted (201); 10.8 MB is refused by the edge (413).
- Spring listens on loopback only.
- Spoofed `X-Forwarded-*`/`Forwarded` headers leave the Google `redirect_uri` on the configured frontend.
- The availability-dates request with `Timezone`, sent cross-origin from the frontend page, returns 200 in all three browsers.

Social callbacks with provider doubles (split row, all three browsers):

- The real backend puts the browser's `state` and the canonical callback into the Google URL.
- Mismatched state, replay, cancellation and an expired attempt are rejected without an exchange.
- A matching state is exchanged once at the login endpoint.
- A link callback without a login makes no exchange.
- A Twitter token mismatch is rejected; a restored login links through the link endpoint with the bearer token.

UI: login, registration, forgot-password and home pages at 1440×1000 were pixel-identical to parent `3fe6599`.

**Findings.**

- WebKit treats hosts under a suffix that is not on the public suffix list (`*.localhost`, `*.test`) as separate sites. It drops the API host's cookie there, while Chromium and Firefox keep it. With `.com`/`.gr` names it keeps it. The plan's `app.phase4.test` names were therefore replaced by `app.phase4.example.com`. Production `skippit.gr`/`api.skippit.gr` is not affected; test deployments of the split arrangement need hostnames under a public suffix.
- Pre-existing and out of scope: the forgot-password form posts the email form-encoded, which Spring's `@RequestBody String` cannot read (404). The reset email was requested with `text/plain` for the check; the emailed link and change page were driven in the UI.

**Unverified.** Real Google/Twitter/Facebook login and linking (no test registrations), real iOS Safari, a real provider-hosted deployment, and the release gate (operator env files, live aliases and certificates).

### Review follow-up (2026-09-23)

Three independent reviews led to these changes:

- **Chat authorization (security fix).** Before the fix, a live attack against conversation 900 showed three ways to read someone else's chat: a `STOMP` frame with no token, one with an invalid token, and a logged-in outsider subscribing. Now `STOMP` frames are authenticated like CONNECT, SEND needs an authenticated session, and SUBSCRIBE is limited to the user's own conversation topics. The same attack script afterwards: all four attempts refused, participants still receive messages.
- **Simpler guard.** The Referer fallback and repeated-header handling were removed; the guard checks the marker and an exact Origin.
- **Removed** the backend Twitter token comparison: both values come from the same request, so it protected nothing. The frontend attempt check remains.
- **Aliases kept** in the `prod`/`stag` origin lists; see [Release gate](#release-gate). No cookie cutover is planned.
- **Tests trimmed** (the environment-precedence test and repeated route rows removed) and **frontend unit tests committed** (`yarn test`).
- **Frontend fixes:** return paths that normalize to `//host` are rejected; a login that completes while the startup refresh is still pending is no longer logged out by that refresh failing.

Checks after the changes: focused Maven tests (72) pass; `yarn test` 5/5, `tsc` and ESLint pass. In HTTP localhost with backend `cd43b32` and frontend `3c11ac3`, these passed in Chromium, Firefox and WebKit:

- auth flows, including the Origin-only guard on same-origin requests and a `/..//evil.test` redirect;
- two-user chat, including restart, polling and logout (WebKit hit the known polling-timeout harness flake once, then passed twice);
- social-callback wiring with doubles.

The HTTPS arrangements were not rerun: the changes do not depend on the routing arrangement, and cross-origin requests always carry Origin.
