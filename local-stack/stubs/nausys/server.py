import itertools
import json
import os
import struct
import threading
import time
import zlib
from datetime import date, datetime, timedelta
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

REST = "/CBMS-external/rest/"
CATALOGUE_PATH = "catalogue/v6/"
OCCUPANCY_PATH = "yachtReservation/v6/occupancy/"
FREE_YACHTS_PATH = "yachtReservation/v6/freeYachts"
PHOTO_PATH = "/skippit-media/nausys/"
PHOTO_URL = os.environ.get("PHOTO_URL", "http://localhost:8080/skippit-media/nausys")
DAYS = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"]


def text(english):
    return {"textEN": english}


def parse_day(value):
    return datetime.strptime(value[:10], "%d.%m.%Y").date()


def show_day(value):
    return value.strftime("%d.%m.%Y")


COUNTRIES = [
    {"id": 1, "code": "GRC", "code2": "GR", "name": text("Greece")},
    {"id": 2, "code": "HRV", "code2": "HR", "name": text("Croatia")},
]
REGIONS = [
    {"id": 11, "countryId": 1, "name": text("Attica")},
    {"id": 12, "countryId": 1, "name": text("Dodecanese")},
    {"id": 13, "countryId": 1, "name": text("Athens area/Saronic/Peloponese")},
    {"id": 21, "countryId": 2, "name": text("Dalmatia")},
]
LOCATIONS = [
    {"id": 2001, "regionId": 11, "name": text("Alimos Marina"), "lat": 37.91, "lon": 23.71},
    {"id": 2002, "regionId": 12, "name": text("Kos Marina"), "lat": 36.89, "lon": 27.30},
    {"id": 2004, "regionId": 12, "name": text("Kos"), "lat": 36.78, "lon": 27.14},
    {"id": 2005, "regionId": 13, "name": text("Lavrion, main port"), "lat": 37.71, "lon": 24.06},
    {"id": 2010, "regionId": 21, "name": text("ACI Marina Split"), "lat": 43.50, "lon": 16.43},
]
COMPANIES = [
    {"id": 1001, "name": "Stub Charter", "phone": "+30 210 000 1001", "email": "bookings-1001@example.test", "countryId": 1,
     "username": "private", "bankAccounts": [{"iban": "private"}]},
    {"id": 1002, "name": "Stub Fleet", "phone": "+30 210 000 1002", "email": "bookings-1002@example.test", "countryId": 1},
    {"id": 1003, "name": "Stub Adriatic", "phone": "+385 21 000 1003", "email": "bookings-1003@example.test", "countryId": 2},
]
BASES = [
    {"id": 5001, "companyId": 1001, "locationId": 2001, "checkInTime": "17:00", "checkOutTime": "09:00", "lat": 37.91, "lon": 23.71,
     "secondaryBase": False, "disabled": False, "returnToBaseNote": text("Return to pontoon C by 09:00.")},
    {"id": 5002, "companyId": 1002, "locationId": 2001, "checkInTime": "18:00", "checkOutTime": "08:30", "lat": 37.91, "lon": 23.71,
     "secondaryBase": False, "disabled": False},
    {"id": 5003, "companyId": 1001, "locationId": 2002, "checkInTime": "16:00", "checkOutTime": "09:00", "lat": 36.89, "lon": 27.30,
     "secondaryBase": True, "disabled": False},
    {"id": 5004, "companyId": 1002, "locationId": 2004, "checkInTime": "17:00", "checkOutTime": "09:00", "lat": 36.78, "lon": 27.14,
     "secondaryBase": True, "disabled": False},
    {"id": 5005, "companyId": 1002, "locationId": 2005, "checkInTime": "17:00", "checkOutTime": "09:00", "lat": 37.71, "lon": 24.06,
     "secondaryBase": True, "disabled": False},
    {"id": 5010, "companyId": 1003, "locationId": 2010, "checkInTime": "17:00", "checkOutTime": "09:00", "lat": 43.50, "lon": 16.43,
     "secondaryBase": False, "disabled": False},
]
SEASONS = [
    {"id": 61, "charterCompanyId": 1001, "season": "2027", "from": "01.12.2026", "to": "31.12.2027", "defaultSeason": True},
    {"id": 62, "charterCompanyId": 1002, "season": "2027", "from": "01.12.2026", "to": "31.12.2027", "defaultSeason": True},
    {"id": 63, "charterCompanyId": 1003, "season": "2027", "from": "01.12.2026", "to": "31.12.2027", "defaultSeason": True},
]
SERVICES = [
    {"id": 7001, "name": text("Transit log")},
    {"id": 7002, "name": text("Final cleaning")},
    {"id": 7003, "name": text("Skipper insurance")},
]

