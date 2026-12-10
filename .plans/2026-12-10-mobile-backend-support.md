# Mobile app, Phase 1: backend support

Status: implemented and verified; awaiting review.

Phase 1 of the mobile app plan (React Native + Expo, in a separate repository). The app
keeps Skippit's own authentication, so the backend needs four things: a token flow that works
without cookies, push notifications, native social login and a chat endpoint that native WebSockets
can reach. Web behavior does not change.

## Terms

- **Native client:** the mobile app. It opts in per request with the header
  `X-Skippit-Client: native` and sends no `Origin` header.
- **ID token:** a signed JWT a provider's native SDK hands the app (Google, Apple, Facebook
  Limited Login). The backend checks its signature against the provider's public keys (JWKS), its
  issuer, its audience (our client IDs) and its expiry.
- **Expo push token:** the device address (`ExponentPushToken[...]`) the app gets from Expo. The
  backend sends pushes for Apple and Google through one Expo API.

## 1. Token flow for native clients

Today the refresh token travels only in the HttpOnly `refresh_token` cookie, and every
`/authentication/**` write needs `X-Skippit-Request: 1` and an allowed `Origin`.

- A request with `X-Skippit-Client: native` and no `Origin` header is a native-mode request. A
  request with an `Origin` is always a web request: browsers always send `Origin` on writes and
  script cannot remove it, so script on an allowed page (for example after an XSS) can never get
  the refresh token in a response body. The native revoke handler has the same condition.
- Every endpoint that issues tokens (password login, every social login, register, confirm, and
  the personal settings name, email and password changes) returns the refresh token in the body as
  `refresh_token` and sets no cookie in native mode. Web responses do not change.
- `POST /authentication/refresh` in native mode reads `refresh_token` from the body and never the
  cookie. A missing one answers 400 `REFRESH_TOKEN_NOT_PRESENT`.
- `POST /authentication/revoke` in native mode reads `refresh_token` from the body (required, 400
  without it), deletes it, answers 200 and sets no cookie. An unknown token still answers 200.
- `AuthenticationRequestGuard` skips the `Origin` check only for native-mode requests without a
  `Cookie` header. It still requires `X-Skippit-Request: 1`. CSRF needs the victim's cookies; a
  request that neither sends nor receives cookies cannot ride a browser session, and a cross-site
  browser page cannot add the custom headers without a CORS preflight that the allowed-origins list
  refuses.
- `docs/routing-and-auth.md` documents the mode.

## 2. Push devices and notifications

- `POST /api/push-devices` with `{"token": "ExponentPushToken[...]"}` registers the caller's device
  (204). A user can have several devices. Registering a token another user had moves it to the
  caller (one atomic upsert).
- `DELETE /api/push-devices` with the same body removes the caller's device (204). It is
  idempotent: an unknown token, or another user's, answers 204 and changes nothing.
- Migration `V12__push_device.sql`: `skp_push_device(token PK, user_fk → skp_user ON DELETE
  CASCADE)`.
- Pushes go to the Expo push API after the transaction commits, on a virtual-thread executor, so
  they never fail or slow the request. Each recipient gets their own Expo call (at most 100
  messages each), so one user's bad token cannot fail another user's push. Failures are logged.
  Tokens whose ticket says `DeviceNotRegistered` are deleted. Disabled and deleted users get no
  push, and a password change or reset deletes all the user's devices, like their refresh tokens.
- App contract: register the token after every sign-in and after a password change, and call
  `DELETE` before revoking on sign-out. A device whose session expired keeps getting the same
  user's pushes until that phone signs in again; like refresh tokens, a social-only user cannot end
  another phone's session today.
  - New chat message → the other participant. `data: {"type": "message", "conversationId": <id>}`.
  - New booking request → the product owner. Approve, reject or cancel → every party (customer,
    owner) except the one who made the change, so an admin's change reaches both.
    `data: {"type": "booking", "bookingId": <id>, "status": "<BookStatus>"}`.
- Settings `skippit.push.expo.url` (default `https://exp.host/--/api/v2/push/send`) and the optional
  secret `skippit.push.expo.access-token` (sent as a bearer token).
- Local stack: switch `expo` (`stub`, `real`) with `local-stack/stubs/expo`. The fake answers the
  send call with a ticket per message, answers `DeviceNotRegistered` for tokens containing
  `stub-unregistered`, and exposes `GET /stub/sent` and `POST /stub/reset`.

