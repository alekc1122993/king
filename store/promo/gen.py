#!/usr/bin/env python3
"""Промо-картинки Кинга: квадрат для поста, вертикаль для историй, широкий баннер."""
import os
from PIL import Image, ImageDraw, ImageFont, ImageFilter
import qrcode

HERE = os.path.dirname(os.path.abspath(__file__))
ROOT = os.path.dirname(os.path.dirname(HERE))
SHOT = os.environ.get("KING_SHOT", "/tmp/home2.png")
URL = "https://github.com/alekc1122993/king"

BG1 = (14, 14, 21)
BG2 = (32, 33, 51)
GOLD = (224, 175, 104)
TEXT = (196, 205, 245)
MUTED = (138, 146, 178)
DARK = (16, 16, 24)

SERIF = os.path.join(ROOT, "app", "assets", "fonts", "PlayfairDisplay.ttf")
SANS = "/usr/share/fonts/TTF/DejaVuSans.ttf"
SANS_B = "/usr/share/fonts/TTF/DejaVuSans-Bold.ttf"


def font(path, size):
    try:
        return ImageFont.truetype(path, size)
    except OSError:
        return ImageFont.truetype(SANS, size)


def bg(w, h):
    img = Image.new("RGB", (w, h), BG1)
    d = ImageDraw.Draw(img)
    for y in range(h):
        t = y / max(1, h - 1)
        c = tuple(round(BG1[i] + (BG2[i] - BG1[i]) * t) for i in range(3))
        d.line([(0, y), (w, y)], fill=c)
    return img


def glow(img, cx, cy, rx, ry, color=GOLD, alpha=52, blur=140):
    layer = Image.new("RGBA", img.size, (0, 0, 0, 0))
    d = ImageDraw.Draw(layer)
    d.ellipse([cx - rx, cy - ry, cx + rx, cy + ry], fill=color + (alpha,))
    img.alpha_composite(layer.filter(ImageFilter.GaussianBlur(blur)))


def tracked(d, xy, text, f, fill, spacing):
    x, y = xy
    for ch in text:
        d.text((x, y), ch, font=f, fill=fill)
        x += d.textlength(ch, font=f) + spacing
    return x


def screen_image(width):
    im = Image.open(SHOT).convert("RGB")
    # без строки состояния и панели навигации
    im = im.crop((0, 45, im.width, 1540))
    # следы плавающего окна Telegram на пустом фоне: клонируем соседний фон
    patch = im.crop((560, 398, 650, 486))
    im.paste(patch, (650, 398))
    h = round(width * im.height / im.width)
    im = im.resize((width, h), Image.LANCZOS)
    mask = Image.new("L", im.size, 0)
    ImageDraw.Draw(mask).rounded_rectangle([0, 0, im.width, im.height], radius=26, fill=255)
    return im, mask


def phone(img, x, y, width, shadow=True):
    shot, mask = screen_image(width)
    pad = 13
    r = 46
    pw, ph = width + pad * 2, shot.height + pad * 2
    if shadow:
        sh = Image.new("RGBA", img.size, (0, 0, 0, 0))
        ImageDraw.Draw(sh).rounded_rectangle([x + 6, y + 18, x + pw + 6, y + ph + 18],
                                             radius=r, fill=(0, 0, 0, 170))
        img.alpha_composite(sh.filter(ImageFilter.GaussianBlur(26)))
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([x, y, x + pw, y + ph], radius=r, fill=(6, 6, 11),
                        outline=(44, 48, 68), width=2)
    img.paste(shot, (x + pad, y + pad), mask)
    return pw, ph


def qr(img, x, y, size, color=GOLD):
    q = qrcode.QRCode(border=1, box_size=10)
    q.add_data(URL)
    q.make(fit=True)
    qr_im = q.make_image(fill_color=color, back_color=(17, 18, 27)).convert("RGB")
    qr_im = qr_im.resize((size, size), Image.NEAREST)
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([x - 10, y - 10, x + size + 10, y + size + 10], radius=18,
                        fill=(17, 18, 27), outline=(52, 56, 80), width=1)
    img.paste(qr_im, (x, y))


