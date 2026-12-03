"""Builds the wiki images in docs/assets/textures from Minecraft's own textures.

Usage: python3 tools/wiki/make_textures.py <unzipped minecraft client jar> src/main/resources/assets/curiouscurses docs/assets/textures
To add a potion, add its name and color to `potions` below and run it again.
"""
import sys, os
from PIL import Image
import numpy as np

MC, MOD, OUT = sys.argv[1], sys.argv[2], sys.argv[3]
T = os.path.join(MC, "assets/minecraft/textures")
def tex(p): return Image.open(os.path.join(T, p)).convert("RGBA")
def save(im, rel):
    p = os.path.join(OUT, rel); os.makedirs(os.path.dirname(p), exist_ok=True); im.save(p, optimize=True)

def tint(im, rgb):
    a = np.array(im).astype(float)
    for i, c in enumerate(rgb): a[..., i] *= c / 255
    return Image.fromarray(a.clip(0, 255).astype("uint8"))
def hexrgb(h): return ((h >> 16) & 255, (h >> 8) & 255, h & 255)

# Plain items
items = {
    "bone_meal": "item/bone_meal.png", "fermented_spider_eye": "item/fermented_spider_eye.png",
    "feather": "item/feather.png", "nautilus_shell": "item/nautilus_shell.png", "poppy": "block/poppy.png",
    "lead": "item/lead.png", "honey_bottle": "item/honey_bottle.png", "rotten_flesh": "item/rotten_flesh.png",
    "blaze_powder": "item/blaze_powder.png", "redstone": "item/redstone.png", "glowstone_dust": "item/glowstone_dust.png",
    "gunpowder": "item/gunpowder.png", "dragon_breath": "item/dragon_breath.png", "nether_wart": "item/nether_wart.png",
    "glass_bottle": "item/glass_bottle.png", "enchanted_book": "item/enchanted_book.png", "milk_bucket": "item/milk_bucket.png",
    "arrow": "item/arrow.png", "saddle": "item/saddle.png", "diamond_chestplate": "item/diamond_chestplate.png",
}
for k, p in items.items(): save(tex(p), f"item/{k}.png")

# Hay Bale as a small isometric block, like in the inventory
def iso_block(top, side, s=4):
    W, H = 16 * s * 2, 18 * s * 2
    T_, R, B, L = (W / 2, 0), (W, W / 4), (W / 2, W / 2), (0, W / 4)
    d = (0, W / 2 + 2 * s)  # face height
    out = Image.new("RGBA", (W, H))
    def face(img, o, ux, vy, shade):
        # out = o + u*ux/16 + v*vy/16  ->  invert for PIL
        a, b, c, e = ux[0] / 16, vy[0] / 16, ux[1] / 16, vy[1] / 16
        det = a * e - b * c
        ia, ib, ic, ie = e / det, -b / det, -c / det, a / det
        data = (ia, ib, -(ia * o[0] + ib * o[1]), ic, ie, -(ic * o[0] + ie * o[1]))
        f = img.transform((W, H), Image.AFFINE, data, resample=Image.NEAREST)
        f = tint(f, (int(255 * shade),) * 3)
        out.alpha_composite(f)
    sub = lambda p, q: (p[0] - q[0], p[1] - q[1])
    face(side, L, sub(B, L), d, 0.8)
    face(side, B, sub(R, B), d, 0.6)
    face(top, T_, sub(R, T_), sub(L, T_), 1.0)
    out = out.crop(out.getbbox())
    sq = Image.new("RGBA", (max(out.size),) * 2)
    sq.paste(out, ((sq.width - out.width) // 2, (sq.height - out.height) // 2))
    return sq
save(iso_block(tex("block/hay_block_top.png"), tex("block/hay_block_side.png")), "item/hay_block.png")

# Potions: base bottle + tinted overlay
DEFAULT = 0x385DC6  # potions without effects (water, awkward)
potions = {"water": DEFAULT, "awkward": DEFAULT, "giantism": 0x6B8E23, "diminution": 0xB57EDC, "avian": 0xD9D2C0,
           "deep": 0x1F8A8A, "pacifism": 0xF4A6C1, "mount": 0x8B5A2B, "pet": 0xC9A36B, "allure": 0xF28CB8, "stench": 0x7D8B3A}
overlay = tex("item/potion_overlay.png")
for name, col in potions.items():
    for kind in ("potion", "splash_potion", "lingering_potion"):
        im = tint(overlay, hexrgb(col)); im.alpha_composite(tex(f"item/{kind}.png"))
        save(im, f"potion/{kind}_{name}.png")
    arrow = tex("item/tipped_arrow_base.png"); arrow.alpha_composite(tint(tex("item/tipped_arrow_head.png"), hexrgb(col)))
    save(arrow, f"potion/tipped_arrow_{name}.png")

# Effect icons: the same textures the mod's atlas uses
effects = {"mount": "item/saddle.png", "deep": "item/nautilus_shell.png", "pacifism": "block/poppy.png", "avian": "item/feather.png",
           "pet": "item/lead.png", "allure": "particle/heart.png", "stench": "item/rotten_flesh.png"}
for k, p in effects.items(): save(tex(p), f"effect/{k}.png")
for k in ("giantism", "diminution"):
    save(Image.open(os.path.join(MOD, f"textures/mob_effect/{k}.png")).convert("RGBA"), f"effect/{k}.png")

# Brewing stand: top part of the GUI plus its bottom border, and the animated sprites
g = tex("gui/container/brewing_stand.png").crop((0, 0, 176, 166))
gui = Image.new("RGBA", (176, 82)); gui.paste(g.crop((0, 0, 176, 78)), (0, 0)); gui.paste(g.crop((0, 162, 176, 166)), (0, 78))
save(gui, "gui/brewing_stand.png")
for s in ("bubbles", "brew_progress", "fuel_length"):
    save(tex(f"gui/sprites/container/brewing_stand/{s}.png"), f"gui/{s}.png")
save(Image.open(os.path.join(MOD, "icon.png")).convert("RGBA"), "logo.png")
print("done")