CATALOGUE = {
    "countries": {"countries": COUNTRIES},
    "regions": {"regions": REGIONS},
    "locations": {"locations": LOCATIONS},
    "charterCompanies": {"companies": COMPANIES},
    "charterBases": {"bases": BASES},
    "seasons": {"seasons": SEASONS},
    "services": {"services": SERVICES},
    "sailTypes": {"sailTypes": [{"id": 3001, "name": text("Full batten")}]},
    "steeringTypes": {"steeringTypes": [{"id": 3101, "name": text("Wheel")}]},
    "yachtCategories": {"categories": [{"id": 3201, "name": text("Sailing yacht")}]},
    "yachtBuilders": {"builders": [{"id": 3301, "name": "Stub Yachts"}]},
    "yachtModels": {"models": [{
        "id": 3401, "name": "Stub 40", "yachtCategoryId": 3201, "yachtBuilderId": 3301,
        "loa": 12.0, "beam": 4.0, "draft": 2.0, "cabins": 3, "wc": 2,
        "waterTank": 300, "fuelTank": 150, "displacement": 8000}]},
    "equipmentCategories": {"equipmentCategories": [{"id": 3501, "name": text("Navigation")}]},
    "equipment": {"equipment": [{"id": 3601, "categoryId": 3501, "name": text("GPS")}]},
}


def check_in_period(first, last, days, check_in="17:00:00", check_out="09:00:00", minimum=None):
    return {"dateFrom": first, "dateTo": last, "checkInTime": check_in, "checkOutTime": check_out,
            **({"minimalReservationDuration": minimum} if minimum else {}),
            **{f"checkIn{day}": day in days for day in DAYS},
            **{f"checkOut{day}": day in days for day in DAYS}}


def price(price_id, first, last, amount, unit="DAILY", currency="EUR"):
    return {"id": price_id, "dateFrom": first, "dateTo": last, "price": amount, "currency": currency, "type": unit}


def yacht(yacht_id, name, company_id, base_id, location_id, seasons, periods, approval=False, fixed=True):
    return {
        "id": yacht_id, "name": name, "companyId": company_id, "baseId": base_id, "locationId": location_id, "yachtModelId": 3401,
        "draft": 2.0, "cabins": 3, "berthsTotal": 8, "maxPersons": 8, "wc": 2, "enginePower": 40.0,
        "steeringTypeId": 3101, "sailTypeId": 3001, "genoaTypeId": 1, "fuelTank": 150, "waterTank": 300,
        "charterType": "BAREBOAT", "needsOptionApproval": approval, "canMakeBookingFixed": fixed,
        "deposit": 2000.0, "depositCurrency": "EUR",
        "standardYachtEquipment": [{"id": 1, "quantity": 1, "equipmentId": 3601}],
        "mainPictureUrl": f"{PHOTO_URL}/{yacht_id}/main.png",
        "pictures": [{"src": f"{PHOTO_URL}/{yacht_id}/main.png", "mainPicture": True},
                     {"src": f"{PHOTO_URL}/{yacht_id}/deck.png"}],
        "checkInPeriods": periods,
        "seasonSpecificData": seasons,
    }


