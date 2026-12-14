#!/usr/bin/env python3
"""
Fast concurrent downloader for the required subsets of chinese-poetry/chinese-poetry
(uses system proxy automatically via urllib).
"""

import concurrent.futures
import sys
import urllib.parse
import urllib.request
from pathlib import Path

BASE_URL = "https://raw.githubusercontent.com/chinese-poetry/chinese-poetry/master/"

FILES = [
    # 唐诗三百首 & 宋词三百首
    "蒙学/tangshisanbaishou.json",
    "全唐诗/唐诗三百首.json",
    "宋词/宋词三百首.json",
    # 诗经 & 楚辞
    "诗经/shijing.json",
    "楚辞/chuci.json",
    # 五代诗词 (南唐二主词 + 花间集)
    "五代诗词/nantang/poetrys.json",
    "五代诗词/nantang/authors.json",
    *[f"五代诗词/huajianji/huajianji-{i}-juan.json" for i in range(1, 11)],
    # 作者简介
    "全唐诗/authors.tang.json",
    "宋词/author.song.json",
    # 全宋词 (0..21000)
    *[f"宋词/ci.song.{i}.json" for i in range(0, 22000, 1000)],
    # 全唐诗 (0..57000)
    *[f"全唐诗/poet.tang.{i}.json" for i in range(0, 58000, 1000)],
]


def download_one(rel_path: str, out_dir: Path) -> str:
    dest = out_dir / rel_path
    if dest.exists() and dest.stat().st_size > 10:
        return f"CACHED {rel_path}"
    dest.parent.mkdir(parents=True, exist_ok=True)
    encoded = "/".join(urllib.parse.quote(part) for part in rel_path.split("/"))
    url = BASE_URL + encoded
    req = urllib.request.Request(url, headers={"User-Agent": "PoetryNiA-Builder/1.0"})
    try:
        with urllib.request.urlopen(req, timeout=25) as resp:
            data = resp.read()
        dest.write_bytes(data)
        return f"OK {rel_path} ({len(data)} B)"
    except Exception as e:
        return f"SKIP {rel_path}: {e}"


def main():
    out_dir = Path(sys.argv[1]) if len(sys.argv) > 1 else Path("poetry_raw")
    out_dir.mkdir(parents=True, exist_ok=True)
    ok = 0
    skip = 0
    with concurrent.futures.ThreadPoolExecutor(max_workers=12) as pool:
        futures = [pool.submit(download_one, f, out_dir) for f in FILES]
        for fut in concurrent.futures.as_completed(futures):
            msg = fut.result()
            if msg.startswith(("OK", "CACHED")):
                ok += 1
            else:
                skip += 1
                print(" ", msg)
    print(f"Download complete: {ok} files ready, {skip} skipped.")


if __name__ == "__main__":
    main()
