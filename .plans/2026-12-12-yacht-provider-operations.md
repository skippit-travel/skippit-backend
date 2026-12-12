# Phase B: yacht listings and provider operations

Implements section 5B of `2026-12-12-yacht-providers-and-geography.md`. Product stays the bookable listing. A separate
vessel holds the physical boat, provider connections supply data and bookings, and one eligibility rule prices every
trip. Phase C (full Nausys import), D (discovery redesign) and E (owner screens) stay out.

## Data

One migration, `V29__yacht_listings_and_providers.sql`, converts Phase A data in place.

| Table | Holds |
| --- | --- |
| `skp_vessel` | Name, model, sail and steering type, dimensions, tanks, cabins, berths. `skp_vessel_equipment` replaces `skp_yacht_equipment_assoc`. |
| `skp_yacht` (the listing, a `Product`) | Vessel, `current` flag, manager (`SKIPPIT` or `OWNER`, host in `skp_product.user_fk`), operator, charter type, capacity, remote photos, one source each for specs, presentation and booking (null is local), booking source version, terms version, pause and review reasons. |
| `skp_operator` | Charter companies, replacing `nss_charter_company`. |
| `skp_provider_connection` | Provider (`NAUSYS`, `LOCAL`), account key, controller (Skippit or an owner), permitted import, sync and booking, last failure. |
| `skp_external_ref` | Connection, kind (`VESSEL`, `OPERATOR`), supplier scope (the Nausys company for yachts), opaque key, local id. Unique per connection, kind, scope and key. |
| `skp_import_run` | Import history: connection, mode, counts, outcome. |
| `skp_yacht_schedule` | Date-bound departure periods per listing: departure and return point (equal at launch), local times, check-in and check-out weekdays, time zone. |
| `skp_vessel_occupancy` | Occupied intervals per vessel and connection, replacing `skp_external_reservation`. Null connection is a local block. |
| `skp_quote` | Expiring server quote: listing, dates, guests, both endpoints, booking source and version, terms version, price, currency, cancellation terms. |
| `skp_booking` | Adds vessel, return point, quote, original booking connection and currency. |

Database rules:

- One current listing per vessel (partial unique index).
- A booking's vessel matches its listing's vessel (composite foreign key to `skp_yacht (id, vessel_fk)`), and every
  yacht booking has one.
- No two active commitments of one vessel overlap, across listings (`EXCLUDE` on vessel and
  `daterange(date_from, date_to)`, checkout-exclusive), next to the existing per-product constraint.
- Schedule periods of one listing do not overlap, start before they end, and return where they depart.

`skp_product.external_source*` and the `BookingManagerSource` enum go. The Nausys reservation record stays private to
the integration and keeps its booking id.

## Providers

`provider` holds the contract and the generic operations:

- `CatalogueProvider` reads a connection's yachts as `SuppliedYacht` records in Skippit terms. `YachtImporter` applies
  them for every provider: it resolves references by connection, kind, scope and key, never by name or model; it
  holds a new vessel whose name and model match another vessel for review; it updates only the field groups whose
  source is that connection; and it never touches status, local edits or another feed's references.
- `BookingProvider` holds, confirms, releases and checks a booking at its original connection. Results are neutral:
  held, confirmed, released, needs approval, unavailable, unknown. Unsupported actions and ambiguous writes are never
  success.
- `LOCAL` reads owner-managed fixture data posted by an admin and books with local holds, host approval and expiry,
  without any external call. `NAUSYS` wraps the existing sync, occupancy and booking code.

Admin operations under `/api/admin`: connections, imports (once or continuous), listings with their sources,
explicit links of an external reference to a vessel, and resuming sales after a booking source switch. Switching the
booking source pauses sales, invalidates quotes through the source version, keeps blocks and holds, and resumes only
when the new source is usable and reflects every future commitment made elsewhere. Earlier bookings keep their
original connection. A failed occupancy read marks its connection, and its listings stop selling until a read
succeeds.

## Booking

`YachtOffers` is the one eligibility and price rule for search, dated detail, availability check, overview, quote and
booking: sellable listing, open departure point, schedule period covering the trip, weekdays, duration, capacity,
priced days, and no overlapping commitment or occupancy of the vessel. The overview of a yacht returns a quote. Single
and linked bookings of a yacht require it, revalidate it, and refuse a changed price, source, departure or term with
409 so that the client quotes again. Bookings snapshot the accepted terms, both endpoints and the original connection.

`BookingService` and `CheckoutService` call `YachtSupply`, never Nausys. Approval, payment and supplier state stay
separate. Admin booking responses name the operator and a neutral supplier state, and two admin actions replace the
Nausys one: book with the supplier again, and check the supplier's state.

## Clients

Regenerate the API types in both clients. Pass the quote from the overview into single and linked yacht bookings.
Port the web admin bookings table and its actions to the neutral supplier fields. No new screens.

## Acceptance

- Local and imported yachts share search, detail and booking, with uploaded and remote photos; a local booking makes
  no supplier call.
- An external ID from another connection never overwrites a listing; reimporting and linking a second source keep one
  vessel and one public listing; owner-managed fields survive a sync.
- Concurrent requests for one vessel leave at most one active commitment; trips keep the Phase A geography checks.
- A booking source switch invalidates quotes, keeps earlier blocks, and earlier bookings act through their original
  connection.
- Existing Nausys paths keep their behaviour: switches, occupancy, approval, holds, checkout, expiry, lost replies,
  cancellation, refunds and linked trips.
