"""Makes public/screens/ and src/screens.json, the list of every Reflux screen on this site, from captures.

    python scripts/make-screens.py <folder of captures>

The folder holds out/ (WebsiteScreensTest, `./gradlew :ui:jvmTest --tests '*WebsiteScreensTest*' -Preflux.showcase=<folder>`)
and app/ (screens of the installed application). Nothing is recoloured or drawn in: a capture is cropped to Reflux's window,
or to the one column of a page that is a column, and scaled. The films on them, their makers and licences are in pilot/media/manifest.json.
"""
import json
import sys
from pathlib import Path

from PIL import Image

HERE = Path(__file__).resolve().parent.parent
SOURCE = Path(sys.argv[1])
OUT = HERE / "public" / "screens"
VERSION, COMMIT = "0.9.0-beta.4", "6177ec44"
ALL = ["gran-dillama", "llama-drama", "charge", "glass-half", "hero", "wing-it"]
HOW = {
    "windows": "Reflux's desktop interface drawn at 1440 by 900 by its own tests, over a library of the six films",
    "phone": "Reflux for Android running on an emulator, with a Jellyfin server holding the six films",
    "tablet": "Reflux for Android running on a tablet emulator, with a Jellyfin server holding the six films",
    "tv": "Reflux for Android running on a Google TV emulator, with a Jellyfin server holding the six films",
    "linux": "Reflux's Flatpak running on Ubuntu 26.04 in a virtual machine, with a folder of the six films",
}
WIDTHS = {"windows": [640, 1024, 1600, 2400], "linux": [640, 1024, 1600], "tablet": [640, 1024, 1600], "tv": [640, 1024, 1600], "phone": [320, 540, 810]}
LINUX = (67, 32, 1920, 1200)
# Pages that are one narrow column in a wide window are shown by that column, in the window's own pixels.
COLUMNS = {
    "desktop-sources": (460, 40, 1190, 440), "desktop-add": (460, 40, 1190, 560), "desktop-downloads": (460, 50, 1190, 640),
    "desktop-profiles": (460, 50, 1190, 640), "desktop-home-layout": (460, 50, 1190, 560),
}

# name: (capture, form, what it shows, films on it)
SCREENS = {
    "desktop-home": ("out/home-desktop", "windows", "Home on a computer: Wing It! ready to resume in the hero, and Continue Watching below it.", ["wing-it", "charge", "hero", "glass-half"]),
    "desktop-movies": ("out/movies-desktop", "windows", "Movies on a computer: six films as posters, with Sort and Filter above them.", ALL),
    "desktop-filter": ("out/filter-desktop", "windows", "The Filter panel over Movies: watched, favorites, genre, years, picture, and which source.", ALL),
    "desktop-sort": ("out/sort-desktop", "windows", "The Sort panel over Movies: title, year, date added, running time, and recently watched.", ALL),
    "desktop-search": ("out/search-desktop", "windows", "Search results for “caminandes”: two films.", ["gran-dillama", "llama-drama"]),
    "desktop-quick-view": ("out/quick-view-desktop", "windows", "Quick view of Hero, opened over the library: what it is, and Resume, without leaving the page.", ALL),
    "desktop-collections": ("out/collections-desktop", "windows", "Collections: Llama night and Friday shorts, each made by hand.", ["gran-dillama", "wing-it"]),
    "desktop-collection": ("out/collection-desktop", "windows", "A collection called Friday shorts, holding Charge, Hero, and Wing It!.", ["charge", "hero", "wing-it"]),
    "desktop-details": ("out/details-wing-it-desktop", "windows", "The page of Wing It!, with its poster, its description, and Resume at 3 minutes.", ["wing-it"]),
    "desktop-versions": ("out/versions-desktop", "windows", "The page of Charge, with two versions: 4K HDR10 from a server, recommended for this display, and 1080p from a folder.", ["charge"]),
    "desktop-player": ("out/player-desktop", "windows", "Wing It! playing, with the player's controls along the bottom.", ["wing-it"]),
    "desktop-player-subtitles": ("out/player-subtitles-desktop", "windows", "The player's Subtitles panel: Off, English, Spanish, German, and Subtitle appearance.", ["wing-it"]),
    "desktop-player-chapters": ("out/player-chapters-desktop", "windows", "The player's Chapters panel, with the chapter playing now marked.", ["wing-it"]),
    "desktop-sources": ("out/sources-desktop", "windows", "Sources: a Jellyfin server called Living Room and a folder called Media, four movies on each.", []),
    "desktop-add": ("out/add-source-desktop", "windows", "Add media: a folder on this device, Jellyfin, Plex, or a network share.", []),
    "desktop-downloads": ("out/downloads-desktop", "windows", "Downloads: Caminandes: Gran Dillama on its way and Glass Half kept on this device.", ["gran-dillama", "glass-half"]),
    "desktop-profiles": ("out/profiles-desktop", "windows", "Who's watching: three profiles, Main, Sam, and Robin.", []),
    "desktop-home-layout": ("out/home-layout-desktop", "windows", "Choosing which rows Home shows, and in what order.", []),
    "linux-home": ("app/linux-home", "linux", "Home in a GNOME window on Ubuntu: Hero in the hero, and six posters below it.", ALL),
    "linux-details": ("app/linux-details", "linux", "The page of Wing It! in a GNOME window on Ubuntu.", ["wing-it"]),
    "linux-player": ("app/linux-player", "linux", "Wing It! playing in a GNOME window on Ubuntu.", ["wing-it"]),
    "tablet-home": ("app/tablet-home", "tablet", "Home on an Android tablet, with the sidebar beside it.", ["hero", "glass-half"]),
    "tablet-movies": ("app/tablet-movies", "tablet", "Movies on an Android tablet.", ALL),
    "tablet-details": ("app/tablet-details", "tablet", "The page of Charge on an Android tablet, with its versions below.", ["charge"]),
    "phone-home": ("app/phone-home", "phone", "Home on an Android phone: a film to pick up, and Continue Watching.", ALL),
    "phone-movies": ("app/phone-movies", "phone", "Movies on an Android phone.", ALL),
    "phone-details": ("app/phone-details", "phone", "The page of Charge on an Android phone.", ["charge"]),
    "phone-versions": ("app/phone-versions", "phone", "The two versions of Charge on an Android phone: 1080p, recommended for this device, and 4K HDR10.", []),
    "phone-quick-view": ("app/phone-quickview", "phone", "Quick view of Hero on an Android phone, opened by holding its poster.", ALL),
    "phone-search": ("app/phone-search", "phone", "Searching for “cam” on an Android phone.", ["gran-dillama", "llama-drama"]),
    "phone-filter": ("app/phone-filter", "phone", "The Filter sheet on an Android phone.", []),
    "phone-player": ("app/phone-player1", "phone", "Wing It! playing on an Android phone held upright.", ["wing-it"]),
    "tv-home": ("app/tv-home", "tv", "Home on a television, with Resume in focus.", ["charge", "hero", "glass-half"]),
    "tv-rail": ("app/tv-rail", "tv", "The menu open on a television: Home, Movies, Shows, Search, Downloads, Sources, Settings, and Profiles.", ["charge", "hero", "glass-half"]),
    "tv-movies": ("app/tv-movies", "tv", "Movies on a television, with one poster in focus.", ALL),
    "tv-quick-view": ("app/tv-quickview", "tv", "Quick view of Caminandes: Llama Drama on a television, opened with the remote's Menu button.", ["llama-drama"]),
    "tv-details": ("app/tv-details-charge", "tv", "The page of Charge on a television, with Resume in focus.", ["charge"]),
    "tv-player": ("app/tv-player", "tv", "Charge paused on a television, with its place on the timeline.", ["charge"]),
}

