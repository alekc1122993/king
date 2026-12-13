#!/usr/bin/env python3
"""Аватарки Кинга для Telegram/VK/GitHub. Круглая безопасная зона, тёмный фон, золото."""
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter, ImageOps

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
OUT = os.path.join(HERE, "avatars")
S = 2048  # рисуем крупно, потом уменьшаем
SERIF = os.path.join(ROOT, "app", "assets", "fonts", "PlayfairDisplay.ttf")
GOLD_LIGHT = (244, 208, 150)
GOLD_DARK = (201, 138, 62)
DARK = (18, 18, 26)


def bg():
    radial = Image.radial_gradient("L").resize((S, S))
    img = ImageOps.colorize(radial, (40, 36, 62), DARK).convert("RGB")
    glow = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    d = ImageDraw.Draw(glow)
    d.ellipse([S * 0.18, S * 0.18, S * 0.82, S * 0.82], fill=(224, 175, 104, 46))
    img = img.convert("RGBA")
    img.alpha_composite(glow.filter(ImageFilter.GaussianBlur(220)))
    return img


def gold_gradient(size):
    grad = Image.new("L", (1, size))
    for y in range(size):
        t = y / max(1, size - 1)
        grad.putpixel((0, y), round(255 * (1 - t)))
    grad = grad.resize((size, size), Image.LANCZOS)
    return ImageOps.colorize(grad, GOLD_LIGHT, GOLD_DARK)


def crown(draw_img, cx, cy, w, h, shadow=True):
    """Корона: три зубца и основание. cx, cy — центр основания."""
    x0, x1 = cx - w / 2, cx + w / 2
    base_y = cy + h * 0.34
    top_y = cy - h * 0.5
    mid = cy - h * 0.02
    pts = [
        (x0, base_y - h * 0.22),
        (x0 + w * 0.10, top_y),
        (cx - w * 0.22, mid - h * 0.06),
        (cx, top_y - h * 0.16),
        (cx + w * 0.22, mid - h * 0.06),
        (x1 - w * 0.10, top_y),
        (x1, base_y - h * 0.22),
    ]
    if shadow:
        sh = Image.new("RGBA", draw_img.size, (0, 0, 0, 0))
        sd = ImageDraw.Draw(sh)
        sd.polygon([(x + 10, y + 18) for x, y in pts], fill=(0, 0, 0, 150))
        sd.rounded_rectangle([x0 + 10, base_y - h * 0.16 + 18, x1 + 10, base_y + h * 0.18 + 18],
                             radius=h * 0.10, fill=(0, 0, 0, 150))
        draw_img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(28)))

    mask = Image.new("L", draw_img.size, 0)
    md = ImageDraw.Draw(mask)
    md.polygon(pts, fill=255)
    md.rounded_rectangle([x0, base_y - h * 0.16, x1, base_y + h * 0.18],
                         radius=h * 0.10, fill=255)
    grad = gold_gradient(draw_img.size[1])
    draw_img.paste(grad, (0, 0), mask)

    d = ImageDraw.Draw(draw_img)
    d.rounded_rectangle([x0, base_y - h * 0.16, x1, base_y + h * 0.18],
                        radius=h * 0.10, outline=(150, 96, 38, 120), width=4)


def ring(img, alpha=90):
    d = ImageDraw.Draw(img)
    r = S * 0.455
    d.ellipse([S / 2 - r, S / 2 - r, S / 2 + r, S / 2 + r],
              outline=(224, 175, 104, alpha), width=7)


def text_center(img, text, font, y, fill):
    d = ImageDraw.Draw(img)
    # разреженные буквы
    widths = [d.textlength(c, font=font) for c in text]
    gap = font.size * 0.12
    total = sum(widths) + gap * (len(text) - 1)
    x = (S - total) / 2
    for c, w in zip(text, widths):
        d.text((x, y), c, font=font, fill=fill)
        x += w + gap


def avatar_crown(with_text=True):
    img = bg()
    ring(img)
    crown(img, S / 2, S * 0.50, S * 0.50, S * 0.34)
    if with_text:
        f = ImageFont.truetype(SERIF, 120)
        text_center(img, "КИНГ", f, S * 0.72, GOLD_LIGHT + (255,))
    return img.convert("RGB").resize((1024, 1024), Image.LANCZOS)


def avatar_k():
    img = bg()
    ring(img)
    f = ImageFont.truetype(SERIF, 900)
    d = ImageDraw.Draw(img)
    box = d.textbbox((0, 0), "К", font=f)
    w, h = box[2] - box[0], box[3] - box[1]
    x = (S - w) / 2 - box[0]
    y = (S - h) / 2 - box[1] + 20
    mask = Image.new("L", (S, S), 0)
    ImageDraw.Draw(mask).text((x, y), "К", font=f, fill=255)
    img.paste(gold_gradient(S), (0, 0), mask)
    crown(img, S / 2, S * 0.20, S * 0.22, S * 0.15, shadow=False)
    return img.convert("RGB").resize((1024, 1024), Image.LANCZOS)


def avatar_icon():
    img = bg()
    ring(img)
    ic = Image.open(os.path.join(ROOT, "icon512.png")).convert("RGB")
    size = int(S * 0.62)
    ic = ic.resize((size, size), Image.LANCZOS)
    mask = Image.new("L", (size, size), 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, size, size], radius=int(size * 0.22), fill=255)
    x = (S - size) // 2
    img.paste(ic, (x, x + int(S * 0.02)), mask)
    return img.convert("RGB").resize((1024, 1024), Image.LANCZOS)


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    avatar_crown(True).save(os.path.join(OUT, "avatar-crown-text.png"))
    avatar_crown(False).save(os.path.join(OUT, "avatar-crown.png"))
    avatar_k().save(os.path.join(OUT, "avatar-k.png"))
    avatar_icon().save(os.path.join(OUT, "avatar-icon.png"))
    print("готово:", OUT)
