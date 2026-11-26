"""Generate simple launcher icons for the MeteoScore app (no external image assets needed)."""
from pathlib import Path
from PIL import Image, ImageDraw

ROOT = Path(__file__).resolve().parent.parent
RES = ROOT / "app" / "src" / "main" / "res"
SIZES = {"mdpi": 48, "hdpi": 72, "xhdpi": 96, "xxhdpi": 144, "xxxhdpi": 192}


def draw_icon(size: int, round_icon: bool) -> Image.Image:
    scale = size / 192.0
    img = Image.new("RGBA", (size, size), (0, 0, 0, 0))
    d = ImageDraw.Draw(img)
    if round_icon:
        d.ellipse((0, 0, size - 1, size - 1), fill=(17, 84, 71, 255))
    else:
        d.rounded_rectangle((0, 0, size - 1, size - 1), radius=int(42 * scale),
                            fill=(17, 84, 71, 255))
    # Sun
    cx, cy, r = 96 * scale, 74 * scale, 30 * scale
    d.ellipse((cx - r, cy - r, cx + r, cy + r), fill=(242, 165, 65, 255))
    for angle in range(0, 360, 45):
        import math
        rad = math.radians(angle)
        x1 = cx + math.cos(rad) * 40 * scale
        y1 = cy + math.sin(rad) * 40 * scale
        x2 = cx + math.cos(rad) * 52 * scale
        y2 = cy + math.sin(rad) * 52 * scale
        d.line((x1, y1, x2, y2), fill=(242, 165, 65, 255), width=max(1, int(7 * scale)))
    # Hills
    d.ellipse((-30 * scale, 120 * scale, 120 * scale, 250 * scale), fill=(255, 255, 255, 255))
    d.ellipse((80 * scale, 132 * scale, 230 * scale, 250 * scale), fill=(228, 243, 238, 255))
    return img


for density, size in SIZES.items():
    folder = RES / f"mipmap-{density}"
    folder.mkdir(parents=True, exist_ok=True)
    draw_icon(size, False).save(folder / "ic_launcher.png")
    draw_icon(size, True).save(folder / "ic_launcher_round.png")

print("Icons generated")
