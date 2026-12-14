# Local development

The quick start in the README covers the usual setup. This page has the details.

## Services

Install Docker with Compose, JDK 21, Node.js and Yarn 4.3.1. Spring and Next run
on your host; Compose runs PostgreSQL, MinIO and Mailpit. No certificates, hosts-file
entry, Nginx, or Node certificate configuration are required.

1. Start infrastructure from this backend directory:
   ```bash
   docker compose -f dev_setup/docker-compose.yml up -d --remove-orphans
   docker compose -f dev_setup/docker-compose.yml ps -a
   docker compose -f dev_setup/docker-compose.yml logs minio-init
   ```
   `minio-init` must exit with code 0. It creates the public bucket with public
   downloads and the private `skippit-proofs` bucket, without deleting objects. `--remove-orphans` removes the old local
   Nginx container when upgrading. Keep the same Compose directory/project name
   to retain the existing PostgreSQL and MinIO volumes. Do not use `down -v`.
2. Start Spring from your IDE with profile `dev`, or in a terminal:
   ```bash
   ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
   ```
3. From `../skippit-web`, follow its README to create `.env.local`, then run:
   ```bash
   corepack yarn install --immutable
   corepack yarn dev
   ```
4. Open `http://localhost:3000`. Always use localhost, including callbacks;
   switching the browser to 127.0.0.1 changes its cookies and stored login state.
   Next forwards `/api`, `/authentication`, `/oauth`, and `/chat` to Spring at
   `http://localhost:8080`, including WebSocket and SockJS requests.

PostgreSQL uses port 5432. MinIO serves S3 and public media on
`http://localhost:9000`; its console is `http://localhost:9001`. Both MinIO ports
are loopback-bound. The bucket is `skippit-media`, region `us-east-1`, access key
`skippit-local`, secret key `skippit-local-secret`. Returned media URLs start
with `http://localhost:9000/skippit-media/`. Images use Next's resizer; documents
open directly. No media passes through the API proxy.

Stop Spring/Next with Ctrl+C or the IDE stop button. Stop infrastructure with:

```bash
docker compose -f dev_setup/docker-compose.yml down
```

Named volumes preserve database rows and media. Personal certificates and trust
settings can remain installed; remove `NODE_EXTRA_CA_CERTS` from the Next launch
configuration. Existing disk uploads require the snapshot transfer procedure in `media-storage.md`.

Mailpit catches every email the backend sends: open `http://localhost:8025`.

## Private configuration

The `dev` profile works without secrets. To use real provider credentials, create the gitignored
`src/main/resources/application-local.yml`, put the secrets there and run with profile `local` (the
default). An older private file needs these updates:

- Keep its secrets and database settings. Copy the `storage`, `web`, and `security.cors` blocks from
  `application-dev.yml`. Under `security.authentication.jwt`, copy its
  `refresh-token-cookie` block. Set the Facebook callback to
  `http://localhost:3000`. Remove old explicit Google/Twitter callback URLs
  so the shared defaults use the new origin. Remove old filesystem upload paths.
  Local cookies have no Domain, use Path=/, HttpOnly and SameSite=Lax, and
  are not Secure. Shared production defaults still use Secure cookies.
- Remove any `allowed-origin-patterns` value: Spring refuses to start with one. List each exact
  frontend origin in `security.cors.allowed-origins` and `messaging.websocket.allowed-origins`.

## Social provider setup

Use separate development registrations; do not change production registrations.
Callback pages belong to Next, which sends the returned credentials to Spring.

- Google: in Google Cloud Console, open **Google Auth Platform → Clients**,
  select your development **Web application** client, add
  `http://localhost:3000/auth/login/google` and
  `http://localhost:3000/auth/link/google` under **Authorized redirect URIs**, and
  save. Under **Audience**, add your test users if the app is in Testing. Copy
  the client ID and secret into the local `google.consumer-id` and
  `google.consumer-secret` settings. Google explicitly permits HTTP localhost
  redirects: https://developers.google.com/identity/protocols/oauth2/web-server.
- X/Twitter: the application uses OAuth 1.0a. In your development app's **User
  authentication settings**, register `/auth/login/twitter` and
  `/auth/link/twitter` at `http://localhost:3000`, if accepted by the console.
  Store its consumer key and secret only in local backend configuration. X
  requires registered callbacks, but its current OAuth 1.0a documentation does
  not establish localhost acceptance. Provider verification remains pending:
  https://docs.x.com/fundamentals/authentication/oauth-1-0a/obtaining-user-access-tokens.
- Facebook: the frontend uses the JavaScript SDK popup, not a Next callback
  page. In a development app, configure the Website Site URL as
  `http://localhost:3000/`, enable JavaScript SDK login and add localhost to its
  allowed domains if supported. Set the same app ID in backend configuration and
  frontend `SKIPPIT_FACEBOOK_APP_ID`; keep the secret only in the backend.
  Meta documentation was rate-limited during this change, so HTTP localhost
  support is unverified: https://developers.facebook.com/docs/facebook-login/web/.

If a provider rejects HTTP localhost, stop and agree a separate approach; do not
switch to 127.0.0.1, restore certificates, or silently disable the provider.
Provider-console registrations and real social authentication are manual checks.
