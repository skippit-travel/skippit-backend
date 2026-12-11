# Local stack

`local-stack/stack` starts everything the backend needs on this machine: PostgreSQL, MinIO, Mailpit and fakes for
every outside API, isolated from every other stack. Developers run the app from their IDE or terminal against it;
agents also run the app in a container, with any number of stacks at once.

Built with create-project-local-stack version 19.

## Commands

| Command | What it does |
| --- | --- |
| `local-stack/stack up` | Start the stack named after the current branch, or update it. The app runs on your machine. |
| `up --app` | Also run the app in a container, built from the current working tree. |
| `up --stubs` | Use the fake of every shared outside API, even one you set to `real`. |
| `up --mode <switch>=<mode>` | Pick one switch's mode, such as `--mode braintree=real`. |
| `up --name <name>` | Start a stack with another name. It gets free ports from the system. |
| `local-stack/stack down` | Stop the containers and keep their data and ports. Deletes the stack file until the next `up`. |
| `local-stack/stack destroy` | Remove the stack: containers, volumes, built images and its files. |
| `local-stack/stack status` | Show the stack's modes, ports and containers. |
| `local-stack/stack env` | Print the stack file: every port, address and value. |
| `local-stack/stack compose -- <args>` | Run `docker compose` on the stack, such as `compose -- logs -f app`. |

Every command takes `--name`; without it, the stack is the one named after the current branch.

## Run the app on your machine

1. Run `local-stack/stack up`. It writes `local-stack/.stack-<branch>.env` and links `local-stack/.stack.env` to it.
   When something else already holds the usual ports, such as `dev_setup/` or another worktree's stack, the stack
   gets free ports instead and says what holds the usual ones.
2. Start the app with profile `dev`, from your IDE or with `./mvnw spring-boot:run -Dspring-boot.run.profiles=dev`.
   The `dev` profile reads `local-stack/.stack.env` and logs one line at startup naming the stack it uses.
3. Read the addresses with `local-stack/stack env`: the API is `SKIPPIT_API_URL`, caught emails are at
   `SKIPPIT_MAIL_UI_URL`, uploaded media at `SKIPPIT_MEDIA_URL`.

Without a running stack the app uses its committed settings, with the usual ports (PostgreSQL 5432, MinIO 9000,
Mailpit 1025, API 8080) and the real outside APIs, as with `dev_setup/`. To run a second copy at once, add a git
worktree and run `local-stack/stack up` in it; each worktree has its own stack and stack file.

The tests need no stack: they start throwaway containers through Testcontainers and never read a stack's settings.

## Services

| Service | What it runs |
| --- | --- |
| `postgres` | PostgreSQL 18, database, user and password `skippit`. Flyway creates the schema on the app's first start. |
| `minio`, `minio-init` | S3 storage with the public bucket `skippit-media`; console on `STORAGE_CONSOLE_PORT`, user `skippit-local`, password `skippit-local-secret`. |
| `mailpit` | Catches every email; web UI and API on `MAIL_UI_PORT`. |
| `app` | The backend from the repo `Dockerfile`, profile `dev` (only with `--app`). |
| `nausys-stub`, `braintree-stub`, `google-stub`, `facebook-stub`, `x-stub`, `apple-stub`, `expo-stub` | Fakes of the outside APIs, from `stubs/<switch>/`. |

## Switches

Each outside API is shared: agents never call the real one without permission. A real mode reads its secret from
your shell environment, and `up` stops and names it when it is missing.

