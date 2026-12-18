"""Downloads ~30 free-licensed nature photos from Wikimedia Commons featured pictures,
crops them to 1920x1080 and writes app/src/main/assets/photos/*.jpg + credits.json.
Runs on the GitHub build machine (it needs internet)."""
import json, os, re, sys, time, urllib.parse, urllib.request, io
from PIL import Image

OUT = sys.argv[1] if len(sys.argv) > 1 else "app/src/main/assets/photos"
WANT = 30
UA = {"User-Agent": "RiyadhHomeTvLauncher/1.0 (github.com/GeelyCar/tv-launcher; build script)"}
FP = " incategory:Featured_pictures_on_Wikimedia_Commons"
CATS = [  # (search words or category, how many to take at most) -- deserts first
    ("search:sand dunes desert" + FP, 6), ("search:desert landscape rocks" + FP, 4), ("search:Saudi Arabia desert" + FP, 2),
    ("Category:Featured pictures of mountains", 4), ("Category:Featured pictures of lakes", 3),
    ("Category:Featured pictures of beaches", 2), ("Category:Featured pictures of waterfalls", 3),
    ("Category:Featured pictures of forests", 2), ("Category:Featured pictures of landscapes", 10),
]
OK_LIC = re.compile(r"^(CC0|Public domain|PD|CC BY(-SA)? [0-9.]+|CC BY(-SA)?)", re.I)
SKIP = re.compile(r"(\b(woman|man|men|women|people|girl|boy|portrait|person|nude|crowd|wedding|soldier|tourist|fishermen|fisherman|church|chapel|cathedral|kirche|kapelle|crkva|iglesia|abbey|monastery|temple|mosque|castle|train|railway|tram|ensis|shell|insect|bird|animal|flower|street|city|town|harbour|harbor|market)s?\b)|kirche|kapelle|kloster|\bBDe\b|Eilean Donan", re.I)

def api(params):
    params.update({"format": "json", "formatversion": "2"})
    url = "https://commons.wikimedia.org/w/api.php?" + urllib.parse.urlencode(params)
    for attempt in range(4):
        try:
            with urllib.request.urlopen(urllib.request.Request(url, headers=UA), timeout=40) as r:
                return json.load(r)
        except Exception as e:
            print("retry", e); time.sleep(3 + attempt * 3)
    return {}

def strip(html):
    t = re.sub(r"<[^>]+>", "", html or "")
    return re.sub(r"\s+", " ", t).strip()

def members(cat):
    if cat.startswith("search:"):
        d = api({"action": "query", "list": "search", "srsearch": cat[7:], "srnamespace": "6", "srlimit": "100"})
        return sorted(m["title"] for m in d.get("query", {}).get("search", []))
    d = api({"action": "query", "list": "categorymembers", "cmtitle": cat, "cmtype": "file", "cmlimit": "200"})
    return sorted(m["title"] for m in d.get("query", {}).get("categorymembers", []))

def info(titles):
    d = api({"action": "query", "titles": "|".join(titles), "prop": "imageinfo", "iiprop": "url|size|extmetadata|mime", "iiurlwidth": "1920"})
    return d.get("query", {}).get("pages", [])

os.makedirs(OUT, exist_ok=True)
picked, seen = [], set()
for cat, limit in CATS:
    if len(picked) >= WANT: break
    titles = [t for t in members(cat) if t not in seen and not SKIP.search(t)]
    print(cat, len(titles), "files")
    got = 0
    for i in range(0, len(titles), 40):
        if got >= limit or len(picked) >= WANT: break
        for p in info(titles[i:i + 40]):
            if got >= limit or len(picked) >= WANT: break
            ii = (p.get("imageinfo") or [{}])[0]
            if ii.get("mime") != "image/jpeg": continue
            w, h = ii.get("width", 0), ii.get("height", 0)
            if w < 1920 or h == 0 or not (1.3 <= w / h <= 2.3): continue
            md = ii.get("extmetadata", {})
            lic = strip(md.get("LicenseShortName", {}).get("value", ""))
            if not OK_LIC.match(lic): continue
            desc = strip(md.get("ObjectName", {}).get("value", "")) or re.sub(r"\.[a-z]+$", "", p["title"][5:], flags=re.I).replace("_", " ")
            if SKIP.search(desc): continue
            seen.add(p["title"])
            picked.append({"title": desc[:70], "artist": strip(md.get("Artist", {}).get("value", ""))[:50], "license": lic, "url": ii.get("thumburl") or ii.get("url")})
            got += 1

credits = []
for n, ph in enumerate(picked):
    name = "nature_%02d.jpg" % (n + 1)
    try:
        with urllib.request.urlopen(urllib.request.Request(ph["url"], headers=UA), timeout=60) as r:
            im = Image.open(io.BytesIO(r.read())).convert("RGB")
        tw, th = 1920, 1080
        s = max(tw / im.width, th / im.height)
        im = im.resize((round(im.width * s), round(im.height * s)), Image.LANCZOS)
        l, t = (im.width - tw) // 2, (im.height - th) // 2
        im.crop((l, t, l + tw, t + th)).save(os.path.join(OUT, name), "JPEG", quality=80, progressive=True)
        credits.append({"file": name, "title": ph["title"], "artist": ph["artist"], "license": ph["license"]})
        print("ok", name, ph["title"])
    except Exception as e:
        print("skip", ph["url"], e)
    time.sleep(0.5)

with open(os.path.join(OUT, "credits.json"), "w", encoding="utf-8") as f:
    json.dump(credits, f, ensure_ascii=False, indent=1)
print("photos:", len(credits))
if len(credits) < 8: sys.exit("too few photos downloaded")
