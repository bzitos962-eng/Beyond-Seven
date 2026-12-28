"""A skin da mae: um personagem comum de Minecraft (64x64, bracos finos), cabelo castanho preso num coque, casaquinho vinho, calca jeans."""
import os, random
from PIL import Image
os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
random.seed(7)
im = Image.new("RGBA", (64, 64), (0, 0, 0, 0))
PELE, CAB, VINHO, CREME, JEANS, SAPATO = (214, 164, 132), (84, 54, 36), (134, 58, 66), (224, 212, 190), (62, 76, 112), (66, 44, 34)


def p(x, y, c, v=0):
    im.putpixel((x, y), tuple(max(0, min(255, k + v)) for k in c) + (255,))


def ret(x, y, w, h, c, var=5, desce=0):
    for j in range(h):
        for i in range(w):
            p(x + i, y + j, c, random.randint(-var, var) - int(desce * j / max(1, h - 1)))


def caixa(x, y, w, h, d, c, var=5, desce=0):
    """as seis faces de uma caixa, no mapa de skin do Minecraft"""
    ret(x + d, y, w, d, c, var); ret(x + d + w, y, w, d, tuple(k - 18 for k in c), var)
    for a, l in ((x, d), (x + d, w), (x + d + w, d), (x + 2 * d + w, w)):
        ret(a, y + d, l, h, c, var, desce)


# cabeca
caixa(0, 0, 8, 8, 8, PELE, 3, 8)
ret(8, 0, 8, 8, CAB, 7)
ret(24, 8, 8, 8, CAB, 7, 10)                                              # nuca
for lado in (0, 16):
    for j in range(8):                                                     # cabelo puxado para tras: cobre em cima e atras da orelha
        for i in range(8):
            atras = i if lado == 16 else 7 - i
            if j < 3 or atras >= 3 and j < 7:
                p(lado + i, 8 + j, CAB, random.randint(-7, 7) - j)
ret(8, 8, 8, 1, CAB, 6)
for x, h in ((8, 4), (9, 2), (10, 2), (11, 1), (13, 1), (14, 2), (15, 4)):
    ret(x, 8, 1, h, CAB, 6)
for x in (9, 14):
    p(x, 12, (246, 244, 240))
for x in (10, 13):
    p(x, 12, (78, 58, 40))
for x in (9, 10, 13, 14):
    p(x, 11, PELE, -26 if x in (10, 13) else -34)
p(11, 13, PELE, -20); p(12, 13, PELE, -16)
p(11, 14, (172, 92, 84)); p(12, 14, (172, 92, 84)); p(10, 14, PELE, -12); p(13, 14, PELE, -12)
# por cima: volume do cabelo e o coque
ret(40, 0, 8, 8, CAB, 7)
ret(40, 8, 8, 1, CAB, 6); p(40, 9, CAB); p(47, 9, CAB)
for lado in (32, 48):
    ret(lado, 8, 8, 2, CAB, 7)
ret(56, 8, 8, 2, CAB, 7); ret(58, 10, 4, 4, tuple(k + 12 for k in CAB), 6); ret(59, 11, 2, 2, tuple(k - 14 for k in CAB), 3)
# tronco: casaquinho aberto sobre a blusa clara
caixa(16, 16, 8, 12, 4, VINHO, 5, 14)
ret(23, 20, 2, 11, CREME, 4, 12)
ret(22, 20, 4, 2, CREME, 4); ret(23, 20, 2, 1, PELE, 3)
for y in range(22, 32):
    p(22, y, VINHO, -24); p(25, y, VINHO, -24)
for y in (24, 27, 30):
    p(21, y, (214, 190, 140))
for x in range(16, 40):
    p(x, 31, VINHO, -26)
# bracos (3 de largura) e pernas
for x, y in ((40, 16), (32, 48)):
    caixa(x, y, 3, 12, 4, VINHO, 5, 14)
    for i in range(14):
        p(x + i, y + 13, VINHO, -26)
    ret(x, y + 14, 14, 2, PELE, 4); ret(x + 7, y, 3, 4, PELE, 4)
for x, y in ((0, 16), (16, 48)):
    caixa(x, y, 4, 12, 4, JEANS, 5, 14)
    ret(x, y + 14, 16, 2, SAPATO, 4); ret(x + 8, y, 4, 4, SAPATO, 4)
im.save("src/main/resources/assets/setealem/textures/entity/mae.png", optimize=True)
