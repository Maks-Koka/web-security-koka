# Generates web-security-koka.postman_collection.json (Tasks 8-10). Author: Koka Maksym Serhiiovych
import json, os

BASE = "{{baseUrl}}"
SAVE_TOKEN = 'pm.collectionVariables.set("{var}", pm.response.json().token);'


def req(name, method, path, token=None, body=None, test=None):
    r = {"method": method, "header": [], "url": {"raw": BASE + path, "host": ["{{baseUrl}}"],
                                                  "path": [p for p in path.split("/") if p]}}
    if token:
        r["auth"] = {"type": "bearer", "bearer": [{"key": "token", "value": "{{" + token + "}}", "type": "string"}]}
    else:
        r["auth"] = {"type": "noauth"}
    if body is not None:
        r["header"].append({"key": "Content-Type", "value": "application/json"})
        r["body"] = {"mode": "raw", "raw": json.dumps(body, indent=2, ensure_ascii=False)}
    item = {"name": name, "request": r}
    if test:
        item["event"] = [{"listen": "test", "script": {"type": "text/javascript", "exec": [test]}}]
    return item


def login(name, email, password, var):
    return req(name, "POST", "/auth/authenticate", body={"email": email, "password": password},
               test=SAVE_TOKEN.format(var=var))


book = {"title": "Zakhar Berkut", "author": "Ivan Franko", "description": "Historical novel"}

collection = {
    "info": {"name": "Web security. Koka Maksym Serhiiovych (Tasks 8-10)",
             "schema": "https://schema.getpostman.com/json/collection/v2.1.0/collection.json"},
    "variable": [{"key": "baseUrl", "value": "http://localhost:8080"},
                 {"key": "userToken", "value": ""}, {"key": "adminToken", "value": ""},
                 {"key": "superToken", "value": ""}],
    "item": [
        {"name": "Task 8. Get JWT", "item": [
            login("Login USER (user@chnu.edu.ua)", "user@chnu.edu.ua", "user", "userToken"),
            login("Login ADMIN (admin@chnu.edu.ua)", "admin@chnu.edu.ua", "admin", "adminToken"),
            login("Login SUPERADMIN (superadmin@chnu.edu.ua)", "superadmin@chnu.edu.ua", "superadmin", "superToken"),
        ]},
        {"name": "Task 9. JWT access to routes", "item": [
            req("01 USER  GET /books -> 200", "GET", "/api/v1/books", "userToken"),
            req("02 USER  GET /hello/user -> 200", "GET", "/api/v1/books/hello/user", "userToken"),
            req("03 USER  GET /hello/admin -> 403", "GET", "/api/v1/books/hello/admin", "userToken"),
            req("04 USER  POST /books -> 403", "POST", "/api/v1/books", "userToken", book),
            req("05 ADMIN GET /hello/admin -> 200", "GET", "/api/v1/books/hello/admin", "adminToken"),
            req("06 ADMIN POST /books -> 200", "POST", "/api/v1/books", "adminToken", book),
            req("07 ADMIN DELETE /books/3 -> 403", "DELETE", "/api/v1/books/3", "adminToken"),
            req("08 SUPERADMIN GET /hello/superadmin -> 200", "GET", "/api/v1/books/hello/superadmin", "superToken"),
            req("09 SUPERADMIN DELETE /books/3 -> 200", "DELETE", "/api/v1/books/3", "superToken"),
            req("10 No token GET /books -> 401", "GET", "/api/v1/books"),
        ]},
        {"name": "Task 10. JWT audit notes", "item": [
            req("1 ADMIN creates book (createdBy = admin)", "POST", "/api/v1/books", "adminToken",
                {"title": "Kaidasheva simia", "author": "Ivan Nechui-Levytskyi", "description": "Social novella"}),
            req("2 SUPERADMIN updates book 1 (lastModifiedBy = superadmin)", "PUT", "/api/v1/books", "superToken",
                {"id": "1", "title": "Kobzar (updated)", "author": "Taras Shevchenko", "description": "Poetry, 1840"}),
            req("3 ADMIN GET audit notes of all books", "GET", "/api/v1/books/audit", "adminToken"),
            req("4 SUPERADMIN GET audit note of book 1", "GET", "/api/v1/books/1/audit", "superToken"),
            req("5 USER GET audit notes -> 403", "GET", "/api/v1/books/audit", "userToken"),
        ]},
    ],
}

out = os.path.join(os.path.dirname(os.path.abspath(__file__)), "web-security-koka.postman_collection.json")
with open(out, "w", encoding="utf-8") as f:
    json.dump(collection, f, indent=2, ensure_ascii=False)
print(out)
