# Operations

## Build and deploy

One image serves every environment. The profile selects the non-sensitive
values and the env file supplies the secrets (see `.env.example`).

### Build with Docker

```bash
docker build -t skippit-backend .
```

### Run with Docker

```bash
docker run --name skippit-back -d \
  --publish 127.0.0.1:8080:8080 \
  --env-file back.env \
  skippit-backend
```

A new destination needs no profile: put every value in the env file.
Logs go to standard output; read them with `docker logs <container>`.

### Production on yeet

Production runs on [yeet](https://yeet.tourik.dev) as three container apps:

| App | Definition | Address |
| --- | --- | --- |
| `skippit-api` | `yeet/` here: backend and PostgreSQL 18 | `https://api.skippit.gr` |
| `skippit-web` | `yeet/` in skippit-web | `https://skippit.gr`, `https://www.skippit.gr` |
| `skippit-media` | `yeet/skippit-media` in skippit-hosting: MinIO | `https://media.skippit.gr` |

To deploy, run the **Deploy to yeet** workflow from the repository's Actions
tab. It tests the chosen branch and stops if a test fails. Then it builds the
image and runs `yeet deploy`, with the `YEET_TOKEN` repository secret. To
deploy without the tests, from a computer logged in with `yeet login`:

```bash
cd yeet
docker compose build
yeet deploy
```

The backend runs the `prod` profile. Its secrets are yeet secrets
(`yeet secret set <NAME>`, value on standard input): `POSTGRES_PASSWORD`,
`SKIPPIT_SECURITY_AUTHENTICATION_JWT_BASE64SECRET`, `SKIPPIT_STORAGE_ACCESSKEY`,
`SKIPPIT_STORAGE_SECRETKEY`, `SPRING_MAIL_PASSWORD` (Brevo SMTP key),
`NAUSYS_PASSWORD`, `BRAINTREE_PRIVATEKEY`,
`SKIPPIT_SECURITY_PROVIDER_FACEBOOK_APPSECRET`,
`SKIPPIT_SECURITY_PROVIDER_TWITTER_CONSUMERSECRET` and
`SKIPPIT_SECURITY_PROVIDER_GOOGLE_CONSUMERSECRET`. Spring reads the database
password from `POSTGRES_PASSWORD`, so PostgreSQL and the backend share it.

The `prod` profile charges cards through Braintree's production environment.
Production on yeet takes no real payments yet: `yeet/compose.yml` points it at the
Braintree sandbox, with the sandbox account's merchant id and public key, and the
`BRAINTREE_PRIVATEKEY` secret holds that account's private key. To take real
payments, remove the four `BRAINTREE_*` values from `yeet/compose.yml` and set the
production account's `BRAINTREE_MERCHANTID`, `BRAINTREE_PUBLICKEY` and
`BRAINTREE_PRIVATEKEY` as yeet secrets: without them every checkout fails.

Every hour the backend asks Braintree about each charge that is not settled yet
(`skippit.booking.settlement.check-interval`). A charge the bank refuses marks its
bookings `PAYMENT_FAILED` and emails the admins. An owner's payout is due only after
the charge is settled.

To use another payment provider, write a class that implements `PaymentGateway`
for it and delete `BraintreePaymentGateway`: bookings and checkout only know the
interface. The website and the mobile app also need that provider's card form,
including the bank's security check (3-D Secure).

yeet accepts secrets only for an app that exists, and a first deploy that does
not start releases the name. To create the app again, first deploy a
placeholder service that answers HTTP on port 8080, set the secrets, then
deploy `yeet/`.

The backend gets 1 GB of memory, half of it for the Java heap. Decoding a
24-megapixel upload peaked at 873 MiB; at 768 MB the kernel killed it.

Rollback:

- Code: `yeet rollback` starts an earlier deploy's images and settings. yeet
  keeps the last 10 deploys.
- Data: yeet copies the PostgreSQL and MinIO volumes every night at 02:00 UTC
  and keeps 30 copies. `yeet restore --to <date>` in `yeet/` and in
  skippit-media's folder puts a night's copy back. Restore both apps to the
  same date, so file records and stored objects match.

## Database

Flyway applies `src/main/resources/db/migration` at startup, before the application accepts traffic. Hibernate validates the schema and does not change it. A fresh database needs an empty schema owned by the application role; that role is not a superuser. New or existing, the database must give that role the `CREATE` privilege, or already have the `btree_gist` extension.

PostgreSQL 18 is the version this schema is generated for. An external managed database is configured only with environment variables:

```bash
SPRING_DATASOURCE_URL=jdbc:postgresql://db.example.internal:5432/skippit?sslmode=require
SPRING_DATASOURCE_USERNAME=skippit
SPRING_DATASOURCE_PASSWORD=...
SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE=10
```

`SPRING_DATASOURCE_HIKARI_MAXIMUMPOOLSIZE` defaults to 10 when omitted.
