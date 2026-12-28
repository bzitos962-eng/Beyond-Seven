"""Texturas, modelos e blocos do lugar. python ferramentas/gerar_blocos.py"""
import json, shutil, re
from base import *
Q = R.parent / "quem-esta-sonhando/src/main/resources/assets/quemsonha"
B = A / "textures/block"; B.mkdir(parents=True, exist_ok=True); r = np.random.default_rng(21); N = 32
def esc(p, o): p.parent.mkdir(parents=True, exist_ok=True); p.write_text(json.dumps(o), "utf8")
def salva(n, c): Image.fromarray(np.clip(c, 0, 255).astype("uint8")).save(B / f"{n}.png")
def repete(f):
    """textura que emenda: media de copias deslocadas"""
    a = f(); h, w = a.shape[:2]; b = np.roll(np.roll(a, h // 2, 0), w // 2, 1); y, x = np.mgrid[0:h, 0:w]; k = np.clip(np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)) / (w / 6), 0, 1)[..., None]; o = a * k + b * (1 - k); o[..., 3] = 255; return o
def chapa(base, **k): return repete(lambda: suja(N, N, base, r, **k))
def mult(c, m): c = c.copy(); c[..., :3] *= m[..., None]; return c
y, x = np.mgrid[0:N, 0:N]
asf = chapa((44, 46, 48), var=.10); pts = r.random((N, N)); asf[pts > .93, :3] *= 1.35; asf[pts < .06, :3] *= .6; salva("asfalto", asf)
g = asf.copy(); cx, cy = 5., 0.
for k in range(60): cx += r.normal() * .9; cy += .7; g[int(cy) % N, int(cx) % N, :3] = 16; g[int(cy) % N, (int(cx) + 1) % N, :3] *= .8
salva("asfalto_rachado", g)
fa = asf.copy(); m = (abs(x - 15.5) < 3.5) & (r.random((N, N)) > .22); fa[m, :3] = np.array((150, 122, 46)) * (.75 + .4 * r.random((m.sum(), 1))); salva("asfalto_faixa", fa)
mo = asf.copy(); mo[..., :3] *= .62; q = ruido(N, N, 6, r); mo[(q > .55), :3] = np.array((20, 30, 32)) + 10 * r.random(((q > .55).sum(), 1)); mo[(q > .74), :3] += (22, 32, 32); salva("asfalto_molhado", mo)
ca = chapa((98, 98, 94), var=.08, escuro=.3); salva("calcada", mult(ca, np.where((x % 16 == 0) | (y % 16 == 0), .6, 1)))
for n, c in (("reboco", (150, 140, 116)), ("reboco_verde", (92, 112, 96)), ("reboco_azul", (88, 104, 116)), ("reboco_rosa", (140, 104, 92)), ("concreto", (104, 104, 100))):
    t = chapa(c, var=.07, escuro=.34, escorre=.10); q = ruido(N, N, 7, r); m = q > .70
    if n != "concreto": salva(n + "_liso", t); t = t.copy(); t[m, :3] = np.array((92, 66, 52)) * (.8 + .4 * r.random((m.sum(), 1))) * np.where(((y % 8 == 0) | ((x + 8 * ((y // 8) % 2)) % 16 == 0)), .62, 1)[m][:, None]; b_ = (q > .67) & ~m; t[b_, :3] *= .6
    salva(n, t)
az = chapa((146, 152, 142), var=.05, escuro=.35, escorre=.12); salva("azulejo", mult(az, np.where((x % 8 == 0) | (y % 8 == 0), .55, 1)))
pi = chapa((130, 134, 124), var=.05, escuro=.4); salva("piso_hospital", mult(pi, np.where(((x // 16 + y // 16) % 2) == 0, .52, 1) * np.where((x % 16 == 0) | (y % 16 == 0), .7, 1)))
ta = chapa((72, 54, 40), var=.12, escuro=.35); salva("tabua", mult(ta, np.where(y % 8 == 0, .45, 1) * (1 + .10 * np.sin(x * .7 + (y // 8) * 5)) * np.where((x + (y // 8) * 11) % 32 == 0, .5, 1)))
fo = chapa((128, 126, 114), var=.04, escuro=.4); salva("forro", mult(fo, np.where((x % 16 == 0) | (y % 16 == 0), .6, 1) * np.where((x % 4 == 2) & (y % 4 == 2), .8, 1)))
salva("ferrugem", mult(chapa((84, 80, 74), var=.12, ferrugem=.42, escuro=.3), np.where(x % 8 == 0, .7, 1))); te = chapa((74, 44, 36), var=.16, escuro=.35); salva("telha", mult(te, np.where(y % 8 < 2, .5, 1) * (.8 + .3 * np.abs(np.sin((x + 4 * ((y // 8) % 2)) * np.pi / 8)))))
pp = chapa((104, 92, 74), var=.05, escuro=.35, escorre=.08); salva("papel_parede", mult(pp, np.where((x % 8 < 2), .82, 1) * np.where((abs(x % 16 - 8) + abs(y % 16 - 8)) < 3, .7, 1)))
salva("terra_batida", chapa((62, 52, 42), var=.18, escuro=.3)); tj = chapa((86, 52, 44), var=.14, escuro=.35); salva("tijolo", mult(tj, np.where((y % 8 == 0) | ((x + 8 * ((y // 8) % 2)) % 16 == 0), .5, 1)))
vi = np.ones((N, N, 4)) * [50, 62, 62, 40]; s = ruido(N, N, 9, r); vi[..., 3] += s * 50; m = np.minimum(np.minimum(x, 31 - x), np.minimum(y, 31 - y)) < 2; vi[m] = [44, 40, 34, 255]; m = ((x + y) % 40 < 3) & (s < .55); vi[m, :3] += 34; salva("vidro_sujo", vi)
ac = vi.copy(); ac[..., :3] = np.array((214, 160, 78)) * (.7 + .4 * s[..., None]); ac[..., 3] = 255; m2 = (abs(x - 15.5) < 1) | (abs(y - 15.5) < 1); ac[m2] = [40, 32, 24, 255]; m = np.minimum(np.minimum(x, 31 - x), np.minimum(y, 31 - y)) < 2; ac[m] = [44, 36, 28, 255]; salva("janela_acesa", ac); ap = ac.copy(); ap[..., :3] = np.where((m | m2)[..., None], ac[..., :3], np.array((13, 18, 20)) + 12 * s[..., None]); salva("janela_escura", ap)
CUBOS = "asfalto asfalto_rachado asfalto_faixa asfalto_molhado calcada reboco reboco_verde reboco_azul reboco_rosa concreto azulejo piso_hospital tabua forro ferrugem telha papel_parede terra_batida tijolo vidro_sujo janela_acesa janela_escura".split()
# ---- tintas dos objetos
for n, c, k in (("m_ferro", (64, 64, 62), dict(var=.14, ferrugem=.28, escuro=.3)), ("m_escuro", (30, 31, 33), dict(var=.18, escuro=.2)), ("m_cinza", (108, 110, 104), dict(var=.10, ferrugem=.14, escuro=.35)), ("m_branco", (168, 166, 154), dict(var=.06, escuro=.3, escorre=.1)), ("m_vermelho", (122, 34, 28), dict(var=.10, ferrugem=.16, escuro=.3)), ("m_azul", (40, 72, 104), dict(var=.1, ferrugem=.12, escuro=.3)), ("m_laranja", (176, 88, 30), dict(var=.08, escuro=.25)), ("m_amarelo", (168, 134, 44), dict(var=.1, ferrugem=.12, escuro=.2)), ("m_madeira", (84, 60, 42), dict(var=.14, escuro=.3)), ("m_papel", (190, 180, 150), dict(var=.05, escuro=.2)), ("m_estofado", (84, 30, 30), dict(var=.12, escuro=.35)), ("m_couro", (40, 34, 30), dict(var=.14)), ("m_latao", (168, 134, 62), dict(var=.12, escuro=.2)), ("m_verde", (52, 78, 62), dict(var=.1, ferrugem=.12, escuro=.3))): salva(n, chapa(c, **k))
lu = np.ones((N, N, 4)) * [240, 236, 196, 255]; lu[..., :3] *= (.94 + .06 * r.random((N, N, 1))); salva("m_luz", lu); lu[..., :3] = lu[..., :3] * .32; salva("m_luz_fraca", lu)
def placa(n, linhas, fundo=(28, 66, 60), cor=(196, 192, 170), w=64, h=64, fer=.2):
    """no dobro do tamanho e com a letra mais larga que couber: placa e para ser lida"""
    w, h = w * 2, h * 2; c = suja(w, h, fundo, r, .1, fer * .8, .3, .1, .1); ms = [texto_px(l) for l in linhas]; es = [max(1, min((w - 8) // m.shape[1], (h - 10) // (len(linhas) * 9))) for m in ms]; yy = (h - sum(9 * e for e in es)) // 2 + 1
    if max(m.shape[1] * e for m, e in zip(ms, es)) < w - 14: c[3:5, 3:-3, :3] = c[-5:-3, 3:-3, :3] = np.array(cor) * .8; c[3:-3, 3:5, :3] = c[3:-3, -5:-3, :3] = np.array(cor) * .8
    for m, e in zip(ms, es):
        b = np.kron(m, np.ones((e, e), bool)); xx = (w - b.shape[1]) // 2 + e // 2; s = c[yy:yy + b.shape[0], xx:xx + b.shape[1]]; b = b[:s.shape[0], :s.shape[1]]; s[b & (r.random(b.shape) > .06)] = [*cor, 255]; yy += 9 * e
    salva(n, c)
placa("p_ponto", ["PONTO", "FINAL"], (150, 146, 132), (40, 40, 38)); placa("p_horario", ["LINHA 007", "23:47", "23:47", "23:47", "23:47"], (176, 168, 142), (40, 34, 30), fer=.06); placa("p_vila", ["VILA", "SETE ALÉM"], w=64, h=64); placa("p_centro", ["CENTRO", "7 KM"]); placa("p_saida", ["SAÍDA", "007"], (60, 30, 26)); placa("p_gas", ["$ 7,00", "LITRO"], (22, 24, 24), (210, 120, 40), fer=.05); placa("p_filme", ["HOJE", "A ÚLTIMA", "VIAGEM"], (110, 30, 26), (220, 200, 150), fer=.05)
def rosto(n, seed, apagado):
    """fotografia velha: gente de pe; apagado = os rostos sumiram"""
    q = np.random.default_rng(seed); im = Image.new("RGB", (32, 32), (150, 134, 104)); d = ImageDraw.Draw(im); d.rectangle((0, 20, 31, 31), fill=(96, 88, 66))
    for k in range(3):
        cx, top = 7 + k * 9, 9 + int(q.integers(0, 6)); d.rectangle((cx - 3, top + 6, cx + 3, 31), fill=tuple(int(v) for v in q.integers(36, 90, 3))); d.rectangle((cx - 2, top, cx + 2, top + 5), fill=(176, 150, 122)); d.rectangle((cx - 2, top - 1, cx + 2, top), fill=(50, 38, 30))
        if apagado: d.rectangle((cx - 2, top + 1, cx + 2, top + 5), fill=(16, 14, 13))
        else: d.point([(cx - 1, top + 3), (cx + 1, top + 3)], fill=(40, 30, 26))
    a = np.dstack([np.asarray(im, float), np.full((32, 32), 255.)]); a[..., :3] *= (.8 + .3 * ruido(32, 32, 6, q))[..., None]; a[:2] = a[-2:] = a[:, :2] = a[:, -2:] = [44, 32, 24, 255]; salva(n, a)
rosto("f_familia", 3, True); rosto("f_familia2", 9, True); rosto("f_passageiros", 5, False)
# ---- modelos
MODELOS = {}
def cx(a, b, tex, rot=None, tudo=()):
    e = {"from": list(a), "to": list(b), "faces": {}}
    for f in "north south east west up down".split():
        u0, u1 = (a[0], b[0]) if f in ("north", "south", "up", "down") else (a[2], b[2]); v0, v1 = (16 - b[1], 16 - a[1]) if f not in ("up", "down") else (a[2], b[2]); s = lambda z: max(0, min(16, z))
        e["faces"][f] = {"texture": "#" + (tex if isinstance(tex, str) else tex.get(f, tex["*"])), "uv": [0, 0, 16, 16] if f in tudo else [s(u0), s(v0), max(s(u1), s(u0) + .5), max(s(v1), s(v0) + .5)]}
    if rot: e["rotation"] = dict(origin=rot[0], axis=rot[1], angle=rot[2])
    return e
def modelo(nome, cs, item=False, pai="minecraft:block/block", extra=None):
    t = sorted({f["texture"][1:] for c in cs for f in c["faces"].values()}); o = {"parent": pai, "textures": {k: f"setealem:block/{k}" for k in t} | {"particle": f"setealem:block/{t[0]}"}, "elements": cs}; o.update(extra or {}); esc(A / f"models/{'item' if item else 'block'}/{nome}.json", o)
def bloco(nome, *estados, emissivo=()):
    for i, cs in enumerate(estados): modelo(f"{nome}_{i}", cs)
    MODELOS[nome] = len(estados)
P = cx
for i in (0, 1): esc(A / f"models/block/orelhao_{i}.json", {"textures": {"particle": "setealem:block/m_laranja"}})     # quem desenha o orelhao e o Mundo.java (modelos/orelhao.modelo)
MODELOS["orelhao"] = 2
bloco("poste_ponto", [P((7, 0, 7), (9, 16, 9), "m_ferro")], [P((7, 0, 7), (9, 14, 9), "m_ferro"), P((1, 2, 9), (15, 16, 10), {"*": "m_ferro", "south": "p_ponto"}, ((8, 8, 8), "z", 22.5), ("south",))])
bloco("horario", [P((1, 1, 0), (15, 15, 1), {"*": "m_ferro", "south": "p_horario"}, None, ("south",))])
for n in ("vila", "centro", "saida"): bloco("placa_" + n, [P((0, 1, 7), (16, 15, 8.5), {"*": "m_ferro", "south": "p_" + n}, ((8, 8, 8), "z", {"vila": 0, "centro": -22.5, "saida": 0}[n]), ("south",))])
bloco("cano", [P((6.3, 0, 6.9), (9.7, 16, 9.1), "m_ferro"), P((6.9, 0, 6.3), (9.1, 16, 9.7), "m_ferro")], [P((6.3, 0, 6.9), (9.7, 16, 9.1), "m_ferro"), P((6.9, 0, 6.3), (9.1, 16, 9.7), "m_ferro"), P((4, 0, 4), (12, 1.5, 12), "m_ferro"), P((5, 1.5, 5), (11, 7, 11), "m_ferro")],
    [P((6.3, 0, 6.9), (9.7, 14.5, 9.1), "m_ferro"), P((6.9, 0, 6.3), (9.1, 14.5, 9.7), "m_ferro"), P((5.8, 14, 5.8), (10.2, 16, 10.2), "m_ferro")])
bloco("lampada", *[[P((3, 14.5, 3), (13, 16, 13), "m_cinza"), P((4, 13.5, 4), (12, 14.5, 12), "m_luz" if k else "m_luz_fraca")] for k in (0, 1)])
bloco("luminaria", *[[P((0, 14.6, 5), (16, 16, 11), "m_cinza"), P((.5, 13.8, 6), (15.5, 14.6, 10), "m_luz" if k else "m_luz_fraca")] for k in (0, 1)])
bloco("poste_luz", *[[P((5.7, 7.5, -10.4), (10.3, 12.5, -5.6), "m_ferro"), P((7, 9.2, -7), (9, 11, 4), "m_ferro"), P((7.4, 3.2, -8.4), (8.6, 4.6, 0), "m_ferro", ((8, 4, -8), "x", -45)), P((5.4, 9, 2), (10.6, 11.4, 6), "m_ferro"), P((4.6, 8.4, 5), (11.4, 11, 15.4), "m_ferro"), P((5.6, 11, 6), (10.4, 11.8, 14), "m_ferro"), P((5.4, 7.5, 5.8), (10.6, 8.4, 14.6), "m_luz" if k else "m_luz_fraca")] for k in (0, 1)])       # o braco vai ate o cano, no bloco de tras
bloco("abajur", *[[P((6, 0, 6), (10, 1, 10), "m_madeira"), P((7.4, 1, 7.4), (8.6, 7, 8.6), "m_latao"), P((4, 6, 4), (12, 12, 12), "m_luz" if k else "m_papel")] for k in (0, 1)])
bloco("bomba", [P((2, 0, 4), (14, 16, 12), "m_vermelho"), P((1, 0, 3), (15, 1.5, 13), "m_cinza"), P((14, 8, 6), (15.2, 14, 9), "m_escuro")], [P((2, 0, 4), (14, 12, 12), "m_vermelho"), P((3, 3, 12), (13, 10, 12.4), {"*": "m_escuro", "south": "p_gas"}, None, ("south",)), P((1, 12, 3), (15, 14, 13), "m_branco"), P((14, 0, 7), (15, 5, 8), "m_couro")])
bloco("radio_px", *[[P((1, 0, 4), (15, 7, 13), "m_verde"), P((2, 3, 13), (9, 6, 13.3), "m_luz" if k else "m_luz_fraca"), P((10.5, 3.5, 13), (13.5, 6.2, 14), "m_escuro"), P((2.4, 1, 13), (4, 2.4, 13.8), "m_latao"), P((5, 1, 13), (6.6, 2.4, 13.8), "m_latao"), P((13, 7, 5), (13.5, 16, 5.5), "m_ferro"), P((3, 7, 7), (6, 8.6, 10), "m_escuro")] for k in (0, 1)])
bloco("gerador", *[[P((0, 1, 3), (16, 3, 13), "m_escuro"), P((1, 3, 3.6), (9, 12, 12.4), "m_amarelo"), P((9, 3, 4), (15, 10, 12), "m_ferro"), P((2, 12, 5), (8, 14, 11), "m_vermelho"), P((10, 10, 10), (11.5, 15, 11.5), "m_escuro"), P((2, 5, 12.4), (6, 9, 13), "m_luz" if k else "m_luz_fraca"), P((1, 0, 3), (3, 1, 13), "m_couro"), P((13, 0, 3), (15, 1, 13), "m_couro")] for k in (0, 1)])
bloco("caixa_luz", *[[P((3, 2, 0), (13, 15, 3), "m_cinza")] + ([P((4, 3, 3), (12, 14, 3.5), "m_verde"), P((7, 6, 3.4), (9, 11, 4.4), "m_vermelho")] if k == 0 else [P((4, 3, 3), (12, 14, 3.2), "m_escuro"), P((7, 9, 3.2), (9, 13, 5), "m_vermelho")]) for k in (0, 1)])
bloco("cadeira_rodas", [P((3, 6, 3), (13, 7.5, 12), "m_couro"), P((3, 7, 2.4), (13, 16, 3.6), "m_couro"), P((1.6, 0, 1.5), (2.4, 10, 11.5), "m_ferro"), P((13.6, 0, 1.5), (14.4, 10, 11.5), "m_ferro"), P((2, 9, 3), (3, 10, 12), "m_couro"), P((13, 9, 3), (14, 10, 12), "m_couro"), P((4, 1, 12), (7, 2, 15), "m_ferro"), P((9, 1, 12), (12, 2, 15), "m_ferro"), P((3, 0, 12), (4, 6, 13), "m_ferro"), P((12, 0, 12), (13, 6, 13), "m_ferro")])
bloco("arquivo", [P((1, 0, 1), (15, 16, 14), "m_verde")] + [P((2, 1 + k * 7.6, 14), (14, 7.6 + k * 7.6, 14.8), "m_cinza") for k in (0, 1)] + [P((6, 5 + k * 7.6, 14.8), (10, 6 + k * 7.6, 15.6), "m_latao") for k in (0, 1)], [P((1, 0, 1), (15, 16, 14), "m_verde"), P((2, 1, 14), (14, 7.6, 14.8), "m_cinza"), P((2, 8.6, 6), (14, 15.2, 20), "m_cinza"), P((3, 10, 14.5), (13, 15.6, 19), "m_papel")])
bloco("poltrona", [P((1, 4, 3), (15, 8, 14), "m_estofado"), P((1, 6, 1), (15, 20, 4), "m_estofado"), P((0, 0, 2), (1.6, 11, 14), "m_escuro"), P((14.4, 0, 2), (16, 11, 14), "m_escuro")])
bloco("tv", *[[P((1, 3, 3), (15, 14, 13), "m_madeira"), P((2, 4.6, 13), (11, 13, 13.4), "m_luz" if k else "m_escuro"), P((12, 10, 13), (14, 12, 13.8), "m_latao"), P((12, 7, 13), (14, 9, 13.8), "m_latao"), P((3, 0, 4), (4.4, 3, 12), "m_madeira"), P((11.6, 0, 4), (13, 3, 12), "m_madeira")] for k in (0, 1)])
bloco("papel", [P((4, 0, 4), (12, .3, 13), "m_papel", ((8, 0, 8), "y", 22.5))], [P((4, 0, 4), (12, .3, 13), "m_papel", ((8, 0, 8), "y", 22.5)), P((3, .3, 2), (11, .6, 11), "m_papel", ((8, 0, 8), "y", -22.5))])
bloco("foto_a", [P((1, 2, 0), (15, 14, 1), {"*": "m_madeira", "south": "f_familia"}, None, ("south",))], [P((1, 2, 0), (15, 14, 1), {"*": "m_madeira", "south": "f_familia2"}, None, ("south",))], [P((1, 2, 0), (15, 14, 1), {"*": "m_madeira", "south": "f_passageiros"}, None, ("south",))], [P((1, 0, 0), (15, 16, .6), {"*": "m_madeira", "south": "p_filme"}, None, ("south",))])
bloco("pilha", [P((5, 0, 6), (11, 2, 8), "m_latao"), P((11, .6, 6.6), (11.8, 1.4, 7.4), "m_cinza"), P((5, 0, 9), (9, 2, 11), "m_escuro"), P((9, 0, 9), (11, 2, 11), "m_latao")])
bloco("chave", [P((6, 0, 3), (7, .8, 11), "m_latao"), P((4.5, 0, 9.5), (8.5, .8, 13), "m_latao"), P((7, 0, 3), (9, .8, 4), "m_latao"), P((7, 0, 5), (8.4, .8, 6), "m_latao")])
bloco("alicate", [P((5, 0, 2), (6.4, 1, 14), "m_vermelho", ((8, 0, 8), "y", 22.5)), P((8, 0, 2), (9.4, 1, 14), "m_vermelho", ((8, 0, 8), "y", -22.5)), P((6, 0, 1), (10, 1.2, 5), "m_ferro")])
bloco("galao", [P((4, 0, 5), (12, 11, 11), "m_vermelho"), P((5, 11, 6), (7, 13, 8), "m_escuro"), P((8, 11, 7), (11.6, 12.6, 9), "m_vermelho")])
bloco("lixeira", [P((3, 0, 3), (13, 13, 13), "m_verde"), P((2.4, 12, 2.4), (13.6, 14, 13.6), "m_ferro"), P((5, 9, 2.6), (11, 11.6, 13.4), "m_escuro")])
bloco("gravador", [P((3, 0, 5), (13, 4, 12), "m_escuro"), P((4, 4, 6), (12, 4.4, 9), "m_cinza"), P((4, 4, 10), (5.5, 5, 11.4), "m_vermelho"), P((6, 4, 10), (7.5, 5, 11.4), "m_cinza"), P((8, 4, 10), (9.5, 5, 11.4), "m_cinza")])
bloco("mochila", [P((3, 0, 5), (13, 12, 11), "m_amarelo"), P((4, 1, 11), (12, 6, 13), "m_amarelo"), P((6, 12, 7), (10, 13.4, 8), "m_couro"), P((7.4, 4, 13), (8.6, 5, 13.4), "m_latao")])
bloco("corrente", [P((0, 5, 7), (16, 6.4, 8.4), "m_ferro", ((8, 8, 8), "z", 22.5)), P((0, 9, 7), (16, 10.4, 8.4), "m_ferro", ((8, 8, 8), "z", -22.5)), P((5.6, 5, 8), (10.4, 11, 10.6), "m_latao"), P((6.4, 11, 8.6), (9.6, 13.6, 9.8), "m_ferro")])
bloco("alcapao", [P((0, 0, 0), (16, 2, 16), "m_ferro"), P((6, 2, 11), (10, 3, 12), "m_escuro"), P((1, 2, 1), (15, 2.4, 2.4), "m_amarelo"), P((1, 2, 13.6), (15, 2.4, 15), "m_amarelo")])
bloco("fita", [P((6.5, 6, 15), (9.5, 9, 16.6), "m_vermelho"), P((6.6, 1, 15.4), (7.8, 6, 16.2), "m_vermelho"), P((8.2, 2, 15.4), (9.4, 6, 16.2), "m_vermelho")])
bloco("projetor", *[[P((3, 5, 3), (13, 12, 13), "m_cinza"), P((6, 7, 13), (10, 11, 16), "m_luz" if k else "m_escuro"), P((4, 12, 4), (6, 16, 9), "m_escuro"), P((9, 12, 6), (11, 16, 12), "m_escuro"), P((6, 0, 6), (10, 5, 10), "m_ferro")] for k in (0, 1)])
bloco("entulho", [P((1, 0, 2), (9, 3, 10), "concreto", ((8, 0, 8), "y", 22.5)), P((7, 0, 7), (15, 5, 14), "tijolo", ((8, 0, 8), "y", -22.5)), P((3, 2, 8), (13, 3.2, 10), "m_madeira", ((8, 0, 8), "y", 45)), P((10, 0, 2), (13, 2, 5), "concreto")])
bloco("cartaz", *[[P((1, 0, 0), (15, 16, .5), {"*": "m_papel", "south": "p_filme" if k else "f_passageiros"}, None, ("south",))] for k in (0, 1)])
# ---- marcas do que aconteceu: sangue, maos, lodo, tabuas, corpos, carros e tumulos
D_ = 64; yd, xd = np.mgrid[0:D_, 0:D_]; X_, Y_ = xd / D_ * 2 - 1, yd / D_ * 2 - 1; rd = np.random.default_rng(77)
def tinta(n, a, cor, corte=.5):
    q = ruido(D_, D_, 9, rd) * .6 + ruido(D_, D_, 3, rd) * .4; v = a + (q - .5) * .9; c = np.zeros((D_, D_, 4)); c[..., :3] = np.array(cor) * (.55 + .75 * q)[..., None]; c[(v > corte) & (v < corte + .12), :3] *= .55; c[..., 3] = np.where(v > corte, 255, 0); salva(n, c)
SG = (74, 12, 9); pingos = np.zeros((D_, D_))
for _ in range(22): px_, py_, rr = *rd.uniform(-.9, .9, 2), rd.uniform(.03, .10); pingos = np.maximum(pingos, np.clip(1.6 - np.hypot(X_ - px_, Y_ - py_) / rr, 0, 1))
tinta("d_poca", np.maximum(np.clip(1.25 - np.hypot(X_ * 1.1, Y_) * 1.25, 0, 1), pingos * .9), SG); tinta("d_pingos", pingos, SG, .6)
faixa_ = np.zeros((D_, D_))
for c_ in (-.42, -.18, .1, .34): faixa_ = np.maximum(faixa_, np.clip(1.15 - abs(X_ - c_ - .05 * np.sin(Y_ * 3 + c_ * 9)) / .11, 0, 1) * (.72 + .3 * rd.random()))
tinta("d_arrasto", faixa_, SG, .62)
pes = np.zeros((D_, D_))
for px_, py_ in ((-.35, .55), (.3, -.35)): pes = np.maximum(pes, np.clip(1.5 - np.hypot((X_ - px_) / .17, (Y_ - py_) / .24), 0, 1)); pes = np.maximum(pes, np.clip(1.5 - np.hypot((X_ - px_) / .12, (Y_ - py_ - .36) / .13), 0, 1)); [pes := np.maximum(pes, np.clip(1.6 - np.hypot(X_ - px_ - k * .075, Y_ - py_ + .30 - abs(k) * .02) / .045, 0, 1)) for k in range(-2, 3)]
tinta("d_pes", pes, SG, .7)
def maos(lista):
    a = np.zeros((D_, D_))
    for hx, hy, e, desce in lista:
        u, v = (X_ - hx) / e, (Y_ - hy) / e; g = lambda cx_, cy_, rx, ry: np.clip(1.6 - np.hypot((u - cx_) / rx, (v - cy_) / ry), 0, 1)
        for q in ((0, 0, .34, .30), (-.32, -.52, .08, .28), (-.11, -.64, .08, .32), (.12, -.62, .08, .31), (.33, -.48, .07, .25), (-.52, -.06, .22, .09)): a = np.maximum(a, g(*q))
        for k in (-.22, 0, .22): a = np.maximum(a, np.clip(1.4 - abs(u - k) / .08, 0, 1) * (v > 0) * np.clip(1.25 - v / (desce + abs(k)), 0, 1))
    return a
tinta("w_maos", maos([(-.45, -.35, .42, 1.6), (.35, -.1, .42, 2.0)]), SG, .68); tinta("w_mancha", np.maximum(np.clip(1.1 - np.hypot(X_ * 1.2, Y_ + .3) * 1.5, 0, 1), np.max([np.clip(1.3 - abs(X_ - c_) / .05, 0, 1) * (Y_ > -.4) * (Y_ < l_) for c_, l_ in ((-.4, .3), (-.2, .8), (.02, .55), (.24, .95), (.42, .2))], 0)), SG, .55)
unhas = np.zeros((D_, D_))
for ox, oy in ((-.5, -.5), (.2, -.2), (-.3, .3)):
    for k in range(4): unhas = np.maximum(unhas, np.clip(1.5 - abs(X_ - ox - k * .13 - (Y_ - oy) * .22) / .028, 0, 1) * (abs(Y_ - oy - k * .04) < .42))
tinta("w_unhas", unhas, (150, 142, 122), .8); tinta("w_mofo", np.clip(.95 - (Y_ + 1) * .36, 0, 1) * .8 + .08, (22, 28, 22), .55); tinta("d_folhas", np.where(rd.random((D_ // 4, D_ // 4)).repeat(4, 0).repeat(4, 1) > .74, .85, 0.), (74, 58, 34), .6)
bloco("sangue", *[[P((0, .1, 0), (16, .25 + k * .05, 16), t, None, ("up", "down"))] for k, t in enumerate(("d_poca", "d_arrasto", "d_pes", "d_pingos"))])
bloco("marca_parede", *[[P((0, 0, .05), (16, 16, .2 + k * .05), t, None, ("south", "north"))] for k, t in enumerate(("w_maos", "w_mancha", "w_unhas", "w_mofo"))])
bloco("folhas_secas", [P((0, .05, 0), (16, .15, 16), "d_folhas", None, ("up", "down"))])
bloco("tapume", [P((-1, 1, 0), (17, 4.6, 1.2), "m_madeira", ((8, 8, 8), "z", 0)), P((-2, 6, .6), (18, 9.8, 1.9), "tabua", ((8, 8, 8), "z", 22.5)), P((-1, 10.8, 0), (17, 14.6, 1.3), "m_madeira", ((8, 8, 8), "z", 0))], [P((-2, 3, 0), (18, 6.8, 1.2), "tabua", ((8, 8, 8), "z", -22.5)), P((-2, 8, .8), (18, 11.8, 2), "m_madeira", ((8, 8, 8), "z", 22.5))])
le = suja(D_, D_, (150, 146, 132), rd, .06, 0, .4); le[..., :3] *= (.8 + .28 * np.sin(xd * .35 + 3 * ruido(D_, D_, 12, rd)))[..., None]; k_ = np.hypot(X_ + .1, Y_ + .45) + (ruido(D_, D_, 7, rd) - .5) * .5 < .38; le[k_, :3] = np.array(SG) * 1.15; salva("m_lencol", le)
sa = suja(D_, D_, (24, 25, 27), rd, .12, 0, .3); sa[abs(xd - 32) < 1.5, :3] = 92; sa[..., :3] *= (.75 + .4 * abs(np.sin(xd * .3 + yd * .12)))[..., None]; salva("m_saco", sa)

bloco("corpo", *[[P((3.4, 0, 9), (12.6, 4.6, 15.4), t, ((8, 0, 12), "y", 0), ("up",)), P((5.6, 1, 10.4), (10.4, 6.2, 14.6), t), P((1.8, 0, 1), (14.2, 5, 9.4), t, None, ("up",)), P((3, 4, 2), (13, 6, 8.4), t), P((3, 0, -13), (13, 4, 1.4), t), P((3.4, 3, -12), (7.6, 4.8, 1), t), P((8.6, 3, -12), (12.8, 4.8, 1), t), P((3.6, 0, -15.6), (12.4, 5.8, -12.6), t)] + ([P((13.6, 0, 3), (17.6, 1.2, 5), "m_pele"), P((17.2, 0, 2.6), (20, .9, 5.2), "m_pele")] if t == "m_lencol" else []) for t in ("m_lencol", "m_saco")])
salva("m_pele", suja(N, N, (120, 122, 108), rd, .10, 0, .4))
placa("p_tumulo", ["1987", "23:47"], (96, 98, 92), (30, 30, 28), 48, 48, .0)
bloco("tumulo", [P((2, 0, 1), (14, 12, 4), {"*": "concreto", "south": "p_tumulo"}, None, ("south",)), P((3.4, 12, 1), (12.6, 14, 4), "concreto"), P((1, 0, 0), (15, 1.4, 5), "concreto")], [P((7, 0, 1.6), (9, 20, 3.4), "m_madeira"), P((2.6, 13, 1.4), (13.4, 15, 3.6), "m_madeira")])
for n_, c_ in (("branco", (128, 126, 114)), ("azul", (44, 60, 78)), ("vinho", (84, 34, 30)), ("queimado", (36, 32, 30))):
    q = suja(D_, D_, c_, rd, .12, .30 if n_ != "queimado" else .5, .4, .25, .25); q[..., :3] *= (1 - np.clip((yd / D_ - .55) * 1.1, 0, .5))[..., None]; salva("m_carro_" + n_, q)
vd = suja(D_, D_, (22, 28, 30), rd, .2); vd[((xd + yd) % 41 < 4), :3] += 22; [vd.__setitem__((abs((xd - 40) * np.sin(a) - (yd - 22) * np.cos(a)) < .7) & (np.hypot(xd - 40, yd - 22) < 26), [92, 100, 100, 255]) for a in np.arange(7) * .47]; salva("m_vidro_carro", vd)
def carro(cor, tras):
    """z vai do para-choque da frente (16) ao de tras (-46); cada bloco leva metade"""
    t = "m_carro_" + cor; TD = ("north", "south", "east", "west", "up", "down"); o = []; dz = 32 if tras else 0; lim = (-46, -14) if tras else (-14, 16)
    def c(x0, y0, z0, x1, y1, z1, tex, rot=None):
        a_, b_ = max(z0, lim[0]), min(z1, lim[1])
        if a_ < b_: o.append(P((x0, y0, a_ + dz), (x1, y1, b_ + dz), tex, ((rot[0][0], rot[0][1], rot[0][2] + dz), *rot[1:]) if rot else None, TD))
    c(-5, 3.6, -44, 21, 10, 14.6, t); c(-4.6, 10, -44, 20.6, 11.6, -29, t); c(-4.6, 10, 0, 20.6, 11.4, 14, t); c(-4.8, 9.8, -30, 20.8, 11.4, 1, t)
    c(-3.4, 11.4, -28, 19.4, 17.6, -5, "m_vidro_carro"); c(-3.6, 17.4, -27, 19.6, 18.8, -7, t)
    for x in (-3.7, 18.7):
        for z in (-28.2, -17.4, -6.4): c(x, 11.2, z, x + 1, 17.8, z + 1.3, t)
    if not tras: o.append(P((-3.2, 11, -6.2), (19.2, 19.2, -5), "m_vidro_carro", ((8, 11, -5.6), "x", -45 if cor != "queimado" else -22.5), TD))
    else: o.append(P((-3.2, 11, 4.2), (19.2, 18.6, 5.4), "m_vidro_carro", ((8, 11, 4.8), "x", 22.5), TD))
    c(-5.6, 4, 14.4, 21.6, 6.4, 16, "m_cinza"); c(-5.6, 4, -46, 21.6, 6.4, -44, "m_cinza"); c(2, 6.8, 14.4, 14, 9.4, 15, "m_escuro")
    for x in (-3.6, 14.6): c(x, 6.6, 14.4, x + 5, 9.8, 15.2, "m_papel" if cor != "queimado" else "m_escuro"); c(x, 6.8, -44.8, x + 5, 9.6, -44, "m_vermelho")
    for x in (-5.4, 18.2):
        for z in (6.6, -36.5):
            if lim[0] <= z <= lim[1]:
                for a_ in (0, 45): o.append(P((x, .1 if a_ == 0 else .1, z - 4.4 + dz), (x + 3.2, 8.9, z + 4.4 + dz), "m_escuro", ((x, 4.5, z + dz), "x", a_) if a_ else None, TD))
                o.append(P((x - .3 if x < 0 else x + .4, 2.4, z - 2.1 + dz), (x + 2.8 if x < 0 else x + 3.5, 6.6, z + 2.1 + dz), "m_ferro", None, TD))
    return o
# lanterna na mao
modelo("lanterna", [P((6.8, 6, 2), (9.2, 8.4, 11), "m_escuro"), P((6.2, 5.4, -1), (9.8, 9, 2), "m_cinza"), P((6.6, 5.8, -1.3), (9.4, 8.6, -1), "m_luz"), P((7.5, 8.4, 5), (8.5, 8.9, 6.5), "m_vermelho")], True, extra={"display": {"firstperson_righthand": {"rotation": [4, 6, 0], "translation": [1, 3.4, -2.5], "scale": [.85, .85, .85]}, "thirdperson_righthand": {"translation": [0, 2, -1], "scale": [.8, .8, .8]}}})
# ---- moveis do mod anterior, envelhecidos
VELHOS = "mesa cadeira sofa armario pia fogao privada pia_banheiro espelho leito monitor soro trilho banco_a banco_b radio planta louca livro relogio mala cama_cabeca cama_pe berco".split()
for n in VELHOS:
    fs = sorted(Q.glob(f"models/block/{n}_[0-9].json")); MODELOS[n] = len(fs)
    for f in fs: t = f.read_text("utf8").replace("quemsonha:", "setealem:"); esc(A / f"models/block/{f.name}", json.loads(t))
    for f in fs:
        for t in set(re.findall(r"quemsonha:block/(\w+)", f.read_text("utf8"))):
            a = np.asarray(Image.open(Q / f"textures/block/{t}.png").convert("RGBA"), float).copy(); h, w = a.shape[:2]; c = a[..., :3].mean(2, keepdims=True); a[..., :3] = (a[..., :3] * .62 + c * .38) * .66 * (.72 + .5 * ruido(w, h, 5, r))[..., None]; salva(t, a) if h == w else Image.fromarray(np.clip(a, 0, 255).astype("uint8")).save(B / f"{t}.png")
for n in MODELOS:
    k = MODELOS[n]; esc(A / f"blockstates/{n}.json", {"variants": {f"facing={l},n={i}": {"model": f"setealem:block/{n}_{min(i, k - 1)}", "y": g} for i in range(4) for l, g in (("south", 0), ("west", 90), ("north", 180), ("east", 270))}})
for n in CUBOS:
    esc(A / f"models/block/{n}.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"setealem:block/{n}"}})
    v = [{"model": f"setealem:block/{n}"}] if n in ("asfalto_faixa", "azulejo", "piso_hospital", "tabua", "telha", "tijolo", "papel_parede", "vidro_sujo", "janela_acesa", "janela_escura", "calcada", "forro", "ferrugem") or n.startswith("reboco") else [{"model": f"setealem:block/{n}", "y": g} for g in (0, 90, 180, 270)]
    if n.startswith("reboco"): esc(A / f"models/block/{n}_liso.json", {"parent": "minecraft:block/cube_all", "textures": {"all": f"setealem:block/{n}_liso"}}); v = [{"model": f"setealem:block/{n}_liso"}]   # parede inteira, sem pedaco caido
    esc(A / f"blockstates/{n}.json", {"variants": {"": v}})
print(len(CUBOS), "cubos;", len(MODELOS), "objetos:", " ".join(f"{k}:{v}" for k, v in MODELOS.items()))
