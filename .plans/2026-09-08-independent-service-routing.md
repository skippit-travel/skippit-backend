# Independent service routing and authentication

Status: proposed; implementation requires explicit approval. Branch: `refactor/independent-service-routing`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

The browser still assumes relative API/authentication/chat routes. Phase 3a established local HTTP routing through Next, but production HTTPS routing and separately addressed frontend/backend services still need an agreed contract. Cookie and callback configuration must support that contract.

## Existing baseline after phase 3a

Reuse the implementation and local verification recorded in [HTTP local development](2026-09-22-http-local-development.md) and its frontend counterpart:

- CORS (the browser permissions for requests between different origins) already covers `/api`, `/authentication`, and `/oauth`. Local verification accepted the configured origin and rejected an untrusted origin.
- Refresh-cookie domain, Secure, HttpOnly, and SameSite settings are configurable. Creation and removal use matching attributes and path `/`. Local HTTP uses host-only cookies with SameSite=Lax; production retains its existing secure-cookie defaults.
- Local callback configuration and email verification/reset links use the localhost frontend address, including its scheme and port. The reset-email template parameter mismatch was corrected.
- Local registration, login, expired-token refresh, logout, verification/reset, media delivery, and two-user chat passed. Chat covered WebSocket, SockJS HTTP fallback, and reconnection after Spring restart.

These checks establish the local baseline only. Real social login/linking, production HTTPS, and separately addressed frontend/backend services remain unverified. Phase 4 must extend the existing configuration and cookie implementation rather than introduce a parallel local implementation.

## Work

1. Define routing for API, authentication/social callbacks, chat including SockJS fallback requests, and media. Document the address contract for the [frontend service integration plan](../../skippit-web/.plans/2026-09-08-portable-frontend-services.md), which owns browser clients. Keep same-origin deployments supported.
2. Extend and verify the existing cross-origin request permissions (CORS) for the agreed production HTTP endpoints and coordinate credentialed browser requests through the linked frontend plan. Set refresh-cookie domain/path/security/SameSite behavior consistently on creation and removal. Review CSRF protection, which prevents another site from causing authenticated browser actions, for the chosen cookie flow.
3. Reuse the existing configurable social-provider callbacks and frontend verification/reset destinations for the agreed production addresses. Document required provider-console settings and trusted proxy/forwarded-header behavior.
4. Verify HTTP and WebSocket origins independently. Keep one Spring web instance; no shared broker in this plan.
5. Reduce proxy configuration to routing and HTTPS handling. Document all required routes and eliminate backend reliance on filesystem media fallback after storage migration. The [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md) owns reference Nginx changes.

## Decisions / limits

Prefer subdomains of one controlled domain, while documenting browser restrictions for unrelated provider domains. Do not promise cookie-based authentication on arbitrary unrelated domains: if that is required, agree on and test a specific supported approach before implementation. No silent authentication redesign.

## Acceptance

- Exercise registration, login, token refresh after expiry, logout, reset/verification links, and supported social login/linking flows through production-style HTTPS same-origin and split-origin deployments. Local phase-3a results do not establish acceptance for either production arrangement.
- Verify rejected untrusted origins and document authorization behavior.
- Exercise chat between two users and reconnection after backend restart, including supported fallback transport.
- Confirm image/document delivery and compare UI screenshots with the existing appearance.
- Changing destinations requires configuration only; provider callback registration changes are documented external steps.
- Preserve the phase-3a HTTP localhost contract and run focused regression checks for routing/authentication behavior changed in this phase. Record real provider flows that could not be exercised as unverified.

## Rollback

Retain the previous route/callback configuration and matching images. Account for cookie clearing and callback registration overlap during a separately approved cutover.
