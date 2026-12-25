# skippit-back: project facts for verify-skippit

The backend of Skippit: a REST API under `/api/**` and `/authentication/**`, chat over STOMP on a WebSocket at `/chat`,
media in S3-compatible storage, emails, and two scheduled jobs. There is no UI in this repository: the frontend
(`skippit-travel/skippit-web`) is another repo and the run never starts it.

## Drivers

- **curl**, through `bin/api`, for every REST route. The backend has no screens of its own.
- **Node 24's built-in WebSocket**, through `bin/stomp`, for chat (STOMP `CONNECT`, `SUBSCRIBE`, `SEND`). The user chose
  this helper over leaving chat undriven. It needs no npm package.
- `bin/db` (psql) and `bin/mail` (Mailpit's API) read side effects: rows and sent emails.

## Isolation

Isolation level: full. `local-stack/stack` builds an isolated, disposable stack per name, with its own free ports.

- The run owns the stack named after `$VERIFY_RUN_ID` (`verify-<6 hex>`, lanes `verify-<6 hex>-l<n>`): the Compose project
  `skippit-<run id>` with its containers, volumes and network, labeled with that project and with
  `com.docker.compose.project.working_dir` = this checkout's `local-stack/`. Its record files are
  `local-stack/.stack-<run id>.{json,lock,env}`.
- `chat-stomp-connect` runs alone and starts a second dev JVM bound to loopback on a random port.
  It uses this stack's services and stops the JVM in recipe cleanup. Only that JVM loads
  `libfaketime` (Linux, installed under `/usr/lib` or unpacked locally with `apt-get download` and
  `dpkg-deb`). The stack and host clocks keep real time.
- With `VERIFY_APP=dev` the run also owns one host process group: `./mvnw spring-boot:run`, started through `bin/detach setsid`,
  whose leader's pid is in `.cache/runs/<run id>/app.pid` and whose environment holds `VERIFY_RUN_ID=<run id>`.
- `--stubs` replaces every shared outside API with the stack's fake: Nausys, Braintree, Google, Facebook, Apple, X and
  Expo. No run
  ever calls a real one.
- Out of reach: a real Braintree charge, decline or webhook; real social-provider consent screens, bad codes or token
  checks; real Nausys data volume and the exact shape of its errors. The stubs below succeed unless a recipe asks
  them to fail.

## Environment

- `bin/launch.sh` runs `local-stack/stack up --stubs --name <run id>` (plus `--app` with `VERIFY_APP=build`), copies the
  stack file to `.cache/runs/<run id>/stack.env`, starts the dev app when `VERIFY_APP=dev`, and waits up to 300 s until
  the account `verify-ready` signs in and reads `GET /api/settings/personal`.
- It exports the timer overrides below into the stack's environment; `local-stack/compose.yaml` passes them to the app
  container.
- `bin/cleanup.sh` stops the dev app's process group (only when its environment names the run), runs
  `local-stack/stack destroy --name <run id>`, and checks that no container, volume, network, record file or process of
  the run remains.
- `bin/doctor.sh` checks that postgres, minio, mailpit (and app, for `build`) of `skippit-<run id>` run from this checkout,
  that the dev app's process group holds the API port, and that `verify-ready` signs in. Each probe retries for 30 s.
- First `bin/verify up` with `VERIFY_APP=build`: 29 s when Docker's build cache already holds the Maven layers; a cold
  image build adds the Maven download and compile (a few minutes). A second `up` with nothing changed: 2 s.
- A second `up` rebuilds the app image when `src/`, `pom.xml` or `Dockerfile` changed and recreates the app container
  (about 25 s); a stub is rebuilt when its `local-stack/stubs/<name>/` changed. With `VERIFY_APP=dev` it always restarts
  the dev app: `reloads` is empty because `./mvnw spring-boot:run` reloads no folder by itself. The database keeps its rows: change, rename or renumber an applied migration only after `verify down`.
- One copy uses about 600 MB: app 350–400 MiB (limit 1 GiB, heap 50%), PostgreSQL 60–75 MiB, MinIO 72 MiB, Mailpit and
  each stub about 12 MiB (limits 64 MiB). Lanes are separate stacks with their own ports, so they never clash.

## Sign-in and data

- `account <name> [user|business|admin]...` signs up `<name>@example.test` with password `Verify-pass-1` through
  `POST /authentication/register`, confirms it through `PUT /authentication/confirm`, and prints the user id. Only the
  admin role is inserted directly (`skp_user_role_assoc`, role 1), because nobody can give it to themselves. Without a
  role the account gets `role.user`.
- `verify-ready` (role user) exists in every run; `verify-fixtures` (admin) once `bin/country` ran. Check:
  `db "select email, status from skp_user where email like 'verify-%'"`.
- Reference data from Flyway `V2__reference_data.sql`: roles 1 admin, 2 business, 3 user; 9 languages, 22
  qualifications, 4 tags, 24 email templates.
- **Greece is seeded** by `V28__shared_geography.sql` with its market open: ISO `GR`, 10 regions, about 80 destinations and
  6 marinas (Kos, Rhodes, Alimos, Olympic, Lefkas, Gouvia), none with coordinates. Check:
  `db "select count(*) from skp_place where kind = 'DEPARTURE_POINT'"` → 6 before any drive. Never change a seeded place
  or Greece itself: every drive shares them. Give a recipe its own region or country for anything it disables, moves or
  closes. Other countries are address countries made with `bin/country`, their market closed.
- Places are found by ref (`place:<id>`, `country:<id>`); `bin/place ref <English name>` prints one. Crew search, yacht
  search, overviews and bookings take refs, not names.
- `bin/launch.sh` saves one baseline `skp_settings` row when the table is empty: VAT 24, commission 10 PERCENTAGE, high
  season 2027-07-01 to 2027-08-31, refund days 60/30/90/60. Without high-season dates `GET /api/bookings/overview` and
  `POST /api/bookings` answer 500 (`BookingService.isHighSeason`). Bookings in June 2027 are low season. Only recipes
  in the `marketplace` group change the row, through `PUT /api/admin/settings` (the app does not see a `bin/db` change), and
  restore it in their cleanup.
- `bin/launch.sh` imports the Nausys stub's catalogue once (`bin/yacht nausys-sync`) through the admin import, as an admin
  would. Greece is the only open market, so these yachts are searchable: `Stub Breeze` (4001) and `Stub Gale` (4002) at
  Alimos Marina, `Stub Drift` (4003), `Stub Kos` (4004) and `Stub Patchwork` (4007). The supplier's Alimos Marina resolves
  to the seeded one by name, so they show in searches of Athens, Attica and Greece. `Stub Bay` (4005) is not searchable
  until an admin decides the place review of the ambiguous location "Kos", nor `Stub Split` (4006) while Croatia is closed.
  Check: `bin/yacht nausys 4001` and `bin/yacht nausys 4002` each print a listing id.
- Yachts: a listing (`skp_yacht`, the product) sells one boat (`skp_vessel`), departs from its schedule
  (`skp_yacht_schedule`), and books through its booking connection (`skp_provider_connection`; none means a local listing).
  The migration seeds one Nausys connection with account `default`; a boat's Nausys id is an `skp_external_ref`.
  `bin/yacht` finds and moves listings, creates connections (`yacht connection`) and removes them with what they imported
  (`yacht forget`); `bin/search-product yacht` makes a local listing with no connection. Yacht requests and trips need the
  `quote.id` of `GET /api/bookings/overview` with `guests`. A recipe that changes Stub Breeze's or Stub Gale's sources, or
  adds a Nausys reference, shares `marketplace` and puts them back in its cleanup.

The runner accepts one group per recipe. The `marketplace` group covers settings and their readers,
the shared image bucket, Nausys data and registration templates. Yacht listings use both storage and
Nausys, and the language recipe checks both registration and booking mail. These overlaps require
the same group. The storage outage recipe runs alone because it also samples all database sessions.

## Timers

| Timer | Production | In the run | How |
| --- | --- | --- | --- |
| `StorageDeletionDrain.drain` (retries S3 deletions that failed after commit) | first after 1 min, then every 10 min | 5 s, then every 5 s | `SKIPPIT_STORAGE_DELETIONDRAIN_{INITIALDELAY,DELAY}` (settings added for this skill, user's choice) |
| `NausysSchedules` catalogue import | nightly at 02:00 UTC+1; off by default, turned on in `yeet/compose.yml` | on, same schedule | left undriven: recipes start the import through the admin route (`bin/yacht nausys-sync`) |
| `NausysSchedules` occupancy read (which yachts are taken at Nausys) | every 1 h; off by default, turned on in `yeet/compose.yml`; a company unread for 2 h 5 min hides its dated availability | on, every 5 s, stale after 20 s | `SKIPPIT_NAUSYS_RESERVATIONS_{ENABLED,INTERVAL,STALEAFTER}` |
| `SupplierRecovery` (rechecks supplier work that is due or was interrupted) | every 2 min | every 2 s | `SKIPPIT_BOOKING_SUPPLIERRECOVERY_CHECKINTERVAL`; an option's deadline is moved with `bin/db` (`skp_booking.supplier_deadline`) |
| `UnreadMessageEmailer.sendEmails` (emails people about unread chat messages) | every 1 min, for messages unread for 5 min | every 1 s, for messages unread for 5 s | `SKIPPIT_MESSAGING_UNREADEMAIL_{CHECKINTERVAL,DELAY}` |
| `BookingRequestExpirer.expireRequests` (cancels booking requests unanswered for 24 hours) | every 1 min | every 1 s, still after 24 h: a recipe moves `skp_booking.inserted_at` back with `bin/db` | `SKIPPIT_BOOKING_REQUESTEXPIRY_CHECKINTERVAL` |
| `BookingRequestExpirer.expireUnpaidInstantBookings` (cancels instant bookings unpaid for 30 minutes) | every 1 min | every 1 s, still after 30 min: the same way | the same |
| `BookingRequestExpirer.expireUnpaidApprovals` (cancels approved bookings whose customer did not pay with another card in 24 hours) | every 1 min | every 1 s, still after 24 h: a recipe moves `skp_booking.payment_due_at` back | the same |
| `BookingRefunder.refundBookings` (returns the money of canceled and rejected paid bookings) | every 10 min | every 1 s | `SKIPPIT_BOOKING_REFUND_CHECKINTERVAL` |
| `PaymentSettlementChecker.checkSettlements` (asks Braintree whether charged payments were settled or refused) | every 1 h | every 1 s | `SKIPPIT_BOOKING_SETTLEMENT_CHECKINTERVAL` |
| Chat client heartbeat timeout | 75 s of silence (3 × 25 s) | advance the second JVM's wall clock 90 s after observing 20 s of traffic | `libfaketime` reads the recipe's offset file. The monotonic clock and the broker's polling interval stay unchanged. |
| Access token lifetime | 600 s | 600 s | never waited out: `signin` signs in again after 480 s; an expired token is a JWT the recipe signs itself with the dev profile's `base64-secret` |
| Refresh token lifetime | 604800 s | same | set `skp_refresh_token.expiration` in the past with `bin/db` |
| Rate limit periods (`RateLimit`) and the cleanup of ended ones (`RateLimiter.removeEndedWindows`) | 15 min and 1 h, cleanup every 10 min | same | left undriven: a recipe takes a fresh address instead of waiting |
| Password-reset token lifetime (`ForgotPasswordRest.RESET_TOKEN_LIFETIME`, 1 h) | 1 h | same | set `skp_user.forgot_password_token_expires_at` in the past with `bin/db` |

All the overrides come from `bin/launch.sh`. Recipes about Nausys data, deletion retries or unread-message emails rely on them.

## Stubs

Each answers on `localhost:<NAME>_STUB_PORT` (env.sh exports it) and `GET /health`. Only Braintree stores data; only the Nausys switches below are state. Braintree,
Google, Facebook, X and Nausys can fail on demand. A stub change takes effect after the next `bin/verify up`, which rebuilds it.

- **nausys**: the catalogue calls of the Agency API, shaped as its guide describes: Greece and Croatia, three companies
  (`Stub Charter` 1001 and `Stub Fleet` 1002 sharing Alimos Marina, `Stub Adriatic` 1003 in Split), a second marina and an
  ambiguous location "Kos" on Kos, and the yachts listed above. Stub Drift moves from Alimos to Kos Marina on 1 July 2027,
  Stub Kos cannot be booked fixed, and Stub Patchwork has an overlapping price, a USD price, a check-in period without days
  and a minimum stay. In November 2027 it moves to "Lavrion, main port" in the combined Athens area/Saronic/Peloponese
  region. `freeYachts` quotes the list price, the client price after a discount, the agency price, the deposit and the
  obligatory extras. The yachts have two remote
  photos, `main.png` and `deck.png`, that the stub itself serves at `http://localhost:$NAUSYS_STUB_PORT/skippit-media/nausys/<yacht id>/`
  (a path the web app accepts as a remote image). Stub Breeze takes check-in and check-out on any day, Stub Gale only on Saturdays. Stub Fleet also
  has an owner fleet, `Stub Harbour` (4008), `Stub Lagoon` (4009) and `Stub Cove` (4010) at Alimos Marina, left out of the catalogue
  until `POST /stub/show/<yacht id>`, so the launch sync never lists them; `POST /stub/reset` leaves them out again. Check: `curl -s localhost:$NAUSYS_STUB_PORT/health`. `POST /stub/fail/<path>`
  (such as `yachts/1001` or `charterCompanies`) makes that call answer `"status":"ERROR"`, `empty/<path>` an empty list,
  `down/<path>` 503, `shrink/<path>` a shorter list and `malformed/<path>` a body that is not JSON. Each lasts until
  `POST /stub/pass/<path>` or `POST /stub/reset`. `POST /stub/unnamed/<yacht id>` lists that yacht with an empty name and
  `hide/<yacht id>` leaves it out, `POST /stub/discount/<percent>` gives every quote a discount, `delay/<ms>` slows every
  call, and `GET /stub/concurrency` reports the most calls in flight at once since `POST /stub/concurrency` reset it.
  It also keeps reservations: the occupancy of a company and year, `createInfo/`, `createOption`, `createBooking`, `stornoOption`,
  `options` and `reservations` work on them. `curl -s localhost:$NAUSYS_STUB_PORT/stub/reservations` lists them,
  `POST /stub/reserve` with `{"yachtId", "from": "dd.MM.yyyy", "to", "type"}` adds one another agency made (`RESERVATION`,
  `OPTION` or `SERVICE`), `POST /stub/lapse/<id>` ends one, and `POST /stub/price/<amount>` sets what Nausys asks (170 EUR a day
  otherwise). `POST /stub/unapproved` makes every later option wait for the charter company's approval
  (`"approved": false`) until `POST /stub/approve/<id>` approves one. `curl -s localhost:$NAUSYS_STUB_PORT/stub/calls` counts
  every Nausys call the app made by path since the stub started. `fail/<path>` takes these calls by their full path, such as `booking/v6/createOption` or
  `yachtReservation/v6/occupancy/1001`, `drop/<path>` makes the call work but answer 504, and `reject/<path>` answers 400 without doing it. The run has booking at Nausys on
  (`skippit.nausys.bookings.enabled`, off in production), so a request for a stub yacht holds an option at the stub once
  the yacht side accepts, and books it once the payment is captured: reset it and read the reservations again in the cleanup, or its days stay taken. The switches live in the stub for the whole run, so only
  recipes marked `# shares: marketplace` use it, and reset it in their cleanup.
- **braintree**: client token, sale, submit for settlement and void succeed; the nonce `stub-declined-nonce` makes the sale
  fail (`Result.isSuccess` false), and a transaction id that starts with `stubfail` makes submit for settlement, void and refund fail; one
  that starts with `stubnosettle` fails only submit for settlement; one that starts with `stubflaky` answers its first submit for settlement with a 500 and settles the next; one that starts with `stubheldsettle` holds its submit for settlement unanswered until `POST /release/<transaction id>` (at most 20 s). A
  nonce containing `stub-tx-<id>` gets the transaction id `<id>`, others get `stubtx01`. A sale sent with
  submit for settlement answers `submitted_for_settlement`, others `authorized`. No webhooks.
  It keeps every sale it received in memory, declined ones too: `curl -s localhost:$BRAINTREE_STUB_PORT/sales` →
  `[{"nonce","amount","orderId"}]`, the amount as sent (`"452.07"`). Send a fresh nonce per check and filter by it.
  A nonce containing `stub-held-` holds its sale unanswered until `POST /release/<nonce>` (at most 20 s), to drive what
  happens while a checkout waits on Braintree. A nonce containing `stub-commitfail-` gets the transaction id
  `stubcommitfail`. A nonce containing `stub-lost-` makes the sale go through but answers 504, as when the reply is lost;
  `stub-lost-processing-` also leaves the sale `authorizing`. `curl -s localhost:$BRAINTREE_STUB_PORT/transactions` lists
  every sale that went through with its `id`, `orderId`, `status` and `amount`, the search by order id answers from that
  list, `POST /refund/<transaction id>` marks one refunded, and `POST /settled/<transaction id>` marks one settled, as
  Braintree does about a day after the charge; `POST /declined/<transaction id>` marks one refused at settlement instead. `curl -s localhost:$BRAINTREE_STUB_PORT/refunds` → `[{"id","amount"}]`
  lists every refund the app asked for, refused ones included. Settlements and voids are kept too, refused ones included: `curl -s localhost:$BRAINTREE_STUB_PORT/settles`
  and `/voids` → `["<transaction id>"]`.
  The client token is a real one for the browser Drop-in: its configuration and card tokenization answer over TLS on
  `https://stub.braintreegateway.com:$BRAINTREE_STUB_CLIENT_API_PORT` (the Drop-in accepts only Braintree's domains
  over https), with a self-signed certificate, so a browser maps the name to `127.0.0.1` (`--host-resolver-rules`), ignores certificate
  errors and, from Chrome 142, runs with `--disable-features=LocalNetworkAccessChecks`: the card fields load from Braintree's
  public `assets.braintreegateway.com` (so the Drop-in needs the internet), and Chrome stops such frames from calling a local address;
  curl reaches it with `-k --resolve stub.braintreegateway.com:$BRAINTREE_STUB_CLIENT_API_PORT:127.0.0.1`. Tokenizing
  `4000111111111115` gives the nonce `stub-declined-nonce-<n>`, any other card `stub-card-nonce-<n>`;
  `curl -s localhost:$BRAINTREE_STUB_PORT/cards` → `[{"nonce","lastFour","cardholderName"}]`.
- **google**: the authorize page redirects back with a code; every code is the verified user `google.user@example.test`
  (id `100000000000000000001`).
- **facebook**: every token is `facebook.user@example.test` (id `200000000000001`); no token validation.
- **ID tokens** (native sign-in): the google, facebook and apple stubs each serve a JWKS with a fresh RSA key per start
  and mint signed ID tokens: `curl -s -X POST localhost:$<NAME>_STUB_PORT/stub/id-token -d '{"sub": "...", ...}'`
  answers `{"idToken"}`; any claim in the body overrides the default (Google audience `skippit-dev-ios`, Facebook the
  dev app ID, Apple `gr.skippit.app.dev` with a private relay email).
- **apple**: only the JWKS and the ID-token mint above; Apple has no web login here.
- **x**: request token, authorize, access token and profile always succeed for `x.user@example.test` (`xavier_ex`).
- **expo**: the push send call keeps every message and answers one ticket per message. A token containing
  `stub-unregistered` gets `DeviceNotRegistered`, one containing `stub-slow` holds the answer 8 s, one containing
  `stub-error` makes the whole call answer 500. `curl -s localhost:$EXPO_STUB_PORT/stub/sent` →
  `[{"authorization", "message": {"to", "title", "body", "data", "sound"}}]`; filter by your own token, never reset it.
- Failure modes, chosen by the value the recipe sends: Google `authenticationCode` `stub-google-refused` makes userinfo
  answer 401 (`social.google.user.not.found`); Facebook `fbAccessToken` `stub-facebook-no-profile` gives a profile with
  no id, `stub-facebook-no-email` one with no email; X `oauthVerifier` `stub-x-no-profile` and `stub-x-no-email` do the
  same for X. A no-email login creates a user with a null email: delete it with `bin/db` in cleanup.

Every social login of a stub therefore lands on the same user: a recipe that signs in with one provider shares that
user with every other recipe of that provider. Mark such recipes `# shares: <provider>-user: the one stub user`.

## Helpers

All are on `PATH` in a recipe and work by hand from the repository root (`.agents/skills/verify-skippit/bin/<name>`).

- `api --as verify-x-owner --expect 201 --json '{"name":"verify-x-1"}' POST /api/companies` prints the body; fails with
  status and body on stderr unless the status matches `--expect` (a regex, default `2..`). Sends `Origin` and
  `X-Skippit-Request: 1` always; `--token <jwt>` instead of `--as`. Extra curl args (`-F`, `-H`, `--data-raw`, `-D`,
  `-b`) go **after** `METHOD path`; before it only `--as`, `--token`, `--expect`, `--json` and `--max-time`. It prints
  the body, so never add `-o` or `-w`. 30 s limit.
- `account verify-x-owner business` → user id (cached per run). `account --password` prints the password.
  Leave accounts to `bin/verify down`: a deleted account keeps its row and its email.
- `signin verify-x-owner` → bearer token, cached for 480 s.
- `db "select status from skp_user where email = 'verify-x-owner@example.test'"` → rows as `a|b`, no header. 10 s connect limit.
- `mail verify-x-owner@example.test 'Verify email'` → newest matching email as JSON `{Subject, To, Text, HTML}`; waits 20 s.
- `stomp --as verify-x-owner --subscribe /topic/conversations/7/messages --send /app/chat/7 '{"content":"hi","uuid":"u1"}' --receive 1`
  prints each MESSAGE as `{"destination","body"}`. It waits for the requested messages or, with `--receive 0`,
  the DISCONNECT receipt. Check delivery separately in that case. The default timeout is 20 s (`--timeout`). `--expect-error 'not allowed'` passes when the
  server's ERROR frame says so. `--frame <command> <destination> <json>` sends a frame with another command, such as
  `MESSAGE`, in place of `SEND`.
- `stomp-raw --as verify-x-a "STOMP|accept-version:1.2|host:localhost|Authorization:Bearer @token"` sends raw frames
  (`COMMAND|header:value|...`, `@token` is the account's token) and prints the frame answering each as
  `{"command","headers"}`.
- `conversation verify-x-a verify-x-b` → id of a new `msg_conversation` row between the two accounts;
  `conversation --delete <id>` removes it with its messages.
- `skipper verify-x-own` → id of a skipper listing filled through every listing step (photos, a company in its own
  country `verify-x-own-greece`, all of Greece as its departure area, one qualification), submitted with ID photos and
  approved ACTIVE by `verify-fixtures`; `--status PENDING` stops after the submit. Cached per owner per run; about 3 s.
- `search-product skipper verify-x-s --types COOK --licence SAILBOAT --lang lang.greek --region verify-x-r --location verify-x-l --days 2028-05-01..2028-05-05:100 --min 2 --max 6 [--instant]`
  → id of an ACTIVE skipper inserted straight into the database with availability days; `search-product yacht <name>
  --days ...`; `search-product booking <product id> <account> <from> <to> APPROVED` → booking id; `--delete <ids>` and
  `--delete-geo <prefix>` clean up. Create the owner account with its role first, or it is made a plain user.
  `--region` makes (or reuses, by English name, a seeded one too) a region in Greece, `--location` a departure point under
  it. A skipper departs from the location, else the region, else all of Greece, and gets no crew type unless `--types`
  gives one (a trip needs `SKIPPER`). A yacht departs from the location, else from Alimos Marina.
- `place ref <English name>` → `place:<id>`; `place greece` → `country:<id>` of Greece.
- `country verify-x-greece` → id of an address country created through the admin API, market closed. ISO codes are
  unique: it takes the first two letters of the last word when free, else a free code from `XA` on.
- `env-value SKIPPIT_API_URL` prints one run value (also `SKIPPIT_MAIL_UI_URL`, `SKIPPIT_MEDIA_URL`, `DB_PORT`, `*_STUB_PORT`).

## Quick look

Run these from the repository root after `.agents/skills/verify-skippit/bin/verify up`. Each look replaces the previous look's evidence.

Read personal settings with the cached `verify-ready` sign-in (under 1 s). Change the path and the `jq` check for another route.

```bash
.agents/skills/verify-skippit/bin/verify look <<'EOF'
api --as verify-ready GET /api/settings/personal | tee "$EVIDENCE/settings.json" | jq -e 'select(.email == "verify-ready@example.test")'
EOF
```

Run the stub catalogue import manually and check its three fleet runs (2 s). Use `yacht nausys-occupancy` and check its health response for an occupancy refresh.

```bash
.agents/skills/verify-skippit/bin/verify look <<'EOF'
yacht nausys-sync | tee "$EVIDENCE/sync.json" | jq -e 'select(length == 3 and all(.[]; .kind == "FLEET" and .trigger == "MANUAL")) | map({kind, trigger})'
EOF
```

Open chat with the same account and check the server's `CONNECTED` frame (under 1 s). Pass another frame to `stomp-raw` after `CONNECT` to check its reply.

```bash
.agents/skills/verify-skippit/bin/verify look <<'EOF'
stomp-raw --as verify-ready 'CONNECT|accept-version:1.2|host:localhost|heart-beat:0,0|Authorization:Bearer @token' | tee "$EVIDENCE/connect.json" | jq -e 'select(.command == "CONNECTED" and .headers["user-name"] == "verify-ready@example.test")'
EOF
```

## Focused checks

- Tests: `./mvnw test` (needs Docker; Testcontainers starts its own services). One class: `./mvnw -q -Dtest=<Class> test`.
- Lint and type checks: `./mvnw -q -DskipTests compile` (no linter is configured).

## Gotchas

- An anonymous call to a protected route gets **403**, not 401: `SecurityConfig` uses `Http403ForbiddenEntryPoint`.
- Every non-GET `/authentication/**` call needs an allowed `Origin` and `X-Skippit-Request: 1`; `bin/api` sends both.
  To check the guard, call `curl` yourself without them.
- Ids come from global sequences and almost nothing is unique by name: posting the same company twice creates two
  rows. Countries are unique by ISO (409), places by English name under one parent (409). Find your rows by your `verify-<feature>-` prefix or by the ids you saved, never by "the only one".
- A record of another user answers 404 (`GET /api/companies/<other's id>`), and that user's list is empty.
- An unknown id in a body answers 400. Where it still gives **500**, with a `DataIntegrityViolationException` in
  `server-errors.txt`, that is a product defect to report, not a recipe error.
- Enums stored with `@Enumerated` default are ordinals in the database: `skp_settings.commission_type` 0 = FIXED,
  1 = PERCENTAGE.
- Admin country bodies take `nameTranslations: {textEN, textEL, ...}`; `name` alone is refused with
  `country.nameTranslations.textEN.null`.
- `docker logs` of the app container (`server-errors.sh`) is the only app log in `build` mode; the management port
  (actuator) is not published. Save `server-errors.sh` output to a file before reading it: piping it into `head` under
  `pipefail` exits 141.
- The sign-in username `<name>@example.test` may be at most 50 characters (`POST /authentication/token` answers 400
  "size must be between 1 and 50"), so account names stay at 37 characters or fewer: `verify-skl-qual-$$-own`, not the
  full feature name.
- Accounts survive between drives of a run, and a deleted one keeps its row and its email. A recipe that changes or
  deletes an account (password, email, registration) or creates a skipper uses a per-drive suffix (`$$` or `$RANDOM`),
  or resets its rows with `bin/db` first.
- A user owns one skipper listing: a second `POST /api/business/listings/skippers` answers 400. Delete it with
  `DELETE /api/business/listings/skippers/{id}`, which marks it DELETED.
- A skipper stores one crew type: two types give 500 (`skp_crew_type_assoc` has `crew_fk` alone as primary key). A
  listing `PUT` without `qualifications` drops them all, so resend them on every save.
- Uploads declare `meta` (`/qualifications`) and `frontMeta`/`backMeta` (listing submit) optional, but a missing one
  gives 500, and logos refuse a missing `meta` with 400: always send `meta={"orientation":1}`. A USER upload to `/api/media` takes no `owner`.
- Admin `POST` of tags needs `"status":"ACTIVE"`, or the status is null and no public list shows the row; a country
  without a status is ACTIVE, and a place takes only `ACTIVE` or `DISABLED`. The status enum has no `INACTIVE`: use `HIDDEN` or `DISABLED`. Admin `PUT` replaces every
  field, `status` included: send full bodies, and never change a seeded row.
- Admin deletes of tags, languages and qualifications are soft (status `DELETED`), and `skp_tag.title` stays unique:
  give tag titles a per-drive suffix. Deletes of countries and places are hard, answer 404 for a missing one and 409
  while anything uses it: delete child places first.
- Every one of the 24 email events has a seeded active template; a recipe that creates one soft-deletes the seeded one
  and restores it, marked `# shares:`. Mailpit keeps mail across drives: count mail only to a fresh recipient per drive.
- Rate limits (429) never reach a recipe's own calls: the run's calls come from a private address, which has no limits
  per address. A recipe gets limited only by sending a public `X-Forwarded-For` (the `dev` profile trusts it), a fresh
  one per drive, or by failing 120 logins for one email in an hour.
- Passwords are stored as `{bcrypt}...`. In dev the guard allows any `http://localhost:<port>` origin; use
  `http://127.0.0.1:<port>` as a refused one. The guard's 403 has an empty body, CORS answers "Invalid CORS request".
- Login's `id_token` is an object `{id, name, accountComplete}`. Register also issues a refresh token.

- The production build's error bodies carry no `message`: Spring hides the reason of a `ResponseStatusException`, and only `OwnerYachtErrorAdvice` controllers and `QuoteConflictException` (quote.changed, quote.expired) add one. Tell refusals apart by status plus stored state, never by grepping a reason.
- Dated yacht details and overviews hide Nausys offers until Skippit has read the occupancy (stale after 20 s): run `yacht nausys-occupancy` and `wait_for` the trip before asserting an offer.
- Mailpit keeps about 500 messages and prunes the oldest. A recipe that needs its own early mail late in a drive checks `msg_message.emailed_at` instead.
- `GET /api/users` answers 500 when another feature deletes a user and its details between the list and the read, so recipes read it with `wait_for`.
- Recipes that pick a free `iso` for a country choose a random `Q?` or `Z?` code, so two features never take the same one.
