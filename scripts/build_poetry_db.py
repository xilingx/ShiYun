#!/usr/bin/env python3
"""
Build offline Room-compatible SQLite database (poetry.db) and offline
pinyin dictionary (poetry_pinyin_dict.json) from chinese-poetry/chinese-poetry.
"""

import csv
import glob
import json
import os
import re
import sqlite3
import sys
from pathlib import Path
from typing import Dict, List, Set, Tuple

csv.field_size_limit(10 * 1024 * 1024)

import zhconv
from pypinyin import Style, pinyin

# Classical poetry polyphone phrases (high-frequency overrides for accurate Ruby pinyin)
CLASSICAL_POLYPHONES: Dict[str, List[str]] = {
    "重阳": ["chóng", "yáng"],
    "重九": ["chóng", "jiǔ"],
    "重午": ["chóng", "wǔ"],
    "重峦": ["chóng", "luán"],
    "重山": ["chóng", "shān"],
    "万重山": ["wàn", "chóng", "shān"],
    "千重": ["qiān", "chóng"],
    "万重": ["wàn", "chóng"],
    "九重": ["jiǔ", "chóng"],
    "重门": ["chóng", "mén"],
    "重楼": ["chóng", "lóu"],
    "重城": ["chóng", "chéng"],
    "重关": ["chóng", "guān"],
    "重云": ["chóng", "yún"],
    "重雾": ["chóng", "wù"],
    "重帘": ["chóng", "lián"],
    "重逢": ["chóng", "féng"],
    "重来": ["chóng", "lái"],
    "重游": ["chóng", "yóu"],
    "重见": ["chóng", "jiàn"],
    "重登": ["chóng", "dēng"],
    "重寻": ["chóng", "xún"],
    "重叠": ["chóng", "dié"],
    "重重": ["chóng", "chóng"],
    "单于": ["chán", "yú"],
    "可汗": ["kè", "hán"],
    "吐蕃": ["tǔ", "bō"],
    "会稽": ["kuài", "jī"],
    "天姥": ["tiān", "mǔ"],
    "龟兹": ["qiū", "cí"],
    "大宛": ["dà", "yuān"],
    "月氏": ["ròu", "zhī"],
    "长安": ["cháng", "ān"],
    "长亭": ["cháng", "tíng"],
    "长江": ["cháng", "jiāng"],
    "长城": ["cháng", "chéng"],
    "长空": ["cháng", "kōng"],
    "长风": ["cháng", "fēng"],
    "长夜": ["cháng", "yè"],
    "长河": ["cháng", "hé"],
    "长相思": ["cháng", "xiāng", "sī"],
    "长恨歌": ["cháng", "hèn", "gē"],
    "长歌": ["cháng", "gē"],
    "长松": ["cháng", "sōng"],
    "长啸": ["cháng", "xiào"],
    "朝辞": ["zhāo", "cí"],
    "朝暮": ["zhāo", "mù"],
    "朝夕": ["zhāo", "xī"],
    "今朝": ["jīn", "zhāo"],
    "明朝": ["míng", "zhāo"],
    "朝露": ["zhāo", "lù"],
    "朝云": ["zhāo", "yún"],
    "朝雨": ["zhāo", "yǔ"],
    "朝阳": ["zhāo", "yáng"],
    "朝来": ["zhāo", "lái"],
    "行路难": ["xíng", "lù", "nán"],
    "琵琶行": ["pí", "pá", "xíng"],
    "一行": ["yī", "háng"],
    "数行": ["shù", "háng"],
    "两行": ["liǎng", "háng"],
    "千行": ["qiān", "háng"],
    "万行": ["wàn", "háng"],
    "雁行": ["yàn", "háng"],
    "将进酒": ["qiāng", "jìn", "jiǔ"],
    "将军": ["jiāng", "jūn"],
    "还乡": ["huán", "xiāng"],
    "未还": ["wèi", "huán"],
    "不还": ["bù", "huán"],
    "归还": ["guī", "huán"],
    "还家": ["huán", "jiā"],
    "还来": ["huán", "lái"],
    "客舍": ["kè", "shè"],
    "茅舍": ["máo", "shè"],
    "竹舍": ["zhú", "shè"],
    "田舍": ["tián", "shè"],
    "舍南": ["shè", "nán"],
    "舍北": ["shè", "běi"],
    "少年": ["shào", "nián"],
    "少小": ["shào", "xiǎo"],
    "年少": ["nián", "shào"],
    "多少": ["duō", "shǎo"],
    "相思": ["xiāng", "sī"],
    "相逢": ["xiāng", "féng"],
    "相见": ["xiāng", "jiàn"],
    "相望": ["xiāng", "wàng"],
    "相知": ["xiāng", "zhī"],
    "相送": ["xiāng", "sòng"],
    "相别": ["xiāng", "bié"],
    "相随": ["xiāng", "suí"],
    "相依": ["xiāng", "yī"],
    "丞相": ["chéng", "xiàng"],
    "宰相": ["zǎi", "xiàng"],
    "乐府": ["yuè", "fǔ"],
    "音乐": ["yīn", "yuè"],
    "雅乐": ["yǎ", "yuè"],
    "礼乐": ["lǐ", "yuè"],
    "白发": ["bái", "fà"],
    "华发": ["huá", "fà"],
    "黑发": ["hēi", "fà"],
    "青发": ["qīng", "fà"],
    "鬓发": ["bìn", "fà"],
    "散发": ["sàn", "fà"],
    "一曲": ["yī", "qǔ"],
    "新曲": ["xīn", "qǔ"],
    "雅曲": ["yǎ", "qǔ"],
    "词曲": ["cí", "qǔ"],
    "曲终": ["qǔ", "zhōng"],
    "曲江": ["qū", "jiāng"],
    "弯曲": ["wān", "qū"],
    "泊秦淮": ["bó", "qín", "huái"],
    "停泊": ["tíng", "bó"],
    "漂泊": ["piāo", "bó"],
    "淡泊": ["dàn", "bó"],
    "湖泊": ["hú", "pō"],
    "燕山": ["yān", "shān"],
    "燕然": ["yān", "rán"],
    "燕赵": ["yān", "zhào"],
    "燕京": ["yān", "jīng"],
    "飞燕": ["fēi", "yàn"],
    "紫燕": ["zǐ", "yàn"],
    "新燕": ["xīn", "yàn"],
    "归燕": ["guī", "yàn"],
    "出塞": ["chū", "sài"],
    "边塞": ["biān", "sài"],
    "塞外": ["sài", "wài"],
    "塞上": ["sài", "shàng"],
    "塞下": ["sài", "xià"],
    "塞北": ["sài", "běi"],
    "关塞": ["guān", "sài"],
    "三更": ["sān", "gēng"],
    "五更": ["wǔ", "gēng"],
    "四更": ["sì", "gēng"],
    "二更": ["èr", "gēng"],
    "初更": ["chū", "gēng"],
    "残更": ["cán", "gēng"],
    "更鼓": ["gēng", "gǔ"],
    "更漏": ["gēng", "lòu"],
    "更衣": ["gēng", "yī"],
    "参差": ["cēn", "cī"],
    "人参": ["rén", "shēn"],
    "弹琴": ["tán", "qín"],
    "横笛": ["héng", "dí"],
    "数声": ["shù", "shēng"],
    "数峰": ["shù", "fēng"],
    "数点": ["shù", "diǎn"],
    "数枝": ["shù", "zhī"],
    "数株": ["shù", "zhū"],
    "数里": ["shù", "lǐ"],
    "数载": ["shù", "zǎi"],
    "数家": ["shù", "jiā"],
    "劲草": ["jìng", "cǎo"],
    "劲风": ["jìng", "fēng"],
    "空山": ["kōng", "shān"],
    "绿杨": ["lǜ", "yáng"],
    "绿水": ["lǜ", "shuǐ"],
    "绿竹": ["lǜ", "zhú"],
    "绿草": ["lǜ", "cǎo"],
    "石径斜": ["shí", "jìng", "xié"],
    "乌衣巷": ["wū", "yī", "xiàng"],
    "泊船瓜洲": ["bó", "chuán", "guā", "zhōu"],
    "水调歌头": ["shuǐ", "diào", "gē", "tóu"],
    "念奴娇": ["niàn", "nú", "jiāo"],
    "满江红": ["mǎn", "jiāng", "hóng"],
    "声声慢": ["shēng", "shēng", "màn"],
    "青玉案": ["qīng", "yù", "àn"],
    "破阵子": ["pò", "zhèn", "zǐ"],
    "虞美人": ["yú", "měi", "rén"],
    "蝶恋花": ["dié", "liàn", "huā"],
    "浣溪沙": ["huàn", "xī", "shā"],
    "菩萨蛮": ["pú", "sà", "mán"],
    "清平乐": ["qīng", "píng", "yuè"],
    "如梦令": ["rú", "mèng", "lìng"],
    "定风波": ["dìng", "fēng", "bō"],
    "临江仙": ["lín", "jiāng", "xiān"],
    "永遇乐": ["yǒng", "yù", "lè"],
    "鹊桥仙": ["què", "qiáo", "xiān"],
    "钗头凤": ["chāi", "tóu", "fèng"],
    "雨霖铃": ["yǔ", "lín", "líng"],
    "江城子": ["jiāng", "chéng", "zǐ"],
    "西江月": ["xī", "jiāng", "yuè"],
    "卜算子": ["bǔ", "suàn", "zǐ"],
    "渔家傲": ["yú", "jiā", "ào"],
    "苏幕遮": ["sū", "mù", "zhē"],
    "相见欢": ["xiāng", "jiàn", "huān"],
    "浪淘沙": ["làng", "táo", "shā"],
    "长相思": ["cháng", "xiāng", "sī"],
    "天净沙": ["tiān", "jìng", "shā"],
}

