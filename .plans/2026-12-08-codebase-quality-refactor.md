# Codebase quality refactor (back, web, hosting)

Status: proposed, waiting for owner decisions and a go per phase.

This plan covers all three repositories. Each phase ships as its own PR in the
repository it touches. Security fixes come first. Mechanical cleanups come before
structural changes, so that structural diffs stay small and easy to review.

## Terms

- **IDOR** (insecure direct object reference): an endpoint accepts an id and acts on
  that record without checking that the caller owns it.
- **OSIV** (Open Session In View): Spring keeps the database session open while the
  controller builds the JSON response. Lazy fields then load silently, one query per
  row (the "N+1" problem).
- **SSR** (server-side rendering): Next.js renders HTML on the server before
  JavaScript runs. Search engines and the first paint rely on it.
- **SWR**: a small React data-fetching library (`useSWR(key, fetcher)`). It caches
  responses, removes duplicate requests and handles out-of-order responses.
- **React Compiler**: already enabled in the web build. It memoizes components
  automatically, so hand-written `useMemo`/`useCallback` add nothing.

## State today

| | Backend (Spring Boot 3.3, Java 21) | Frontend (Next 15 pages router, React 19, MUI 6) | Hosting (Ansible + yeet) |
|---|---|---|---|
| Size | ~570 Java files | 429 source files, 188 still JS | 30 files |
| Builds | Compiles in ~20s offline | `tsc`, ESLint and `next build` pass | n/a |
| Tests | 82 tests; default run fails because `contextLoads` needs Postgres | 5 tests (auth client), pass | `tests/check_ingress.py` |
| CI | Manual deploy only; no build/test on PRs | Manual deploy only | none |
| Agent docs | No CLAUDE.md; README 467 lines, mostly one-off procedures | No CLAUDE.md | README ok |

The main problems, in order of importance:

1. **Security holes in the backend.** Anyone can register as an admin. Business users
   can approve or cancel any booking. Several endpoints have no owner or admin checks.
2. **The frontend renders no HTML on the server.** Every route returns an empty
   `<div id="__next"></div>`, so search engines see nothing.
3. **The same thing is done in several ways** in both repositories. An agent or a new
   developer cannot tell which way is current. Backend examples: two base-service
   classes, three repository base types, three validation styles, four error-return
   styles, two admin-check styles, config read three ways. Frontend examples: three
   table systems, two menu systems, two form layers, CSS and SCSS modules, PropTypes
   next to TS types, five copies of the import alias configuration.
4. **Over-engineering.** A Facade, Factory, interface and static utils for each
   workflow. A string-keyed `TransformOptions` field selector. A Nausys "clone" layer
   that writes 22 tables and reads 2. Quartz for one job. A 9-file Google Maps module
   for one static marker.
5. **Noise.** About 18% of backend lines are Javadoc that repeats the types (251
   `@author`, 122 "Constructor" blocks, 66 "Private constructor to hide…"), 62
   `SPRING_KEY` bean-name constants, 108 redundant `@Autowired`, about 220 lines of
   commented-out code. Frontend: about 140 commented-out code blocks, 84 `useEffect`
   calls, 54 redundant `useMemo`/`useCallback`, 251 `any`.
6. **No safety net.** No CI checks, thin tests, and lint rules that check almost nothing.

## Phase 0: security and correctness fixes (backend, urgent)

I confirmed S1, A1, A2, A3 and A5 by reading the code. All are small changes.

