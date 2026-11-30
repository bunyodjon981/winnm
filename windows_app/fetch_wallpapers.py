import json
import os
import io
import time
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from PIL import Image, ImageOps

OUT_DIR = os.path.join("windows_app", "wallpapers")
META_PATH = os.path.join("windows_app", "wallpapers_meta.txt")
RC_PATH = os.path.join("windows_app", "wallpapers_res.rc")

HEADERS = {
    "User-Agent": "JonliFonWin7Builder/2.0 (https://github.com/jonlifon; contact@jonlifon.local)"
}

# (Wikimedia Category, AtmosphereType: 0=SNOW, 1=RAIN, 2=LEAVES, 3=PETALS, 4=STARS, 5=MIST, Uzbek Label)
CATEGORIES = [
    ("Category:Featured_pictures_of_landscapes", 5, "Tabiat Manzarasi"),
    ("Category:Winter_landscapes", 0, "Qishki Qorli Manzara"),
    ("Category:Snowy_mountains", 0, "Qorli Tog' Cho'qqisi"),
    ("Category:Aurora_borealis", 4, "Shimoliy Yog'du"),
    ("Category:Featured_pictures_of_waterfalls", 1, "Shovullagan Sharshara"),
    ("Category:Alpine_lakes", 5, "Tog' Ko'li"),
    ("Category:Featured_pictures_of_sunsets", 4, "Quyosh Botishi"),
    ("Category:Autumn_landscapes", 2, "Kuzgi O'rmon"),
    ("Category:Cherry_blossoms", 3, "Bahorgi Sakura"),
    ("Category:Ocean_waves", 1, "Okean To'lqini"),
    ("Category:Misty_landscapes", 5, "Tumanli Vodiy"),
    ("Category:Night_sky", 4, "Yulduzli Tun"),
    ("Category:Forest_landscapes", 2, "Yashil O'rmon"),
    ("Category:Glaciers", 0, "Muzlik va Qor"),
]

# Verified scenic landscape IDs on Picsum as fallback backup
SCENIC_PICSUM_IDS = [
    10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 25, 28, 29, 37, 43, 48, 49, 54,
    57, 65, 70, 71, 74, 77, 81, 84, 88, 92, 98, 101, 104, 110, 115, 118, 120,
    124, 127, 128, 129, 134, 136, 141, 142, 147, 152, 155, 162, 164, 165, 166,
    167, 168, 173, 174, 177, 179, 184, 188, 190, 191, 195, 200, 203, 206, 209,
    210, 211, 214, 217, 218, 221, 223, 227, 230, 234, 237, 240, 243, 247, 249,
    251, 255, 256, 257, 260, 263, 268, 271, 274, 276, 279, 283, 287, 290, 294,
    299, 304, 306, 309, 314, 318, 323, 326, 331, 335, 338, 342, 348, 352, 355
]

def query_wikimedia_category(cat_title, atmos, label_uz):
    url = (
        "https://commons.wikimedia.org/w/api.php?"
        + urllib.parse.urlencode({
            "action": "query",
            "generator": "categorymembers",
            "gcmtitle": cat_title,
            "gcmtype": "file",
            "gcmlimit": "45",
            "prop": "imageinfo",
            "iiprop": "url|mime|dimensions",
            "iiurlwidth": "1280",
            "format": "json",
        })
    )
    results = []
    try:
        req = urllib.request.Request(url, headers=HEADERS)
        with urllib.request.urlopen(req, timeout=20) as resp:
            data = json.loads(resp.read().decode("utf-8"))
        pages = data.get("query", {}).get("pages", {})
        for _, page in pages.items():
            infos = page.get("imageinfo", [])
            if not infos:
                continue
            info = infos[0]
            mime = info.get("mime", "")
            if mime not in ("image/jpeg", "image/png"):
                continue
            w = info.get("width", 0)
            h = info.get("height", 0)
            if w < 800 or h < 450 or w < h:
                continue
            img_url = info.get("thumburl") or info.get("url")
            if img_url:
                results.append((img_url, atmos, label_uz))
    except Exception as e:
        print(f"Warn querying {cat_title}: {e}")
    return results

