import hashlib
import json
from pathlib import Path
from urllib.request import Request, urlopen

BASE = "https://www.feed-me-app.com/open-food-data/v1/"
PINNED = {"file": "off-pl.ac401545.txt", "sha256": "ac4015450d3ae2f69efccd8de5d3a253ff787cad7d4460ad435405c46337a679", "rows": 19999}

def get(url):
    with urlopen(Request(url, headers={"User-Agent": "FitPlan/0.52 catalog downloader (github.com/tarapaldo/Fit-plan-)"}), timeout=30) as r:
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

def previous_release():
    """Recover the verified base catalog even when both Feed Me requests fail."""
    import io
    import zipfile
    url = "https://github.com/tarapaldo/Fit-plan-/releases/download/fitplan-106/FitPlan.apk"
    with urlopen(Request(url, headers={"User-Agent": "FitPlan catalog recovery"}), timeout=90) as response:
        apk = response.read(48662378)
    if hashlib.sha256(apk).hexdigest() != "2c9ab7f7996f8baf928624b2e2159a8aace4266b10af05c2b53b6aaac6a08edc":
        raise ValueError("Unexpected FitPlan 106 APK checksum")
    with zipfile.ZipFile(io.BytesIO(apk)) as archive:
        data = archive.read("assets/off-pl.txt")
        lines = data.decode("utf-8").splitlines()
        rows = sum(1 for line in lines[lines.index("#data")+1:] if line and not line.startswith("#"))
        if rows < 1000:
            raise ValueError("Incomplete fallback catalog")
        Path("app/src/main/assets/off-pl.txt").write_bytes(data)
        if "assets/off-pl-extra.txt" in archive.namelist():
            Path("app/src/main/assets/off-pl-extra.txt").write_bytes(archive.read("assets/off-pl-extra.txt"))
        print(f"Recovered {rows} rows from verified FitPlan 106")

try:
    manifest = json.loads(get(BASE + "manifest.json"))
    if manifest["schema"] != 1:
        raise ValueError("Unsupported catalog schema")
    download(manifest["countries"]["PL"])
except Exception as exc:
    print(f"Current catalog unavailable, using verified snapshot: {exc}")
    try:
        download(PINNED)
    except Exception as error:
        print(f"Snapshot unavailable: {error}")
        previous_release()
