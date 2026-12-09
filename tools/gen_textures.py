"""Generates the reticulated python entity textures (128x128, layout matches ReticModel.java).
Run from anywhere:  python tools/gen_textures.py   (needs: pip install pillow)
The GitHub workflow runs this automatically before the Gradle build."""
import os
import random
from pathlib import Path
from PIL import Image

OUT = Path(__file__).resolve().parent.parent / "src/main/resources/assets/reticmod/textures/entity/reticulated_python"
OUT.mkdir(parents=True, exist_ok=True)
for f in OUT.glob("*.png"):
    f.unlink()

W = [4, 5, 6, 7, 8, 8, 8, 8, 8, 8, 8, 8, 8, 8, 7, 7, 6, 6, 5, 4, 4, 3, 3, 2, 2, 2]
H = [3, 4, 5, 6, 7, 7, 7, 7, 7, 7, 7, 7, 7, 7, 6, 6, 5, 5, 4, 4, 3, 3, 2, 2, 2, 2]
SEGS = len(W)
SEG_LEN = 4

# name: (base, dark, light, style)
PAL = {
    "normal":          ((128, 100, 56), (48, 36, 24), (206, 172, 104), None),
    "tiger":           ((150, 106, 48), (34, 24, 16), (208, 158, 72), "tiger"),
    "albino":          ((236, 208, 104), (160, 96, 184), (255, 242, 190), None),
    "golden_child":    ((200, 152, 56), (96, 58, 16), (244, 214, 120), None),
    "super_tiger":     ((176, 120, 38), (18, 12, 8), (220, 170, 70), "tiger"),
    "platinum":        ((176, 176, 182), (78, 80, 92), (232, 232, 238), None),
    "anthrax":         ((52, 46, 42), (14, 12, 12), (120, 108, 96), None),
    "sunfire":         ((214, 108, 40), (120, 40, 14), (250, 190, 90), None),
    "motley":          ((140, 108, 62), (52, 38, 24), (214, 180, 112), "motley"),
    "lavender_albino": ((226, 214, 236), (170, 130, 206), (250, 246, 255), None),
    "jaguar":          ((138, 134, 122), (30, 28, 26), (200, 194, 176), "jaguar"),
}
PATTERNS = ["normal", "pied", "kalatoa"]
WHITE = (242, 240, 232)


def faces(u0, v0, w, h, d):
    return {"top": (u0 + d, v0, w, d), "bottom": (u0 + d + w, v0, w, d),
            "right": (u0, v0 + d, d, h), "front": (u0 + d, v0 + d, w, h),
            "left": (u0 + d + w, v0 + d, d, h), "back": (u0 + 2 * d + w, v0 + d, w, h)}


def clamp(v):
    return max(0, min(255, int(v)))


def jit(c, r):
    n = r.randint(-6, 6)
    return (clamp(c[0] + n), clamp(c[1] + n), clamp(c[2] + n), 255)


def darken(c, f):
    return tuple(int(v * f) for v in c)


