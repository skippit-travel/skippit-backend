import itertools
import json
import os
import struct
import zlib
from datetime import datetime
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

REST = "/CBMS-external/rest/"
CATALOGUE_PATH = "catalogue/v6/"
OCCUPANCY_PATH = "yachtReservation/v6/occupancy/"
COMPANIES = {1001: ("Stub Charter", 4001, "Stub Breeze"), 1002: ("Stub Fleet", 4002, "Stub Gale")}


def text(english):
    return {"textEN": english}


CATALOGUE = {
    "charterCompanies": {"companies": [
        {"id": company_id, "name": name, "companyName": f"{name} Ltd", "phone": f"+30 210 000 {company_id}", "email": f"bookings-{company_id}@example.test"}
        for company_id, (name, _, _) in COMPANIES.items()]},
    "locations": {"locations": [{"id": 2001, "name": text("Stub Marina"), "lat": 37.94, "lon": 23.64, "regionId": 1}]},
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

DAYS = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"]
PHOTO_URL = os.environ.get("PHOTO_URL", "http://localhost:8080/skippit-media/nausys")


def yacht(yacht_id, name, company_id, check_in_days):
    return {
        "id": yacht_id, "name": name, "companyId": company_id, "locationId": 2001, "yachtModelId": 3401,
        "draft": 2.0, "cabins": 3, "berthsTotal": 8, "maxPersons": 8, "wc": 2, "enginePower": 40.0,
        "steeringTypeId": 3101, "sailTypeId": 3001, "genoaTypeId": 1, "fuelTank": 150, "waterTank": 300,
        "standardYachtEquipment": [{"id": 1, "quantity": 1, "equipmentId": 3601}],
        "mainPictureUrl": f"{PHOTO_URL}/{yacht_id}/main.png",
        "pictures": [{"src": f"{PHOTO_URL}/{yacht_id}/main.png", "mainPicture": True},
                     {"src": f"{PHOTO_URL}/{yacht_id}/deck.png"}],
        "checkInPeriods": [{
            "dateFrom": "01.01.2027", "dateTo": "31.12.2027", "checkInTime": "17:00:00", "checkOutTime": "09:00:00",
            **{f"checkIn{day}": day in check_in_days for day in DAYS},
            **{f"checkOut{day}": day in check_in_days for day in DAYS}}],
        "seasonSpecificData": [{"seasonId": 1, "prices": [
            {"id": 1, "dateFrom": "05.06.2027", "dateTo": "25.06.2027", "price": 1400.0, "currency": "EUR", "type": "WEEKLY"}]}],
    }


CHECK_IN_DAYS = {4001: DAYS, 4002: ["Saturday"]}

YACHT_LISTS = {
    f"yachts/{company_id}": {"yachts": [yacht(yacht_id, yacht_name, company_id, CHECK_IN_DAYS[yacht_id])]}
    for company_id, (_, yacht_id, yacht_name) in COMPANIES.items()}


path_modes = {}
reservations = {}
reservation_ids = itertools.count(70001)
settings = {"price": None, "approved": True, "unnamed": set()}
calls = {}
PHOTO_PATH = "/skippit-media/nausys/"


def png(size, rgb):
    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)
    rows = b"".join(b"\x00" + rgb * size for _ in range(size))
    return (b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", size, size, 8, 2, 0, 0, 0))
            + chunk(b"IDAT", zlib.compress(rows)) + chunk(b"IEND", b""))


PHOTO = png(64, bytes.fromhex("2a6f97"))


def day(text):
    return datetime.strptime(text, "%d.%m.%Y")


def company_of(yacht_id):
    return next((company_id for company_id, (_, yacht, _) in COMPANIES.items() if yacht == yacht_id), None)


def is_taken(yacht_id, first, last, own_id=None):
    return any(
        r["yachtId"] == yacht_id and r["reservationStatus"] in ("OPTION", "RESERVATION", "SERVICE") and r["id"] != own_id
        and day(r["from"]) < day(last) and day(r["to"]) > day(first)
        for r in reservations.values())


def add_reservation(yacht_id, first, last, status):
    reservation = {"id": next(reservation_ids), "yachtId": yacht_id, "from": first, "to": last, "reservationStatus": status, "version": 1}
    reservations[reservation["id"]] = reservation
    return reservation


def shown(r):
    price = settings["price"] or f"{170 * (day(r['to']) - day(r['from'])).days}.00"
    return {
        "id": r["id"], "uuid": f"stub-{r['id']}-{r['version']}", "reservationStatus": r["reservationStatus"], "yachtId": r["yachtId"],
        "periodFrom": f"{r['from']} 17:00", "periodTo": f"{r['to']} 09:00", "agency": "Stub Agency", "client": r.get("client"),
        **({"optionTill": "01.06.2027 23:59"} if r["reservationStatus"] == "OPTION" else {}),
        "priceListPrice": price, "agencyPrice": price, "clientPrice": price, "paymentCurrency": "EUR", "approved": r.get("approved", True)}