| Switch | Modes | Default | Shared | What the fake does not cover |
| --- | --- | --- | --- | --- |
| `app` | `host`, `container` | `host` | no | |
| `web` | `fixed` (`localhost:3000`), `given` (`SKIPPIT_WEB_ADDR`) | `fixed` | no | |
| `nausys` | `stub`, `real` (`NAUSYS_PASSWORD`) | `stub` | yes | Answers the ten catalogue calls with two companies, each with one yacht priced 5–25 June 2027, and one of each type. `POST /stub/fail/<path>` makes one call answer with Nausys status `ERROR`, `POST /stub/empty/<path>` with an empty list, until `POST /stub/pass/<path>` or `POST /stub/reset`. No real data volume or locations mapping. |
| `braintree` | `stub`, `real` (`BRAINTREE_PRIVATEKEY`) | `stub` | yes | Client token, sale, submit for settlement and void succeed; the nonce `stub-declined-nonce` declines the sale, and one containing `stub-lost-` sells but answers 504. Sales can be searched by order id, and refunded once `POST /settled/<id>` has settled them. Serves the browser Drop-in a client token whose configuration and card tokenization answer over TLS on `https://stub.braintreegateway.com:<BRAINTREE_STUB_CLIENT_API_PORT>`: the browser must map that name to `127.0.0.1`, accept the stub's self-signed certificate and, in Chrome 142 or later, run with `--disable-features=LocalNetworkAccessChecks` (the card fields come from Braintree's public `assets.braintreegateway.com`, which Chrome otherwise stops from calling a local address). The Drop-in's script and card fields still load from Braintree over the internet. The card `4000111111111115` gets a declined nonce. No validation errors, 3-D Secure, PayPal or webhooks. |
| `nausys` | `stub`, `real` (`NAUSYS_PASSWORD`) | `stub` | yes | Answers the ten catalogue calls with two companies, each with one yacht priced 5–25 June 2027, and one of each type. `POST /stub/fail/<path>` makes one call answer with Nausys status `ERROR`, `POST /stub/empty/<path>` with an empty list, until `POST /stub/pass/<path>` or `POST /stub/reset`. Keeps reservations in memory: occupancy, options and bookings work on them. No real data volume or locations mapping. |
| `braintree` | `stub`, `real` (`BRAINTREE_PRIVATEKEY`) | `stub` | yes | Client token, sale, submit for settlement and void succeed; the nonce `stub-declined-nonce` declines the sale, and one containing `stub-lost-` sells but answers 504. Sales can be searched by order id. Serves the browser Drop-in a client token whose configuration and card tokenization answer over TLS on `https://stub.braintreegateway.com:<BRAINTREE_STUB_CLIENT_API_PORT>`: the browser must map that name to `127.0.0.1`, accept the stub's self-signed certificate and, in Chrome 142 or later, run with `--disable-features=LocalNetworkAccessChecks` (the card fields come from Braintree's public `assets.braintreegateway.com`, which Chrome otherwise stops from calling a local address). The Drop-in's script and card fields still load from Braintree over the internet. The card `4000111111111115` gets a declined nonce. No validation errors, 3-D Secure, PayPal or webhooks. |
| `google` | `stub`, `real` (`SKIPPIT_SECURITY_PROVIDER_GOOGLE_CONSUMERSECRET`) | `stub` | yes | The authorize page redirects straight back with a code; every code logs in the same verified user. No consent screen or bad codes. Serves a JWKS and mints ID tokens for the native login: `POST /stub/id-token` with claims to override (`sub`, `email`, `aud`, `exp`, ...) answers `{"idToken"}`. |
| `facebook` | `stub`, `real` (`SKIPPIT_SECURITY_PROVIDER_FACEBOOK_APPSECRET`) | `stub` | yes | Every token is the same user. No token validation; the JavaScript SDK popup runs in the frontend and is not faked. Serves a JWKS and mints Limited Login tokens with `POST /stub/id-token`, as the `google` fake does. |
| `apple` | `stub`, `real` | `stub` | yes | Serves a JWKS and mints Sign in with Apple identity tokens with `POST /stub/id-token`, as the `google` fake does; the default user has a private relay email. No authorization codes, token revocation or server-to-server notifications. The real mode reads only Apple's public keys. |
| `x` | `stub`, `real` (`SKIPPIT_SECURITY_PROVIDER_TWITTER_CONSUMERSECRET`) | `stub` | yes | Request token, authorize redirect, access token and profile always succeed for one user. No signature checks or users without email. |
| `expo` | `stub`, `real` (`SKIPPIT_PUSH_EXPO_ACCESSTOKEN`, exported empty when the Expo project has no enhanced push security) | `stub` | yes | The push send call answers one ticket per message: `DeviceNotRegistered` for a token containing `stub-unregistered`, `ok` for others. A token containing `stub-slow` holds the answer 8 s, one containing `stub-error` makes the whole call answer 500. `GET /stub/sent` lists every message received as `{"authorization", "message"}`, `POST /stub/reset` empties it. No receipts, rate limits or delivery. |

The `web` switch sets the frontend address that emails and social-login redirects point to. The frontend's stack
starts this stack with `--mode web=given` and `SKIPPIT_WEB_ADDR` set to its own `localhost:<port>`.

The image build needs internet for: Docker Hub (`eclipse-temurin` and `python` base images),
`repo.maven.apache.org` (the Maven wrapper, Maven and the dependencies) and `dl-cdn.alpinelinux.org` (the Braintree
fake's `openssl`, for its certificate).

## Needs

No other repository. The frontend (`skippit-travel/skippit-web`) calls this backend and starts this stack; the
backend never calls it.

## Provides

| Value | What it is |
| --- | --- |
| `SKIPPIT_API_URL` | The backend's address on this machine. |
| `SKIPPIT_MEDIA_URL` | Public base address of uploaded media, including the bucket. |
| `SKIPPIT_MAIL_UI_URL` | Mailpit's web UI and API, to read the emails the backend sent. |

## Decisions

- 2026-12-09: Fakes for all five outside APIs (Nausys, Braintree, Google, Facebook, X); their addresses became settings that default to the real ones.
- 2026-12-09: All five outside APIs are shared, so `--stubs` fakes them, and the fakes are also the default for `up`.
- 2026-12-09: A real mode reads its secret from the shell environment and `up` stops when it is missing; real connections were not proved when the stack was built.
- 2026-12-09: The `dev` profile accepts any `http://localhost:<port>` origin, so a future frontend stack on any port can call the backend.
- 2026-12-09: Tests use Testcontainers; `StorageIntegrationTest` runs in every test run and its restart test was removed.
- 2026-12-09: No other repository is started: the frontend calls the backend, never the other way round.
- 2026-12-09: MinIO comes from `cgr.dev/chainguard/minio`, pinned by digest, in the stack, `dev_setup/` and the tests, because Docker Hub removed `minio/minio` and `minio/mc`.
- 2026-12-09: The `dev` profile reads the frontend address from `WEB_ADDR` (default `localhost:3000`); the `web` switch lets the frontend's stack set it to its own port.
- 2026-12-10: The `google`, `facebook` and new `apple` fakes mint ID tokens for the native social logins with a fresh RSA key per start, in plain Python shared through `stubs/idtoken.py`, so their images build from `stubs/` and need no packages.
- 2026-12-10: A fake of the Expo push API (`expo`), so push notifications for the mobile app can be checked without a phone.
- 2026-12-10: The Braintree fake serves the browser Drop-in on a Braintree host name over TLS, because the Drop-in accepts only Braintree's domains over https; the browser maps the name to the stub and accepts its self-signed certificate.
