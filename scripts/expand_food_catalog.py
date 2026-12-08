"""Supplement Polish catalog using the official OFF export; do not overwrite baseline."""
import math
import re
from pathlib import Path
import duckdb

ROOT = Path("app/src/main/assets")
URL = "https://huggingface.co/datasets/openfoodfacts/product-database/resolve/main/food.parquet"
baseline = ROOT / "off-pl.txt"
seen = set()
active = False
for line in baseline.read_text(encoding="utf-8").splitlines():
    if line == "#data":
        active = True
    elif active and not line.startswith("#"):
        seen.add(line.split("\t", 1)[0])
con = duckdb.connect()
con.execute("SET threads=2")
con.execute("INSTALL httpfs")
con.execute("LOAD httpfs")
cursor = con.execute("""
SELECT code, product_name, brands, quantity, product_quantity, product_quantity_unit, nutriments
FROM read_parquet(?)
WHERE NOT coalesce(obsolete, false)
  AND (list_contains(countries_tags, 'en:poland') OR lang = 'pl' OR starts_with(code, '590'))
  AND product_name IS NOT NULL
ORDER BY last_modified_t DESC NULLS LAST
""", [URL])
def clean(s):
    return re.sub(r"[\t\r\n]+", " ", str(s or "")).strip()
def numeric(x):
    try:
        v = float(x)
        return v if math.isfinite(v) and v >= 0 else None
    except (ValueError, TypeError):
        return None
def fmt(x):
    return "" if x is None else format(x, ".6g")
rows = []
while len(rows) < 40000:
    batch = cursor.fetchmany(1000)
    if not batch:
        break
    for code, names, brand, pack, qty, unit, nutriments in batch:
        if not code or not re.fullmatch(r"[0-9]{8,14}", code) or code in seen:
            continue
        by_lang = {x.get("lang"): clean(x.get("text")) for x in (names or []) if x}
        name = by_lang.get("pl") or by_lang.get("main") or next((v for v in by_lang.values() if v), "")
        if not name:
            continue
        n = {x.get("name"): numeric(x.get("100g")) for x in (nutriments or []) if x}
        energy = n.get("energy-kcal")
        if energy is None and n.get("energy-kj") is not None:
            energy = n["energy-kj"] / 4.184
        # Include incomplete records; Android requests missing nutrition from the label.
        unit = clean(unit).lower()
        liquid = unit == "ml"
        amount = numeric(qty) if unit in ("g", "ml") else None
        if not amount:
            amount = 100
        row = [code, name, clean(brand), fmt(amount), clean(pack), "l" if liquid else "", fmt(energy), fmt(n.get("proteins")), fmt(n.get("carbohydrates")), fmt(n.get("fat"))]
        rows.append("\t".join(row))
        seen.add(code)
        if len(rows) >= 40000:
            break
if not rows:
    raise RuntimeError("No supplemental products returned")
tmp = ROOT / "off-pl-extra.tmp"
tmp.write_text("# Open Food Facts contributors; ODbL 1.0; official Parquet export\n#data\n" + "\n".join(rows) + "\n", encoding="utf-8")
tmp.replace(ROOT / "off-pl-extra.txt")
print(f"Supplemental Polish catalog: {len(rows)} additional records")
