# Independent service routing and authentication

Status: implementation-ready proposal after preparation on 2026-09-23; application implementation still requires explicit approval. Implementation branch: `refactor/independent-service-routing`.

[Umbrella plan](2026-09-08-deployment-portability.md) · [Frontend counterpart](../../skippit-web/.plans/2026-09-08-portable-frontend-services.md)

## Objective and agreed scope

Support both one public origin and separate frontend/backend origins under one controlled domain. An origin is the scheme, hostname, and port of an address. The agreed separate-address example is `https://skippit.gr` for Next and `https://api.skippit.gr` for Spring. They may run on different hosting companies. Each chosen hosting plan must support the required custom hostname and HTTPS; provider selection and free-tier suitability are later work.

Database and object storage may be hosted independently. Their addresses do not determine browser login behavior. Unrelated frontend/backend provider domains, multiple Spring instances, a shared chat broker, new authentication frameworks, and production cutover are outside this phase. Existing aliases may remain explicit allowed origins, but must not be advertised as working cross-site cookie deployments merely because they appear in a CORS list.

Preparation settles the technical approach below. It does not authorize implementation, DNS changes, provider-console edits, or deployment.

## Existing baseline and code findings

Reuse [phase 3a](2026-09-22-http-local-development.md). Next already proxies local `/api`, `/authentication`, `/oauth`, and `/chat` over HTTP. Spring already registers CORS (browser permissions for requests between origins) for API/authentication/OAuth routes. Cookie domain, Secure, HttpOnly, and SameSite attributes are configurable; creation and clearing both use path `/`. Local callbacks and verification/reset links retain scheme and port.

Phase 3a verified local authentication, media, WebSocket and SockJS HTTP fallback. Its backend-restart check used a separate STOMP test client, not the application's `useChat` hook. The real UI uses a client with reconnection disabled and a single SockJS object. Do not present the harness result as proof of UI reconnection. Real social-provider login/linking and production HTTPS remain unverified.

Inspected baseline: backend parent `e178b96`, frontend parent `3fe6599`, Spring Boot 3.3.1. Relevant files are `SecurityConfig`, `AccessTokenUtils`, `AuthenticationRest`, `SocialProviderConfig`, the three social REST controllers, `WebSocketConfig`, and the frontend files listed in its counterpart.

- Only refresh and revoke read the refresh cookie. Protected API requests use an explicit bearer access token; keep that separation.
- Production currently derives the cookie domain from the frontend hostname and leaves SameSite unspecified. New deployment examples must explicitly use the cookie contract below.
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

## Cookie and browser-request protection

Keep the existing access-token/refresh-token model and cookie name `refresh_token`. For the supported new configurations use an empty cookie domain (omit Domain), path `/`, HttpOnly=true, SameSite=Lax, and Secure=true in HTTPS deployments. Local HTTP retains Secure=false. Creation and clearing must use matching attributes. A host-only cookie belongs to whichever public host answered the authentication request: `skippit.gr` behind the shared edge or `api.skippit.gr` for direct API access. It need not be shared with JavaScript or sibling hosts. Keep the domain override for explicitly configured legacy deployments; do not derive new examples' cookie domain from `skippit.web.domain`.

