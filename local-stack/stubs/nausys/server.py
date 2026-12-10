import json
from http.server import BaseHTTPRequestHandler, ThreadingHTTPServer

PREFIX = "/CBMS-external/rest/catalogue/v6/"
COMPANY_ID = 1001


def text(english):
    return {"textEN": english}


CATALOGUE = {
    "charterCompanies": {"companies": [{"id": COMPANY_ID, "name": "Stub Charter", "companyName": "Stub Charter Ltd"}]},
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

YACHTS = {"yachts": [{
    "id": 4001, "name": "Stub Breeze", "companyId": COMPANY_ID, "locationId": 2001, "yachtModelId": 3401,
    "draft": 2.0, "cabins": 3, "berthsTotal": 8, "maxPersons": 8, "wc": 2, "enginePower": 40.0,
    "steeringTypeId": 3101, "sailTypeId": 3001, "genoaTypeId": 1, "fuelTank": 150, "waterTank": 300,
    "standardYachtEquipment": [{"id": 1, "quantity": 1, "equipmentId": 3601}],
    "pictures": [],
    "checkInPeriods": [{
        "dateFrom": "01.01.2027", "dateTo": "31.12.2027", "checkInTime": "17:00:00", "checkOutTime": "09:00:00",
        **{f"checkIn{day}": day == "Saturday" for day in DAYS},
        **{f"checkOut{day}": day == "Saturday" for day in DAYS}}],
    "seasonSpecificData": [{"seasonId": 1, "prices": [
        {"id": 1, "dateFrom": "05.06.2027", "dateTo": "25.06.2027", "price": 1400.0, "currency": "EUR", "type": "WEEKLY"}]}],
}]}


path_modes = {}


class Handler(BaseHTTPRequestHandler):
    protocol_version = "HTTP/1.1"

    def do_GET(self):
        if self.path == "/health":
            return self.reply(200, {"status": "OK"})
        self.reply(404, {"status": "ERROR"})

    def do_POST(self):
        self.rfile.read(int(self.headers.get("Content-Length", 0)))
        if self.path.startswith("/stub/"):
            mode, _, target = self.path.removeprefix("/stub/").partition("/")
            if mode == "reset":
                path_modes.clear()
            elif mode == "pass":
                path_modes.pop(target, None)
            elif mode in ("fail", "empty"):
                path_modes[target] = mode
            else:
                return self.reply(404, {"status": "ERROR", "errorCode": 404})
            return self.reply(200, path_modes)
        path = self.path.removeprefix(PREFIX) if self.path.startswith(PREFIX) else None
        body = YACHTS if path == f"yachts/{COMPANY_ID}" else CATALOGUE.get(path)
        if body is None:
            return self.reply(404, {"status": "ERROR", "errorCode": 404})
        mode = path_modes.get(path)
        if mode == "empty":
            body = {key: [] for key in body}
        self.reply(200, {"status": "ERROR" if mode == "fail" else "OK", **body})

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