def pill(img, x, y, w, h, label, f, fill=GOLD, fg=DARK):
    d = ImageDraw.Draw(img)
    d.rounded_rectangle([x, y, x + w, y + h], radius=h // 2, fill=fill)
    tw = d.textlength(label, font=f)
    d.text((x + (w - tw) / 2, y + (h - f.size) / 2 - 2), label, font=f, fill=fg)


def icon(img, x, y, size):
    ic = Image.open(os.path.join(ROOT, "icon512.png")).convert("RGB")
    ic = ic.resize((size, size), Image.LANCZOS)
    img.paste(ic, (x, y))


# ---------- квадрат 1080x1080 ----------
def square():
    w = h = 1080
    img = bg(w, h).convert("RGBA")
    glow(img, 770, 560, 330, 330, alpha=60, blur=150)
    d = ImageDraw.Draw(img)

    icon(img, 66, 62, 88)
    f_title = font(SERIF, 150)
    d.text((60, 138), "КИНГ", font=f_title, fill=GOLD)
    f_tag = font(SANS, 33)
    d.text((66, 330), "браузер без лишнего шума", font=f_tag, fill=TEXT)

    f_bul = font(SANS, 27)
    bullets = [
        "свой поиск и тёмная тема",
        "режет рекламу на сайтах",
        "вкладки, история, закладки",
        "без подписок и слежки",
    ]
    y = 420
    for b in bullets:
        d.ellipse([70, y + 10, 82, y + 22], fill=GOLD)
        d.text((100, y), b, font=f_bul, fill=TEXT)
        y += 48

    f_cta = font(SANS_B, 24)
    pill(img, 66, 640, 300, 62, "Скачать APK", f_cta)
    f_link = font(SANS, 21)
    d.text((66, 720), "github.com/alekc1122993/king", font=f_link, fill=MUTED)
    d.text((66, 754), "Android 5.0+ · бесплатно", font=f_link, fill=MUTED)

    phone(img, 650, 208, 350)
    qr(img, 66, 880, 130)
    return img.convert("RGB")


# ---------- история 1080x1920 ----------
def story():
    w, h = 1080, 1920
    img = bg(w, h).convert("RGBA")
    glow(img, 540, 1130, 380, 430, alpha=55, blur=170)
    d = ImageDraw.Draw(img)

    f_small = font(SANS_B, 25)
    tracked(d, (470, 92), "ANDROID", f_small, GOLD, 6)
    f_title = font(SERIF, 190)
    title = "КИНГ"
    tw = d.textlength(title, font=f_title)
    d.text(((w - tw) / 2, 122), title, font=f_title, fill=GOLD)
    f_tag = font(SANS, 37)
    tag = "браузер без лишнего шума"
    tw = d.textlength(tag, font=f_tag)
    d.text(((w - tw) / 2, 360), tag, font=f_tag, fill=TEXT)

    phone(img, 270, 455, 540)

    f_cta = font(SANS_B, 31)
    pill(img, 340, 1665, 400, 78, "Скачать APK", f_cta)
    f_link = font(SANS, 25)
    link = "github.com/alekc1122993/king"
    tw = d.textlength(link, font=f_link)
    d.text(((w - tw) / 2, 1760), link, font=f_link, fill=MUTED)
    f_small2 = font(SANS, 23)
    s = "бесплатно · без подписок"
    tw = d.textlength(s, font=f_small2)
    d.text(((w - tw) / 2, 1800), s, font=f_small2, fill=MUTED)
    return img.convert("RGB")


# ---------- широкий 1280x720 ----------
def wide():
    w, h = 1280, 720
    img = bg(w, h).convert("RGBA")
    glow(img, 1000, 380, 300, 300, alpha=55, blur=150)
    d = ImageDraw.Draw(img)

    icon(img, 62, 56, 74)
    f_title = font(SERIF, 128)
    d.text((56, 126), "КИНГ", font=f_title, fill=GOLD)
    f_tag = font(SANS, 30)
    d.text((62, 286), "браузер без лишнего шума", font=f_tag, fill=TEXT)

    f_bul = font(SANS, 24)
    bullets = ["свой поиск и тёмная тема",
               "режет рекламу на сайтах",
               "вкладки, история, закладки",
               "без подписок и слежки"]
    y = 352
    for b in bullets:
        d.ellipse([64, y + 9, 74, y + 19], fill=GOLD)
        d.text((90, y), b, font=f_bul, fill=TEXT)
        y += 42

    f_cta = font(SANS_B, 22)
    pill(img, 60, 545, 270, 56, "Скачать APK", f_cta)
    f_link = font(SANS, 19)
    d.text((60, 622), "github.com/alekc1122993/king", font=f_link, fill=MUTED)
    d.text((60, 650), "Android 5.0+ · бесплатно", font=f_link, fill=MUTED)

    phone(img, 910, 60, 290)
    return img.convert("RGB")


if __name__ == "__main__":
    os.makedirs(HERE, exist_ok=True)
    square().save(os.path.join(HERE, "promo-square-1080.png"))
    story().save(os.path.join(HERE, "promo-story-1080x1920.png"))
    wide().save(os.path.join(HERE, "promo-wide-1280x720.png"))
    print("готово")
