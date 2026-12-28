"""Genera los dos PDF incluidos en la app. Requiere ReportLab y las fuentes indicadas."""
from math import cos, pi, sin
from pathlib import Path
from subprocess import check_output

from reportlab.lib.colors import HexColor
from reportlab.lib.utils import ImageReader
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.pdfgen.canvas import Canvas

ROOT = Path(__file__).resolve().parents[1]
ASSETS = ROOT / "app/src/main/assets"
SEAL_IMAGE = ROOT / "assets/sello.jpg"
BRAND = "MihuraPDF"
W, H = 600, 820
INK = HexColor("#191914")
MILK = HexColor("#fffef8")
SUN = HexColor("#ffdc45")

for name, query in {
    "Text": "Liberation Sans",
    "Heavy": "Liberation Sans:style=Bold",
    "Mono": "Liberation Mono:style=Bold",
    "Book": "Liberation Serif",
    "Display": "Liberation Serif:style=Bold",
    "Italic": "Liberation Serif:style=Italic",
}.items():
    filename = check_output(["fc-match", "-f", "%{file}", query], text=True)
    pdfmetrics.registerFont(TTFont(name, filename))


def document(name, title):
    c = Canvas(str(ASSETS / name), pagesize=(W, H), invariant=True, pageCompression=1)
    c.setTitle(title)
    c.setAuthor(BRAND)
    c.setCreator(BRAND)
    c.setSubject("Edición para Android")
    return c


def text(c, x, y, value, font="Text", size=18, color=INK, align="left", tracking=0):
    width = pdfmetrics.stringWidth(value, font, size) + max(0, len(value) - 1) * tracking
    x -= width * {"left": 0, "center": .5, "right": 1}[align]
    c.setFillColor(color)
    line = c.beginText(x, y)
    line.setFont(font, size)
    line.setCharSpace(tracking)
    line.textOut(value)
    c.drawText(line)


def line(c, x1, y1, x2, y2, width=1.5, color=INK):
    c.setLineWidth(width)
    c.setStrokeColor(color)
    c.line(x1, y1, x2, y2)


def dot(c, x, y, r, color=INK):
    c.setFillColor(color)
    c.circle(x, y, r, fill=1, stroke=0)


def star(c, x, y, size, color=INK, n=4):
    p = c.beginPath()
    for i in range(2 * n):
        r = size * (.25 if i % 2 else 1)
        angle = i * pi / n
        (p.lineTo if i else p.moveTo)(x + cos(angle) * r, y + sin(angle) * r)
    p.close()
    c.setFillColor(color)
    c.drawPath(p, fill=1, stroke=0)


def sheet(c):
    c.setFillColor(MILK)
    c.rect(0, 0, W, H, fill=1, stroke=0)
    c.setLineJoin(1)
    c.setLineCap(1)


def header(c, number):
    sheet(c)
    text(c, 46, 764, BRAND, "Heavy", 23, tracking=-.9)
    text(c, W - 46, 767, "ANDROID    /    0.1.6", "Mono", 13, align="right", tracking=1.2)
    line(c, 46, 742, 554, 742, 2)
    line(c, 46, 85, 554, 85, 2)
    text(c, 46, 46, "GUÍA DE LECTURA", "Mono", 14, tracking=1.5)
    text(c, W - 46, 46, f"0{number}   /   04", "Mono", 14, align="right", tracking=1.5)


def book(c, x, y):
    """Una pila de hojas abiertas, cada una trazada con dos curvas de Bézier."""
    c.saveState()
    c.translate(x, y)
    dot(c, 60, 122, 134, SUN)
    for side in [-1, 1]:
        c.saveState()
        c.scale(side, 1)
        for i in range(23):
            t = i / 22
            tip = 245 - 99 * t ** 1.7
            tip_y = 13 + 167 * t
            p = c.beginPath()
            p.moveTo(0, -48)
            p.curveTo(42 - 33 * t, 14 + 111 * t, 145 - 69 * t, -28 + 158 * t, tip, tip_y)
            p.lineTo(tip, tip_y + 58)
            p.curveTo(145 - 69 * t, 30 + 158 * t, 42 - 33 * t, 72 + 111 * t, 0, 10)
            p.close()
            c.setLineWidth(5 if i == 0 else 2)
            c.setStrokeColor(INK)
            c.setFillColor(INK if i == 0 else MILK)
            c.drawPath(p, fill=1, stroke=1)
        c.restoreState()
    star(c, -226, 210, 20)
    star(c, -191, 249, 8)
    star(c, -11, 276, 15)
    star(c, 222, 181, 15)
    c.restoreState()


