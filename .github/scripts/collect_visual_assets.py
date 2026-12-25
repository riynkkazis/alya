#!/usr/bin/env python3
"""Copy visual assets from one checked-out repository ref into the collection."""
from __future__ import annotations

import csv
import re
import shutil
import sys
from pathlib import Path
from urllib.parse import quote

if len(sys.argv) != 5:
    raise SystemExit("usage: collect_visual_assets.py SOURCE REPO REF OUTPUT")

source = Path(sys.argv[1]).resolve()
repo = sys.argv[2]
ref = sys.argv[3]
output = Path(sys.argv[4]).resolve()

IMAGE_EXTS = {
    ".png", ".jpg", ".jpeg", ".webp", ".gif", ".svg", ".avif", ".bmp",
    ".tif", ".tiff", ".ico", ".icns", ".heic", ".heif", ".apng",
}
OTHER_ASSET_EXTS = {
    ".ttf", ".otf", ".woff", ".woff2", ".eot", ".lottie", ".riv", ".tgs",
    ".mp4", ".webm", ".mov", ".m4v",
}
ASSET_DIRS = {
    "asset", "assets", "image", "images", "icon", "icons", "graphics",
    "artwork", "screenshot", "screenshots", "font", "fonts", "lottie",
    "animation", "animations",
}
SPECIAL_NAMES = re.compile(
    r"(splash|launch|launcher|logo|icon|banner|wallpaper|background|"
    r"onboarding|empty[-_ ]?state|placeholder|cover|poster)",
    re.IGNORECASE,
)

safe_ref = quote(ref, safe="._-")
destination_root = output / repo / safe_ref
records: list[tuple[str, str, str, int]] = []

def is_visual_asset(path: Path) -> bool:
    rel = path.relative_to(source)
    parts = [part.lower() for part in rel.parts]
    suffix = path.suffix.lower()
    in_asset_dir = any(
        part in ASSET_DIRS
        or part.endswith(".xcassets")
        or re.fullmatch(r"(drawable|mipmap)(-[a-z0-9_-]+)?", part) is not None
        for part in parts[:-1]
    )
    in_xcassets = any(part.endswith(".xcassets") for part in parts[:-1])
    special_name = SPECIAL_NAMES.search(path.name) is not None
    if suffix in IMAGE_EXTS or suffix in OTHER_ASSET_EXTS:
        return True
    if path.name == "Contents.json" and in_xcassets:
        return True
    if suffix == ".xml":
        return in_asset_dir and (
            any(re.fullmatch(r"(drawable|mipmap)(-[a-z0-9_-]+)?", p) for p in parts[:-1])
            or special_name
            or "vector" in parts
        )
    if suffix == ".json":
        return in_asset_dir and (
            "lottie" in parts or "animation" in parts or "animations" in parts
        )
    if suffix in {".storyboard", ".xib", ".plist"}:
        return special_name or "launchscreen" in "".join(parts) or in_xcassets
    if suffix == ".pdf":
        return in_asset_dir or special_name
    return False

for path in sorted(source.rglob("*")):
    if not path.is_file() or path.is_symlink():
        continue
    if not is_visual_asset(path):
        continue
    rel = path.relative_to(source)
    target = destination_root / rel
    target.parent.mkdir(parents=True, exist_ok=True)
    shutil.copy2(path, target)
    size = target.stat().st_size
    records.append((repo, ref, rel.as_posix(), size))

manifest = output / "asset-manifest.csv"
new_file = not manifest.exists()
with manifest.open("a", newline="", encoding="utf-8") as handle:
    writer = csv.writer(handle)
    if new_file:
        writer.writerow(["repository", "ref", "source_path", "bytes"])
    writer.writerows(records)

print(f"{repo}@{ref}: {len(records)} assets")
