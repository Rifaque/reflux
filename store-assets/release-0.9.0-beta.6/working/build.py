"""Reflux 0.9.0-beta.6 store screenshots: the storyboard as data, written out as one HTML composition per shot.

    python -I working/build.py          (from the release folder; then render with LaunchFrame's render_html.py)

Every UI pixel is a source capture from ../source-screenshots, scaled uniformly (never stretched): a frame is a crop
rectangle in source pixels placed at a destination width, its height following from the crop's own aspect. The
backdrop is the same capture blurred far past legibility, standing for Reflux's Media Atmosphere (DESIGN.md).
"""
import html
import pathlib

HERE = pathlib.Path(__file__).resolve().parent
LOCKUP = (HERE / "brand" / "reflux-lockup.svg").read_text(encoding="utf-8")
LOCKUP = LOCKUP[LOCKUP.index("<svg"):].replace('role="img" aria-label="Reflux"', 'class="lockup"')

P_ = (1080, 2400); T10_ = (2560, 1600); T7_ = (1920, 1200); TV_ = (1920, 1080)
SRC = {  # source pixel sizes (source-screenshots/captures.json has each capture's device)
    **{f"phone-{n}": P_ for n in ("home", "details", "details-versions", "quickview", "miniplayer", "search", "movies", "home-layout")},
    "phone-player-landscape": (2400, 1080),
    **{f"tablet10-{n}": T10_ for n in ("home", "details", "quickview", "movies", "player", "miniplayer", "search")},
    **{f"tablet7-{n}": T7_ for n in ("home", "details", "quickview", "movies", "player")},
    # Google TV emulator and the physical Fire TV stick: both 1920 x 1080.
    **{f"tv-{n}": TV_ for n in ("home", "quickview", "keyboard", "movies-rail", "movies", "details", "player")},
    **{f"firetv-{n}": TV_ for n in ("home", "quickview", "keyboard", "movies-rail", "movies", "details", "player")},
}


def frame(src, dest, crop=None, radius=40, rotate=False, edge=True):
    """A real capture, cropped (x, y, w, h in source px) and placed at dest (x, y, width) on the canvas."""
    sw, sh = SRC[src]
    cx, cy, cw, ch = crop or (0, 0, sw, sh)
    dx, dy, dw = dest
    scale = dw / (ch if rotate else cw)
    box_w, box_h = (ch * scale, cw * scale) if rotate else (cw * scale, ch * scale)
    img_w = sw * scale
    if rotate:  # the landscape capture turned a quarter anticlockwise, as a phone turned to the left
        inner = (f'<div class="rot" style="width:{cw*scale:.1f}px;height:{ch*scale:.1f}px;left:{(box_w-cw*scale)/2:.1f}px;'
                 f'top:{(box_h-ch*scale)/2:.1f}px"><img src="../../../source-screenshots/{src}.png" '
                 f'style="width:{img_w:.1f}px;left:{-cx*scale:.1f}px;top:{-cy*scale:.1f}px" alt=""></div>')
    else:
        inner = (f'<img src="../../../source-screenshots/{src}.png" style="width:{img_w:.1f}px;left:{-cx*scale:.1f}px;'
                 f'top:{-cy*scale:.1f}px" alt="">')
    cls = "frame" + ("" if edge else " flat")
    return (f'<div class="{cls}" style="left:{dx}px;top:{dy}px;width:{box_w:.1f}px;height:{box_h:.1f}px;'
            f'border-radius:{radius}px">{inner}</div>')


def text(head, sub, box, size, align="left", mark=False):
    x, y, w = box
    mk = f'<div class="mark">{LOCKUP}</div>' if mark else ""
    return (f'<div class="copy {align}" style="left:{x}px;top:{y}px;width:{w}px;--h:{size}px">{mk}'
            f'<h1>{html.escape(head)}</h1>' + (f'<p>{html.escape(sub)}</p>' if sub else "") + "</div>")


