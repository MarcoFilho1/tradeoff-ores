#!/usr/bin/env python3
"""Gera as texturas 16x16 dos minerios (Python 3, so biblioteca padrao).

Porta do algoritmo dos rascunhos aprovados (drawStone, drawOre, drawIngot).
Deterministico: a semente e fixa por minerio. Para um novo minerio (Plano 2),
acrescente uma entrada em ORES.

Uso: python3 tools/gen_textures.py
"""
import os
import struct
import zlib

ROOT = os.path.join(os.path.dirname(os.path.abspath(__file__)), "..")
TEX = os.path.join(ROOT, "src/main/resources/assets/tradeoff_ores/textures")

STONES = {
    "tuff": {"pal": ["#4f5049", "#5f6058", "#6e6f66", "#7f8076"], "w": [2, 4, 4, 2]},
    "stone": {"pal": ["#646464", "#747474", "#848484", "#959595"], "w": [2, 4, 4, 2]},
    "deepslate": {"pal": ["#2c2c31", "#38383d", "#444449", "#515157"], "w": [2, 4, 4, 2], "hstreak": True},
}

ORES = [
    {"id": "celerita", "stone": "tuff", "seed": 1001,
     "pal": ["#7a4100", "#d98c10", "#ffc23d", "#fff1a8"]},
]


def rng(seed):
    """mulberry32, igual ao rascunho."""
    state = [seed & 0xFFFFFFFF]

    def nxt():
        state[0] = (state[0] + 0x6D2B79F5) & 0xFFFFFFFF
        s = state[0]
        t = ((s ^ (s >> 15)) * (1 | s)) & 0xFFFFFFFF
        t = ((t + (((t ^ (t >> 7)) * (61 | t)) & 0xFFFFFFFF)) & 0xFFFFFFFF) ^ t
        return (((t ^ (t >> 14)) & 0xFFFFFFFF)) / 4294967296

    return nxt


def hexrgba(h):
    return (int(h[1:3], 16), int(h[3:5], 16), int(h[5:7], 16), 255)


class Img:
    def __init__(self, w=16, h=16):
        self.w, self.h = w, h
        self.p = [(0, 0, 0, 0)] * (w * h)

    def px(self, x, y, col):
        if 0 <= x < self.w and 0 <= y < self.h:
            self.p[y * self.w + x] = hexrgba(col)

    def save(self, path):
        raw = b"".join(
            b"\x00" + b"".join(bytes(self.p[y * self.w + x]) for x in range(self.w))
            for y in range(self.h))

        def chunk(tag, data):
            c = struct.pack(">I", len(data)) + tag + data
            return c + struct.pack(">I", zlib.crc32(tag + data) & 0xFFFFFFFF)

        png = (b"\x89PNG\r\n\x1a\n"
               + chunk(b"IHDR", struct.pack(">IIBBBBB", self.w, self.h, 8, 6, 0, 0, 0))
               + chunk(b"IDAT", zlib.compress(raw, 9))
               + chunk(b"IEND", b""))
        os.makedirs(os.path.dirname(path), exist_ok=True)
        with open(path, "wb") as f:
            f.write(png)


def pick_w(r, arr, w):
    t = r() * sum(w)
    for i, v in enumerate(arr):
        t -= w[i]
        if t <= 0:
            return v
    return arr[-1]


def shuffle(r, items):
    items = list(items)
    for i in range(len(items) - 1, 0, -1):
        j = int(r() * (i + 1))
        items[i], items[j] = items[j], items[i]
    return items


def draw_stone(img, kind, r):
    s = STONES[kind]
    for y in range(16):
        for x in range(16):
            w = list(s["w"])
            if s.get("hstreak") and y % 4 == 1:
                w = [5, 4, 1, 0]
            img.px(x, y, pick_w(r, s["pal"], w))


def draw_crystals(img, pal, r, centers, shape, count):
    chosen = shuffle(r, centers)[:count]
    for cx, cy in chosen:
        n = 3 + int(r() * 3)
        pts = [(cx + dx, cy + dy) for dx, dy in shuffle(r, shape[:n + 1])[:n]]
        pts = [(x, y) for x, y in pts if 0 <= x < 16 and 0 <= y < 16]
        has = set(pts)
        for x, y in pts:
            if (x + 1, y + 1) not in has and x + 1 < 16 and y + 1 < 16:
                img.px(x + 1, y + 1, pal[0])
        for x, y in pts:
            img.px(x, y, pal[1])
        pts.sort(key=lambda p: p[0] + p[1])
        img.px(pts[0][0], pts[0][1], pal[3])
        if len(pts) > 1:
            img.px(pts[1][0], pts[1][1], pal[2])