Both HTTPS addresses are within the same site for SameSite cookies, while being different origins for CORS. Credentialed browser requests are still necessary. This follows [MDN's cookie rules](https://developer.mozilla.org/en-US/docs/Web/HTTP/Reference/Headers/Set-Cookie); SameSite alone does not establish that a sibling origin is trusted.

Use an explicit request guard for non-safe methods on `/authentication/**` (anything except GET, HEAD, OPTIONS). Require `X-Skippit-Request: 1` and an exact trusted source origin. Use Origin when present; otherwise parse the origin from Referer. Reject absent, malformed, `null`, multiple, or untrusted source values with 403 before any cookie/token mutation. Never fall back from a present invalid Origin to Referer. Reuse the configured exact CORS origin list, not wildcard patterns or a suffix match. Apply this to login, registration, provider URL requests, social login/linking, confirm/reset, refresh, and revoke. Exempt OPTIONS from the guard so CORS preflight can run without cookies. Command-line authentication clients must supply the marker and an allowed Origin explicitly.

This is the [OWASP custom-header plus origin-check approach](https://cheatsheetseries.owasp.org/cheatsheets/Cross-Site_Request_Forgery_Prevention_Cheat_Sheet.html#employing-custom-request-headers-for-ajaxapi). The marker is not a secret; ordinary HTML forms cannot add it. Spring's session-based CSRF token mechanism remains disabled deliberately; the new guard protects these browser authentication endpoints without introducing a server session or CSRF-token bootstrap. `/api/**` retains bearer authorization; a refresh cookie alone must not authenticate API mutations. SockJS transport requests are not subject to this authentication-route guard.

Run CORS before the request guard and JWT processing. Use exact frontend origins and credentials=true; explicitly allow the marker, Content-Type, Authorization, and the methods the clients use (GET, HEAD, POST, PUT, PATCH, DELETE, OPTIONS). Preserve existing exposed response headers. Requests must reach neither controllers nor cookie mutation on guard failure, even when Spring regards a request as same-origin and its CORS filter would otherwise skip it. Do not broaden management/documentation endpoint exposure.

## Callbacks, email links, and proxy trust

Google and Twitter return to Next's existing `/auth/login/{provider}` and `/auth/link/{provider}` pages. The browser then calls Spring's `/authentication/{provider}/login` or `/link` with credentials and the request marker. Linking also requires the current bearer token. Use each provider's link service for link exchanges and login service for login exchanges. Facebook keeps its SDK popup and existing backend exchange; preserve login/link context in its client calls.

Bind a Google redirect to its initiating browser tab: generate 32 cryptographically random bytes in the browser, send the encoded `state` with the `/google/url` request, and have Spring include it through the existing provider library. Store the attempt in sessionStorage with provider, login/link context, roles, safe local return path, creation time, and state. On return, require a matching unconsumed attempt no older than ten minutes before exchanging the code. Reject missing/mismatched/expired attempts and consume the attempt once on success or provider cancellation. Twitter stores its existing request token/secret in the same per-tab attempt and requires returned `oauth_token` to match before exchange. Do not add database state or replace the provider SDKs. Callback handling runs after router readiness and browser initialization, not during server rendering; consume once despite React rerenders. Restrict stored return destinations to local application paths.

Use the existing configured frontend origin for `/auth/verify` and `/auth/forgot/change`. Keep provider callbacks on that same canonical frontend origin so browser attempt storage remains available. No API-host callback registration is required by this design.

Required operator configuration, documented but not changed in this phase:

- Google web client: register `https://skippit.gr/auth/login/google` and `https://skippit.gr/auth/link/google` as exact authorized redirect URIs; substitute the approved isolated frontend hostname for testing. Match the corresponding backend callback properties. See [Google's redirect and state contract](https://developers.google.com/identity/protocols/oauth2/web-server).
- X/Twitter OAuth 1.0a app: register the corresponding `/auth/login/twitter` and `/auth/link/twitter` callback URLs and retain the existing request-token flow. See [X's OAuth 1.0a flow](https://docs.x.com/fundamentals/authentication/oauth-1-0a/obtaining-user-access-tokens).
- Facebook: use the same app ID in frontend/backend, configure the canonical frontend website/domain and JavaScript SDK login permissions for the existing popup flow. Exact current console labels and provider acceptance remain an external verification item; the public Meta documentation could not be retrieved during preparation. Do not invent callback routes or declare this provider verified.

Set `server.forward-headers-strategy=NONE` explicitly for the baseline: application links and trust decisions use configuration, not user-supplied Host/Forwarded headers. The edge preserves route, query, body, Origin, cookies and Set-Cookie, forwards WebSocket upgrade, and provides HTTPS. It must not manufacture the request marker, rewrite cookie domains, or supply authentication behavior. A future deployment that needs forwarded-header interpretation must separately configure a known trusted proxy and prevent direct bypass; do not enable blanket trust now. See [Spring Boot 3.3 proxy handling](https://docs.spring.io/spring-boot/3.3/how-to/webserver.html).

Reference Nginx and legacy filesystem media-fallback removal remain owned by the [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md). Application verification uses isolated test routing; it does not require changing live Nginx.

## Chat contract

Keep one Spring web instance and bearer authentication in STOMP CONNECT (the first chat protocol message). Validate missing, malformed, expired and invalid tokens explicitly; do not rely on Java assertions. HTTP cookies do not authorize chat. Keep exact allowed frontend origins on WebSocket and SockJS, with Spring's SockJS service owning fallback CORS rather than overlapping servlet CORS configuration. The accepted fallback is XHR polling; legacy iframe/JSONP transports are not required. See [Spring token authentication](https://docs.spring.io/spring-framework/reference/web/websocket/stomp/authentication-token-based.html).

The frontend must create a new SockJS connection for each reconnect, refresh the bearer token before every attempt, restore subscriptions once, and stop retries on logout/unmount. Test the actual UI hook through backend restart. Preserve existing message destinations and conversation authorization behavior; this is not a chat authorization redesign.

## Implementation steps

1. Add supported configuration examples and validation, cookie settings, and the authentication request guard with focused tests. Keep the phase-3a HTTP setup working.
2. Coordinate the frontend client change; record paired commits/versions before verification. Old clients lack the marker, so these are a coordinated release, not independently deployable changes.
3. Correct provider context/service selection, add callback correlation, and test callbacks with provider-service doubles. These tests establish application wiring, not provider approval.
4. Harden chat CONNECT rejection and verify the paired UI's fresh connections, token refresh, fallback, and cleanup.
5. Document configuration, route ownership, operator callback settings, and the verification results in both plans and READMEs. No dependency upgrade, schema change, data migration, or hosting implementation is required.

## Acceptance and evidence

Use isolated data and three configurations: existing HTTP localhost through Next; HTTPS `app.phase4.test` with a same-origin edge; and HTTPS `app.phase4.test` plus `api.phase4.test` with direct browser API/chat requests. Use trusted test certificates and local-only name resolution in the disposable browser. Do not alter personal trust stores, production DNS, or normal HTTP developer setup. Obtain authorization before starting app servers; reuse existing suitable servers. Build the paired images once and run those same digests for the two HTTPS arrangements. Image publication is outside scope.

- Focused tests cover cookie creation/clearing, the guard's accepted/rejected source/header combinations, preflight, actual route coverage, callback correlation, link-service selection, and invalid chat CONNECT tokens. Check API mutations reject cookie-only authentication.
- In real browsers exercise registration, login, reload restoration, expired-token refresh including concurrent requests, logout followed by reload, email verification/reset, upload and all image variants, and direct document delivery. Check cookies and network destinations, not just HTTP response status. Compare the existing UI appearance. Use Chromium and Firefox for the cookie/CORS checks.
- Test a hostile unrelated origin and an unlisted sibling origin, forged form posts, missing/invalid source headers and missing marker. Assert rejected auth requests cause no token rotation/revocation or Set-Cookie. Spoofed Host/Forwarded headers must not change configured callbacks or trust decisions.
- Exercise the real two-user chat UI over WebSocket and forced XHR polling, restart Spring, allow the access token to expire before reconnect, and verify resumed message delivery without duplicate subscriptions. Logout/unmount must stop reconnects. Reject untrusted handshake origins and invalid CONNECT tokens.
- Real Google/Twitter/Facebook login and linking require approved isolated registrations and credentials. Run them when available; record each unavailable flow as unverified. Provider doubles and URL inspection are not substitutes for real provider acceptance. No production-readiness claim while required provider checks are outstanding.
- Run focused Maven tests, frontend type/lint checks on changed files, configuration checks, and `git diff --check`. Record exact commands and results at implementation time; no application checks were run during this preparation.

## Rollout and rollback boundaries

Deploy matched frontend/backend versions; reload old tabs so the new request marker and addresses take effect. Do not claim uninterrupted login across cookie-host changes. Before a separately approved cutover, inventory existing Domain cookies and rehearse clearing them using the old cookie attributes and serving hosts, including duplicate same-name parent-domain/host-only cookies. Cookie migration is a cutover prerequisite, not a reason to accept an arbitrary duplicate token. Restore matched previous images/configuration for rollback; retain old callback registrations through the approved overlap period. No live cookie cleanup or session invalidation is authorized here.

## Preparation verification

On 2026-09-23, read the above source paths, installed STOMP compatibility client, phase-3a records and reconnect harness, and primary documentation linked here. Reviewed the route inventory and both plans together; rendered both plans and checked Markdown links and the Git diff. This is design/source verification only. No runtime behavior, real provider flow, or hosting compatibility has been newly exercised.