def page(w, h, atmos, body, plain=False):
    bg = "" if plain else f'<img class="atmos" src="../../../source-screenshots/{atmos}.png" alt="">'
    return f"""<!doctype html>
<html lang="en"><head><meta charset="utf-8"><title>Reflux store screenshot</title>
<link rel="stylesheet" href="../../campaign.css">
<style>html, body {{ width: {w}px; height: {h}px; }}</style></head>
<body class="{'plain' if plain else ''}">{bg}<div class="veil"></div>
{body}
</body></html>
"""


# ---- the storyboard (design-system.md has each shot's feature, evidence and reasons) --------------------------------
P = (1080, 1920)
L = (1920, 1080)  # tablets (both sizes) and TV: 16:9 landscape


def tv_set(p):
    return [
        (L, f"{p}-home", [text("Your media, played well.", "", (96, 70, 1200), 64, mark=True),
                          frame(f"{p}-home", (220, 250, 1480), radius=24)]),
        (L, f"{p}-quickview", [text("Press Menu for a quick look.", "Play, favorite or download without opening the page.", (96, 330, 480), 64),
                               frame(f"{p}-quickview", (620, 220, 1240), crop=(386, 266, 1148, 548), radius=24)]),
        (L, f"{p}-keyboard", [frame(f"{p}-keyboard", (60, 140, 1180), crop=(180, 40, 1700, 1036), radius=24),
                              text("A keyboard made for the remote.", "Matching titles appear as you type.", (1310, 350, 520), 64)]),
        (L, f"{p}-movies-rail", [frame(f"{p}-movies-rail", (220, 40, 1480), radius=24),
                                 text("Everything is a press of Left away.", "", (96, 902, 1728), 60, align="center")]),
        (L, f"{p}-details", [text("Pick up exactly where you stopped.", "", (96, 60, 1728), 60, align="center"),
                             frame(f"{p}-details", (240, 200, 1440), crop=(116, 0, 1804, 830), radius=24)]),
        (L, f"{p}-player", None),  # unaltered capture (Google's TV quality guidance asks for at least one)
    ]