| # | Problem | Evidence | Fix |
|---|---|---|---|
| S1 | **Anyone can make themselves an admin.** Registration copies the client's `roles` list onto the new user, so `["role.admin"]` gives `ADMIN_AUTHORITY`. Social sign-up does the same. | `RegisterService.createNativeUser`, `createSocialUser`; `RegisterDto.roles` has no validation | Allow only `role.user` and `role.business`. **Owner:** query production for users with role 1. |
| A5/S2 | Admin endpoints rely on 35 copy-pasted `isAdmin` checks. Some have none: `DELETE /api/admin/{tags,areas,languages}/{id}`, `EmailEventRest`, `AdminNausysRest`. | `SecurityConfig` only requires `authenticated()`; `TagRest.java:100` | One rule, `/api/admin/** hasAuthority(ADMIN_AUTHORITY)`. Delete the inline checks. |
| A1 | Any business user can approve, reject or cancel **any** booking. The email goes to the approver, not the customer. | `BookingsRest.java:277-349` | Look the booking up by `(bookingId, productOwner)`. Email `booking.getUser()`. |
| A2 | `GET /api/users` returns every user's email, name and roles to any logged-in user. | `UserRest.java:48` | Delete it, or make it admin-only (check whether the web app calls it). |
| A3 | `DELETE /api/users` passes the user id as a crew id, so it deletes **another** crew's listing. | `UserRest.java:66` → `CrewService.deleteCrew(crewId)` | Delete the caller's own crews. |
| A4 | Company records: a user can overwrite, delete or attach companies they don't own. | `CompanyDetailsRest` DELETE/logo/`createUpdate`; `SkippersListingFacade.saveDraft:263` | Look up by `(id, userId)`. That finder already exists. |
| S3 | Uploads accept an `owner` parameter that is never checked, so a user can replace another user's photo, CV or gallery. | `UploadRest.java:87` | Owner must be the caller, or the caller must be an admin. |
| S4 | Social login links accounts by any email or id match across providers. Google's `verified_email` is ignored. A missing email throws a null-pointer error. | `UserRepository.java:22-31`, `GoogleRest.java:115`, `RegisterService.java:119` | Look up by `(provider, socialId)`. Link by email only when verified. |
| S5 | Forgot-password reveals which emails have accounts. Reset tokens never expire. Resetting a password does not revoke refresh tokens. The confirmation token is logged at INFO. | `ForgotPasswordRest.java:58`, `ConfirmRest.java:55` | Fix each one. Token expiry needs a migration column. |
| S6 | Nausys credentials go over plain `http://`. `RestTemplate` has no timeouts. | `NausysApi.java` | Use `https` (verified to work) and set timeouts. |
| A6 | `POST /availability` creates a new row on every call (`orElse` always runs the save). | `BusinessAvailabilityRest.java:85`, `SkippersListingFacade.java:148` | `orElseGet`. |
| A7 | `ReviewRest.post` builds error responses but never returns them. | `ReviewRest.java:70,78` | Add `return`. |
| A8 | `PUT /admin/locations/{id}` ignores the path id and crashes on a null mapping. | `AdminLocationsRest.java:127` | Use the path id; handle null. |
| A9 | Bad input causes 500s: phone validator, `Status.valueOf`, `sort.split(":")[1]`. | `IsPhoneValidImpl.java:39`, `SkippersListingRest.java:258`, `CrewService.java:234` | Return 400s. |
| A10 | Multi-step writes are not atomic. Facades have no `@Transactional`. | `submitForReview`, `saveDraft`, availability `/dates` | `@Transactional` on the use-case method. |
| S7 | Secrets appear in the yml git history. | `git log -p` on `application*.yml` | **Owner:** confirm they were rotated. |

Verification: run Spring against the local Postgres from `dev_setup`. Reproduce each
hole with curl before the fix and show it closed after. I don't plan regression tests
unless you ask for them.

## Phase 1: backend mechanical cleanup (no behavior or API change)

1. **Safety net first.**
   - Add a `test.yml` workflow (`./mvnw -B test` on PRs).
   - Delete `contextLoads`, or run it on Testcontainers (decision D10).
   - Commit a `dev` profile with dummy secrets, so a fresh clone runs without
     hand-making `application-local.yml`.
2. **Dead code.** Each item checked with grep:
   - `searchOld` ×2, `ProductAvailabilityFactory`, `AbstractGenericService`/`Repository`.
   - Empty controllers (`UserDetailsRest`, `RoleRest`, `PermissionRest`) and empty services.
   - 11 unused `Transform*` methods; unused repositories, entities and DTOs; 5 unused
     Nausys DTOs; the no-op `syncCountryStates`; `Globals`, `FileUtils`,
     `EmailService.send`.
   - Dead mail resolvers, package marker classes and placeholder config metadata.
   - `InitializeDummyData` (it holds a personal email and a password hash).
   - `TransformOptions.addField`/`hasAny`; 9 unused validation groups.
3. **Noise strip.** Remove `@author`, Javadoc that repeats the types, `SPRING_KEY`
   constants and `@Service("…")` names, redundant `@Autowired`, commented-out code,
   unused loggers and TODOs that nobody will act on. Rename the `mediaItem` lambda
   leftovers.
4. **Formatting.** Add `.editorconfig` and reformat once (79+ files mix tabs and
   spaces). Separate commit, so `git blame` can skip it.
5. **Build cleanup (`pom.xml`).**
   - Drop the dead QueryDSL-3 `apt-maven-plugin` (it prints an error on every build),
     the no-op `jackson-bom` dependency, and the WAR leftovers
     (`SpringBootServletInitializer`, provided Tomcat).
   - Switch to `jackson-datatype-hibernate6`; use `${hibernate.version}` for the
     enhance plugin; drop `reactor-core` (replace `Tuple2` with a record).
