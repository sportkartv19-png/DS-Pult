"""Генератор текстур мода. Запуск: python3 tools/make_textures.py"""
import math
import os
from PIL import Image, ImageDraw, ImageFilter

OUT = os.path.join(os.path.dirname(__file__), "..", "src/main/resources/assets/dspult/textures/blocks")
os.makedirs(OUT, exist_ok=True)

S = 4          # суперсэмплинг
N = 64         # размер текстуры блока


def hexc(h, a=255):
    h = h.lstrip("#")
    return (int(h[0:2], 16), int(h[2:4], 16), int(h[4:6], 16), a)


def lerp(a, b, t):
    return tuple(int(a[i] + (b[i] - a[i]) * t) for i in range(len(a)))


def vgrad(size, top, bottom):
    w, h = size
    img = Image.new("RGB", size)
    d = ImageDraw.Draw(img)
    for y in range(h):
        d.line([(0, y), (w, y)], fill=lerp(top[:3], bottom[:3], y / max(1, h - 1)))
    return img


def save(img, name, size=N):
    img = img.resize((size, size), Image.LANCZOS)
    img.convert("RGBA").save(os.path.join(OUT, name + ".png"))


def steel(n=N):
    """Тёмный металлический корпус с фаской и заклёпками (в суперсэмплированном размере)."""
    sz = n * S
    img = vgrad((sz, sz), hexc("#313844"), hexc("#222831"))
    d = ImageDraw.Draw(img)
    b = 2 * S
    d.rectangle([0, 0, sz - 1, sz - 1], outline=hexc("#0f1217"), width=b)
    d.rectangle([b, b, sz - 1 - b, sz - 1 - b], outline=hexc("#4a5463"), width=S)
    d.rectangle([sz - 1 - b - S, b, sz - 1 - b, sz - 1 - b], outline=hexc("#171b22"), width=S)
    for cx, cy in [(6, 6), (n - 7, 6), (6, n - 7), (n - 7, n - 7)]:
        x, y, r = cx * S, cy * S, int(1.6 * S)
        d.ellipse([x - r, y - r, x + r, y + r], fill=hexc("#5b6676"), outline=hexc("#12161c"))
        d.ellipse([x - r // 2, y - r // 2 - 1, x, y - 1], fill=hexc("#8d99ab"))
    return img


def recess(d, n, accent, glow):
    """Утопленная панель с цветной окантовкой."""
    x0, y0, x1, y1 = 11 * S, 11 * S, (n - 11) * S, (n - 11) * S
    d.rectangle([x0, y0, x1, y1], fill=hexc("#0c1016"))
    d.rectangle([x0, y0, x1, y1], outline=accent, width=S)
    if glow:
        d.rectangle([x0 - S, y0 - S, x1 + S, y1 + S], outline=accent[:3] + (110,), width=S)
    return x0, y0, x1, y1


def arcs(d, cx, cy, accent, widths, start, end, radii):
    for r, w in zip(radii, widths):
        d.arc([cx - r, cy - r, cx + r, cy + r], start, end, fill=accent, width=w)


def transmitter_side(on):
    n = N
    accent = hexc("#ffb347") if on else hexc("#d9822b")
    img = steel()
    d = ImageDraw.Draw(img, "RGBA")
    x0, y0, x1, y1 = recess(d, n, accent, on)
    cx, cy = n * S // 2, (y0 + y1) // 2 + 4 * S
    # антенна
    d.line([(cx, cy + 12 * S), (cx, cy - 6 * S)], fill=accent, width=2 * S)
    d.polygon([(cx - 6 * S, cy + 14 * S), (cx + 6 * S, cy + 14 * S), (cx, cy + 6 * S)], fill=accent)
    r = int(2.4 * S)
    d.ellipse([cx - r, cy - 8 * S - r, cx + r, cy - 8 * S + r], fill=hexc("#fff4d6") if on else accent)
    # волны излучения
    wcol = accent if on else accent[:3] + (190,)
    arcs(d, cx, cy - 8 * S, wcol, [S, S, S], 300, 60, [7 * S, 11 * S, 15 * S])
    arcs(d, cx, cy - 8 * S, wcol, [S, S, S], 120, 240, [7 * S, 11 * S, 15 * S])
    # светодиод
    lx, ly = x1 - 5 * S, y0 + 5 * S
    d.ellipse([lx - 2 * S, ly - 2 * S, lx + 2 * S, ly + 2 * S], fill=hexc("#ffe08a") if on else hexc("#4a3a22"))
    return img


def receiver_side(on):
    n = N
    accent = hexc("#5be3ff") if on else hexc("#2aa6c4")
    img = steel()
    d = ImageDraw.Draw(img, "RGBA")
    x0, y0, x1, y1 = recess(d, n, accent, on)
    cx, cy = n * S // 2, (y0 + y1) // 2 - 3 * S
    # тарелка-приёмник
    d.pieslice([cx - 11 * S, cy - 8 * S, cx + 11 * S, cy + 14 * S], 0, 180, fill=accent)
    d.pieslice([cx - 8 * S, cy - 6 * S, cx + 8 * S, cy + 10 * S], 0, 180, fill=hexc("#0c1016"))
    d.line([(cx, cy + 3 * S), (cx, cy + 14 * S)], fill=accent, width=2 * S)
    d.line([(cx - 6 * S, cy + 14 * S), (cx + 6 * S, cy + 14 * S)], fill=accent, width=2 * S)
    r = int(2 * S)
    d.ellipse([cx - r, cy - 2 * S - r, cx + r, cy - 2 * S + r], fill=hexc("#e8fbff") if on else accent)
    # входящие волны
    wcol = accent if on else accent[:3] + (190,)
    arcs(d, cx + 10 * S, cy - 11 * S, wcol, [S, S], 120, 190, [6 * S, 10 * S])
    # светодиод
    lx, ly = x1 - 5 * S, y0 + 5 * S
    d.ellipse([lx - 2 * S, ly - 2 * S, lx + 2 * S, ly + 2 * S], fill=hexc("#c8f6ff") if on else hexc("#173540"))
    return img


def top_plate(accent, on, kind):
    n = N
    img = steel()
    d = ImageDraw.Draw(img, "RGBA")
    # вентиляционные прорези
    for i in range(5):
        y = (14 + i * 8) * S
        d.rectangle([14 * S, y, (n - 14) * S, y + 3 * S], fill=hexc("#0b0e13"))
        d.line([(14 * S, y + 3 * S), ((n - 14) * S, y + 3 * S)], fill=hexc("#434d5b"), width=1)
    cx = n * S // 2
    cy = n * S // 2
    r = 6 * S
    d.ellipse([cx - r, cy - r, cx + r, cy + r], fill=hexc("#10141a"), outline=accent, width=S)
    ir = 3 * S
    d.ellipse([cx - ir, cy - ir, cx + ir, cy + ir], fill=accent if on else accent[:3] + (150,))
    return img


def machine_bottom():
    img = steel()
    d = ImageDraw.Draw(img, "RGBA")
    d.rectangle([12 * S, 12 * S, (N - 12) * S, (N - 12) * S], outline=hexc("#12161c"), width=S)
    return img


def monitor_body():
    n = 32
    sz = n * S
    img = vgrad((sz, sz), hexc("#2b313b"), hexc("#1b2028"))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, sz - 1, sz - 1], outline=hexc("#0e1115"), width=S)
    d.rectangle([S, S, sz - 1 - S, sz - 1 - S], outline=hexc("#3d4654"), width=1)
    return img


