# skippit-back

Backend of Skippit, a marketplace for booking yachts and skippers. It serves the REST API, login
(JWT and social providers), chat (STOMP over WebSocket), media uploads to S3-compatible storage and
the Nausys yacht sync.

Related repositories, usually checked out next to this one:

- `../skippit-web`: the Next.js frontend.
- `../skippit-hosting`: the production media storage app (MinIO).

## Stack

Java 21, Spring Boot 4.2 (Maven wrapper), PostgreSQL 18 with Flyway, Hibernate with JPA
Specifications and QueryDSL, Spring Security (OAuth2 resource server for JWTs), Jackson 3,
Thymeleaf for emails, AWS SDK for S3, Braintree payments.

## Commands

```bash
local-stack/stack up                                    # the developer's stack: PostgreSQL, MinIO, Mailpit, fakes
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # API on the stack's API_PORT (8080 without a stack)
./mvnw test                                             # needs Docker, no stack
./mvnw -q -Dtest=AccessTokenUtilsTest test              # one test class
./mvnw -q -Dtest=GenerateOpenApiContract test           # rewrite openapi.json, needs Docker
```

The `dev` profile carries dummy secrets that only work against local services, so no
configuration is needed. `dev_setup/docker-compose.yml` still starts the same services on fixed
ports for developers who prefer it. CI (`.github/workflows/test.yml`) runs the full test suite on
every pull request and before every workflow deploy.

## API contract

`openapi.json` describes the API, and `skippit-web` and `skippit-mobile` generate their types from
it. Never edit it by hand.

- After changing an endpoint or a type it sends or receives, rewrite `openapi.json` and commit it.
  CI fails a pull request whose file does not match the code. Then run `generate:api` in both apps.
- Mark a response field `@NotNull` only when the backend always sends it: the apps then read it
  without a check. `@JsonInclude(NON_EMPTY)` leaves out nulls, empty strings and empty lists.
- Return a record or a class from an endpoint, never an `ObjectNode`: the contract cannot describe it.
- springdoc, which builds the contract, is a test dependency only, so a deployed backend never
  serves the contract. Keep it out of the main code.

## Local stack

`local-stack/stack` runs this repo's isolated local stack. [`local-stack/README.md`](local-stack/README.md) lists its commands, services and switches.

- To check your work against the running app, use the verify skill (see Verification below): it runs its own stack. If you start one by hand, use `local-stack/stack up --app --stubs --name <name>`, with a name no one else uses, such as your task id. `--app` runs the app in a container, and `--stubs` replaces every shared service with a stub; never call a shared service without the user's permission for that run.
- Read ports and addresses from `local-stack/stack env --name <name>`. Never assume a port.
- When you are done, run `local-stack/stack destroy --name <name>`, also after a failure.
- Never run `up`, `down` or `destroy` without `--name`: the default name is the developer's own stack.
- Tests need no stack: they start throwaway copies of the services they use and never read a stack's settings.

## Verification

Before calling work on skippit complete, verify it with
[verify-skippit](.agents/skills/verify-skippit/SKILL.md), as its "Check a change" section says.
Size the check to what could go wrong: no drive for a change nobody can notice, one
`verify look` for one that only alters how something looks or reads, a recipe up to the step
that matters for one result, and whole recipes for changed behavior.

For a bug, drive the feature that shows it before the fix, and see it fail. Update the
recipes for behavior the change adds, alters or removes. An edited recipe need not be run.
Drive only the changed behavior while working. Finish each drive before editing or reviewing.
Wait for every reviewer before editing or driving. After all reviews, the outer caller runs
`.agents/skills/verify-skippit/bin/verify affected` once, which lists recipes near the change
and drives nothing. It then drives only those with a result the change could alter, resolves
failures and runs `verify down`. Run `verify all` only when asked.

Never attach to or change services and data the verification did not create. Report each
driven feature as pass, fail or blocked, include proof for the feature of the change
(embedded `.png` screenshot for a UI, or a short verbatim response, output, or log excerpt
otherwise, with absolute paths checked after `verify down`), and report cleanup failures
separately.

Never write tests (unit, integration, regression or end-to-end) unless the user asks for them.
Running the existing tests is still part of the checks below.

Run the focused checks relevant to the change as well:

- Tests: `./mvnw test` (needs Docker, no stack)
- Lint and type checks: `./mvnw -q -DskipTests compile` (no linter is configured)

`/verify-skippit full` drives every feature, repairs the failing ones and records what no recipe
covers. `/maintain-project-verification-skill` brings this skill up to date with its generator.

## Code layout

Code lives in `src/main/java/com/skippit`, one flat package per feature. A feature package holds
its controllers (`*Rest`), services, entities, repositories, DTOs, static `Transform*` mappers, JPA
Specifications and QueryDSL predicates. A `*Facade` combines several services for one use case.

