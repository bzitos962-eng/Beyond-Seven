"""Pecas comuns dos geradores: ruido, tintas e o formato .modelo (ossos + quadrados) que Modelo.java le."""
import gzip, pathlib, struct
import numpy as np
from PIL import Image, ImageDraw, ImageFont
R = pathlib.Path(__file__).resolve().parent.parent
RES = R / "src/main/resources"; A = RES / "assets/setealem"

def ruido(w, h, celula, r):
    """manchas suaves de 0 a 1, do tamanho pedido"""
    a, b = max(2, int(h / celula) + 2), max(2, int(w / celula) + 2)
    g = Image.fromarray((r.random((a, b)) * 255).astype("uint8")).resize((max(w, b * int(max(1, celula))), max(h, a * int(max(1, celula)))), Image.BICUBIC)
    return np.asarray(g, float)[:h, :w] / 255

def suja(w, h, base, r, var=.10, ferrugem=0., escuro=0., escorre=0., borda=.0):
    """chapa pintada: cor de base, manchas, ferrugem, sujeira que escorre e borda mais escura"""
    c = np.ones((h, w, 3)) * np.array(base, float)
    c *= (1 + (r.random((h, w)) - .5) * 2 * var * .6 + (ruido(w, h, 5, r) - .5) * 2 * var)[..., None]
    if escuro:
        m = np.clip((ruido(w, h, 6, r) - (1 - escuro)) * 2.4, 0, 1)[..., None]; c = c * (1 - m * .30)
    if ferrugem:
        m = ruido(w, h, 7, r) * .7 + ruido(w, h, 2.2, r) * .3
        k = (m > 1 - ferrugem)[..., None]; f = np.array([92, 52, 32.]) * (.65 + .7 * r.random((h, w)))[..., None]; c = np.where(k, f, c)
        k2 = ((m > 1 - ferrugem - .05) & ~(m > 1 - ferrugem))[..., None]; c = np.where(k2, c * .62, c)
    if escorre:
        t = np.zeros((h, w))
        for x in range(w):
            if r.random() < escorre:
                a = int(r.integers(0, max(1, h // 2))); b = int(a + r.integers(2, max(3, h // 2 + 2))); t[a:b, x] = np.linspace(1, 0, len(t[a:b, x]))
        c *= (1 - .42 * t)[..., None]
    if borda and w > 3 and h > 3:
        c[0] *= 1 + borda * .8; c[-1] *= 1 - borda; c[:, 0] *= 1 - borda * .5; c[:, -1] *= 1 - borda * .6
    return np.dstack([np.clip(c, 0, 255), np.full((h, w), 255.)])

LETRAS = {  # 5 de altura
 "A": "010 101 111 101 101", "B": "110 101 110 101 110", "C": "011 100 100 100 011", "D": "110 101 101 101 110", "E": "111 100 110 100 111", "F": "111 100 110 100 100", "G": "011 100 101 101 011", "H": "101 101 111 101 101", "I": "1 1 1 1 1",
 "J": "001 001 001 101 010", "K": "101 101 110 101 101", "L": "100 100 100 100 111", "M": "10001 11011 10101 10001 10001", "N": "1001 1101 1011 1001 1001", "O": "010 101 101 101 010", "P": "110 101 110 100 100", "Q": "010 101 101 110 011", "R": "110 101 110 101 101", "S": "011 100 010 001 110",
 "T": "111 010 010 010 010", "U": "101 101 101 101 111", "V": "101 101 101 101 010", "X": "101 101 010 101 101", "Z": "111 001 010 100 111", "Y": "101 101 010 010 010", "0": "111 101 101 101 111", "1": "01 11 01 01 01", "2": "110 001 010 100 111", "3": "110 001 010 001 110", "4": "101 101 111 001 001", "5": "111 100 110 001 110", "6": "011 100 111 101 111", "7": "111 001 010 010 010", "8": "111 101 111 101 111", "9": "111 101 111 001 110",
 ":": "0 1 0 1 0", " ": "00 00 00 00 00", "-": "000 000 111 000 000", ".": "0 0 0 0 1", "/": "001 001 010 100 100", "!": "1 1 1 0 1", "$": "011 110 010 011 110", ",": "0 0 0 1 1"}
def texto_px(t):
    """letra de pontinhos; acento e cedilha viram um ponto em cima ou embaixo. 7 de altura"""
    import unicodedata
    cols = []
    for ch in t.upper():
        d = unicodedata.normalize("NFD", ch); g = LETRAS[d[0]].split(); w = len(g[0]); m = np.zeros((8, w + 1), bool)
        for y in range(5):
            for x in range(w): m[y + 2, x] = g[y][x] == "1"
        if len(d) > 1:
            if d[1] == "\u0327": m[7, w // 2] = 1
            elif d[1] == "\u0303": m[0, :w] = [i % 2 == 0 for i in range(w)]; m[0, w // 2] = 1
            else: m[0, min(w - 1, w // 2 + 1 if w > 2 else 0)] = 1; 
        cols.append(m)
    return np.hstack(cols)[:, :-1]

class Modelo:
    def __init__(s, lado=512):
        s.ossos, s.q, s.lado, s.im, s.x, s.y, s.alto, s.guardado = [], [], lado, np.zeros((lado, lado, 4)), 0, 0, 0, {}
    def osso(s, nome, pai, pivo):
        s.ossos.append((nome, -1 if pai is None else s.i(pai), pivo)); return len(s.ossos) - 1
    def i(s, nome): return next(k for k, o in enumerate(s.ossos) if o[0] == nome)
    def espaco(s, a, chave=None):
        """cola a imagem a (h, w, 4) no atlas e devolve u0 v0 u1 v1"""
        if chave in s.guardado and chave is not None: return s.guardado[chave]
        h, w = a.shape[:2]
        if s.x + w + 2 > s.lado: s.x, s.y, s.alto = 0, s.y + s.alto, 0
        if s.y + h + 2 > s.lado: raise SystemExit(f"atlas cheio ({s.lado})")
        b = np.pad(a, ((1, 1), (1, 1), (0, 0)), mode="edge"); s.im[s.y:s.y + h + 2, s.x:s.x + w + 2] = b
        o = ((s.x + 1) / s.lado, (s.y + 1) / s.lado, (s.x + 1 + w) / s.lado, (s.y + 1 + h) / s.lado); s.x += w + 2; s.alto = max(s.alto, h + 2)
        if chave is not None: s.guardado[chave] = o
        return o
    def quad(s, osso, grupo, n, p): s.q.append((s.i(osso) if isinstance(osso, str) else osso, grupo, n, p))
    def salvar(s, nome):
        d = A / "modelos"; d.mkdir(parents=True, exist_ok=True); (A / "textures/entity").mkdir(parents=True, exist_ok=True)
        o = bytearray(struct.pack(">i", len(s.ossos)))
        for n, p, v in s.ossos: b = n.encode(); o += struct.pack(">H", len(b)) + b + struct.pack(">i3f", p, *v)
        o += struct.pack(">i", len(s.q))
        for b, g, n, p in s.q:
            o += struct.pack(">bb3f", b, g, *n)
            for v in p: o += struct.pack(">5f", *v)
        (d / f"{nome}.modelo").write_bytes(gzip.compress(bytes(o), mtime=0))
        Image.fromarray(np.clip(s.im, 0, 255).astype("uint8")).save(A / f"textures/entity/{nome}.png"); print(nome, len(s.q), "faces", s.lado)
