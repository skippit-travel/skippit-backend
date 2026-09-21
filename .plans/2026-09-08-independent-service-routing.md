# Independent service routing and authentication

Status: proposed. Branch: `refactor/independent-service-routing`.

[Umbrella plan](2026-09-08-deployment-portability.md)

## Problem

The browser assumes relative API/authentication/chat routes. Cookie domains and callbacks are environment-specific; current CORS registration excludes authentication paths. Hosting and development proxy configurations differ.

## Work

1. Define routing for API, authentication/social callbacks, chat including SockJS fallback requests, and media. Document the address contract for the [frontend service integration plan](../../skippit-web/.plans/2026-09-08-portable-frontend-services.md), which owns browser clients. Keep same-origin deployments supported.
2. Configure cross-origin request permissions (CORS) for the actual HTTP endpoints and coordinate credentialed browser requests through the linked frontend plan. Set refresh-cookie domain/path/security/SameSite behavior consistently on creation and removal. Review CSRF protection, which prevents another site from causing authenticated browser actions, for the chosen cookie flow.
3. Configure social-provider callbacks and frontend verification/reset destinations. Document required provider-console settings and trusted proxy/forwarded-header behavior.
4. Verify HTTP and WebSocket origins independently. Keep one Spring web instance; no shared broker in this plan.
5. Reduce proxy configuration to routing and HTTPS handling. Document all required routes and eliminate backend reliance on filesystem media fallback after storage migration. The [hosting follow-up](../../skippit-hosting/.plans/2026-09-08-update-portable-vm-provisioning.md) owns reference Nginx changes.

## Decisions / limits

Prefer subdomains of one controlled domain, while documenting browser restrictions for unrelated provider domains. Do not promise cookie-based authentication on arbitrary unrelated domains: if that is required, agree on and test a specific supported approach before implementation. No silent authentication redesign.

## Acceptance

- Exercise registration, login, token refresh after expiry, logout, reset/verification links, and supported social login/linking flows through same-origin and split-origin deployments.
- Verify rejected untrusted origins and document authorization behavior.
- Exercise chat between two users and reconnection after backend restart, including supported fallback transport.
- Confirm image/document delivery and compare UI screenshots with the existing appearance.
- Changing destinations requires configuration only; provider callback registration changes are documented external steps.

## Rollback

Retain the previous route/callback configuration and matching images. Account for cookie clearing and callback registration overlap during a separately approved cutover.
