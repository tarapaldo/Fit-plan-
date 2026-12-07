import hashlib
import json
from pathlib import Path
from urllib.request import Request, urlopen

BASE = "https://www.feed-me-app.com/open-food-data/v1/"
PINNED = {"file": "off-pl.ac401545.txt", "sha256": "ac4015450d3ae2f69efccd8de5d3a253ff787cad7d4460ad435405c46337a679", "rows": 19999}

def get(url):
    with urlopen(Request(url, headers={"User-Agent": "FitPlan/0.52 catalog downloader (github.com/tarapaldo/Fit-plan-)"}), timeout=90) as r:
        return r.read(12_000_001)

def download(meta):
    name = meta["file"]
    if not name.startswith("off-pl.") or not name.endswith(".txt") or "/" in name:
        raise ValueError("Unexpected Poland catalog filename")
    data = get(BASE + name)
    if len(data) > 12_000_000 or hashlib.sha256(data).hexdigest() != meta["sha256"]:
        raise ValueError("Catalog checksum mismatch")
    lines = data.decode("utf-8").splitlines()
    start = lines.index("#data")
    rows = sum(1 for line in lines[start+1:] if line and not line.startswith("#"))
    if rows != meta["rows"] or rows < 1000:
        raise ValueError(f"Unexpected catalog row count: {rows}")
    print(f"Polish catalog: {rows} rows")
    Path("app/src/main/assets/off-pl.txt").write_bytes(data)

try:
    manifest = json.loads(get(BASE + "manifest.json"))
    if manifest["schema"] != 1:
        raise ValueError("Unsupported catalog schema")
    download(manifest["countries"]["PL"])
except Exception as exc:
    print(f"Current catalog unavailable, using verified snapshot: {exc}")
    download(PINNED)