def occupancy(path):
    company_id, _, year = path.removeprefix(OCCUPANCY_PATH).partition("/")
    return {"companyId": int(company_id), "year": int(year), "reservations": [
        {"id": r["id"], "yachtId": r["yachtId"], "locationFromId": 2001, "locationToId": 2001, "reservationType": r["reservationStatus"],
         "periodFrom": r["from"], "checkInTime": "17:00:00", "periodTo": r["to"], "checkOutTime": "09:00:00"}
        for r in reservations.values()
        if r["reservationStatus"] in ("OPTION", "RESERVATION", "SERVICE")
        and company_of(r["yachtId"]) == int(company_id) and year in (r["from"][-4:], r["to"][-4:])]}


def refused(status, code):
    return {"status": status, "errorCode": code}


def found(body, *statuses):
    return {"status": "OK", "reservations": [
        shown(reservations[i]) for i in body.get("reservations", []) if i in reservations and reservations[i]["reservationStatus"] in statuses]}


def change(body, before, after):
    r = reservations.get(body.get("id"))
    if r is None or r["reservationStatus"] != before or body.get("uuid") != f"stub-{r['id']}-{r['version']}":
        return refused("OPERATION_NOT_ALLOWED", 101)
    if after == "OPTION" and is_taken(r["yachtId"], r["from"], r["to"], r["id"]):
        return refused("OPERATION_NOT_ALLOWED", 101)
    if after == "OPTION":
        r["approved"] = settings["approved"]
    r["reservationStatus"] = after
    r["version"] += 1
    return shown(r)


def create_info(body):
    client = body.get("client", {})
    if not all((client.get("name"), client.get("surname"), client.get("email"), body.get("periodFrom"), body.get("periodTo"))):
        return refused("INSUFFICIENT_DATA", 201)
    if company_of(body.get("yachtID")) is None:
        return refused("INVALID_YACHT_ID", 402)
    r = add_reservation(body["yachtID"], body["periodFrom"], body["periodTo"], "INFO")
    r["client"] = client
    return shown(r)


BOOKING_CALLS = {
    "yachtReservation/v6/reservations": lambda body: found(body, "RESERVATION"),
    "yachtReservation/v6/options": lambda body: found(body, "OPTION"),
    "booking/v6/createInfo/": create_info,
    "booking/v6/createOption": lambda body: change(body, "INFO", "OPTION"),
    "booking/v6/createBooking": lambda body: change(body, "OPTION", "RESERVATION"),
    "booking/v6/stornoOption": lambda body: change(body, "OPTION", "STORNO"),
}


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        if self.path == "/health":
            return self.reply(200, {"status": "OK"})
        if self.path == "/stub/reservations":
            return self.reply(200, list(reservations.values()))
        if self.path == "/stub/calls":
            return self.reply(200, calls)
        if self.path.startswith(PHOTO_PATH):
            return self.photo()
        self.reply(404, {"status": "ERROR"})

    def do_POST(self):
        body = json.loads(self.rfile.read(int(self.headers.get("Content-Length", 0))) or "{}")
        if self.path.startswith("/stub/"):
            return self.stub(body)
        path = self.path.removeprefix(REST) if self.path.startswith(REST) else ""
        calls[path] = calls.get(path, 0) + 1
        if path in BOOKING_CALLS:
            return self.book(path, body)
        if path.startswith(OCCUPANCY_PATH):
            return self.reply(200, refused("ERROR", 999) if path_modes.get(path.rpartition("/")[0]) == "fail" else occupancy(path))
        path = path.removeprefix(CATALOGUE_PATH) if path.startswith(CATALOGUE_PATH) else None
        answer = YACHT_LISTS.get(path, CATALOGUE.get(path))
        if answer is None:
            return self.reply(404, {"status": "ERROR", "errorCode": 404})
        mode = path_modes.get(path)
        if mode == "empty":
            answer = {key: [] for key in answer}
        if path in YACHT_LISTS:
            answer = {"yachts": [{**y, "name": ""} if y["id"] in settings["unnamed"] else y for y in answer["yachts"]]}
        self.reply(200, {"status": "ERROR" if mode == "fail" else "OK", **answer})

    def stub(self, body):
        mode, _, target = self.path.removeprefix("/stub/").partition("/")
        if mode == "reset":
            path_modes.clear()
            reservations.clear()
            settings["price"] = None
            settings["approved"] = True
            settings["unnamed"].clear()
        elif mode == "pass":
            path_modes.pop(target, None)
        elif mode in ("fail", "empty", "drop"):
            path_modes[target] = mode
        elif mode == "reserve":
            return self.reply(200, add_reservation(body["yachtId"], body["from"], body["to"], body.get("type", "RESERVATION")))
        elif mode == "price":
            settings["price"] = target
        elif mode == "lapse":
            reservations[int(target)]["reservationStatus"] = "STORNO"
        elif mode == "unnamed":
            settings["unnamed"].add(int(target))
        elif mode == "unapproved":
            settings["approved"] = False
        elif mode == "approve":
            reservations[int(target)]["approved"] = True
        else:
            return self.reply(404, {"status": "ERROR", "errorCode": 404})
        self.reply(200, path_modes)

    def book(self, path, body):
        mode = path_modes.get(path)
        if mode == "fail" or not body.get("credentials", {}).get("password"):
            return self.reply(200, refused("AUTHENTICATION_ERROR", 100))
        answer = BOOKING_CALLS[path](body)
        if mode == "drop":
            return self.reply(504, {})
        self.reply(200, answer)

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