6. **Small fixes.**
   - Inject the Spring `ObjectMapper` instead of 13 `new ObjectMapper()` calls.
   - Bind `Locale` with `@RequestParam` (removes 9 hand-written parses).
   - Use literal `/api`, `/authentication` and `/api/admin` paths instead of
     `${skippit.rest.*}`. Security rules already hard-code these, so a changed key
     would silently bypass them.
   - Remove CORS entries for routes that don't exist; tighten the API's CSP.
7. **Docs.**
   - Add `CLAUDE.md` with layout, conventions, commands, and where authorization
     lives.
   - Cut the README to about 80 lines of setup/run/test/deploy. Move the one-off
     cutover procedures out (git keeps them).

## Phase 2: frontend quick wins

1. **Fix SSR.**
   - Import `i18n.en.js` statically and drop the `locale === null → return null` gate
     in `_app.tsx`.
   - Drop `{initialized && children}` in `LayoutDefault.tsx`.
   - Delete the old JSS cleanup effect.
   - Fix any browser-only code that this exposes, e.g. `useState(window.FB)`.
   - Verify with curl that `/legal/privacy` contains its text.
2. **Component bugs found while reading.**
   - Chat send reloads the page (`ChatBox.tsx:95`, missing `preventDefault`).
   - The calendar `keydown` listener is never removed.
   - `window.screen` is used instead of the window size.
   - `isEditing` is passed onto a DOM `<section>`.
   - notistack `classes` is given an object; `NumericFormat` is given an `Intl` object
     as `format`.
   - The mobile booking widget drops departure and guests.
   - `TextInput` crashes when `value` is undefined.
   - State is mutated in `useCrewListings`.
3. **Dead code.**
   - Dead files: about 15, verified with knip and grep.
   - 48 unused exports.
   - Commented-out code, `console.log` calls and label comments.
   - The behavior-dead components `OnErrorFocusToTheMessage`, `Sticky`
     (use CSS `position: sticky`), and the unused map features.
   - Remove the 54 `useMemo`/`useCallback`.
4. **Dependencies.**
   - Remove unused: `express`, `http-proxy-middleware`, `file-loader`, `polished`,
     `cross-env`, `env-cmd`, `@mui/styled-engine-sc`, `@mui/x-license-pro`,
     `react-is`, `eslint-config-airbnb`, `@storybook/addon-actions`.
   - Replace with built-ins: `jsonwebtoken` (browser decode only), `query-string`,
     `uuid`, and `lodash.cloneDeep` (`structuredClone`).
5. **Tooling.**
   - Native flat ESLint config with `typescript-eslint`.
   - `no-explicit-any` as a warning.
   - `no-restricted-imports` banning `useEffect`/`useLayoutEffect` (with an allowlist
     that shrinks to zero) and `axios` outside the API module.
   - Delete `jsconfig.json` and the broken `@/*` alias. Add `*.tsbuildinfo` to
     `.gitignore`.
   - A PR workflow running lint, `tsc`, test and build.
   - One Node version for the Dockerfile, CI and `engines`.
6. **Copy-paste merges.**
   - `SearchSkipperWidget`/`SearchYachtsWidget` differ in 4 lines; their SCSS files
     are identical.
   - `useSearchCrew`/`useSearchYachts`.
   - Four copies of the price breakdown become one `OfferBreakdown` component.
   - Default labels for `showConfirmationModal`.
   - Thin wrappers: `Link` → `next/link`; delete the icon and menu re-export barrels;
     inline `Alert`, `SearchButton`, `PasswordInput` and the `*-styled` files.
   - Fix copied page component names (three admin pages are all named
     `AdminLocationsPage`).
7. **Docs.** Add `CLAUDE.md` with layout, conventions (no effects, no `any`, SWR for
   reads, CSS modules), and commands.

## Phase 3: backend structural changes (small API risk)

1. **One way to report errors.** Services throw `NotFound`, `Forbidden` and `Conflict`
   exceptions. The existing `@ControllerAdvice` maps them to HTTP status codes.
   Controllers bind the request, call one service method and map the result to a DTO.
   Business logic and email sending leave `BookingsRest`, `BusinessAvailabilityRest`
   and `AdminLocationsRest`. I'll check error body shapes against the web app.