def paint_segment(im, i, pal, pattern, r):
    base, dark, light, style = pal
    kal = pattern == "kalatoa"
    pied = pattern == "pied"
    if kal:
        base = darken(base, 0.72)
        light = (clamp(light[0] - 14), light[1], clamp(light[2] + 24))   # faint blue sheen
    belly = tuple(clamp(v + 28) for v in light)
    w, h, d = W[i], H[i], SEG_LEN
    u0, v0 = (i % 5) * 24, 20 + (i // 5) * 12
    for face, (fx, fy, fw, fh) in faces(u0, v0, w, h, d).items():
        for x in range(fw):
            for y in range(fh):
                c = base
                # position along the body, measured from the front of the snake (px)
                if face == "top":
                    B = i * d + (d - 1 - y)
                elif face == "right":
                    B = i * d + (d - 1 - x)
                elif face == "left":
                    B = i * d + x
                else:
                    B = i * d + 1
                t = B % 12
                if face == "bottom":
                    c = belly
                elif face == "top":
                    dx = abs(x - (w - 1) / 2) / (w / 2)
                    dt = abs(t - 5.5) / 6.0
                    dia = dx + dt
                    if style == "motley":
                        if abs(x - (w - 1) / 2) < 0.6:
                            c = dark
                    elif style == "jaguar":
                        if (B * 2 + x * 3) % 7 == 0:
                            c = dark
                    else:
                        if dia <= 0.95: c = dark
                        if dia <= 0.40: c = light
                        if kal and 0.95 < dia <= 1.2: c = light       # ringed diamonds
                    if style == "tiger" and B % 3 == 0 and dia > 0.4:
                        c = dark
                    if pied and (i in (5, 6, 11, 12, 18)) and x < w / 2:
                        c = WHITE
                elif face in ("left", "right"):
                    ny = y / max(1, fh - 1)
                    if ny >= 0.8:
                        c = belly
                    elif style == "motley":
                        if ny < 0.15: c = dark
                    elif style == "jaguar":
                        if (B * 3 + y * 5) % 7 == 0: c = dark
                    else:
                        if ny <= 0.55 * (1 - abs(t - 5.5) / 4.5) and abs(t - 5.5) < 4.5: c = dark
                        if (t < 2 or t > 9) and 0.35 <= ny <= 0.62: c = light
                        if kal and (B * 3 + y * 2) % 5 == 0 and 0.15 < ny < 0.8: c = light
                    if style == "tiger" and B % 3 == 0 and ny < 0.8:
                        c = dark
                    if pied and ny >= 0.55:
                        c = WHITE
                else:  # front / back
                    if y >= fh - 2:
                        c = belly
                if pied and i >= SEGS - 4:
                    c = WHITE
                im.putpixel((fx + x, fy + y), jit(c, r))


def paint_head(im, pal, pattern, r):
    base, dark, light, style = pal
    if pattern == "kalatoa":
        base = darken(base, 0.72)
    belly = tuple(clamp(v + 28) for v in light)
    # skull: 6x4x6 at (0,0)
    F = faces(0, 0, 6, 4, 6)
    for face, (fx, fy, fw, fh) in F.items():
        for x in range(fw):
            for y in range(fh):
                c = base
                if face == "bottom":
                    c = belly
                elif face == "top":
                    if abs(abs(x - 2.5) - (5 - y) * 0.45) < 0.65: c = dark      # arrow points to the snout
                elif y == fh - 1:
                    c = belly
                im.putpixel((fx + x, fy + y), jit(c, r))
    rx, ry, _, _ = F["right"]; lx, ly, _, _ = F["left"]
    im.putpixel((rx + 4, ry + 1), (10, 10, 10, 255)); im.putpixel((rx + 3, ry + 1), (230, 190, 40, 255))
    im.putpixel((lx + 1, ly + 1), (10, 10, 10, 255)); im.putpixel((lx + 2, ly + 1), (230, 190, 40, 255))
    for x in range(6):
        im.putpixel((rx + x, ry + 3), dark + (255,)); im.putpixel((lx + x, ly + 3), dark + (255,))
    # snout: 4x3x3 at (0,12)
    S = faces(0, 12, 4, 3, 3)
    for face, (fx, fy, fw, fh) in S.items():
        for x in range(fw):
            for y in range(fh):
                c = belly if (face == "bottom" or y == fh - 1) else base
                if face == "front" and y == 1 and x in (0, 3):
                    c = dark                                                       # nostrils
                im.putpixel((fx + x, fy + y), jit(c, r))
    # tongue: 1x1x4 at (16,12) -> 10x5 block
    for x in range(10):
        for y in range(5):
            im.putpixel((16 + x, 12 + y), (200, 40, 70, 255))


for pattern in PATTERNS:
    for cname, pal in PAL.items():
        r = random.Random(sum(map(ord, pattern + cname)))
        im = Image.new("RGBA", (128, 128), (0, 0, 0, 0))
        paint_head(im, pal, pattern, r)
        for i in range(SEGS):
            paint_segment(im, i, pal, pattern, r)
        im.save(OUT / f"{pattern}_{cname}.png")
print(len(list(OUT.glob("*.png"))), "textures written to", OUT)
