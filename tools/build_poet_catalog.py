#!/usr/bin/env python3
"""Regenerates app/src/main/assets/poets.json.

Joins PoetryDB's author list with Wikipedia (dates, short biography, portrait).
Names that are ambiguous on Wikipedia are pinned in OVERRIDES so that a poet is
never shown with a namesake's face. Run from the repository root:

    python3 tools/build_poet_catalog.py
"""
import json
import re
import subprocess
import time
import urllib.parse

OUTPUT = "app/src/main/assets/poets.json"
PORTRAIT_WIDTH = 500  # One of Wikimedia's standard thumbnail sizes.

OVERRIDES = {
    "Ann Taylor": "Ann Taylor (poet)",
    "Charlotte Smith": "Charlotte Smith (writer)",
    "Edward Fitzgerald": "Edward FitzGerald (poet)",
    "Edward Thomas": "Edward Thomas (poet)",
    "James Thomson": "James Thomson (poet, born 1700)",
    "Jane Taylor": "Jane Taylor (poet)",
    "John Trumbull": "John Trumbull (poet)",
    "Major Henry Livingston, Jr.": "Henry Livingston Jr.",
    "Oliver Wendell Holmes": "Oliver Wendell Holmes Sr.",
    "Richard Lovelace": "Richard Lovelace (poet)",
    "Robert Herrick": "Robert Herrick (poet)",
    "Robinson": "Mary Robinson (poet)",
    "Sir John Suckling": "John Suckling (poet)",
    "Thomas Campbell": "Thomas Campbell (poet)",
    "William Browne": "William Browne (poet)",
}

# PoetryDB lists some poets under a partial name or without its accents.
DISPLAY_NAMES = {
    "Anne Bronte": "Anne Brontë",
    "Charlotte Bronte": "Charlotte Brontë",
    "Edward Fitzgerald": "Edward FitzGerald",
    "Emily Bronte": "Emily Brontë",
    "Robinson": "Mary Robinson",
}

# Used when Wikimedia has no machine-readable author for a licence that needs one.
ARTIST_FALLBACKS = {"Charles Kingsley": "Charles Watkins, Wellcome Collection"}

# Lead images that are not a likeness of the poet.
NOT_A_PORTRAIT = {"Jupiter Hammon", "Thomas Chatterton", "William Browne"}


def get(url):
    result = subprocess.run(
        ["curl", "-sSL", "--fail", "--retry", "4", "--retry-all-errors", "--retry-delay", "4",
         "-m", "40", "-A", "poetry-reader/1.0", url],
        capture_output=True, check=True)
    time.sleep(1)  # Requests are sequential and paced: Wikipedia rate-limits bursts.
    return json.loads(result.stdout)


def wikipedia(**params):
    params = {"action": "query", "format": "json", "formatversion": 2, **params}
    return get("https://en.wikipedia.org/w/api.php?" + urllib.parse.urlencode(params))["query"]


def lookup(titles):
    query = wikipedia(
        prop="pageimages|description|extracts|pageprops|info", inprop="url", redirects=1,
        piprop="thumbnail|name", pithumbsize=PORTRAIT_WIDTH, pilimit=20,
        exintro=1, explaintext=1, exsentences=3, exlimit=20, titles="|".join(titles))
    renamed = {r["from"]: r["to"] for k in ("normalized", "redirects") for r in query.get(k, [])}
    pages = {p["title"]: p for p in query["pages"]}
    found = {}
    for title in titles:
        target = title
        while target in renamed:
            target = renamed[target]
        found[title] = pages[target]
    return found


def licences(files):
    query = wikipedia(prop="imageinfo", iiprop="extmetadata",
                      iiextmetadatafilter="LicenseShortName|Artist",
                      titles="|".join("File:" + f for f in files))
    return {p["title"][5:].replace(" ", "_"): p["imageinfo"][0]["extmetadata"]
            for p in query["pages"] if p.get("imageinfo")}


def clean(text):
    text = re.sub(r"\s+", " ", text)
    # Plain-text extracts drop pronunciations but leave their punctuation behind.
    return re.sub(r"\(\s*,(?:\s*commonly)?\s*;?\s*", "(", text).replace(" ()", "").strip() or None


def chunks(items, size):
    return [items[i:i + size] for i in range(0, len(items), size)]


def main():
    names = get("https://poetrydb.org/author")["authors"]
    titles = [OVERRIDES.get(n, n) for n in names]
    pages = {k: v for part in map(lookup, chunks(titles, 20)) for k, v in part.items()}
    files = sorted({p["pageimage"] for p in pages.values() if "pageimage" in p})
    licence = {k: v for part in map(licences, chunks(files, 40)) for k, v in part.items()}

    catalog = []
    for name, title in zip(names, titles):
        page = pages[title]
        if page.get("missing") or "disambiguation" in page.get("pageprops", {}):
            print("UNRESOLVED", name, "->", title)
            catalog.append({"name": name})
            continue
        entry = {
            "name": name,
            "displayName": DISPLAY_NAMES.get(name),
            "description": page.get("description"),
            "biography": clean(page.get("extract", "")),
            "wikipediaUrl": page["fullurl"],
        }
        if "thumbnail" in page and name not in NOT_A_PORTRAIT:
            meta = licence.get(page["pageimage"], {})
            entry["portraitUrl"] = page["thumbnail"]["source"].split("?")[0]
            entry["portraitLicence"] = meta.get("LicenseShortName", {}).get("value")
            if not re.match(r"public domain|cc0|no restrictions", entry["portraitLicence"] or "", re.I):
                artist = re.sub(r"<[^>]+>", "", meta.get("Artist", {}).get("value", ""))
                entry["portraitArtist"] = clean(artist) or ARTIST_FALLBACKS.get(name)
                print("CREDIT", name, entry["portraitLicence"], entry["portraitArtist"], page["pageimage"])
        else:
            print("NO PORTRAIT", name)
        catalog.append({k: v for k, v in entry.items() if v})

    with open(OUTPUT, "w", encoding="utf-8") as out:
        json.dump(catalog, out, ensure_ascii=False, indent=1)
        out.write("\n")
    print(len(catalog), "poets,", sum("portraitUrl" in p for p in catalog), "portraits")


if __name__ == "__main__":
    main()