CJK_RE = re.compile(r"[\u4e00-\u9fff\u3400-\u4dbf]")


def to_simplified(text: str) -> str:
    if not text:
        return ""
    return zhconv.convert(text.strip(), "zh-cn")


def clean_paragraphs(paragraphs) -> str:
    if not paragraphs:
        return ""
    if isinstance(paragraphs, str):
        paragraphs = [paragraphs]
    lines = [to_simplified(str(p)) for p in paragraphs if str(p).strip()]
    return "\n".join(lines)


def load_json_safe(path: Path):
    try:
        with open(path, "r", encoding="utf-8") as f:
            return json.load(f)
    except Exception as e:
        print(f"  [WARN] Failed to load {path}: {e}")
        return None


def main():
    if len(sys.argv) < 4:
        print("Usage: build_poetry_db.py <chinese-poetry-repo-dir> <output-db-path> <output-pinyin-json> [werner-poetry-dir]")
        sys.exit(1)

    repo_dir = Path(sys.argv[1])
    db_path = Path(sys.argv[2])
    pinyin_path = Path(sys.argv[3])
    werner_dir = Path(sys.argv[4]) if len(sys.argv) >= 5 else None

    db_path.parent.mkdir(parents=True, exist_ok=True)
    pinyin_path.parent.mkdir(parents=True, exist_ok=True)

    # Deduplicated poems: key -> dict
    poems_map: Dict[Tuple[str, str, str], dict] = {}
    authors_map: Dict[str, dict] = {}

    def add_poem(
        title: str,
        author: str,
        dynasty: str,
        category: str,
        content: str,
        tags: List[str],
        rhythmic: str = "",
        is_featured: int = 0,
    ):
        title_s = to_simplified(title)
        author_s = to_simplified(author) or "佚名"
        dynasty_s = to_simplified(dynasty)
        category_s = to_simplified(category)
        rhythmic_s = to_simplified(rhythmic)
        if not title_s or not content:
            return
        first_line = content.split("\n")[0][:12]
        key = (title_s, author_s, first_line)
        clean_tags = [to_simplified(t) for t in tags if t and str(t).strip()]
        if key in poems_map:
            existing = poems_map[key]
            existing["is_featured"] = max(existing["is_featured"], is_featured)
            merged_tags = list(dict.fromkeys(existing["tags"] + clean_tags))
            existing["tags"] = merged_tags
            if not existing["rhythmic"] and rhythmic_s:
                existing["rhythmic"] = rhythmic_s
        else:
            poems_map[key] = {
                "title": title_s,
                "author": author_s,
                "dynasty": dynasty_s,
                "category": category_s,
                "content": content,
                "tags": list(dict.fromkeys(clean_tags)),
                "rhythmic": rhythmic_s,
                "is_featured": is_featured,
            }

    def add_author(name: str, dynasty: str, desc: str):
        name_s = to_simplified(name)
        if not name_s:
            return
        desc_s = to_simplified(desc)
        if name_s not in authors_map or len(desc_s) > len(authors_map[name_s]["description"]):
            authors_map[name_s] = {
                "name": name_s,
                "dynasty": to_simplified(dynasty),
                "description": desc_s,
            }

    print("1. Loading 唐诗三百首...")
    for cand in [
        repo_dir / "蒙学" / "tangshisanbaishou.json",
        repo_dir / "全唐诗" / "唐诗三百首.json",
    ]:
        if cand.exists():
            data = load_json_safe(cand)
            if isinstance(data, dict) and "content" in data:
                for section in data["content"]:
                    stype = section.get("type", "")
                    for item in section.get("content", []):
                        add_poem(
                            title=item.get("chapter", "") or item.get("title", ""),
                            author=item.get("author", ""),
                            dynasty="唐",
                            category="诗",
                            content=clean_paragraphs(item.get("paragraphs", [])),
                            tags=["唐诗三百首", stype],
                            is_featured=1,
                        )
            elif isinstance(data, list):
                for item in data:
                    add_poem(
                        title=item.get("title", ""),
                        author=item.get("author", ""),
                        dynasty="唐",
                        category="诗",
                        content=clean_paragraphs(item.get("paragraphs", [])),
                        tags=["唐诗三百首"] + (item.get("tags") or []),
                        is_featured=1,
                    )

    print("2. Loading 宋词三百首...")
    for cand in [repo_dir / "宋词" / "宋词三百首.json"]:
        if cand.exists():
            data = load_json_safe(cand)
            if isinstance(data, list):
                for item in data:
                    rhy = item.get("rhythmic", "")
                    add_poem(
                        title=rhy,
                        author=item.get("author", ""),
                        dynasty="宋",
                        category="词",
                        content=clean_paragraphs(item.get("paragraphs", [])),
                        tags=["宋词三百首"] + (item.get("tags") or []),
                        rhythmic=rhy,
                        is_featured=1,
                    )

    print("3. Loading 诗经 & 楚辞...")
    shijing_path = repo_dir / "诗经" / "shijing.json"
    if shijing_path.exists():
        data = load_json_safe(shijing_path) or []
        for item in data:
            tags = ["诗经", item.get("chapter", ""), item.get("section", "")]
            add_poem(
                title=item.get("title", ""),
                author="佚名",
                dynasty="先秦",
                category="诗经",
                content=clean_paragraphs(item.get("content", [])),
                tags=tags,
                is_featured=1,
            )

    chuci_path = repo_dir / "楚辞" / "chuci.json"
    if chuci_path.exists():
        data = load_json_safe(chuci_path) or []
        for item in data:
            tags = ["楚辞", item.get("section", "")]
            add_poem(
                title=item.get("title", ""),
                author=item.get("author", "屈原"),
                dynasty="先秦",
                category="楚辞",
                content=clean_paragraphs(item.get("content", [])),
                tags=tags,
                is_featured=1,
            )

    print("4. Loading 五代诗词 (南唐二主词 & 花间集)...")
    for path_str in glob.glob(str(repo_dir / "五代诗词" / "**" / "*.json"), recursive=True):
        p = Path(path_str)
        if "author" in p.name.lower() or "intro" in p.name.lower():
            continue
        data = load_json_safe(p)
        if isinstance(data, list):
            for item in data:
                if "paragraphs" not in item:
                    continue
                rhy = item.get("rhythmic", "")
                title = item.get("title", "") or rhy
                add_poem(
                    title=title,
                    author=item.get("author", ""),
                    dynasty="五代",
                    category="词",
                    content=clean_paragraphs(item.get("paragraphs", [])),
                    tags=["五代词"],
                    rhythmic=rhy,
                    is_featured=1 if "李煜" in str(item.get("author", "")) else 0,
                )

    print("5. Loading 全宋词...")
    for path_str in sorted(glob.glob(str(repo_dir / "宋词" / "ci.song.*.json"))):
        data = load_json_safe(Path(path_str))
        if isinstance(data, list):
            for item in data:
                rhy = item.get("rhythmic", "")
                add_poem(
                    title=rhy,
                    author=item.get("author", ""),
                    dynasty="宋",
                    category="词",
                    content=clean_paragraphs(item.get("paragraphs", [])),
                    tags=item.get("tags") or [],
                    rhythmic=rhy,
                    is_featured=0,
                )

    print("6. Loading 全唐诗...")
    for path_str in sorted(glob.glob(str(repo_dir / "全唐诗" / "poet.tang.*.json"))):
        data = load_json_safe(Path(path_str))
        if isinstance(data, list):
            for item in data:
                add_poem(
                    title=item.get("title", ""),
                    author=item.get("author", ""),
                    dynasty="唐",
                    category="诗",
                    content=clean_paragraphs(item.get("paragraphs", [])),
                    tags=item.get("tags") or [],
                    is_featured=0,
                )

    print("6b. Loading 全宋诗 (Plan B)...")
    featured_song_poets = {"苏轼", "王安石", "陆游", "杨万里", "范成大", "黄庭坚", "欧阳修", "朱熹", "林逋", "文天祥"}
    for path_str in sorted(glob.glob(str(repo_dir / "全唐诗" / "poet.song.*.json"))):
        data = load_json_safe(Path(path_str))
        if isinstance(data, list):
            for item in data:
                author_s = to_simplified(item.get("author", ""))
                add_poem(
                    title=item.get("title", ""),
                    author=author_s,
                    dynasty="宋",
                    category="诗",
                    content=clean_paragraphs(item.get("paragraphs", [])),
                    tags=item.get("tags") or [],
                    is_featured=1 if (author_s in featured_song_poets and len(item.get("paragraphs") or []) <= 4) else 0,
                )

    print("6c. Loading 元曲, 曹操诗集, 纳兰性德...")
    yuanqu_path = repo_dir / "元曲" / "yuanqu.json"
    if yuanqu_path.exists():
        data = load_json_safe(yuanqu_path) or []
        for item in data:
            add_poem(
                title=item.get("title", ""),
                author=item.get("author", ""),
                dynasty="元",
                category="曲",
                content=clean_paragraphs(item.get("paragraphs", [])),
                tags=["元曲"],
                is_featured=1 if item.get("author") in ("马致远", "关汉卿", "张养浩", "白朴") else 0,
            )

    caocao_path = repo_dir / "曹操诗集" / "caocao.json"
    if caocao_path.exists():
        data = load_json_safe(caocao_path) or []
        for item in data:
            add_poem(
                title=item.get("title", ""),
                author="曹操",
                dynasty="汉魏",
                category="诗",
                content=clean_paragraphs(item.get("paragraphs", [])),
                tags=["曹操诗集"],
                is_featured=1,
            )

    nalan_path = repo_dir / "纳兰性德" / "纳兰性德诗集.json"
    if nalan_path.exists():
        data = load_json_safe(nalan_path) or []
        for item in data:
            add_poem(
                title=item.get("title", ""),
                author="纳兰性德",
                dynasty="清",
                category="词",
                content=clean_paragraphs(item.get("para", []) or item.get("paragraphs", [])),
                tags=["纳兰词"],
                is_featured=1,
            )

    print("7. Loading Authors...")
    for author_file, dyn in [
        (repo_dir / "全唐诗" / "authors.tang.json", "唐"),
        (repo_dir / "宋词" / "author.song.json", "宋"),
        (repo_dir / "全唐诗" / "authors.song.json", "宋"),
        (repo_dir / "五代诗词" / "nantang" / "authors.json", "五代"),
    ]:
        if author_file.exists():
            data = load_json_safe(author_file)
            if isinstance(data, list):
                for item in data:
                    add_author(
                        name=item.get("name", ""),
                        dynasty=dyn,
                        desc=item.get("desc", "") or item.get("description", "") or item.get("short_description", ""),
                    )

    if werner_dir and werner_dir.exists():
        print("7b. Merging Werneror/Poetry (all classical dynasties: 汉/魏晋南北朝/隋/辽金/元/明/清)...")
        cipai_set: Set[str] = set()
        cipai_file = werner_dir / "cipai_2.txt"
        if cipai_file.exists():
            for line in cipai_file.read_text(encoding="utf-8", errors="ignore").splitlines():
                cp = line.strip()
                if len(cp) >= 2:
                    cipai_set.add(cp)

        werner_files = [
            ("先秦.csv", "先秦"),
            ("秦.csv", "先秦"),
            ("汉.csv", "汉"),
            ("魏晋.csv", "魏晋南北朝"),
            ("魏晋末南北朝初.csv", "魏晋南北朝"),
            ("南北朝.csv", "魏晋南北朝"),
            ("隋.csv", "隋"),
            ("隋末唐初.csv", "隋"),
            ("辽.csv", "辽金"),
            ("金.csv", "辽金"),
            ("宋末金初.csv", "辽金"),
            ("金末元初.csv", "辽金"),
            ("元.csv", "元"),
            ("宋末元初.csv", "元"),
            ("元末明初.csv", "明"),
            ("明_1.csv", "明"),
            ("明_2.csv", "明"),
            ("明_3.csv", "明"),
            ("明_4.csv", "明"),
            ("明末清初.csv", "明"),
            ("清_1.csv", "清"),
            ("清_2.csv", "清"),
            ("清末民国初.csv", "清"),
            ("清末近现代初.csv", "清"),
        ]
        featured_classic_poets = {
            "陶渊明", "曹植", "谢灵运", "鲍照", "嵇康", "阮籍",
            "杨慎", "唐寅", "于谦", "王守仁", "高启", "文徵明", "汤显祖", "戚继光",
            "龚自珍", "郑燮", "袁枚", "黄景仁", "林则徐", "王国维", "元好问",
        }
        sentence_split_re = re.compile(r"(?<=[。！？])")

        werner_added = 0
        for fname, norm_dynasty in werner_files:
            fpath = werner_dir / fname
            if not fpath.exists():
                continue
            with open(fpath, "r", encoding="utf-8", errors="replace") as f:
                reader = csv.reader(f)
                header = next(reader, None)
                for row in reader:
                    if len(row) < 4:
                        continue
                    title_raw = row[0].strip()
                    author_raw = row[2].strip() or "佚名"
                    body_raw = row[3].strip()
                    if not title_raw or not body_raw or len(body_raw) > 4000:
                        continue
                    # Split dense single-line body into clean poetic lines
                    lines = [s.strip() for s in sentence_split_re.split(body_raw) if s.strip()]
                    content = "\n".join(lines) if lines else body_raw
                    # Detect Ci vs Shi via cipai list
                    title_head = title_raw.split()[0].split("·")[0].split("・")[0]
                    is_ci = title_head in cipai_set
                    cat = "词" if is_ci else "诗"
                    rhy = title_head if is_ci else ""
                    is_feat = 1 if (author_raw in featured_classic_poets and len(lines) <= 6) else 0
                    before = len(poems_map)
                    # Werneror CSV is already Simplified Chinese; skip slow zhconv
                    first_line = content.split("\n")[0][:12]
                    key = (title_raw, author_raw, first_line)
                    if key not in poems_map:
                        poems_map[key] = {
                            "title": title_raw,
                            "author": author_raw,
                            "dynasty": norm_dynasty,
                            "category": cat,
                            "content": content,
                            "tags": [f"{norm_dynasty}{cat}"],
                            "rhythmic": rhy,
                            "is_featured": is_feat,
                        }
                        werner_added += 1
            print(f"  Merged {fname} -> total poems: {len(poems_map)}")
        print(f"Werneror/Poetry added {werner_added} new poems.")

    print(f"Total unique poems: {len(poems_map)}, authors: {len(authors_map)}")

    # Write Room-compatible SQLite database
    if db_path.exists():
        db_path.unlink()

    conn = sqlite3.connect(str(db_path))
    cur = conn.cursor()
    cur.execute("PRAGMA journal_mode=OFF;")
    cur.execute("PRAGMA synchronous=OFF;")

    cur.execute(
        """
        CREATE TABLE poems (
            id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
            title TEXT NOT NULL,
            author TEXT NOT NULL,
            dynasty TEXT NOT NULL,
            category TEXT NOT NULL,
            content TEXT NOT NULL,
            tags TEXT NOT NULL,
            rhythmic TEXT NOT NULL,
            is_featured INTEGER NOT NULL
        );
        """
    )

    cur.execute(
        """
        CREATE TABLE authors (
            name TEXT PRIMARY KEY NOT NULL,
            dynasty TEXT NOT NULL,
            description TEXT NOT NULL
        );
        """
    )

    # Sort featured poems first so lower IDs are classic poems
    sorted_poems = sorted(
        poems_map.values(),
        key=lambda x: (-x["is_featured"], x["dynasty"], x["author"], x["title"]),
    )

    cur.executemany(
        """
        INSERT INTO poems (title, author, dynasty, category, content, tags, rhythmic, is_featured)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """,
        [
            (
                p["title"],
                p["author"],
                p["dynasty"],
                p["category"],
                p["content"],
                ",".join(p["tags"]),
                p["rhythmic"],
                p["is_featured"],
            )
            for p in sorted_poems
        ],
    )

    cur.executemany(
        """
        INSERT OR REPLACE INTO authors (name, dynasty, description)
        VALUES (?, ?, ?)
        """,
        [(a["name"], a["dynasty"], a["description"]) for a in authors_map.values()],
    )

    cur.execute("CREATE INDEX index_poems_dynasty ON poems(dynasty);")
    cur.execute("CREATE INDEX index_poems_category ON poems(category);")
    cur.execute("CREATE INDEX index_poems_author ON poems(author);")
    cur.execute("CREATE INDEX index_poems_title ON poems(title);")
    cur.execute("CREATE INDEX index_poems_is_featured ON poems(is_featured);")

    conn.commit()
    cur.execute("VACUUM;")
    conn.close()

    size_mb = db_path.stat().st_size / (1024 * 1024)
    print(f"Created SQLite DB: {db_path} ({size_mb:.2f} MB)")

    # Build compact offline CJK -> Pinyin dictionary covering every character in the corpus
    print("8. Generating offline pinyin dictionary...")
    unique_chars: Set[str] = set()
    for p in sorted_poems:
        for field in (p["title"], p["author"], p["content"]):
            for ch in CJK_RE.findall(field):
                unique_chars.add(ch)
    for phrase in CLASSICAL_POLYPHONES:
        for ch in CJK_RE.findall(phrase):
            unique_chars.add(ch)

    char_pinyin: Dict[str, str] = {}
    for ch in sorted(unique_chars):
        res = pinyin(ch, style=Style.TONE, heteronym=False, errors="ignore")
        if res and res[0] and res[0][0]:
            char_pinyin[ch] = res[0][0]

    pinyin_payload = {
        "phrases": CLASSICAL_POLYPHONES,
        "chars": char_pinyin,
    }
    with open(pinyin_path, "w", encoding="utf-8") as f:
        json.dump(pinyin_payload, f, ensure_ascii=False, separators=(",", ":"))

    py_kb = pinyin_path.stat().st_size / 1024
    print(f"Created Pinyin Dict: {pinyin_path} ({len(char_pinyin)} chars, {len(CLASSICAL_POLYPHONES)} phrases, {py_kb:.1f} KB)")


if __name__ == "__main__":
    main()