def cover(c):
    header(c, 1)
    text(c, 43, 621, "Primeros", "Display", 120, tracking=-6)
    text(c, 48, 526, "pasos", "Italic", 126, tracking=-6)
    text(c, 552, 558, "Tu primer PDF", "Text", 21, align="right")
    text(c, 552, 530, f"en {BRAND}", "Text", 21, align="right")
    book(c, 300, 183)
    c.showPage()


def how_to(c):
    header(c, 2)
    text(c, 44, 637, "A tu ritmo", "Display", 86, tracking=-4)
    text(c, 47, 585, "Tres gestos para leer con una mano.", "Book", 30)
    for i, (title, detail, tip) in enumerate([
        ("Pasar página", "Desliza a izquierda o derecha.", "También puedes usar las flechas."),
        ("Ampliar un detalle", "Da dos toques sobre el papel.", "Otros dos y vuelves a la página entera."),
        ("Mover el papel", "Arrastra la página ampliada.", "Separa dos dedos para acercarte más."),
    ]):
        y = 490 - i * 146
        if i:
            line(c, 46, y + 58, 554, y + 58, 1)
        dot(c, 77, y + 3, 31, SUN)
        text(c, 77, y - 5, str(i + 1), "Heavy", 25, align="center")
        text(c, 132, y - 4, title, "Heavy", 29, tracking=-.7)
        text(c, 132, y - 40, detail, "Text", 22)
        text(c, 132, y - 69, tip, "Text", 22)
    c.showPage()


def small_print(c):
    header(c, 3)
    text(c, 44, 642, "La letra pequeña", "Display", 73, tracking=-3.6)
    text(c, 47, 586, "Da dos toques en la línea amarilla.", "Book", 30)
    line(c, 46, 528, 554, 528, 1)

    # A type specimen in real PDF points. Keep the small line short enough
    # to fit on screen after a double tap anywhere along the highlight.
    for words, size, y in [
        ("Una", 100, 396),
        ("página", 56, 338),
        ("más y me", 32, 296),
        ("voy a dormir.", 18, 261),
        ("Eso dije hace seis capítulos.", 8, 225),
    ]:
        mid = y + size * .31
        text(c, 47, mid - 4, f"{size} pt", "Mono", 13)
        line(c, 106, mid, 118, mid, 1)
        line(c, 482, mid, 494, mid, 1)
        if size == 8:
            c.setFillColor(SUN)
            c.rect(235, y - 8, 130, 22, stroke=0, fill=1)
        text(c, 300, y, words, "Heavy" if size == 8 else "Display", size,
             align="center", tracking=0 if size == 8 else -size * .04)

    line(c, 46, 183, 554, 183, 1)
    text(c, 300, 144, "Pulsa la flecha derecha.", "Italic", 19, align="center")
    c.showPage()


def polygon(c, points, fill, width=2.5):
    path = c.beginPath()
    path.moveTo(*points[0])
    for point in points[1:]:
        path.lineTo(*point)
    path.close()
    c.setFillColor(fill)
    c.setStrokeColor(INK)
    c.setLineWidth(width)
    c.drawPath(path, fill=1, stroke=1)