WHOLE_SEASON = ("01.12.2026", "31.12.2027")
YACHTS = [
    yacht(4001, "Stub Breeze", 1001, 5001, 2001,
          [{"seasonId": 61, "baseId": 5001, "prices": [price(1, *WHOLE_SEASON, 200.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)]),
    yacht(4002, "Stub Gale", 1002, 5002, 2001,
          [{"seasonId": 62, "baseId": 5002, "prices": [price(2, *WHOLE_SEASON, 1400.0, "WEEKLY")]}],
          [check_in_period(*WHOLE_SEASON, ["Saturday"], "18:00:00", "08:30:00")], approval=True),
    yacht(4003, "Stub Drift", 1001, 5001, 2001,
          [{"seasonId": 61, "baseId": 5001, "prices": [price(3, "01.12.2026", "30.06.2027", 180.0)]},
           {"seasonId": 61, "baseId": 5003, "prices": [price(4, "01.07.2027", "31.12.2027", 240.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)]),
    yacht(4004, "Stub Kos", 1001, 5003, 2002,
          [{"seasonId": 61, "baseId": 5003, "prices": [price(5, *WHOLE_SEASON, 210.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)], fixed=False),
    yacht(4005, "Stub Bay", 1002, 5004, 2004,
          [{"seasonId": 62, "baseId": 5004, "prices": [price(6, *WHOLE_SEASON, 190.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)]),
    yacht(4006, "Stub Split", 1003, 5010, 2010,
          [{"seasonId": 63, "baseId": 5010, "prices": [price(7, *WHOLE_SEASON, 230.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)]),
    yacht(4007, "Stub Patchwork", 1002, 5002, 2001,
          [{"seasonId": 62, "baseId": 5002, "prices": [
              price(8, "01.12.2026", "31.10.2027", 160.0),
              price(9, "10.06.2027", "16.06.2027", 175.0),
              price(10, "01.10.2027", "31.10.2027", 150.0, "DAILY", "USD")]},
           {"seasonId": 62, "baseId": 5005, "prices": [price(14, "01.11.2027", "31.12.2027", 160.0)]}],
          [check_in_period("01.12.2026", "31.07.2027", DAYS),
           check_in_period("01.08.2027", "31.08.2027", []),
           check_in_period("01.09.2027", "31.12.2027", DAYS, minimum=3)]),
    yacht(4008, "Stub Harbour", 1002, 5002, 2001,
          [{"seasonId": 62, "baseId": 5002, "prices": [price(11, *WHOLE_SEASON, 220.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)]),
    yacht(4009, "Stub Lagoon", 1002, 5002, 2001,
          [{"seasonId": 62, "baseId": 5002, "prices": [price(12, *WHOLE_SEASON, 205.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)]),
    yacht(4010, "Stub Cove", 1002, 5002, 2001,
          [{"seasonId": 62, "baseId": 5002, "prices": [price(13, *WHOLE_SEASON, 195.0)]}],
          [check_in_period(*WHOLE_SEASON, DAYS)]),
]
OWNER_FLEET = {4008, 4009, 4010}
YACHT_BY_ID = {y["id"]: y for y in YACHTS}
BASE_BY_ID = {b["id"]: b for b in BASES}
EXTRAS = [
    {"serviceId": 7001, "calculationType": "ADVANCE_PAYMENT", "currency": "EUR", "amount": "150.00", "totalPrice": "150.00"},
    {"serviceId": 7002, "calculationType": "SEPARATE_PAYMENT", "currency": "EUR", "amount": "120.00", "totalPrice": "120.00"},
    {"serviceId": 7003, "calculationType": "INCLUDED_IN_PRICE", "currency": "EUR", "amount": "0.00", "totalPrice": "0.00"},
]

lock = threading.Lock()
path_modes = {}
reservations = {}
reservation_ids = itertools.count(70001)
calls = {}
traffic = {"current": 0, "max": 0}
settings = {}


def reset_settings():
    settings.update({"price": None, "discount": 0, "approved": True, "unnamed": set(), "delay": 0.0, "hidden": set(OWNER_FLEET)})


reset_settings()


def png(size, rgb):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    rows = b"".join(b"\x00" + rgb * size for _ in range(size))
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 2, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(rows)) + chunk(b"IEND", b""))


PHOTO = png(64, bytes.fromhex("2a6f97"))


def location_on(y, day):
    for season in y["seasonSpecificData"]:
        for p in season["prices"]:
            if parse_day(p["dateFrom"]) <= day <= parse_day(p["dateTo"]):
                return BASE_BY_ID[season["baseId"]]["locationId"]
    return BASE_BY_ID[y["baseId"]]["locationId"]


def nightly(y, day):
    found = [p for season in y["seasonSpecificData"] for p in season["prices"]
             if p["currency"] == "EUR" and parse_day(p["dateFrom"]) <= day <= parse_day(p["dateTo"])]
    if not found:
        return None
    p = found[-1]
    return p["price"] / 7 if p["type"] == "WEEKLY" else p["price"]


def is_taken(yacht_id, first, last, own_id=None):
    return any(
        r["yachtId"] == yacht_id and r["id"] != own_id and blocks(r)
        and parse_day(r["from"]) < parse_day(last) and parse_day(r["to"]) > parse_day(first)
        for r in reservations.values())


def blocks(r):
    return r["reservationStatus"] in ("OPTION", "RESERVATION", "SERVICE")


def add_reservation(yacht_id, first, last, status, guests=None, client_price=None, agency_price=None):
    y = YACHT_BY_ID[yacht_id]
    location = location_on(y, parse_day(first))
    r = {"id": next(reservation_ids), "yachtId": yacht_id, "from": first, "to": last, "reservationStatus": status, "version": 1,
         "location": location, "guests": guests, "clientPrice": client_price, "agencyPrice": agency_price, "approved": True,
         "optionTill": show_day(date.today() + timedelta(days=3)) + " 23:59:00"}
    reservations[r["id"]] = r
    return r


def money(amount):
    return f"{amount:.2f}"


def offer(y, first, last):
    start, end = parse_day(first), parse_day(last)
    nights = [nightly(y, start + timedelta(days=n)) for n in range((end - start).days)]
    if not nights or None in nights:
        return None
    list_price = round(sum(nights), 2)
    client_price = float(settings["price"]) if settings["price"] else round(list_price * (100 - settings["discount"]) / 100, 2)
    return list_price, client_price, round(client_price * 0.8, 2)


def free_yachts(body):
    first, last = body.get("periodFrom"), body.get("periodTo")
    if not first or not last or body.get("currency", "EUR") != "EUR":
        return refused("INSUFFICIENT_DATA", 201)
    answer = []
    for yacht_id in body.get("yachts", []):
        y = YACHT_BY_ID.get(yacht_id)
        if y is None or yacht_id in settings["hidden"] or is_taken(yacht_id, first, last):
            continue
        priced = offer(y, first, last)
        if priced is None:
            continue
        list_price, client_price, agency_price = priced
        location = location_on(y, parse_day(first))
        advance = sum(float(e["totalPrice"]) for e in EXTRAS if e["calculationType"] == "ADVANCE_PAYMENT")
        answer.append({
            "yachtId": yacht_id, "periodFrom": first, "periodTo": last, "locationFromId": location, "locationToId": location,
            "status": "FREE",
            "price": {"priceListPrice": money(list_price), "clientPrice": money(client_price), "currency": "EUR",
                      "discounts": [{"type": "EARLY_BOOKING", "value": settings["discount"]}] if settings["discount"] else [],
                      "depositAmount": money(y["deposit"]), "depositWhenInsuredAmount": "500.00",
                      "agencyCommission": money(client_price - agency_price)},
            "totalPriceWithExtras": money(agency_price + advance),
            "paymentPlans": [{"date": show_day(date.today() + timedelta(days=3)), "percentage": 50},
                             {"date": show_day(parse_day(first) - timedelta(days=30)), "percentage": 50}],
            "obligatoryExtras": EXTRAS,
        })
    return {"status": "OK", "freeYachts": answer}


def shown(r):
    return {
        "id": r["id"], "uuid": f"stub-{r['id']}-{r['version']}", "reservationStatus": r["reservationStatus"], "yachtId": r["yachtId"],
        "periodFrom": f"{r['from']} 17:00", "periodTo": f"{r['to']} 09:00", "locationFromId": r["location"], "locationToId": r["location"],
        **({"numberOfGuests": r["guests"]} if r.get("guests") is not None else {}),
        **({"optionTill": r["optionTill"]} if r["reservationStatus"] == "OPTION" else {}),
        **({"clientPrice": r["clientPrice"], "agencyPrice": r["agencyPrice"], "currency": "EUR"} if r.get("clientPrice") else {}),
        "approved": r.get("approved", True), "status": "OK"}


def occupancy(path):
    company_id, _, year = path.removeprefix(OCCUPANCY_PATH).partition("/")
    return {"status": "OK", "reservations": [
        {"id": r["id"], "yachtId": r["yachtId"], "locationFromId": r["location"], "locationToId": r["location"],
         "reservationType": r["reservationStatus"], "periodFrom": r["from"], "checkInTime": "17:00:00", "periodTo": r["to"],
         "checkOutTime": "09:00:00", **({"optionValidTill": r["optionTill"]} if r["reservationStatus"] == "OPTION" else {})}
        for r in reservations.values()
        if blocks(r) and YACHT_BY_ID[r["yachtId"]]["companyId"] == int(company_id) and year in (r["from"][-4:], r["to"][-4:])]}


def refused(status, code):
    return {"status": status, "errorCode": code}


def found(body, *statuses):
    return {"status": "OK", "reservations": [
        shown(reservations[i]) for i in body.get("reservations", []) if i in reservations and reservations[i]["reservationStatus"] in statuses]}


def change(body, before, after):
    r = reservations.get(body.get("id"))
    if r is None or r["reservationStatus"] not in before or body.get("uuid") != f"stub-{r['id']}-{r['version']}":
        return refused("OPERATION_NOT_ALLOWED", 101)
    y = YACHT_BY_ID[r["yachtId"]]
    if after == "OPTION" and is_taken(r["yachtId"], r["from"], r["to"], r["id"]):
        return refused("OPERATION_NOT_ALLOWED", 101)
    if after == "OPTION":
        r["approved"] = settings["approved"] and not y["needsOptionApproval"]
    if after == "RESERVATION" and (not y["canMakeBookingFixed"] or not r["approved"]):
        return refused("OPERATION_NOT_ALLOWED", 101)
    r["reservationStatus"] = after
    r["version"] += 1
    return shown(r)


def create_info(body):
    client = body.get("client", {})
    first, last = body.get("periodFrom"), body.get("periodTo")
    if not all((client.get("name"), client.get("surname"), client.get("email"), first, last)):
        return refused("INSUFFICIENT_DATA", 201)
    y = YACHT_BY_ID.get(body.get("yachtID"))
    if y is None:
        return refused("INVALID_YACHT_ID", 402)
    priced = offer(y, first, last)
    if priced is None:
        return refused("INVALID_PERIOD", 403)
    _, client_price, agency_price = priced
    advance = sum(float(e["totalPrice"]) for e in EXTRAS if e["calculationType"] == "ADVANCE_PAYMENT")
    r = add_reservation(y["id"], first, last, "INFO", body.get("numberOfGuests"), money(client_price), money(agency_price + advance))
    r["client"] = client
    return shown(r)


BOOKING_CALLS = {
    "yachtReservation/v6/reservations": lambda body: found(body, "RESERVATION"),
    "yachtReservation/v6/options": lambda body: found(body, "OPTION"),
    "yachtReservation/v6/stornos": lambda body: found(body, "STORNO"),
    "yachtReservation/v6/infos": lambda body: found(body, "INFO"),
    FREE_YACHTS_PATH: free_yachts,
    "booking/v6/createInfo/": create_info,
    "booking/v6/createOption": lambda body: change(body, ("INFO",), "OPTION"),
    "booking/v6/createBooking": lambda body: change(body, ("OPTION",), "RESERVATION"),
    "booking/v6/stornoOption": lambda body: change(body, ("OPTION",), "STORNO"),
}


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        if self.path == "/health":
            return self.reply(200, {"status": "OK"})
        with lock:
            if self.path == "/stub/reservations":
                return self.reply(200, list(reservations.values()))
            if self.path == "/stub/calls":
                return self.reply(200, calls)
            if self.path == "/stub/concurrency":
                return self.reply(200, traffic)
        if self.path.startswith(PHOTO_PATH):
            return self.photo()
        self.reply(404, {"status": "ERROR"})

    def do_POST(self):
        body = json.loads(self.rfile.read(int(self.headers.get("Content-Length", 0))) or "{}")
        if self.path.startswith("/stub/"):
            with lock:
                return self.stub(body)
        path = self.path.removeprefix(REST) if self.path.startswith(REST) else ""
        with lock:
            calls[path] = calls.get(path, 0) + 1
            traffic["current"] += 1
            traffic["max"] = max(traffic["max"], traffic["current"])
            delay = settings["delay"]
        try:
            if delay:
                time.sleep(delay)
            with lock:
                status, answer = self.answer(path, body)
            self.reply(status, answer)
        finally:
            with lock:
                traffic["current"] -= 1

    def answer(self, path, body):
        if not (body.get("password") or body.get("credentials", {}).get("password")):
            return 200, refused("AUTHENTICATION_ERROR", 100)
        mode = path_modes.get(path)
        if path.startswith(OCCUPANCY_PATH):
            mode = path_modes.get(path, path_modes.get(path.rpartition("/")[0]))
        if mode == "fail":
            return 200, refused("ERROR", 999)
        if mode == "down":
            return 503, {}
        if mode == "reject":
            return 400, {"status": "ERROR"}
        if path in BOOKING_CALLS:
            answer = BOOKING_CALLS[path](body)
        elif path.startswith(OCCUPANCY_PATH):
            answer = occupancy(path)
        else:
            answer = self.catalogue(path.removeprefix(CATALOGUE_PATH) if path.startswith(CATALOGUE_PATH) else None, mode)
            if answer is None:
                return 404, {"status": "ERROR", "errorCode": 404}
        if mode == "drop":
            return 504, {}
        return 200, answer

    def catalogue(self, path, mode):
        if path is None:
            return None
        if path.startswith("yachts/"):
            company_id = int(path.removeprefix("yachts/"))
            items = [{**y, "name": ""} if y["id"] in settings["unnamed"] else y
                     for y in YACHTS if y["companyId"] == company_id and y["id"] not in settings["hidden"]]
            answer = {"yachts": items}
        elif path in CATALOGUE:
            answer = CATALOGUE[path]
        else:
            return None
        list_field = next(iter(answer))
        if mode == "empty":
            answer = {list_field: []}
        elif mode == "shrink":
            answer = {list_field: answer[list_field][:1]}
        elif mode == "malformed":
            answer = {list_field: [{**answer[list_field][0], "id": "not-a-number"}, *answer[list_field][1:]]}
        return {"status": "OK", **answer}

    def stub(self, body):
        mode, _, target = self.path.removeprefix("/stub/").partition("/")
        if mode == "reset":
            path_modes.clear()
            reservations.clear()
            reset_settings()
            traffic["max"] = traffic["current"]
        elif mode == "pass":
            path_modes.pop(target, None)
        elif mode in ("fail", "empty", "drop", "down", "reject", "shrink", "malformed"):
            path_modes[target] = mode
        elif mode == "reserve":
            r = add_reservation(body["yachtId"], body["from"], body["to"], body.get("type", "RESERVATION"))
            if body.get("optionTill"):
                r["optionTill"] = body["optionTill"]
            return self.reply(200, r)
        elif mode == "price":
            settings["price"] = target or None
        elif mode == "discount":
            settings["discount"] = int(target)
        elif mode == "delay":
            settings["delay"] = int(target) / 1000
        elif mode == "lapse":
            reservations[int(target)]["reservationStatus"] = "STORNO"
        elif mode == "unnamed":
            settings["unnamed"].add(int(target))
        elif mode == "hide":
            settings["hidden"].add(int(target))
        elif mode == "show":
            settings["hidden"].discard(int(target))
        elif mode == "unapproved":
            settings["approved"] = False
        elif mode == "approve":
            reservations[int(target)]["approved"] = True
        elif mode == "concurrency":
            traffic["max"] = traffic["current"]
        else:
            return self.reply(404, {"status": "ERROR", "errorCode": 404})
        self.reply(200, path_modes)

    def photo(self):
        self.send_response(200)
        self.send_header("Content-Type", "image/png")
        self.send_header("Content-Length", str(len(PHOTO)))
        self.end_headers()
        self.wfile.write(PHOTO)

    def reply(self, status, body):
        data = json.dumps(body).encode()
        self.send_response(status)
        self.send_header("Content-Type", "application/json")
        self.send_header("Content-Length", str(len(data)))
        self.end_headers()
        self.wfile.write(data)


class Server(ThreadingHTTPServer):
    request_queue_size = 128


Server(("", 8080), Handler).serve_forever()