def draw_ore(img, pal, r):
    centers = [(3, 3), (11, 2), (7, 7), (13, 10), (3, 12), (9, 13), (1, 7)]
    shape = [(0, 0), (1, 0), (0, 1), (1, 1), (-1, 0), (0, -1), (2, 0), (0, 2)]
    draw_crystals(img, pal, r, centers, shape, 5)


def draw_ingot(img, pal):
    rows = {5: (6, 11), 6: (5, 11), 7: (4, 11), 8: (3, 11), 9: (3, 10), 10: (3, 9)}
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            c = pal[1]
            if y == 5:
                c = pal[3]
            elif x == a:
                c = pal[2]
            elif y >= 9 or x == b:
                c = pal[0]
            img.px(x, y, c)
    img.px(7, 7, pal[2])
    img.px(8, 7, pal[2])


def draw_chunk(img, pal, rows, stone_pal=None, r=None):
    """Pedaco irregular: linhas {y: (x0, x1)} com luz no canto superior esquerdo."""
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            c = pal[1]
            if y == min(rows) or x == a:
                c = pal[2]
            elif y == max(rows) or x == b:
                c = pal[0]
            img.px(x, y, c)
    top = min(rows)
    img.px(rows[top][0] + 1, top, pal[3])


def draw_raw(img, pal, stone, r):
    """Celerita bruta: pedra de tufo em forma de pepita, com cristais ambar."""
    rows = {3: (6, 10), 4: (4, 12), 5: (3, 13), 6: (3, 13), 7: (2, 13),
            8: (2, 13), 9: (3, 13), 10: (3, 12), 11: (4, 11), 12: (6, 10)}
    sp = STONES[stone]["pal"]
    for y, (a, b) in rows.items():
        for x in range(a, b + 1):
            c = pick_w(r, sp, [2, 4, 4, 2])
            if y == 3 or x == a:
                c = sp[3] if r() < 0.7 else sp[2]
            elif y >= 11 or x == b:
                c = sp[0] if r() < 0.7 else sp[1]
            img.px(x, y, c)
    centers = [(5, 5), (9, 4), (7, 8), (11, 8), (5, 10), (9, 10)]
    shape = [(0, 0), (1, 0), (0, 1), (1, 1)]
    for cx, cy in shuffle(r, centers)[:4]:
        pts = [(cx + dx, cy + dy) for dx, dy in shuffle(r, shape)[:3]]
        has = set(pts)
        for x, y in pts:
            if (x + 1, y + 1) not in has:
                img.px(x + 1, y + 1, pal[0])
        for x, y in pts:
            img.px(x, y, pal[1])
        pts.sort(key=lambda p: p[0] + p[1])
        img.px(pts[0][0], pts[0][1], pal[3])
        img.px(pts[1][0], pts[1][1], pal[2])


def draw_fragment(img, pal):
    """Fragmento: ingote pequeno, forma de estilhaco."""
    rows = {5: (7, 9), 6: (6, 10), 7: (5, 10), 8: (5, 10), 9: (6, 10), 10: (7, 9)}
    draw_chunk(img, pal, rows)
    img.px(7, 7, pal[2])


def main():
    for o in ORES:
        oid = o["id"]
        r = rng(o["seed"])
        img = Img()
        draw_stone(img, o["stone"], r)
        draw_ore(img, o["pal"], r)
        img.save(os.path.join(TEX, "block", oid + "_ore.png"))

        img = Img()
        draw_raw(img, o["pal"], o["stone"], rng(o["seed"] + 1))
        img.save(os.path.join(TEX, "item", "raw_" + oid + ".png"))

        img = Img()
        draw_fragment(img, o["pal"])
        img.save(os.path.join(TEX, "item", oid + "_fragment.png"))

        img = Img()
        draw_ingot(img, o["pal"])
        img.save(os.path.join(TEX, "item", oid + "_ingot.png"))
        print("ok", oid)


if __name__ == "__main__":
    main()
