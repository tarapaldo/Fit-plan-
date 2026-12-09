#!/usr/bin/env python3
"""Validate/import individually reviewed FitPlan animation sprite sheets.

Usage:
    python scripts/import_anatomical_atlas.py approved.zip
    python scripts/import_anatomical_atlas.py --check
    python scripts/import_anatomical_atlas.py --check --complete

A valid file is not proof of correct technique; visual review is still required.
Never modify the muscle-map assets, database, app package or signing key.
"""
import argparse
import hashlib
import io
import re
import unicodedata
import zipfile
from pathlib import Path
from PIL import Image, ImageChops, ImageStat

ROOT = Path(__file__).resolve().parents[1]
OUT = ROOT / "app/src/main/assets/anatomical_exercises"
LIBRARY = ROOT / "app/src/main/java/pl/fitplan/app/ExerciseLibrary.java"
PREFIX = "app/src/main/assets/anatomical_exercises/"

def slug(text):
    text = unicodedata.normalize("NFD", text.lower().replace("ł", "l"))
    text = "".join(c for c in text if unicodedata.category(c) != "Mn")
    return re.sub(r"[^a-z0-9]+", "-", text).strip("-")

def expected_files():
    pairs = re.findall(r'new E\("([^"]+)","([^"]+)"', LIBRARY.read_text(encoding="utf-8"))
    expanded = LIBRARY.with_name("FreeExerciseExpansion.java")
    if expanded.exists():
        pairs += re.findall(r'new ExerciseLibrary\.E\("([^"]+)","([^"]+)"', expanded.read_text(encoding="utf-8"))
    names = {slug(name)+"__"+slug(gear)+".webp" for name, gear in pairs}
    if len(names) != len(pairs) or not names:
        raise ValueError("Duplicate or missing exercise identifiers")
    return names

def inspect(data, name):
    with Image.open(io.BytesIO(data)) as source:
        if source.format != "WEBP" or getattr(source, "n_frames", 1) != 1:
            raise ValueError(name+": expected one WebP sprite sheet")
        w, h = source.size
        if w % 4 or h % 4 or not (256 <= w <= 2048 and 256 <= h <= 2048):
            raise ValueError(name+": invalid 4x4 dimensions")
        image = source.convert("RGB")
    fw, fh = w//4, h//4
    frames = []
    for i in range(16):
        x, y = (i%4)*fw, (i//4)*fh
        frame = image.crop((x+1,y+1,x+fw-1,y+fh-1))
        gray = frame.convert("L")
        if ImageStat.Stat(gray).stddev[0] < 7:
            raise ValueError(name+f": empty/uniform frame {i+1}")
        frames.append(frame)
    # Static holds (planks etc.) intentionally need no visible motion.
    if not name.startswith("deska-"):
        differences = [sum(ImageStat.Stat(ImageChops.difference(frames[0], f)).mean)/3
                       for f in frames[1:]]
        if max(differences, default=0) < .75:
            raise ValueError(name+": no appreciable motion")
    return hashlib.sha256(image.tobytes()).hexdigest()

def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("archive", nargs="?")
    parser.add_argument("--check", action="store_true")
    parser.add_argument("--complete", action="store_true")
    args = parser.parse_args()
    expected = expected_files()
    current = {p.name:p.read_bytes() for p in OUT.glob("*.webp")}
    incoming = {}
    if args.archive:
        with zipfile.ZipFile(args.archive) as z:
            for info in z.infolist():
                if not info.filename.startswith(PREFIX) or not info.filename.endswith(".webp"):
                    continue
                name = info.filename[len(PREFIX):]
                if "/" in name or name in incoming or info.file_size > 8_000_000:
                    raise ValueError("Unsafe or duplicate archive member: "+name)
                incoming[name] = z.read(info)
        if not incoming:
            raise ValueError("No matching WebP sprite sheets in archive")
    elif not args.check:
        parser.error("Provide an archive or --check")
    overlap = set(current) & set(incoming)
    if overlap:
        raise ValueError('Refusing to overwrite existing animations: '+', '.join(sorted(overlap)))
    merged = dict(current, **incoming)
    hashes = {}
    for name,data in sorted(merged.items()):
        if name not in expected:
            raise ValueError("Not in current exercise library: "+name)
        sha = inspect(data, name)
        if sha in hashes:
            raise ValueError("Identical exercise artwork: "+name+" and "+hashes[sha])
        hashes[sha] = name
    missing = expected-set(merged)
    print(f"Valid sprite sheets: {len(merged)}/{len(expected)}")
    for name in sorted(missing):
        print("Missing:", name)
    if args.complete and missing:
        raise SystemExit("Full atlas is incomplete")
    if incoming and not args.check:
        OUT.mkdir(parents=True, exist_ok=True)
        for name,data in incoming.items():
            (OUT/name).write_bytes(data)

if __name__ == "__main__":
    main()