| Package | Contents |
| --- | --- |
| `booking`, `availability`, `search` | bookings, calendars, public search |
| `product`, `skipper`, `yacht` | `Product` is the shared base entity of skippers and yachts |
| `listing`, `review` | business listing flow with admin review; customer reviews |
| `messaging` | chat over STOMP |
| `user`, `company`, `payment` | accounts, roles, registration, settings; companies; payouts and Braintree |
| `location`, `reference`, `settings` | countries to areas; languages, qualifications, tags (`/api/commons`); Skippit settings |
| `email`, `newsletter`, `storage` | outgoing mail; newsletter; uploads, S3 media, deletion queue |
| `nausys` | Nausys yacht sync (`dto/` holds its API types) |
| `security` | JWT, login, social providers, `SecurityConfig`; routes under `/authentication` |
| `common` | shared bases (`AbstractService`, `AbstractRepository`, `BaseModel`), validation, utils |
| `config` | app-wide Spring configuration |

Admin controllers (`/api/admin/**`) live in the feature they administer. Flyway migrations are in
`src/main/resources/db/migration`. Email templates are rows in the database, seeded by
`V2__reference_data.sql`.

## Conventions

- Services extend `AbstractService`, which makes them `@Transactional`.
- Use constructor injection, without `@Autowired` on a single constructor.
- Controllers return the body type directly. Report errors by throwing Spring's
  `ResponseStatusException` from the service that finds the problem. Do not build error
  `ResponseEntity`s or return null.
- Admin routes go under `/api/admin/**`, where `SecurityConfig` enforces the admin role. Do not
  add role checks inside controllers. Every admin collection has the same contract: `GET` list,
  `POST` create, `PUT /{id}` update, `DELETE /{id}`.
- Look up owner-only resources by id and owner together, and return 404 when they do not match.
- Every schema change is a new migration `V<n>__description.sql`. Never edit an applied one.
  Hibernate only validates the schema (`ddl-auto: validate`).
- JSON is Jackson 3 (`tools.jackson`). Inject Spring's `JsonMapper` to parse JSON and build trees
  with `JsonNodeFactory.instance`. Never import Jackson 2 (`com.fasterxml.jackson.databind`), which
  some libraries still pull in. Only the annotations keep the `com.fasterxml.jackson.annotation`
  package.

## Comments

- No comments in code, whether inline, at the end of a line, or above a function or class.
  No Javadoc. Use clear names instead.
- The only exception is code a careful reader would mistake for a bug. Explain why it is not: a
  workaround (`// lib X drops the last row on a full page, fetch one extra`), a deliberate choice
  (`// no retry: not idempotent`), an ordering that matters, or an exception swallowed on purpose.
- Never comment on what a variable holds, what the next line does, block labels
  (`// Step 2: validate`), history (`// added for X`), or notes to the reviewer.
- Before committing, check every comment you added. If a reader wouldn't mistake the code for a
  bug without it, delete it.

## Gotchas

- `@CurrentUser` finds the user through the `currentUserService` bean by name in SpEL. The
  compiler cannot see that dependency, so do not rename or remove the bean.
- `UploadFacade.upload` must run outside a transaction (`Propagation.NEVER`): it writes to S3
  before it saves the database row.
- `/api/**` accepts only the bearer token. The refresh cookie alone never authenticates.
- The nightly Nausys sync runs only when `skippit.nausys.scheduler.enabled` is true, and the hourly
  availability refresh only when `skippit.nausys.reservations.enabled` is. Both are off by default;
  production turns them on in `yeet/compose.yml`.
- Spring ignores `Host` and `Forwarded` headers. Links and callbacks always come from
  configuration (`skippit.web.*`).

## Configuration

- `application.yml` holds shared defaults; `application-{dev,stag,prod}.yml` override them per
  environment.
- Secrets come from environment variables with Spring's own names. `.env.example` lists them all.
  Never commit secrets.
- Developers may keep real provider credentials in the gitignored `application-local.yml`
  (profile `local`, the default). Do not read or edit it.

## Deployment

Production runs on yeet (`yeet/compose.yml`) at `https://api.skippit.gr`. The **Deploy to yeet**
GitHub Actions workflow deploys it on manual dispatch, after the tests pass. Never deploy,
roll back or change yeet secrets unless asked. Details are in `docs/operations.md`.

## Further reading

- `docs/local-development.md`: local services, private configuration, social provider setup
- `docs/routing-and-auth.md`: allowed origins, refresh cookie, request protection, edge proxy
- `docs/media-storage.md`: S3 storage, deletion queue, opt-in storage integration tests
- `docs/operations.md`: Docker image, production on yeet, rollback, backups, external database
- `.plans/`: past and current implementation plans
