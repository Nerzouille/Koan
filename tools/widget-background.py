#!/usr/bin/env python3
"""Bakes the search widget's pill (surface, 1dp inside edge, two soft shadows) into 9-patch PNGs.

RemoteViews has no elevation, so the shadow is drawn into the background. Pure Python (zlib
only): run it again after changing a value below, from the repo root:

    python3 tools/widget-background.py

Writes res/drawable-xxxhdpi/widget_pill.9.png (light) and res/drawable-night-xxxhdpi/ (dark).
Values: docs/DESIGN_SYSTEM.md, "Search widget".
"""
import math
import os
import struct
import zlib

SCALE = 4  # xxxhdpi: 4 px per dp
PAD_X = 3  # dp left and right of the pill: its edges line up with the icon grid (layout uses the same)
PAD_Y = 8  # dp above and below, for the downward shadow (layout uses the same)
HEIGHT = 56  # dp, the pill
RADIUS = HEIGHT / 2
STRETCH = 2  # dp, the straight middle that stretches
EDGE = 1  # dp, inside edge

THEMES = {
    "drawable-xxxhdpi": {
        "surface": (0xFF, 0xFF, 0xFF, 1.0),
        "edge": (0x1C, 0x1C, 0x30, 0x0F / 255),
        # (offset y dp, blur dp, alpha), CSS box-shadow style
        "shadows": [(1, 2, 0x14 / 255), (3, 6, 0x1A / 255)],
    },
    "drawable-night-xxxhdpi": {
        "surface": (0x1C, 0x1C, 0x1E, 1.0),
        "edge": (0xFF, 0xFF, 0xFF, 0x1A / 255),
        "shadows": [(1, 2, 0x66 / 255), (3, 6, 0x4D / 255)],
    },
}


def stadium_distance(x, y, left, right, cy, r):
    """Signed distance (px) to a horizontal stadium: negative inside."""
    cx = min(max(x, left), right)
    return math.hypot(x - cx, y - cy) - r


def render(theme):
    s = SCALE
    w_px = int((2 * (PAD_X + RADIUS) + STRETCH) * s)
    h_px = int((2 * PAD_Y + HEIGHT) * s)
    r = RADIUS * s
    left = (PAD_X + RADIUS) * s
    right = left + STRETCH * s
    cy = (PAD_Y + RADIUS) * s
    sr, sg, sb, sa = theme["surface"]
    er, eg, eb, ea = theme["edge"]
    rows = []
    for j in range(h_px):
        row = []
        y = j + 0.5
        for i in range(w_px):
            x = i + 0.5
            # Shadows: a blurred stadium is close to the normal CDF of the signed distance.
            keep = 1.0
            for dy, blur, alpha in theme["shadows"]:
                sigma = max(blur / 2 * s, 0.5)
                d = stadium_distance(x, y - dy * s, left, right, cy, r)
                a = alpha * 0.5 * math.erfc(d / (sigma * math.sqrt(2)))
                keep *= 1 - a
            shadow = 1 - keep
            # Faded to exactly 0 at the image's border on every side: the launcher never cuts it.
            tx = min(max(min(x, w_px - x) / (PAD_X * s), 0.0), 1.0)
            ty = min(max(min(y, h_px - y) / (PAD_Y * s), 0.0), 1.0)
            t = min(tx, ty)
            shadow *= t * t * (3 - 2 * t)
            # Surface and inside edge, anti-aliased on the pixel.
            d = stadium_distance(x, y, left, right, cy, r)
            cover = min(max(0.5 - d, 0.0), 1.0)
            inner = min(max(0.5 - (d + EDGE * s), 0.0), 1.0)
            ring = (cover - inner) * ea
            # Shadow (black) under the pill, then the surface, then the edge.
            out_a = shadow
            out_c = (0.0, 0.0, 0.0)
            # surface over shadow
            a = cover * sa
            out_c = tuple((c * a + oc * out_a * (1 - a)) for c, oc in zip((sr, sg, sb), out_c))
            out_a = a + out_a * (1 - a)
            out_c = tuple(c / out_a if out_a > 0 else 0 for c in out_c)
            # edge over that
            a = ring
            if a > 0:
                out_c = tuple((c * a + oc * out_a * (1 - a)) for c, oc in zip((er, eg, eb), out_c))
                out_a = a + out_a * (1 - a)
                out_c = tuple(c / out_a if out_a > 0 else 0 for c in out_c)
            row.append((*[int(round(min(max(c, 0), 255))) for c in out_c], int(round(out_a * 255))))
        rows.append(row)
    return rows, w_px, h_px


def nine_patch(rows, w, h):
    """Adds the 1px 9-patch border: stretch = the straight middle (and the middle row), padding = the pill."""
    s = SCALE
    black = (0, 0, 0, 255)
    clear = (0, 0, 0, 0)
    sx0 = int((PAD_X + RADIUS) * s)
    sx1 = sx0 + int(STRETCH * s)
    sy = h // 2
    pad_x = int(PAD_X * s)
    pad_y = int(PAD_Y * s)
    out = []
    top = [clear] + [black if sx0 <= i < sx1 else clear for i in range(w)] + [clear]
    out.append(top)
    for j, row in enumerate(rows):
        lft = black if j == sy else clear
        rgt = black if pad_y <= j < h - pad_y else clear
        out.append([lft] + row + [rgt])
    bottom = [clear] + [black if pad_x <= i < w - pad_x else clear for i in range(w)] + [clear]
    out.append(bottom)
    return out, w + 2, h + 2


def write_png(path, rows, w, h):
    raw = b"".join(b"\x00" + bytes(c for px in row for c in px) for row in rows)

    def chunk(kind, data):
        return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xFFFFFFFF)

    png = b"\x89PNG\r\n\x1a\n" + chunk(b"IHDR", struct.pack(">IIBBBBB", w, h, 8, 6, 0, 0, 0))
    png += chunk(b"IDAT", zlib.compress(raw, 9)) + chunk(b"IEND", b"")
    os.makedirs(os.path.dirname(path), exist_ok=True)
    with open(path, "wb") as f:
        f.write(png)


if __name__ == "__main__":
    res = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..", "app", "src", "main", "res")
    for folder, theme in THEMES.items():
        rows, w, h = render(theme)
        rows, w, h = nine_patch(rows, w, h)
        path = os.path.normpath(os.path.join(res, folder, "widget_pill.9.png"))
        write_png(path, rows, w, h)
        print(path, w, h)
