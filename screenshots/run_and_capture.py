"""Executes the requests of a task against the running app and saves one PNG per request.

Usage: python run_and_capture.py <task_dir_name> <http_file | postman:FolderName> [baseUrl]
Real requests, real responses. Author: Koka Maksym Serhiiovych
"""
import base64, html, json, os, re, subprocess, sys, urllib.request, urllib.error

HERE = os.path.dirname(os.path.abspath(__file__))
CHROME = r"C:\Program Files\Google\Chrome\Application\chrome.exe"


def parse_http(path):
    text = open(path, encoding="utf-8").read()
    reqs = []
    for block in re.split(r"^###", text, flags=re.M):
        lines = block.strip("\n").split("\n")
        title = lines[0].strip()
        rest = lines[1:]
        while rest and not re.match(r"^(GET|POST|PUT|DELETE)\s", rest[0]):
            rest = rest[1:]
        if not rest:
            continue
        method, url = rest[0].split()[:2]
        headers, body, i = {}, None, 1
        while i < len(rest) and rest[i].strip():
            k, v = rest[i].split(":", 1)
            headers[k.strip()] = v.strip()
            i += 1
        b = "\n".join(rest[i:]).strip()
        body = b or None
        reqs.append({"title": title, "method": method, "url": url, "headers": headers, "body": body})
    return reqs


def basic(headers):
    a = headers.get("Authorization", "")
    m = re.match(r"Basic (\S+) (\S+)$", a)
    if m:
        headers["Authorization"] = "Basic " + base64.b64encode(f"{m[1]}:{m[2]}".encode()).decode()
    return headers


def send(r, base):
    url = r["url"].replace("http://localhost:8080", base)
    data = r["body"].encode() if r["body"] else None
    req = urllib.request.Request(url, data=data, method=r["method"], headers=basic(dict(r["headers"])))
    try:
        with urllib.request.urlopen(req) as resp:
            return resp.status, resp.read().decode(errors="replace")
    except urllib.error.HTTPError as e:
        return e.code, e.read().decode(errors="replace")


def pretty(s):
    try:
        return json.dumps(json.loads(s), indent=2, ensure_ascii=False)
    except Exception:
        return s


def render(png, task, n, r, status, body, shown_headers):
    color = "#2e7d32" if status < 300 else ("#ef6c00" if status == 403 else "#c62828")
    hdrs = "\n".join(f"{k}: {v}" for k, v in shown_headers.items())
    page = f"""<html><head><meta charset="utf-8"><style>
body{{font-family:Segoe UI,Arial;margin:0;background:#f5f5f5}}
.top{{background:#263238;color:#fff;padding:10px 16px;font-size:15px}}
.box{{background:#fff;margin:12px 16px;padding:12px 16px;border-radius:6px;box-shadow:0 1px 3px #0002}}
pre{{font-family:Consolas,monospace;font-size:13px;margin:4px 0;white-space:pre-wrap;word-break:break-all}}
.st{{display:inline-block;color:#fff;background:{color};padding:4px 12px;border-radius:4px;font-weight:bold}}
.m{{font-weight:bold;color:#1565c0}}</style></head><body>
<div class="top">{html.escape(task)} &nbsp;|&nbsp; web-security-koka &nbsp;|&nbsp; Koka Maksym Serhiiovych</div>
<div class="box"><b>#{n}. {html.escape(r['title'])}</b>
<pre><span class="m">{r['method']}</span> {html.escape(r['url'])}
{html.escape(hdrs)}</pre>{('<pre>' + html.escape(r['body']) + '</pre>') if r['body'] else ''}</div>
<div class="box">Response: <span class="st">{status}</span><pre>{html.escape(pretty(body)[:2500]) or '(empty body)'}</pre></div>
</body></html>"""
    tmp = png[:-4] + ".html"
    open(tmp, "w", encoding="utf-8").write(page)
    subprocess.run([CHROME, "--headless=new", "--disable-gpu", "--hide-scrollbars",
                    f"--screenshot={png}", "--window-size=1100,700", "file:///" + tmp.replace("\\", "/")],
                   check=True, capture_output=True)
    os.remove(tmp)


def from_postman(folder, root):
    col = json.load(open(os.path.join(root, "postman", "web-security-koka.postman_collection.json"), encoding="utf-8"))
    items = next(f["item"] for f in col["item"] if f["name"].startswith(folder))
    reqs = []
    for it in items:
        q = it["request"]
        h = {x["key"]: x["value"] for x in q["header"]}
        if q["auth"]["type"] == "bearer":
            h["Authorization"] = "Bearer " + q["auth"]["bearer"][0]["value"]
        reqs.append({"title": it["name"], "method": q["method"], "url": q["url"]["raw"].replace("{{baseUrl}}", "http://localhost:8080"),
                     "headers": h, "body": q.get("body", {}).get("raw")})
    return reqs


def main():
    task, source = sys.argv[1], sys.argv[2]
    base = sys.argv[3] if len(sys.argv) > 3 else "http://localhost:8085"
    root = os.path.dirname(HERE)
    if source.startswith("postman:"):
        reqs = from_postman(source[8:], root)
        tokens = {}
        for v, email, pw in [("userToken", "user@chnu.edu.ua", "user"), ("adminToken", "admin@chnu.edu.ua", "admin"),
                             ("superToken", "superadmin@chnu.edu.ua", "superadmin")]:
            _, b = send({"url": "http://localhost:8080/auth/authenticate", "method": "POST",
                         "headers": {"Content-Type": "application/json"},
                         "body": json.dumps({"email": email, "password": pw})}, base)
            tokens[v] = json.loads(b)["token"]
    else:
        reqs = parse_http(source)
        tokens = {}
    out = os.path.join(HERE, task)
    os.makedirs(out, exist_ok=True)
    for n, r in enumerate(reqs, 1):
        shown = dict(r["headers"])
        real = dict(r["headers"])
        for k, v in tokens.items():
            if "{{" + k + "}}" in real.get("Authorization", ""):
                real["Authorization"] = "Bearer " + v
                shown["Authorization"] = "Bearer " + v[:40] + "...  ({{" + k + "}})"
        status, body = send({**r, "headers": real}, base)
        render(os.path.join(out, f"{n:02d}.png"), task, n, r, status, body, shown)
        print(n, status, r["title"])


if __name__ == "__main__":
    main()