## 3. Native social login

One small `IdTokenVerifier` wraps Spring Security's `NimbusJwtDecoder` (JWKS URI, accepted issuers,
accepted audiences, expiry). Each provider builds its own.

- **Google:** `POST /authentication/google/id-token` with `{"idToken", "roles"}`. Same matching and
  creation rules as the existing Google login (`sub` is the Google id, `email_verified` decides
  whether the email may match an existing account). Audiences:
  `skippit.security.provider.google.audiences` (default: the web client ID; add the iOS and
  Android client IDs). Issuers `https://accounts.google.com` and `accounts.google.com`.
- **Facebook:** the existing `POST /authentication/facebook/login` already accepts a user access
  token from the native SDK: `FacebookRest.callFacebook` wraps the client's token, calls
  `GET <graph>/me?fields=...` and signs it with scribejava's `FacebookService.signRequest`, which
  adds `access_token` and `appsecret_proof` (HMAC-SHA256 of the token with the app secret). Nothing
  ties it to tokens from the JavaScript SDK; a token from the iOS or Android SDK for the same app ID
  works, and one from another app fails the proof. The app must use the same Facebook app ID with
  its iOS and Android platforms added.
- **Facebook Limited Login** (iOS when the user declines tracking returns an OIDC token instead):
  fits the same verifier, so it is supported: `POST /authentication/facebook/id-token`. Issuer
  `https://www.facebook.com`, audience the app ID, JWKS
  `https://limited.facebook.com/.well-known/oauth/openid/jwks/` (Facebook's discovery document
  names a `www.facebook.com` host for the same keys; both are settings). Email counts as verified
  when present, as in the classic login. The token's `sub` is stored as the `facebook_id`. Facebook's Limited
  Login FAQ says to use the app-scoped ID in the OIDC token, which is what the classic login stores,
  but its discovery document lists the subject type "pairwise". If the two ids ever differed, a
  person who first signed in with the classic login would get a second account, because email
  matching only finds accounts with a confirmed password-login email. Follow-up: confirm with a real
  account during the mobile sign-in phase that both logins give the same id.
- **Sign in with Apple:** `POST /authentication/apple/id-token` with
  `{"idToken", "firstName", "lastName", "roles"}`. Apple sends the name only on the first
  authorization, so the app forwards it; it is used only when the account is created. If that first
  name never arrives (for example the first attempt failed after Apple returned it), the account has
  no name, so after every sign-in the app reads `GET /api/settings/personal` and asks the user for a
  missing first name. Issuer
  `https://appleid.apple.com`, audiences `skippit.security.provider.apple.audiences` (bundle IDs;
  empty by default, which refuses every token). `email_verified` (string or boolean) decides
  matching. Private relay addresses (`@privaterelay.appleid.com`) are treated like any verified
  address. Migration `V13__apple_login.sql` adds `apple_id` (unique) and `apple_email`.
- An invalid token answers 404 `social.<provider>.user.not.found`, the existing social login
  error. An unreachable JWKS answers 502.
- JWKS URIs and issuers are settings, so the local stack's `google`, `facebook` and new `apple`
  stubs serve a JWKS and mint test tokens (`POST /stub/id-token`). The three share
  `local-stack/stubs/idtoken.py` (pure Python RSA, a fresh key per start).

## 4. Chat

The raw WebSocket endpoint `/chat` already exists next to SockJS, and CONNECT already carries the
bearer token. React Native's WebSocket sends an `Origin` derived from the target URL (Android's
`WebSocketModule.kt` adds `getDefaultOrigin(url)`, for example `https://api.example.com`), which is not an allowed origin and, behind the TLS proxy, not the same
origin either, so `/chat` refuses the handshake with 403. A raw STOMP endpoint `/chat/native` accepts
any origin; that is safe because chat authenticates with the bearer token in CONNECT, never with a
cookie. The edge already forwards `/chat/...`.

## Decisions

- Header `X-Skippit-Client: native` selects native mode. It is not added to the CORS allowed
  headers, so browsers cannot send it cross-origin.
- Native mode covers every token-issuing endpoint, not only login and refresh: the app also
  registers, confirms and changes its password, and a cookie set on those responses would be
  stored by the OS cookie jar and sent back, which brings back the `Origin` check.