def closed_book(c):
    # The endpaper mirrors the open book on the cover.
    dot(c, 324, 383, 154, SUN)
    dot(c, 391, 438, 122, MILK)
    star(c, 368, 451, 26)
    star(c, 423, 503, 12)
    star(c, 481, 458, 8)
    star(c, 126, 432, 16)
    star(c, 84, 376, 8)
    star(c, 513, 294, 14)

    c.saveState()
    c.translate(298, 281)
    c.rotate(-9)
    # Lower cover, page block and exposed edges.
    polygon(c, [(-184, -103), (95, -103), (184, 39), (-95, 39)], INK)
    polygon(c, [(-176, -97), (91, -97), (176, 38), (176, 88),
                (-176, -47)], MILK)
    for dy in (5, 10, 16, 21, 29, 36, 42):
        line(c, -171, -97 + dy, 91, -97 + dy, .85)
        line(c, 91, -97 + dy, 176, 38 + dy, .85)
    line(c, 91, -97, 91, -47)
    polygon(c, [(21, -67), (52, -67), (52, -136), (36, -124), (21, -136)], SUN)
    polygon(c, [(-184, -45), (95, -45), (184, 97), (-95, 97)], INK)
    c.transform(1, 0, 89 / 142, 1, -16.3, 0)
    line(c, -116, -42, -116, 94, 1, MILK)
    text(c, 10, 16, BRAND, "Heavy", 32, color=MILK, align="center", tracking=-1.6)
    line(c, -15, 3, 35, 3, 2.5, SUN)
    c.restoreState()


def last_page(c):
    header(c, 4)
    text(c, 44, 637, "Ahora sí.", "Display", 94, tracking=-4)
    text(c, 47, 585, "Gracias por leer hasta la letra pequeña.", "Book", 29)
    closed_book(c)
    c.showPage()


def seal(c, x, y):
    c.saveState()
    c.translate(x, y)
    c.rotate(9)
    dot(c, 0, 0, 78, SUN)
    c.setStrokeColor(INK)
    c.setLineWidth(2.8)
    c.circle(0, 0, 78)

    # El recorte es del PDF. El JPEG original se conserva dentro de la página.
    frame = c.beginPath()
    frame.circle(0, 5, 65)
    c.saveState()
    c.clipPath(frame, stroke=0)
    c.drawImage(ImageReader(str(SEAL_IMAGE)), -65, -60, 130, 130)
    c.restoreState()
    c.setLineWidth(1.6)
    c.drawPath(frame, stroke=1, fill=0)

    c.setFillColor(SUN)
    c.setLineWidth(2.6)
    c.roundRect(-61, -79, 122, 39, 10, stroke=1, fill=1)
    text(c, 0, -72, "CAÍ", "Heavy", 30, align="center", tracking=-1)
    for sx in (-43, 43):
        star(c, sx, -60, 6)
    c.restoreState()


def certificate(c):
    sheet(c)
    c.setFillColor(SUN)
    c.rect(0, 0, W, H, stroke=0, fill=1)
    c.setStrokeColor(INK)
    c.setLineWidth(2.5)
    c.setFillColor(MILK)
    c.rect(22, 22, 556, 776, fill=1, stroke=1)
    c.setLineWidth(1)
    c.rect(30, 30, 540, 760)
    text(c, 56, 742, BRAND, "Heavy", 23, tracking=-.8)
    text(c, 544, 745, "N.º  28 / 12", "Mono", 16, align="right")
    line(c, 56, 718, 544, 718)
    text(c, 300, 651, "POR SU INQUEBRANTABLE FE", "Mono", 15, align="center", tracking=2)
    text(c, 300, 539, "Diploma de", "Display", 87, align="center", tracking=-4)
    text(c, 300, 445, "inocente", "Italic", 110, align="center", tracking=-4)
    star(c, 85, 470, 17)
    star(c, 515, 496, 13)
    for i, words in enumerate([
        "Se certifica que quien presenta este PDF",
        "se descargó una APK el 28 de diciembre",
        "y hasta leyó las instrucciones.",
    ]):
        text(c, 300, 375 - i * 34, words, "Book", 26, align="center")
    seal(c, 300, 199)
    for x in [65, 394]:
        line(c, x, 166, x + 141, 166)
    text(c, 135, 180, "28 dic 2026", "Italic", 24, align="center")
    text(c, 465, 180, BRAND, "Italic", 26, align="center")
    text(c, 300, 68, "PARECÍA DE FIAR", "Mono", 14, align="center", tracking=4)
    c.showPage()


if __name__ == "__main__":
    ASSETS.mkdir(exist_ok=True, parents=True)
    guide = document("primeros-pasos.pdf", f"Primeros pasos con {BRAND}")
    cover(guide)
    how_to(guide)
    small_print(guide)
    last_page(guide)
    guide.save()
    edition = document("edicion.pdf", f"Diploma de inocente · {BRAND}")
    certificate(edition)
    edition.save()