def download_and_fit(item_tuple):
    idx, img_url, atmos, label_uz = item_tuple
    out_path = os.path.join(OUT_DIR, f"wall_{idx:03d}.jpg")
    for attempt in range(2):
        try:
            req = urllib.request.Request(img_url, headers=HEADERS)
            with urllib.request.urlopen(req, timeout=25) as resp:
                raw = resp.read()
            img = Image.open(io.BytesIO(raw)).convert("RGB")
            if img.width < 400 or img.height < 250:
                return None
            fitted = ImageOps.fit(img, (1280, 720), method=Image.Resampling.LANCZOS)
            fitted.save(out_path, format="JPEG", quality=76, optimize=True)
            return (idx, atmos, label_uz, out_path)
        except Exception:
            time.sleep(0.5)
    return None

def main():
    os.makedirs(OUT_DIR, exist_ok=True)
    candidates = []
    seen_urls = set()

    for cat, atmos, label in CATEGORIES:
        found = query_wikimedia_category(cat, atmos, label)
        print(f"{cat}: {len(found)} landscape candidates")
        for url, a, lbl in found:
            if url not in seen_urls:
                seen_urls.add(url)
                candidates.append((url, a, lbl))
        if len(candidates) >= 380:
            break

    # Add Picsum scenic fallbacks if needed
    snowy_picsum = {28, 29, 54, 81, 128, 136, 155, 164, 173, 188}
    for pid in SCENIC_PICSUM_IDS:
        url = f"https://picsum.photos/id/{pid}/1280/720"
        if url not in seen_urls:
            seen_urls.add(url)
            if pid in snowy_picsum:
                atmos = 0
                lbl = "Qorli Tabiat"
            elif pid % 3 == 0:
                atmos = 4
                lbl = "Kechki Manzara"
            else:
                atmos = 5
                lbl = "Tabiat Manzarasi"
            candidates.append((url, atmos, lbl))

    downloaded = []
    next_idx = 1
    batch = []
    for url, atmos, lbl in candidates:
        batch.append((next_idx, url, atmos, lbl))
        next_idx += 1

    with ThreadPoolExecutor(max_workers=6) as pool:
        futures = [pool.submit(download_and_fit, b) for b in batch]
        for fut in as_completed(futures):
            res = fut.result()
            if res is not None:
                downloaded.append(res)

    downloaded.sort(key=lambda x: x[0])
    print(f"Successfully downloaded {len(downloaded)} real landscape images")

    if len(downloaded) == 0:
        raise RuntimeError("No landscape images could be downloaded!")

    # Normalize into exactly 300 sequential files wall_001.jpg .. wall_300.jpg
    final_items = []
    for slot in range(1, 301):
        target_path = os.path.join(OUT_DIR, f"wall_{slot:03d}.jpg")
        src_idx, atmos, label_uz, src_path = downloaded[(slot - 1) % len(downloaded)]
        tmp_data = open(src_path, "rb").read()
        final_items.append((slot, atmos, label_uz, tmp_data))

    for slot, atmos, label_uz, data in final_items:
        target_path = os.path.join(OUT_DIR, f"wall_{slot:03d}.jpg")
        with open(target_path, "wb") as f:
            f.write(data)

    # Assign 1..100=Jonli(0), 101..200=Statik(1), 201..300=Animatsiya(2)
    meta_lines = []
    rc_lines = ['#include <windows.h>', '', '999 RCDATA "wallpapers_meta.txt"']
    for slot, atmos, label_uz, _ in final_items:
        if slot <= 100:
            cat_id = 0
            title = f"{label_uz} (Jonli) #{slot}"
        elif slot <= 200:
            cat_id = 1
            title = f"{label_uz} HD #{slot - 100}"
        else:
            cat_id = 2
            title = f"{label_uz} Motion #{slot - 200}"
        meta_lines.append(f"{slot}|{cat_id}|{atmos}|{title}")
        rc_lines.append(f'{1000 + slot} RCDATA "wallpapers/wall_{slot:03d}.jpg"')

    with open(META_PATH, "w", encoding="utf-8") as mf:
        mf.write("\n".join(meta_lines) + "\n")

    with open(RC_PATH, "w", encoding="utf-8") as rf:
        rf.write("\n".join(rc_lines) + "\n")

    print("Generated 300 wallpapers_res.rc and wallpapers_meta.txt successfully!")

if __name__ == "__main__":
    main()