- `refresh_token` uses the same snake case as `access_token`.
- Native revoke is its own handler (`headers = X-Skippit-Client=native`), so the web handler, which
  reads no body, stays as it is.
- Push device removal takes the token in the body, like registration: Expo tokens contain `[` and
  `]`, which need encoding in a path or query.
- Push texts are English. Localizing them needs the user's language, which the backend does not
  store; follow-up.
- After-commit work follows the existing pattern (`TransactionSynchronization.afterCommit`) and runs
  on a virtual-thread executor, instead of `@Async`, whose default executor the WebSocket broker's
  executors make ambiguous.
- Push receipts (Expo's second step, which can also report `DeviceNotRegistered` later) are not
  polled; follow-up if stale tokens pile up.
- Env names follow the repository's rule (Spring's own names): `SKIPPIT_PUSH_EXPO_ACCESSTOKEN`
  rather than `EXPO_ACCESS_TOKEN`.
- No nonce check on ID tokens: they are audience-bound, signed and short-lived (Apple about 10
  minutes, Google and Facebook about an hour), and they come straight from the provider's SDK over
  TLS. A leaked token could be replayed until it expires; add a nonce if the app starts sending one.
- All app variants use one Expo project, so a user's tokens never mix projects in one Expo call.
- A booking request with a message gives the owner two pushes: the booking one opens the booking,
  the message one opens the conversation.
- Apple token revocation on account deletion (Apple asks for it) needs the Sign in with Apple
  private key; it belongs to the account deletion work in mobile Phase 5.

## Configuration

| Setting | Env variable | Default |
| --- | --- | --- |
| `skippit.security.provider.google.audiences` | `SKIPPIT_SECURITY_PROVIDER_GOOGLE_AUDIENCES` | the web client ID |
| `skippit.security.provider.google.jwks-uri` | `SKIPPIT_SECURITY_PROVIDER_GOOGLE_JWKSURI` | `https://www.googleapis.com/oauth2/v3/certs` |
| `skippit.security.provider.facebook.jwks-uri` | `SKIPPIT_SECURITY_PROVIDER_FACEBOOK_JWKSURI` | Limited Login JWKS |
| `skippit.security.provider.apple.audiences` | `SKIPPIT_SECURITY_PROVIDER_APPLE_AUDIENCES` | empty (Apple login off) |
| `skippit.security.provider.apple.jwks-uri` | `SKIPPIT_SECURITY_PROVIDER_APPLE_JWKSURI` | `https://appleid.apple.com/auth/keys` |
| `skippit.push.expo.url` | `SKIPPIT_PUSH_EXPO_URL` | `https://exp.host/--/api/v2/push/send` |
| `skippit.push.expo.access-token` | `SKIPPIT_PUSH_EXPO_ACCESSTOKEN` | empty (secret, optional) |

Issuers are settings too (`...google.issuers`, `...facebook.issuer`, `...apple.issuer`) with the
real values as defaults.

Needs from a person later: the Google iOS and Android client IDs, the Apple bundle ID (and Sign in
with Apple enabled for it), iOS and Android platforms on the existing Facebook app, an Expo access
token if the Expo project enables enhanced push security, and, for Apple's private relay to deliver
our emails, the sending domain registered under Sign in with Apple for Email Communication.

## Verification

Recipes in `.agents/skills/verify-skippit/features/`, driven against the verify skill's own stack:

- `auth-native-client`: native login, refresh and revoke without Origin or cookie; no Set-Cookie;
  a native request carrying a Cookie still needs Origin; the marker is still required. The
  existing `auth-refresh-revoke` and `auth-request-guard` recipes prove the web flow is unchanged.
- `push-devices`: register, move to another user, idempotent delete, validation.
- `push-notifications`: a chat message and a booking approval reach the Expo fake with the right
  data; a `DeviceNotRegistered` ticket deletes the token.
- `social-google-id-token`, `social-apple`, `social-facebook-limited`: login through the stubs'
  minted tokens; wrong audience, issuer, expired or forged tokens are refused.
- `chat-native-stomp`: `/chat` refuses a foreign Origin, `/chat/native` connects, sends and receives.

Plus `./mvnw test` and `./mvnw -q -DskipTests compile`.
