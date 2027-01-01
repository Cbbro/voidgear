"""Regenerates the particle and health bar textures. Run from the project root (needs Pillow)."""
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
