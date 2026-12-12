# Shared geography and yacht providers

Proposed design for review · 12 December 2026

**A guest chooses a departure, a boat and dates.** Skippit determines who supplies the boat, whether that trip can be sold and who must confirm it. A skipper can offer departures even where no supplier has yachts. Removing a supplier must leave places, crew profiles and booked trips intact.

This is a pre-launch redesign. Start with a clean marketplace dataset. Keep the existing application, PostgreSQL and the useful booking machinery. No compatibility layer for test records, second search service or separate provider applications. Nausys is the first external provider. Both Skippit and verified owners can import from any supported provider. Design for both now and defer the owner screens.

**Agreed launch scope.** Enable Greece first and take payments in euros. Guests rent the entire yacht and return it to the pickup marina. Exclude individual cabin rentals and one-way charters. Show each physical boat once, even if several providers supply it.

**First milestone.** A skipper can offer departures in Kos before a single boat is imported. When two companies supply boats at the same marina, a guest searching Kos finds both, sees one marina and can add that skipper to either eligible boat. The only routine admin choice is enabling Greece.

[Places and crew](#1-one-geography-two-questions-for-crew) · [Provider model](#2-separate-the-boat-the-offer-and-the-supplier) · [Import](#3-import-nausys-without-making-its-geography-our-geography) · [Booking](#4-search-quote-and-book-the-same-trip) · [Delivery](#5-delivery-order-and-acceptance) · [Decisions](#cutover-and-remaining-decisions)

## What the investigation found

On an isolated empty database with the existing simulator, the initial data contained 9 area groups and 104 areas, but zero countries, regions or locations. Sync imported one Nausys location and two yachts. Neither yacht had a Skippit location.

| Local observation | What it tells us |
| --- | --- |
| 5–12 June 2027, no location, two yachts. Create a same-named marina, sync and filter by it, zero. Link the external ID and sync, two. Filter by its region, zero. | Import depends on a manual link. Yacht search only understands exact location codes. This reproduces the failure without any deleted data. |
| 6–8 June, both yachts returned despite Saturday-only arrival and departure | A priced day does not establish a valid charter. |
| The existing combined-trip verification assigns the marina directly in the database | It exercises the trip after setup. It cannot catch a broken import-to-search path. |

The current code explains these results.

- **Places and people.** Both clients collect regions and area groups. The form describes regions as cruising preferences and area groups as departure coverage. Profile editing changes regions, public profiles display area groups under “Travels to”, and SkipperService searches regions. Standalone booking offers the full location list. BookingService.createTrip takes the yacht's location but does not check the skipper's coverage. Today several crew roles share the skipper listing.
- **Yachts.** YachtSyncService finds old yachts by external ID alone. NausysMappings picks the first duplicate. TransformMigrateYacht takes the first check-in period and combines prices from all seasons into daily amounts. YachtRest accepts dates but drops them. Combined trips store departure only on the skipper booking. Admin reads the current yacht location.
- **Providers.** Product already supports a host, availability and files. Owner listing and calendar endpoints are skipper-specific. Yacht media, admin booking actions, BookingService and CheckoutService know about Nausys. The client serialises calls inside one application process. The optional scheduler defaults to a ten-minute catalogue interval and can continue after a failed reference import.
- **Clients.** Web home requires a location. Both clients use flat location codes, one map point per yacht and euro formatting. Web offers a skipper at yacht checkout. Mobile currently submits individual bookings. Both generate types from the backend API contract.

These are observations about the checked-in code, local simulator and supplied **NauSYS API v6 Agency guide, July 2024**. Page references below use that edition. Its examples are not a sample of the fleet available to a particular agency.

## 1. One geography, two questions for crew

Keep countries as shared reference data with unique two-letter country codes. A separate market setting enables departures by country. A disabled market can still be a company's legal address. Enabling a country should be the only routine geographic setup.

| Place | Example | Purpose |
| --- | --- | --- |
| Country | Greece | Market and broad search |
| Region | Dodecanese | Broad search and crew coverage |
| Destination | Kos | A recognisable island, city or town |
| Departure point | Kos Marina | A real marina, port or meeting point |

Give each place a stable Skippit ID, kind, parent, translated names, searchable aliases, optional coordinates and active state. Use the existing country ID for the root and a single place table below it. Use typed references for country or place in the API. Enforce parent kinds and country consistency. Index parent and normalized names. Names and coordinates are not identities. Resolve ancestry in PostgreSQL over these few levels. No distance search is needed.

**Do not manufacture a destination.** A verified departure point may sit directly under a region until we know its destination. It remains searchable by point, region and country. If all we know is a broad area, allow discovery of that area, but require a resolved departure point before selling a yacht trip. A pin at an island's centre is misleading.

Seed reviewed regions, destinations, aliases and known departure points independently of yacht supply, starting with Greece. Use the existing area names and English and Greek translations as candidates. Check country membership and parentage individually. For example, the old data puts Athens and Lavrio under a disabled mainland group and marks Kos as a non-port. Do not copy those flags into the new model. Admins can add places for independent crew and future owners without any provider ID.

**Where can you start?** Each crew listing selects one or more enabled countries, regions, destinations or departure points. Store the selections, never an expanded list of today's marinas. A selected ancestor covers later additions. A broad search finds crew whose coverage intersects the requested subtree, including a skipper covering only one marina. Show the actual coverage. At checkout the guest selects a covered point or accepts the yacht's point. A region and a single marina within it are not interchangeable at checkout.

**Where do you sail?** Store optional cruising preferences separately against the same places. They describe the profile only. Use these two labels consistently in setup, editing, search results and public profiles for every crew role. Remove the parallel area and area-group system.

Disabling a market hides its subtree from new business immediately, including direct links and checkout. Keep prior bookings accessible. Renames retain IDs. Before merging or moving places, preview affected crew coverage and future departures, resolve conflicts and retain aliases. Never silently broaden a crew member's commitments across markets.

## 2. Separate the boat, the offer and the supplier

Keep Product as the bookable listing shared by search, reviews and bookings. Turn today's Yacht subtype into a yacht listing backed by a separate vessel. Keep one product per crew listing. Record who manages the listing, where its details came from and which system controls new bookings independently.

| Record | Responsibility and constraints |
| --- | --- |
| Vessel | Physical boat, model, builder, category, specifications and equipment. Stable local identity across supplier changes. |
| Yacht listing | Product ID, vessel, operator, listing manager (Skippit or a verified owner), publication state, charter type, capacity, photos and terms. An owner can manage a listing while an external system handles reservations. |
| Provider connection | A supported integration and an account authorised for a specific fleet. A charter company is an operator within a feed. Record who controls the connection and which boats and actions it permits. |
| Listing sources | Retain import history separately from ongoing sync. Assign one source for specifications, one for presentation (description and photos) and one for the booking calendar, rates and reservations together. Each can be local or a permitted connection. |
| External reference | Unique connection, record kind and supplier key pointing to one local record. Include the supplier's company scope where its IDs require it. Keep supplier keys opaque. Several keys can resolve to one place. |
| Departure schedule | Listing, valid dates, departure and return points, applicable operator base, local times, time zone, permitted weekdays and minimum duration. Rates and restrictions retain their applicable dates and locations. |
| Quote | Expiring offer for a listing, itinerary, dates, guests and price breakdown. Bind the quote to the active booking source and terms version. Keep supplier references private. |
| Booking | Listing, vessel where applicable, accepted itinerary and quote snapshot, host, original booking source, booking status and payment status. Keep supplier actions and references separately. |

**One sellable listing per vessel at launch.** Enforce it in the database. Preserve the existing overlap protection for crew and enforce it by vessel for yacht requests, holds and confirmed bookings, even across listing replacements. Use arrival-inclusive, checkout-exclusive intervals. Lock resources in stable order for combined trips. Keep existing product IDs for public listing links throughout a listing's lifetime.

Never merge boats by name or model. Agency access cannot rely on registration numbers (p. 260). Reuse known references. Flag likely cross-source duplicates for review before publication, including direct submissions. Require ownership evidence for claims. When a verified owner imports a boat Skippit already lists, link the new reference to the existing vessel and listing after review. Keep its public link, reviews and bookings. Import access alone never transfers management rights.

### How a listing gets its data

| Who manages the listing | How it starts | Who handles new reservations |
| --- | --- | --- |
| Skippit | Import from any supported provider | The selected provider, with staff handling manual steps |
| Verified owner | Enter details manually | Skippit with owner approval |
| Verified owner | Import once from a supported provider | Skippit after existing commitments and external sales are reconciled |
| Verified owner | Import and keep syncing, or connect an existing listing | The selected provider, with owner or staff action where required |

Use the same matching and review process for every import. Keep references from other feeds for duplicate detection. Only the selected sources can update the listing. For example, an owner can edit the description and photos while the connected system updates specifications, rates and availability. A one-time import copies permitted data into a draft and creates no continuing sync.

**Changing the booking source.** Pause new sales, invalidate outstanding quotes, account for existing holds and bookings and verify that the old sales channel is closed or shares the same calendar. Resume only after the new source reflects all blocked dates. Keep earlier bookings with their original source for changes and cancellations. If access fails, pause affected sales and flag outstanding obligations for staff. Never switch to a local calendar automatically.

### Provider boundary

A provider adapter is the code translating one supplier's data and actions into Skippit terms. Register it by connection type in the existing backend. No supplier types, IDs or status strings in guest APIs, payment logic or search queries.

Skippit controls publication, reviewed identities, place names, coverage and booking history. A sync may change only the fields assigned to that connection. Removing a boat from one feed cannot erase another feed’s records, owner edits or an admin suspension.

| Operation | Shared result | Skippit-managed operation | Nausys example |
| --- | --- | --- | --- |
| Supply listings and occupied dates | Validated records with stable identities | Owner edits and calendar writes | Catalogue and occupancy imports |
| Quote a trip | Available with terms, unavailable, changed or needs review | Local prices and rules | Live availability and price check |
| Hold and release | Held until a deadline, pending approval, refused or unknown | Local reservation and expiry | Option and option cancellation |
| Confirm and check status | Confirmed with reference, pending, refused or unknown | Host decision and local record | Fixed booking or operator action |
| Cancel | Confirmed cancellation or manual action outstanding | Local policy | Operator follow-up for fixed bookings |

Declare support for import, ongoing sync and booking operations separately. Offer only the modes the provider and account permit. Derive supported actions from the connection, listing rules and current response. If a provider cannot guarantee a hold or final price, use an explicit request with staff verification before charging. A missing capability must never be treated as success. A new provider supplies its translation, supported operations and configuration. It reuses the same catalogue, search and booking flows.

Use shared media records for uploaded and remote photos, with source, ordering and primary image. Normalize supplier model and category IDs into Skippit's vocabulary. Boat type is a yacht attribute. Skipper licence class and sail equipment answer different questions. Do not infer a licence requirement from a category name.

## 3. Import Nausys without making its geography our geography

### Resolve the supplier's records

The guide distinguishes four things that the current sync collapses or discards.

| Evidence in the guide | Design consequence |
| --- | --- |
| Country codes are optional. Regions refer to countries. Locations refer to regions (pp. 193, 230–231, 247). Examples include both Abacos and ACI Marina Cres (p. 27). | Follow the IDs to establish country. Do not assume every location is a marina or that a town or island is supplied separately. |
| A charter base belongs to a company and references a location. It has coordinates, operating dates and handover details (pp. 184–185). | Keep operator bases distinct from public places. Two companies at the same marina can have different check-in instructions. |
| A yacht has a default base and location. A season can specify its own pair. Seasons can be location-restricted (pp. 250, 258–260, 306–307). | Resolve departures for the requested period. A change of base must not move existing reservations or overwrite other seasons. |
| Check-in periods carry weekday and duration rules. Rates have a currency, date span, daily or weekly unit and possible location list (pp. 270–271, 282–283). | Preserve all applicable rules. Never turn a weekly price into seven independently sellable days. |

1. Keep a private local copy of the agency catalogue. Import countries, regions, locations, companies, bases, seasons, price lists, model and equipment dictionaries and company fleets in dependency order. Keep the remaining accessible catalogue data in the supplier copy. Store each resource with its key, import run and retrieval time. Keep credentials and reservation/customer data out of catalogue copies.
2. Follow base → location → region → country. Match country codes to enabled markets, resolving three-letter codes through the country dictionary. If codes are missing, use a previously verified reference or request review. Keep excluded inventory private. Re-evaluate the stored copy when a market is enabled.
3. Reuse reviewed external references first. For new places use authoritative parent IDs, exact normalized names or aliases and consistent location evidence. Create missing unambiguous regions and named departure points automatically. Attach a destination only with positive evidence, such as a unique known alias in that region and corroborating location data. Use coordinates to suggest candidates. Never select the nearest island or the first duplicate. A company base ID alone does not identify a public marina.
4. Save the original base and location IDs even when matching fails. Distinguish an unknown destination from an unknown departure. Queue missing parents, conflicts, ambiguous points and changed identities once per source record, showing affected listings and proposed matches. An admin can link, create, merge or exclude. Preserve corrections on later runs. Recompute affected schedules immediately from the stored data.
5. For each season use its explicit base and location, filling missing values from a consistent base relationship or the yacht default only when unambiguous. Check company ownership, season scope, base opening dates and location-specific rates. Conflicts block only the affected periods. Split schedules at changes. Never combine unrelated periods into one itinerary.

### Run imports safely

The guide requires a local catalogue and sequential requests (pp. 5–6). Schedule the catalogue nightly after 01:00 GMT+1, for example 02:00 at fixed UTC+1. Update occupancy hourly per company and relevant year, including trips spanning New Year. Occupancy includes other agencies' reservations, options and service blocks (pp. 86–87, 295–296). The agency's own reservations list alone is insufficient.

- Funnel manual runs, scheduled reads, live quotes and booking calls through a single Nausys request coordinator across application instances. Use database coordination so two instances cannot call concurrently. Prefer time-sensitive booking work between background calls. Do not hold a booking row lock during network calls.
- Validate each response according to its endpoint, including status and error codes (pp. 253–254). Stage a complete import before replacing the last good data for its scope. Stop dependent imports on missing prerequisites. A timeout, malformed response or suspicious empty fleet never clears inventory. Retire missing records only after a complete authoritative snapshot. Require confirmation for an unexpected complete disappearance.
- Replace occupancy only for successfully refreshed scopes. Retain supplier reservation IDs, status, times and expiry. Recognise our own hold during rechecks without ignoring unrelated blocks. Keep local commitments independent of imports. Retry safe reads with bounded delays. Record age per scope. Proposed default after two missed hourly refreshes is to suppress availability claims until a live check succeeds.
- Report last attempt, last complete success, failed scopes and counts by outcome. Reconcile received listings to published, excluded market, unresolved geography, no eligible dates, unsupported terms or review. Show partial season issues separately. Alert when a nonempty import produces no searchable listings. Admins can inspect reasons and retry a failed scope.

## 4. Search, quote and book the same trip

**Discovery stays local.** Offer a localized place search with kind, parent names and stable IDs. Include an “Anywhere” option. Suggest places with relevant supply for the selected product. Crew setup and owner setup can choose any enabled place, even before there is supply. Searching a destination includes its departure points. Searching a marina matches that point alone. Without dates show listings with a future eligible departure, clearly labelling indicative prices. Do not invent a single current marina for a yacht that moves.

**Use one eligibility rule** for results, detail, calendar, quote, skipper pairing and booking. Match the market, requested place, schedule, capacity, charter type, check-in and return days, duration, rates, occupied dates and existing commitments. Validate each full trip, including across rate changes. Exclude cabin-only offers and trips that end at another marina. Send unclear base changes or unpriceable combinations to review. Respect included crew and never offer a second skipper on an already skippered charter. Require the selected person to offer the skipper role, cover the actual departure and be available. Do all checks on the server.

**Example.** A boat leaves Athens in May and Kos Marina in July. A July search for Kos returns it once. A July search for Athens does not. A skipper covering the Dodecanese can join in Kos. A skipper who lists the Dodecanese only as a cruising preference cannot. If the supplier later moves July departures, existing bookings still show their agreed marina and staff see the discrepancy.

### Final price

Quote through the selected booking source. For Nausys, use a live Free yacht request for one selected yacht and period with availability and options respected. Request obligatory services and payment plans together. Obligatory services are omitted for multi-yacht or multi-period requests (pp. 80–81, 212–217). Compare returned departure and arrival with the selected trip. Never call the supplier once per search result.

Keep money in exact decimal or minor units with currency. Separate charter price, discounts, mandatory extras included, payable now or payable at base, refundable deposit, platform charges and supplier cost. The agency's advance amount is not the customer's total (pp. 213, 284, 301–303). Avoid adding included extras twice. Keep initial checkout in euros. Do not convert or relabel unsupported currencies. Show supplier payment obligations separately from customer charges. Require review if the marketplace cannot honour the terms.

The customer accepts a dated quote. Recheck before commitment. A changed price, port, time or material term requires fresh consent. Unavailable inventory cannot be booked. Never accept amounts or a provider choice from the client.

### Booking and recovery

Keep booking approval, supplier state and payment state separate. Persist the intended action before each external write, record its result in a short transaction and reuse one operation ID across retries of that action. A timeout means the result is unknown. Check the supplier or payment record before repeating any write. Never expose a supplier security code to a client or log.

1. Reserve the local dates atomically and snapshot both endpoints, local times, guests, quote and cancellation terms. Preserve the existing request expiry and linked bookings. For a combined trip, both parties accept before a supplier hold or payment capture. A card authorization only reserves funds.
2. For Nausys, create INFO with the agreed details. It blocks nothing. Verify yacht, dates, bases, locations, totals and currency against the response. Then request a non-waiting OPTION. Record the reservation ID, latest security code and expiry privately. The code can change after updates (pp. 109–112, 283–284, 291–292, 299).
3. Check both the yacht's approval rules and the returned approval state. A waiting or unapproved option is insufficient. If the operator must approve or make the booking fixed, surface a staff task and verify the outcome. Never send an unsupported confirmation or automatically charge against an unverified hold (pp. 259, 284).
4. With a valid approved hold and permission to confirm, capture the yacht payment once, then convert the option to a fixed reservation. Recheck expired holds before late payment. Mark the yacht confirmed only after verified supplier confirmation. Preserve independent skipper payment and refund records. A failed skipper charge after yacht commitment needs recovery, never automatic cancellation of the yacht.
5. Release eligible holds on refusal, expiry or failed payment. If capture succeeds but confirmation is uncertain, keep dates blocked, inform staff and show confirmation pending. Look up known IDs in reservations, options, infos and cancellations (pp. 68–73, 97, 304). Escalate ambiguous outcomes. Refund once on definitive failure. Never blindly create a second reservation or charge.
6. Storno option cancels options and waiting options (p. 114). The guide documents no equivalent agency action for fixed bookings. Track manual cancellation through operator acknowledgement. Keep inventory blocked until release is verified. Record customer refunds independently.

For manual providers show the required staff action, evidence, deadline and responsible operator. Listings using the local calendar use local holds, host approval and expiry. Neither path should fabricate an external reservation.

## 5. Delivery order and acceptance

Each step ends with a working local application. Keep incomplete yacht inventory unpublished. Change both clients with each public contract change. Regenerate OpenAPI and client types, then remove obsolete routes and fields once their consumers are switched. Do not maintain two long-term sources of truth.

### A. Places and crew first

Introduce the shared directory, market control, place search, coverage and cruising preferences. Replace area administration, location mapping fields and duplicated translation keys. Move crew setup, edit, profile, search and standalone booking together. Keep business address countries independent. Initially use the new departure point for fixed-base yachts.

**Exit check.** With every provider disconnected, select a region for a skipper, add a new point and find that skipper there on both clients. Book a covered point. Reject an unrelated point even if submitted directly. Disable the country and confirm that new departures disappear while the booking and company address remain readable.

### B. Listings and provider operations

Separate vessel, listing manager, import history, active sources, schedules, quotes, occupancy and booking actions. Keep the existing approval, payment, refund and linked-trip behaviour behind the shared operations. Move supplier details out of checkout, public media responses and admin action names. Route the current integration through the new boundary. Use a locally managed listing as a fixture to exercise the direct path before investing in owner screens.

**Exit check.** Local and imported listings share one search, detail and booking contract. A local booking makes zero supplier calls. Importing the same external ID from another connection cannot overwrite it. Concurrent attempts to book one vessel yield at most one active commitment. Reimport through a second provider leaves one public listing. Switching booking sources preserves blocked dates and routes older bookings to their original source.

### C. Complete the Nausys import and booking path

Expand the local simulator to represent the guide's country, region, base, season, quote and approval cases. Deliver the catalogue copy, matching, per-period schedules, occupancy refresh, live pricing, reservation recovery and admin review tools. Keep manual and scheduled runs on the same path.

**Exit check.** From an empty database enable one country and import two companies sharing a marina, a second marina on the same island, a seasonal move and a disabled market. Search at each level, choose a yacht, add a compatible skipper and complete checkout without assigning a location in SQL. Repeat sync without duplicates. Verify failed imports, stale availability, invalid weekdays, overlapping seasons, price changes, pending approval, lost responses and manual cancellation. Resolve an ambiguous point once and see it appear without another supplier download.

### D. Finish discovery and trip management across clients

- **Shared API.** Pass the chosen place, dates, guests and yacht category into search. Return listing ID, matched departure, charter type and price basis. Pass a selected itinerary and quote ID through overview, single booking and linked trip. Return actionable changes when a quote expires. Expose only valid next actions for the current role.
- **Web.** Update home, featured places, search filters, result cards, product pages, maps, calendars, skipper picker, checkout, trip details and shareable links. Replace provider-specific admin buttons with sync health, place review and booking recovery actions.
- **Mobile.** Update Explore, filters, profile and yacht detail, map, departure selector, booking, trip details and business editors. Carry the selected place into yacht detail as well as crew detail. Add the linked-trip flow using the same API. Keep navigation and notification links consistent.
- **Both.** Show the booked departure in confirmations and messages. Keep price filters, sorting and card labels on the same basis. Use yacht category for boat filtering and leave licence filters on people. Remove stale area and location-code assumptions from shared links, caches and public listing discovery.

**Exit check.** Walk the same dated search through web and mobile. Compare listings, departure, totals, eligible skippers and booking states. Verify unauthorised actions are refused and a later sync changes only future offers.

### E. Direct owner publishing, when requested

Let owners create a listing manually or select any supported provider, authorise access, choose boats and preview matches before importing. Offer one-time import and continuous sync where supported. Show which fields remain editable and where to change synced values. Allow owners to connect existing listings later. Include ownership checks, drafts, review, media, calendar, rates, departure selection, approvals, messages and payout routing.

**Exit check.** Import a boat already listed by Skippit through a different provider. Verify the claim, preserve the listing ID and confirm that a second sync leaves owner-managed photos untouched. Reject an unauthorised claim. Check that a one-time import stays unchanged, a connected listing receives calendar updates and loss of booking access prevents new sales.

## Cutover and remaining decisions

Use new versioned database migrations and reproducible reference seeds. Leave applied migrations unchanged. Exercise every release on a fresh isolated database. For the pre-launch cutover, prepare a clean database alongside the old one, apply migrations, seed required settings and reference data, bootstrap admin access through the existing process, enable selected markets, import and inspect counts before switching clients. No migration of old test accounts, listings, bookings or manual links is required. Keep the prior environment available for rollback. Switching, resetting or deleting deployed data requires separate approval.

Before enabling real transactions, validate the following against authorised agency data or supplier clarification. The simulator proves our handling of the cases it represents.

- Confirm the scope of external IDs, location granularity, time zones, boundary dates, missing seasonal fields and empty rate location lists. The guide defines the empty-list rule for seasons explicitly. Do not assume it applies to every field.
- Compare location and base identifiers across catalogue, Free yacht, INFO and occupancy responses. Some field descriptions refer to bases while the reservation object exposes both IDs. Verify how the supplier chooses the route, since the documented INFO request has no explicit base selector.
- Confirm quote components, deposits, payment timing, operator approvals and fixed-booking cancellation procedures. Run in request-only mode for any unverified capability.
- Before offering owner imports, verify how each provider authorises access to a fleet, which content can be copied and which operations the account permits. The Nausys agency guide alone does not establish a self-service owner connection flow.