SHOTS = {
    "google-play/phone": [
        (P, "phone-home", [text("Your media, played well.", "Folders, Jellyfin, Plex and shares in one library.", (84, 150, 912), 92, mark=True),
                           frame("phone-home", (110, 560, 860), crop=(0, 72, 1080, 2148), radius=56)]),
        (P, "phone-details", [frame("phone-details", (110, 110, 860), crop=(0, 72, 1080, 1690), radius=48),
                              text("Pick up exactly where you stopped.", "Resume, or start from the beginning.", (84, 1530, 912), 84)]),
        (P, "phone-quickview", [text("A closer look, one long press away.", "Play, favorite or download, straight from the grid.", (84, 150, 912), 84),
                                frame("phone-quickview", (0, 650, 1080), crop=(0, 1085, 1080, 1270), radius=0, edge=False)]),
        (P, "phone-player-landscape", [text("The picture comes first.", "The controls step aside while you watch.", (84, 230, 912), 92),
                                       frame("phone-player-landscape", (0, 700, 1080), crop=(420, 0, 1740, 1080), radius=0, edge=False)]),
        (P, "phone-miniplayer", [text("Keep browsing while it plays.", "The mini-player stays with you.", (84, 170, 912), 92),
                                 frame("phone-miniplayer", (90, 620, 900), crop=(0, 1085, 1080, 1255), radius=44)]),
        (P, "phone-home-layout", [text("Home, in your order.", "Drag its rows to where you want them.", (84, 150, 912), 92),
                                  frame("phone-home-layout", (80, 490, 920), crop=(0, 250, 1080, 1900), radius=48)]),
    ],
    "google-play/tablet-10-inch": [
        (L, "tablet10-home", [text("Your media, played well.", "Folders, Jellyfin, Plex and network shares, in one library.", (110, 300, 540), 84, mark=True),
                              frame("tablet10-home", (720, 130, 1500), crop=(0, 48, 2560, 1480), radius=28)]),
        (L, "tablet10-details", [frame("tablet10-details", (60, 113, 1240), crop=(450, 56, 2110, 1144), radius=28),
                                 text("Pick up exactly where you stopped.", "Resume, or start from the beginning.", (1370, 370, 460), 72)]),
        (L, "tablet10-quickview", [frame("tablet10-quickview", (330, 130, 1260), crop=(738, 495, 1085, 614), radius=28),
                                   text("A closer look without leaving the grid.", "", (120, 940, 1680), 60, align="center")]),
        (L, "tablet10-miniplayer", [text("Keep browsing while it plays.", "The mini-player stays in the corner, out of the way.", (110, 360, 470), 72),
                                    frame("tablet10-miniplayer", (640, 160, 1220), crop=(0, 48, 2560, 1480), radius=28)]),
        (L, "tablet10-player", [text("Made for the big screen in your hands.", "", (120, 64, 1680), 64, align="center"),
                                frame("tablet10-player", (340, 210, 1240), radius=28)]),
    ],
    "google-play/tablet-7-inch": [
        (L, "tablet7-home", [text("Your media, played well.", "In one library, from wherever it lives.", (100, 300, 500), 80, mark=True),
                             frame("tablet7-home", (680, 125, 1340), crop=(196, 48, 1724, 1080), radius=28)]),
        (L, "tablet7-details", [frame("tablet7-details", (70, 160, 1180), crop=(196, 48, 1724, 1060), radius=28),
                                text("Pick up exactly where you stopped.", "Resume, or start from the beginning.", (1320, 360, 500), 72)]),
        (L, "tablet7-quickview", [text("A closer look, in place.", "", (100, 64, 1720), 68, align="center"),
                                  frame("tablet7-quickview", (330, 230, 1260), crop=(384, 295, 1152, 612), radius=28)]),
        (L, "tablet7-player", [frame("tablet7-player", (90, 170, 1180), radius=28),
                               text("The picture comes first.", "Controls step aside while you watch.", (1360, 380, 460), 72)]),
        (L, "tablet7-movies", [frame("tablet7-movies", (200, -40, 1520), crop=(196, 48, 1724, 1040), radius=28),
                               text("Your collection at a glance.", "", (100, 922, 1720), 64, align="center")]),
    ],
    "google-play/tv": tv_set("tv"),
    "amazon-appstore/fire-tv": tv_set("firetv"),
}

FEATURE = [  # Google Play feature graphic, 1024 x 500: brand-led, no device, the idea in the middle
    ((1024, 500), "tablet10-home", [text("Your media, played well.", "", (64, 160, 400), 54, mark=True),
                              frame("tablet10-home", (476, 101, 500), crop=(440, 60, 1430, 850), radius=16)]),
]

BACKGROUND = ((1920, 1080), "firetv-home")  # Fire TV background: colour only, no logo or title


def main():
    out = []
    for target, shots in SHOTS.items():
        folder = HERE / target
        folder.mkdir(parents=True, exist_ok=True)
        for old in folder.glob("*.html"):
            old.unlink()
        for i, (size, atmos, layers) in enumerate(shots, 1):
            w, h = size
            if layers is None:  # a plain capture, full canvas, nothing added
                body = frame(atmos, (0, 0, w), radius=0, edge=False)
                doc = page(w, h, atmos, body, plain=True)
            else:
                doc = page(w, h, atmos, "\n".join(layers))
            (folder / f"{i:02d}.html").write_text(doc, encoding="utf-8")
            out.append(f"{target}/{i:02d}.html")
    fg = HERE / "google-play" / "feature-graphic"
    fg.mkdir(parents=True, exist_ok=True)
    size, atmos, layers = FEATURE[0]
    doc = page(*size, atmos, "\n".join(layers)).replace('<body class="">', '<body class="feature">')
    (fg / "01.html").write_text(doc, encoding="utf-8")
    bg = HERE / "amazon-appstore" / "fire-tv-background"
    bg.mkdir(parents=True, exist_ok=True)
    size, atmos = BACKGROUND
    doc = page(*size, atmos, "").replace('<body class="">', '<body class="background">')
    (bg / "01.html").write_text(doc, encoding="utf-8")
    print("wrote", len(out) + 2, "compositions")


if __name__ == "__main__":
    main()
