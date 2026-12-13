#!/usr/bin/env python3
"""Аватарки для Telegram-бота и почты Кинга: конверт и пузырь чата с короной."""
import os
from PIL import Image, ImageDraw, ImageFilter, ImageOps

HERE = os.path.dirname(os.path.abspath(__file__))
OUT = os.path.join(HERE, "avatars")
S = 2048
SERIF = os.path.join(os.path.dirname(os.path.dirname(HERE)), "app", "assets", "fonts", "PlayfairDisplay.ttf")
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


def crown_points(cx, cy, w, h):
    x0, x1 = cx - w / 2, cx + w / 2
    base_y = cy + h * 0.34
    top_y = cy - h * 0.5
    mid = cy - h * 0.02
    return [
        (x0, base_y - h * 0.22),
        (x0 + w * 0.10, top_y),
        (cx - w * 0.22, mid - h * 0.06),
        (cx, top_y - h * 0.16),
        (cx + w * 0.22, mid - h * 0.06),
        (x1 - w * 0.10, top_y),
        (x1, base_y - h * 0.22),
    ], x0, x1, base_y, h


def draw_crown(mask_draw, cx, cy, w, h, fill):
    pts, x0, x1, base_y, hh = crown_points(cx, cy, w, h)
    mask_draw.polygon(pts, fill=fill)
    mask_draw.rounded_rectangle([x0, base_y - hh * 0.16, x1, base_y + hh * 0.18],
                                radius=hh * 0.10, fill=fill)


def ring(img, alpha=80):
    d = ImageDraw.Draw(img)
    r = S * 0.47
    d.ellipse([S / 2 - r, S / 2 - r, S / 2 + r, S / 2 + r],
              outline=(224, 175, 104, alpha), width=6)


def finish(img, name):
    ring(img)
    img.convert("RGB").resize((1024, 1024), Image.LANCZOS).save(os.path.join(OUT, name))
    print("готово:", name)


def bot_avatar():
    img = bg()
    # тень пузыря
    sh = Image.new("RGBA", (S, S), (0, 0, 0, 0))
    sd = ImageDraw.Draw(sh)
    sd.rounded_rectangle([S * 0.18 + 12, S * 0.20 + 20, S * 0.82 + 12, S * 0.70 + 20],
                         radius=S * 0.12, fill=(0, 0, 0, 170))
    sd.polygon([(S * 0.28 + 12, S * 0.68 + 20), (S * 0.28 + 12, S * 0.83 + 20),
                (S * 0.43 + 12, S * 0.68 + 20)], fill=(0, 0, 0, 170))
    img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(26)))

    mask = Image.new("L", (S, S), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle([S * 0.18, S * 0.20, S * 0.82, S * 0.70], radius=S * 0.12, fill=255)
    md.polygon([(S * 0.28, S * 0.68), (S * 0.28, S * 0.83), (S * 0.43, S * 0.68)], fill=255)
    # корона вырезается из пузыря
    draw_crown(md, S * 0.5, S * 0.45, S * 0.30, S * 0.21, 0)
    img.paste(gold_gradient(S), (0, 0), mask)
    finish(img, "bot-chat.png")


def mail_avatar():
    img = bg()
    d = ImageDraw.Draw(img)
    grad = gold_gradient(S)

    # конверт: заливка с вырезанным клапаном
    mask = Image.new("L", (S, S), 0)
    md = ImageDraw.Draw(mask)
    md.rounded_rectangle([S * 0.15, S * 0.28, S * 0.85, S * 0.74], radius=S * 0.06, fill=255)
    img.paste(grad, (0, 0), mask)

    # линии клапана тёмные
    d.line([(S * 0.15, S * 0.28), (S * 0.5, S * 0.56), (S * 0.85, S * 0.28)],
           fill=(24, 22, 32, 255), width=26, joint="curve")

    # печать с короной
    seal = Image.new("L", (S, S), 0)
    sd = ImageDraw.Draw(seal)
    sd.ellipse([S * 0.40, S * 0.46, S * 0.60, S * 0.66], fill=255)
    img.paste(grad, (0, 0), seal)
    seal_d = ImageDraw.Draw(img)
    seal_d.ellipse([S * 0.40, S * 0.46, S * 0.60, S * 0.66],
                   outline=(150, 96, 38, 160), width=6)
    draw_crown(seal_d, S * 0.5, S * 0.565, S * 0.11, S * 0.075, (24, 22, 32, 255))
    finish(img, "mail-envelope.png")


if __name__ == "__main__":
    os.makedirs(OUT, exist_ok=True)
    bot_avatar()
    mail_avatar()