OUT.mkdir(parents=True, exist_ok=True)
images, kept = {}, set()
for name, (path, form, alt, films) in SCREENS.items():
    im = Image.open(SOURCE / f"{path}.png").convert("RGB")
    if form == "linux":
        im = im.crop(LINUX)
    if name in COLUMNS:
        im = im.crop(tuple(2 * v for v in COLUMNS[name]))
    widths = [w for w in WIDTHS[form] if w <= im.width]
    for w in widths:
        small = im.resize((w, round(w * im.height / im.width)), Image.LANCZOS)
        small.save(OUT / f"{name}-{w}.avif", quality=58, speed=4)
        kept.add(f"{name}-{w}.avif")
    # The one file for a browser without AVIF, which is also what the address of the picture is.
    top = min(widths[-1], 1600)
    im.resize((top, round(top * im.height / im.width)), Image.LANCZOS).save(OUT / f"{name}-{top}.webp", quality=80, method=6)
    kept.add(f"{name}-{top}.webp")
    images[name] = {"form": form, "alt": alt, "width": top, "height": round(top * im.height / im.width), "widths": widths, "films": films}
# The six posters by themselves, for the map of sources (src/show/SourceMap.jsx).
for film in ALL:
    im = Image.open(HERE / "pilot" / "media" / "art" / f"poster-{film}.jpg").convert("RGB")
    h = min(im.height, round(im.width * 1.5))
    im = im.crop((0, (im.height - h) // 2, im.width, (im.height + h) // 2))
    for w in (200, 360):
        im.resize((w, round(w * 1.5)), Image.LANCZOS).save(OUT / f"poster-{film}-{w}.avif", quality=58, speed=4)
        kept.add(f"poster-{film}-{w}.avif")
    im.resize((360, 540), Image.LANCZOS).save(OUT / f"poster-{film}-360.webp", quality=80, method=6)
    kept.add(f"poster-{film}-360.webp")
for old in OUT.iterdir():
    if old.name not in kept:
        print("no longer used:", old.name)
(HERE / "src" / "screens.json").write_text(json.dumps({"version": VERSION, "commit": COMMIT, "how": HOW, "images": images}, indent=1, ensure_ascii=False) + "\n", encoding="utf-8")
print(len(images), "screens,", sum((OUT / k).stat().st_size for k in kept) // 1024, "KB")
