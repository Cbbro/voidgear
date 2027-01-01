"""Regenerates the inventory icons, particle and health bar textures. Run from the project root (needs Pillow)."""
import json, os, random
from PIL import Image

ROOT = "src/main/resources/assets/voidgear/textures"
FRAMES = 64
rng = random.Random(263)
COLORS = [(20,70,80),(30,100,100),(45,110,115),(70,85,125),(85,110,165),(45,165,165),(40,190,195),(95,180,150)]
DOTS = [(rng.randrange(16), rng.randrange(16), rng.choice(COLORS), rng.choice([1, 1, 2])) for _ in range(34)]

def portal(frame):
    img = Image.new("RGBA", (16, 16), (5, 10, 20, 255))
    for x, y, c, speed in DOTS:
        img.putpixel((x, (y + frame * speed * 16 // FRAMES) % 16), c + (255,))
    return img

# the inside of the vanilla heart, so the black outline stays visible
FULL = [".........", "..##.##..", ".#######.", ".#######.", ".#######.", "..#####..", "...###...", "....#....", "........."]
HALF = [".........", "..##.....", ".####....", ".####....", ".####....", "..###....", "...##....", "....#....", "........."]

os.makedirs(f"{ROOT}/block", exist_ok=True)
os.makedirs(f"{ROOT}/gui/sprites/hud", exist_ok=True)
portal(0).save(f"{ROOT}/block/void_particle.png")
for name, rows in (("void_heart_full", FULL), ("void_heart_half", HALF)):
    sheet = Image.new("RGBA", (9, 9 * FRAMES))
    for f in range(FRAMES):
        tile = portal(f)
        for y, row in enumerate(rows):
            for x, ch in enumerate(row):
                if ch == "#":
                    sheet.putpixel((x, f * 9 + y), tile.getpixel((x, y)))
    sheet.save(f"{ROOT}/gui/sprites/hud/{name}.png")
    with open(f"{ROOT}/gui/sprites/hud/{name}.png.mcmeta", "w") as fh:
        json.dump({"animation": {"frametime": 2}}, fh)

# Inventory icons. The game caches those, so they need a real animated sprite.
ICON_FRAMES = 128
irng = random.Random(26)
SPECKS = [(irng.randrange(32), irng.randrange(32), irng.choice(COLORS), irng.choice([1, 1, 2]),
           irng.choice([[(0, 0)], [(0, 0), (1, 0)], [(0, 0), (1, 0), (0, 1), (1, 1)]])) for _ in range(46)]

def sky(frame):
    img = Image.new("RGBA", (32, 32), (5, 10, 20, 255))
    for x, y, c, speed, clump in SPECKS:
        oy = round(frame * speed * 32 / ICON_FRAMES)
        for dx, dy in clump:
            img.putpixel(((x + dx) % 32, (y + dy + oy) % 32), c + (255,))
    return img

os.makedirs(f"{ROOT}/item", exist_ok=True)
skies = [sky(f) for f in range(ICON_FRAMES)]
items = "src/main/resources/assets/voidgear/items"
for file in sorted(os.listdir(items)):
    name = file[:-5]
    with open(f"{items}/{file}") as fh:
        model = json.load(fh)["model"]
    if "fallback" not in model or name.endswith("void_block"):
        continue  # a plain block item
    special = model["fallback"]["model"]
    mask = special.get("mask", ["#" * 16] * 16)
    sheet = Image.new("RGBA", (32, 32 * ICON_FRAMES))
    for f, tile in enumerate(skies):
        for y in range(32):
            for x in range(32):
                if mask[y // 2][x // 2] == "#":
                    sheet.putpixel((x, f * 32 + y), tile.getpixel((x, y)))
    sheet.save(f"{ROOT}/item/{name}.png")
    with open(f"{ROOT}/item/{name}.png.mcmeta", "w") as fh:
        json.dump({"animation": {"frametime": 1}}, fh)

# Void Block and its inverted White Void Block
os.makedirs(f"{ROOT}/block", exist_ok=True)
for name, invert in [("void_block", False), ("white_void_block", True)]:
    sheet = Image.new("RGBA", (32, 32 * ICON_FRAMES))
    for f, tile in enumerate(skies):
        if invert:
            r, g, b, a = tile.split()
            gray = tile.convert("L").point(lambda v: max(0, 245 - v))
            tile = Image.merge("RGBA", [gray, gray, gray, a])
        sheet.paste(tile, (0, f * 32))
    sheet.save(f"{ROOT}/block/{name}.png")
    with open(f"{ROOT}/block/{name}.png.mcmeta", "w") as fh:
        json.dump({"animation": {"frametime": 2}}, fh)

# What placed Void Blocks use: one marker colour each, which the terrain shader turns into the portal
Image.new("RGB", (16, 16), (3, 1, 2)).save(f"{ROOT}/block/void_solid.png")
Image.new("RGB", (16, 16), (252, 254, 253)).save(f"{ROOT}/block/white_void_solid.png")
