#!/usr/bin/env python3
"""Gera as texturas dos minerios (Python 3, so biblioteca padrao).

Porta do algoritmo dos rascunhos aprovados (drawStone, drawOre, drawIngot) e das
placas incrustadas (PLACAS em .superpowers/brainstorm/*/content/estilos-v8.html):
camada de placas da armadura (64x32, formato humanoid/humanoid_leggings do jogo) e
placa pequena na cabeca das ferramentas fundidas.
Deterministico: a semente e fixa por minerio. Para um novo minerio, acrescente uma entrada em ORES.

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
    # pedra com manchas de musgo (Vitalita): pedra comum + aglomerados verdes
    "mossy": {"pal": ["#646464", "#747474", "#848484", "#959595"], "w": [2, 4, 4, 2],
              "moss": ["#24521f", "#3f8f3a", "#6cc45a"]},
    # bloco de espeleotema (Pluminita): marrom-terroso com veios verticais
    "dripstone": {"pal": ["#6b5240", "#7d6350", "#8f7560", "#a28b75"], "w": [2, 4, 4, 2], "vstreak": True},
    "calcite": {"pal": ["#cdcdc7", "#dadad4", "#e6e6e1", "#f2f2ee"], "w": [2, 4, 4, 2]},
}

ORES = [
    # emblem: simbolo 4x2 no escudo do peito; Celerita = seta para baixo. Letras: X = claro,
    # H/L = brilho, D = escuro. emblem_cols troca as cores (indices da paleta) quando o
    # claro nao aparece bem sobre o miolo do escudo.
    {"id": "celerita", "stone": "tuff", "seed": 1001,
     "pal": ["#7a4100", "#d98c10", "#ffc23d", "#fff1a8"],
     "emblem": ["X..X", ".HX."]},
    {"id": "brasita", "stone": "stone", "seed": 1002,
     "pal": ["#5e0b0b", "#b0231b", "#ec4a30", "#ffb08a"],
     "emblem": [".X.X", "XHHX"]},  # brasa: chama de duas pontas sobre a base acesa
    {"id": "vitalita", "stone": "mossy", "seed": 1003,
     "pal": ["#8a2350", "#e05f97", "#f59cc0", "#ffe0ec"],
     "leaf": ["#24521f", "#3f8f3a", "#6cc45a"],
     "emblem": ["XX.X", ".XX."], "emblem_cols": {"X": 3}},  # coracao com o vinco em cima
    {"id": "pluminita", "stone": "dripstone", "seed": 1004,
     "pal": ["#24527d", "#5aa6e0", "#a8dcff", "#ffffff"],
     "emblem": [".XX.", "X..X"], "emblem_cols": {"X": 3}},  # seta para cima
    {"id": "zefirita", "stone": "calcite", "seed": 1005,
     "pal": ["#0b3f3c", "#e4f7f4", "#ffffff", "#7fe6da"],
     "emblem": ["XXX.", ".XXX"], "emblem_cols": {"X": 3}},  # duas rajadas de vento
    {"id": "umbrita", "stone": "deepslate", "seed": 1006,
     "pal": ["#1a0a30", "#4b1c80", "#8a4fd6", "#e2c8ff"],
     "emblem": [".XX.", "XDXX"], "emblem_cols": {"X": 3, "D": 0}},  # olho com a pupila escura
]

# Variantes so do bloco (sem bruto, lingote nem ferramentas): mesmo minerio sobre outra pedra.
# A semente e a do minerio base, entao os cristais ficam no mesmo lugar, como no ferro de deepslate.
BLOCK_VARIANTS = [
    {"id": "deepslate_brasita", "base": "brasita", "stone": "deepslate"},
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
            self.p[y * self.w + x] = hexrgba(col) if isinstance(col, str) else col

    def get(self, x, y):
        return self.p[y * self.w + x]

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
    if s.get("vstreak"):
        for x in range(16):
            if x % 4 == 1:
                for y in range(16):
                    if r() < 0.7:
                        img.px(x, y, s["pal"][0] if r() < 0.5 else s["pal"][1])
    if s.get("moss"):
        m = s["moss"]
        for _ in range(5):
            cx, cy = int(r() * 16), int(r() * 16)
            for dx, dy in [(0, 0), (1, 0), (0, 1), (-1, 0), (1, 1)]:
                if r() < 0.75:
                    img.px(cx + dx, cy + dy, pick_w(r, m, [2, 4, 2]))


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


# ---------- placas na armadura ----------

# Pixels opacos em iron, diamond e netherite ao mesmo tempo (texturas do jogo 26.1.2,
# entity/equipment/humanoid e humanoid_leggings). A placa so pinta onde as tres bases
# tem pixel, para nunca ficar solta sobre a pele.
MASK_HUMANOID = [
    "........########................................................",
    "........########................................................",
    "........########................................................",
    "........########................................................",
    "........########................................................",
    "........########................................................",
    "........########................................................",
    "........########................................................",
    "################################................................",
    "################################................................",
    "################################................................",
    "#########..##..#################................................",
    "####.......##.......############................................",
    "........................########................................",
    "..........................####..................................",
    "................................................................",
    "........####................................####................",
    "........####................................####................",
    "........####................................####................",
    "........####................................####................",
    "................######....########....##################........",
    "................######....##############################........",
    "................#######..###############################........",
    "................##############################........##........",
    "................##############################........##........",
    "................########################........................",
    "...######.......########################........................",
    "########################################........................",
    "########################################........................",
    "################.....######......######.........................",
    "################......####......................................",
    "################................................................",
]
MASK_LEGGINGS = ["." * 64] * 16 + ["....####" + "." * 56] * 4 + ["#" * 16 + "." * 48] * 7 + [
    "##################....####....##########........................",
    "########################################........................",
] + ["." * 16 + "#" * 24 + "." * 24] * 3

# Caixas do modelo humanoide: (u, v, largura, altura, profundidade). Faces na textura:
# lado direito do jogador (u, v+p), frente (u+p, v+p), lado esquerdo (u+p+l, v+p),
# costas (u+2p+l, v+p), topo (u+p, v). Os membros esquerdos usam a mesma regiao espelhada.
BOX = {"head": (0, 0, 8, 8, 8), "body": (16, 16, 8, 12, 4),
       "arm": (40, 16, 4, 12, 4), "leg": (0, 16, 4, 12, 4)}


class Face:
    """Pinta numa face da caixa com coordenadas locais (0,0 = canto de cima a esquerda,
    vista de fora). mirror espelha na horizontal. Respeita a mascara das bases."""

    def __init__(self, img, mask, box, face, mirror=False):
        u, v, w, h, d = BOX[box]
        self.img, self.mask, self.mirror = img, mask, mirror
        self.ox, self.oy, self.fw, self.fh = {
            "right": (u, v + d, d, h), "front": (u + d, v + d, w, h),
            "left": (u + d + w, v + d, d, h), "back": (u + 2 * d + w, v + d, w, h),
            "top": (u + d, v, w, d)}[face]

    def px(self, x, y, c):
        if not (0 <= x < self.fw and 0 <= y < self.fh):
            return
        if self.mirror:
            x = self.fw - 1 - x
        tx, ty = self.ox + x, self.oy + y
        if self.mask[ty][tx] == "#":
            self.img.px(tx, ty, c)

    def row(self, y, x0, x1, c):
        for x in range(x0, x1 + 1):
            self.px(x, y, c)

    def pts(self, lst, c):
        for x, y in lst:
            self.px(x, y, c)

    def map(self, rows, x0, y0, cols):
        for j, r in enumerate(rows):
            for i, ch in enumerate(r):
                if ch in cols:
                    self.px(x0 + i, y0 + j, cols[ch])


def draw_plates(ore):
    """PLACAS do rascunho aprovado, levado para o formato de armadura do jogo.
    Devolve (camada humanoid, camada humanoid_leggings)."""
    d, m, l, h = ore["pal"]
    hum, leg = Img(64, 32), Img(64, 32)
    F = lambda box, face, mirror=False: Face(hum, MASK_HUMANOID, box, face, mirror)

    # capacete: faixa arredondada na testa com brilho no meio, faixa nos lados e
    # placa de bochecha (desce na metade de tras, onde o capacete do jogo desce).
    f = F("head", "front")
    f.row(0, 1, 6, l); f.row(1, 0, 7, m); f.row(2, 1, 6, d); f.px(3, 1, h); f.px(4, 1, l)
    for face, mirror in (("right", False), ("left", True)):
        f = F("head", face, mirror)
        f.row(0, 0, 7, m); f.row(1, 0, 7, d)
        f.map([".LL.", "LMMM", ".MM."], 1, 2, {"L": l, "M": m}); f.px(2, 3, h)
    f = F("head", "back")
    f.row(0, 0, 7, m); f.row(1, 1, 6, m); f.row(2, 2, 5, d)

    # peitoral: escudo no meio do peito com o simbolo do minerio e cantos nos ombros.
    f = F("body", "front")
    f.map(["MMMMMM", "MLLLLM", "MLLLLM", "MLLLLM", ".MLLM.", "..MM.."], 1, 3, {"M": d, "L": m})
    cols = {"X": l, "L": h, "H": h, "D": d}
    cols.update({k: ore["pal"][i] for k, i in ore.get("emblem_cols", {}).items()})
    f.map(ore["emblem"], 2, 4, cols)
    f.pts([(0, 0), (1, 0), (6, 0), (7, 0), (0, 1), (7, 1)], m)
    f = F("body", "back")
    f.map([".MMMM.", "MLLLLM", ".MLLM.", "..MM.."], 1, 2, {"M": d, "L": m}); f.px(3, 3, l)

    # bracos: ombreiras de 3 a 4 pixels com a borda de baixo arredondada.
    for face in ("right", "front", "left", "back"):
        f = F("arm", face)
        f.row(0, 0, 3, l); f.row(1, 0, 3, m); f.row(2, 0, 3, m)
        f.pts([(1, 3), (2, 3)], m); f.pts([(0, 3), (3, 3)], d)
        if face == "front":
            f.px(1, 1, h)
    f = F("arm", "top")
    for y in range(4):
        f.row(y, 0, 3, m)
    f.px(1, 1, l)

    # botas: biqueira na frente e uma faixa na sola em volta (linhas 8-11 da perna).
    f = F("leg", "front")
    f.row(11, 0, 3, m); f.pts([(1, 10), (2, 10)], m); f.px(1, 11, l)
    for face in ("right", "left", "back"):
        F("leg", face).row(11, 0, 3, m)

    # perneiras: joelheira oval na frente e placas menores nos lados, junto do joelho.
    G = lambda face, mirror=False: Face(leg, MASK_LEGGINGS, "leg", face, mirror)
    f = G("front")
    f.map([".MM.", "MLLM", "MLLM", ".MM."], 0, 2, {"M": m, "L": l}); f.px(1, 3, h)
    G("right").map([".M.", "MLM", ".M."], 1, 2, {"M": m, "L": l})
    G("left").map([".M.", "MLM", ".M."], 0, 2, {"M": m, "L": l})
    return hum, leg


# ---------- placa nas ferramentas ----------

# Canto de cima a esquerda da placa 2x2 na cabeca de cada ferramenta (o desenho das
# bases ferro, diamante e netherite e o mesmo). As posicoes foram escolhidas para a
# sombra, na linha de baixo, cair sobre pixel da ferramenta nas tres bases.
# Enxada: a faixa fica no encontro da cabeca com o cabo e nao leva a linha escura
# (sobre a lamina, ela parecia um buraco; ver commit f906c62).
TOOL_PLATE = {"pickaxe": (8, 2), "axe": (8, 3), "shovel": (11, 3), "hoe": (11, 3), "sword": (4, 8)}
NO_SHADE = {"hoe"}
# Preto com 22% de opacidade, igual a sombra das placas do rascunho. So nas ferramentas:
# a camada da armadura usa render cortado (sem meia transparencia), entao fica sem sombra.
SHADE = (0, 0, 0, 56)


def draw_tool_plate(ore, tool):
    d, m, l, h = ore["pal"]
    img = Img()
    x, y = TOOL_PLATE[tool]
    if tool not in NO_SHADE:
        img.px(x, y + 2, SHADE); img.px(x + 1, y + 2, SHADE)
    img.px(x, y, l); img.px(x + 1, y, h)
    img.px(x, y + 1, m); img.px(x + 1, y + 1, d)
    return img


def main():
    for o in ORES:
        oid = o["id"]
        r = rng(o["seed"])
        img = Img()
        draw_stone(img, o["stone"], r)
        draw_ore(img, o["pal"], r)
        if o.get("leaf"):
            for (lx, ly), c in zip([(1, 1), (14, 4), (5, 10), (12, 14), (9, 0)], shuffle(r, o["leaf"] + o["leaf"])):
                img.px(lx, ly, c)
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

        hum, leg = draw_plates(o)
        hum.save(os.path.join(TEX, "entity", "equipment", "humanoid", "plates_" + oid + ".png"))
        leg.save(os.path.join(TEX, "entity", "equipment", "humanoid_leggings", "plates_" + oid + ".png"))
        for tool in TOOL_PLATE:
            draw_tool_plate(o, tool).save(os.path.join(TEX, "item", "overlay", oid + "_" + tool + ".png"))
        print("ok", oid)

    by_id = {o["id"]: o for o in ORES}
    for v in BLOCK_VARIANTS:
        base = by_id[v["base"]]
        r = rng(base["seed"])
        img = Img()
        draw_stone(img, v["stone"], r)
        draw_ore(img, base["pal"], r)
        img.save(os.path.join(TEX, "block", v["id"] + "_ore.png"))
        print("ok", v["id"])


if __name__ == "__main__":
    main()