2. **Booking.**
   - One `BookingService` with a `switch (type)` for the two real differences between
     skipper and yacht bookings.
   - Delete `BookFacade`, `BookServiceFactory`, the `BookService` interface and its
     two near-identical (~95%) implementations, and the params class hierarchy.
   - The pricing formula (written 4 times) becomes `Offer.of(amount, settings)`.
   - The static-field "utils beans" (`PricingUtils`, `BookingUtils`,
     `CancellationUtils`) become plain injected code.
   - Delete `ProductFacade` and `CancellationFacade`.
3. **Shrink `AbstractService`.**
   - `findById` returns `Optional`.
   - Soft and hard delete get explicit names (`delete` means soft in one base class
     and hard in the other today).
   - The repository becomes `protected`, so callers stop using `getRepo()` (63 calls).
   - Merge `CountryService` into `LocationService`.
4. **Validation.**
   - Keep the four wizard step groups and loop over them instead of listing the
     cascade by hand.
   - Each edit endpoint takes a small request record with plain constraints, instead
     of the full `CrewListingDto` plus one of 7 `CrewEdit*` groups (one of those groups
     currently validates nothing).
   - Admin DTOs use jakarta constraints instead of hand-written `validateX(dto, isPut)`.
5. **Persistence.**
   - Delete the association entities that map the same join tables as `Crew`'s
     `@ManyToMany` collections, plus their repositories and `CrewAssociationsService`.
   - Replace `@Data` on entities with `@Getter @Setter`.
   - Add `hibernate.default_batch_fetch_size: 50`.
   - Rename the QueryDSL `*Specification` classes to `*Predicates`, so they aren't
     confused with JPA `Specification`.
6. **Search.** Extract the ~60 shared lines of crew and yacht search (sort, price
   subquery, paging). Replace the deprecated `fetchCount`.
7. **Smaller over-abstractions.**
   - Uploads: an interface, 4 implementations and a factory become one `switch`.
   - Quartz becomes `@Scheduled` + `@ConditionalOnProperty` (decision D7).
   - Config is read three ways today; use typed `@ConfigurationProperties` per area.
   - The three social controllers (544 lines) repeat the same link and conflict logic;
     move it into one `SocialAuthService`.
   - Merge the duplicated Nausys sync order lists; one `NausysClient.post(path, type)`
     replaces 17 copy-paste methods.

## Phase 4: frontend structural changes

1. **Typed API and SWR.**
   - Replace `actions/Backend.js` and `AjaxService` with one typed module:
     `api.get<T>(path, query)`, plus `post`, `put` and `del`.
   - Endpoints become plain path functions.
   - axios serializes query parameters (today they are serialized twice).
   - Move the loading spinner out of the HTTP layer.
   - About 40 files and 52 GET calls move to `useSWR`; the 63 writes call
     `mutate(key)` afterwards.
   - This removes about 52 of the 84 effects.
2. **Auth store.**
   - One `auth-store.ts` read through `useSyncExternalStore`, holding the
     single-flight refresh.
   - Replaces the static `AuthUtils` class, `AuthService`, the React context and
     `useInitializeAuth`.
   - Fixes the circular import and the refresh that fires during render.
   - The existing auth tests stay as the safety net.
3. **One form layer.** Each field calls Formik's `useField` and renders MUI directly.
   Delete the 10 `fields/*` adapters, whose error handling is copied 10 times and
   behaves inconsistently. `SelectInput` gets an "all" option prop, replacing two
   near-copies.
4. **MUI theme.**
   - One `createTheme` holding Button and Typography defaults.
   - Delete the `Button` and `Typography` wrappers (85 importers) and most of the 80
     global `.Mui*` overrides.
   - Use CSS media queries instead of `useWindowSize`.
5. **One table system.** Move the 8 react-table-6 tables to the existing MUI DataGrid
   `DataTable`, then remove `react-table-6`. Standardize menus on MUI `Menu`.
6. **TypeScript everywhere.**
   - Convert folder by folder: `actions`, `auth`, `hooks`, `utils`, then components.
   - Delete PropTypes and `utils/shapes` as each folder converts; remove `prop-types`.
   - Type `ROUTES` with `as const`; type translation keys.
   - Drive `any` to zero.
7. **Smaller rewrites.**
   - Google Maps becomes one component with a ref callback.
   - `useChat`: a websocket store plus CSS-driven scrolling.
   - Four social landing pages become one `[provider]` page.
   - Copied admin CRUD pages become one component.
   - Hooks get one home (`src/hooks`); file names become kebab-case; drop the barrels.

## Phase 5: large changes that need a decision first

- **Response DTOs.** One record per response shape with a static `from(entity)`,
  replacing the string-keyed `TransformOptions`, 9 raw builder casts and the DTO
  inheritance. JSON stays identical. Done one entity at a time. I prefer this over
  MapStruct: the mappings are small and conditional, and the build already runs Lombok
  and QueryDSL annotation processors.