def monitor_stand():
    n = 32
    sz = n * S
    img = vgrad((sz, sz), hexc("#5a6475"), hexc("#3a4150"))
    d = ImageDraw.Draw(img)
    d.rectangle([0, 0, sz - 1, sz - 1], outline=hexc("#1c2028"), width=S)
    d.line([(S, S), (sz - S, S)], fill=hexc("#8896ab"), width=S)
    return img


def monitor_screen(on):
    """Рисуем в пропорции 14:10 (передняя грань экрана), потом растягиваем в квадрат."""
    W, H = 280 * 2, 200 * 2
    img = Image.new("RGB", (W, H), hexc("#0e1115")[:3])
    d = ImageDraw.Draw(img, "RGBA")
    d.rectangle([0, 0, W - 1, H - 1], outline=hexc("#2f3641"), width=4)
    # экран
    m = 26
    sx0, sy0, sx1, sy1 = m, m, W - m, H - m - 16
    bg = vgrad((sx1 - sx0, sy1 - sy0), hexc("#0c1a2e") if on else hexc("#0a0f16"),
               hexc("#060c16") if on else hexc("#05080d"))
    img.paste(bg, (sx0, sy0))
    d.rectangle([sx0 - 3, sy0 - 3, sx1 + 3, sy1 + 3], outline=hexc("#05070a"), width=3)

    if on:
        grid = hexc("#35d6ff", 28)
        for x in range(sx0, sx1, 24):
            d.line([(x, sy0), (x, sy1)], fill=grid, width=1)
        for y in range(sy0, sy1, 24):
            d.line([(sx0, y), (sx1, y)], fill=grid, width=1)
        track = hexc("#6fe3ff")
        w = 6
        # главные пути
        yA, yB, yC = sy0 + 70, sy0 + 130, sy0 + 190
        d.line([(sx0 + 20, yA), (sx1 - 20, yA)], fill=track, width=w)
        d.line([(sx0 + 20, yB), (sx1 - 20, yB)], fill=track, width=w)
        # съезды (стрелки)
        d.line([(sx0 + 140, yA), (sx0 + 190, yB)], fill=track, width=w)
        d.line([(sx0 + 150, yB), (sx0 + 200, yC)], fill=track, width=w)
        d.line([(sx0 + 190, yC), (sx1 - 20, yC)], fill=track, width=w)
        d.line([(sx0 + 20, yC), (sx0 + 120, yC)], fill=track, width=w)
        d.line([(sx0 + 120, yC), (sx0 + 150, yB)], fill=track, width=w)
        # светофоры
        for (px, py, col) in [(sx0 + 40, yA - 16, "#ff4040"), (sx1 - 44, yB - 16, "#ffd34a"),
                              (sx0 + 40, yB + 16, "#ff4040"), (sx1 - 60, yC + 16, "#f2f7ff")]:
            d.ellipse([px - 7, py - 7, px + 7, py + 7], fill=hexc(col, 70))
            d.ellipse([px - 4, py - 4, px + 4, py + 4], fill=hexc(col))
        # заголовок станции
        d.rectangle([sx0 + 14, sy0 + 12, sx0 + 110, sy0 + 26], fill=hexc("#35d6ff", 70))
        d.rectangle([sx0 + 14, sy0 + 12, sx0 + 18, sy0 + 26], fill=hexc("#35d6ff"))
        img = img.filter(ImageFilter.GaussianBlur(0.6))
        d = ImageDraw.Draw(img, "RGBA")
    else:
        # лёгкий блик на выключенном экране
        d.polygon([(sx0 + 20, sy0), (sx0 + 120, sy0), (sx0 + 40, sy1), (sx0, sy1)], fill=hexc("#ffffff", 10))
    # светодиод питания и кнопки
    ly = H - 16
    d.ellipse([W // 2 - 5, ly - 5, W // 2 + 5, ly + 5], fill=hexc("#ff9a2e") if on else hexc("#3a2a15"))
    for i in range(3):
        bx = W - 60 + i * 14
        d.rectangle([bx, ly - 4, bx + 8, ly + 4], fill=hexc("#3d4654"))
    return img


def main():
    save(transmitter_side(False), "transmitter_side")
    save(transmitter_side(True), "transmitter_side_on")
    save(top_plate(hexc("#d9822b"), False, "t"), "transmitter_top")
    save(top_plate(hexc("#ffb347"), True, "t"), "transmitter_top_on")
    save(receiver_side(False), "receiver_side")
    save(receiver_side(True), "receiver_side_on")
    save(top_plate(hexc("#2aa6c4"), False, "r"), "receiver_top")
    save(top_plate(hexc("#5be3ff"), True, "r"), "receiver_top_on")
    save(machine_bottom(), "machine_bottom")
    save(monitor_body(), "monitor_body", 32)
    save(monitor_stand(), "monitor_stand", 32)
    save(monitor_screen(False), "monitor_screen_off", 128)
    save(monitor_screen(True), "monitor_screen_on", 128)


if __name__ == "__main__":
    main()