- **OSIV off**, with `@EntityGraph` on the finders that need it. Every endpoint needs
  a regression pass.
- **Nausys.** Drop the write-only clone layer and sync straight into the skippit tables
  plus their mapping tables by upserting on the external id. This also fixes catalogue
  items added since 0.7.0 never getting mapped. Needs a migration that drops about 17
  `nss_*` tables.
- **JWT** on `spring-boot-starter-oauth2-resource-server` (Nimbus HS512). This
  replaces the hand-rolled, static-state JWT code (6 classes) while keeping the same
  claims and key.
- **Spring Boot upgrade** from 3.3.1, whose open-source support has ended. Move
  `SecurityConfig` to the lambda DSL first.
- **Package layout and naming** (decisions D1, D2).
- **Unify the admin CRUD style** (bulk `PUT List` vs per-item `/{id}`). Breaks the
  frontend contract, so ship it with a matching web PR.
- **Remove Area/AreaGroup** if Region/Location replaced it. Needs a migration and an
  API change.

## Hosting

The hosting repository is in good shape. Findings:

- Production runs on yeet. The Ansible VM path in this repository is not used by any
  environment: `hosts-prod` and `hosts-stag` have no hosts (decision D9).
- The hostname list expression
  `[frontend] + aliases + ([api] if api else [])` is repeated 4 times. Define it once
  as `skippit_hostnames` in `group_vars`.
- The MinIO bucket init script is copied 3 times: `examples/local-services.yml`,
  `yeet/skippit-media/compose.yml` and `skippit-back/dev_setup`.
- Backend: `application-prod.yml` datasource and SendGrid settings are overridden by
  yeet's environment, so they mislead. `application-stag.yml` has no environment. The
  root `docker-compose.yml` duplicates `yeet/compose.yml` under another image name.
  The deploy workflows install `@tourik/yeet@latest` unpinned. The Dockerfile runs as
  root.
- `skippit-back/releases/` (105 SQL files), `scripts/*.sql`, the adoption SQL,
  `StorageTool` backfill, and all 8 finished backend plans are one-off history. Delete
  them and move the deletion drain into an in-app `@Scheduled` job (decision D8).

## Owner decisions

| # | Question | My recommendation |
|---|---|---|
| D1 | Backend packages: layer-first (today, inconsistent) or one folder per feature like `feature/messaging`? | Per feature. One folder per feature is easier for agents. It is a big move, so do it last. |
| D2 | Domain name: `Crew` (tables) or `Skipper` (URLs, product type)? | Rename Java to `Skipper`; keep table names. |
| D3 | Frontend data library? | SWR. It is smaller than TanStack Query and fits the existing axios client. |
| D4 | MUI X Pro `DateRangePicker` runs without a license key (likely shows a watermark in production). Buy a license or use two free `DatePicker`s? | Two free pickers, unless you already have a license. |
| D5 | Styling: CSS modules only, or SCSS modules only? | SCSS modules plus one MUI theme. 36 of 37 SCSS files use the breakpoint mixin. |
| D6 | Fake data shown to users (rating 4.9 from 345 reviews, "responds within 5 hours", fixed check-in times). Remove or hide? | Remove until real data exists. |
| D7 | Nausys scheduler is disabled in production. Keep it on `@Scheduled`, or delete it and sync manually? | `@Scheduled`, off by default. |
| D8 | Delete `releases/`, `scripts/*.sql`, the adoption SQL and the finished plans? | Yes. Git keeps the history. |
| D9 | Keep the Ansible VM path in skippit-hosting now that production runs on yeet? | Keep only if you want a non-yeet fallback; otherwise delete. |
| D10 | `contextLoads` test: delete, or run on Testcontainers (Docker in CI)? | Delete now; add Testcontainers when OSIV/DTO work starts. |
| D11 | Storybook is broken (missing addon, stale stories). Fix or delete? | Delete. |
| D12 | Greek translation can't be reached (`setLocale` is never called). Ship a switcher or delete `i18n.el.js`? | Delete until needed. |

## Proposed split into PRs

1. back: Phase 0 security fixes (one PR, after go).
2. back: Phase 1 mechanical cleanup + CI + CLAUDE.md.
3. web: Phase 2 quick wins + CI + CLAUDE.md.
4. back: Phase 3, one PR per numbered item.
5. web: Phase 4, one PR per numbered item. SWR and the auth store need D3.
6. Phase 5 items and hosting, one PR each, after the matching decisions.
