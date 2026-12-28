"""As criaturas e as pessoas, esculpidas em cubinhos. Frente = -Z, direita delas = +X, pes em y 0, 1 = um bloco. python ferramentas/gerar_gente.py"""
import sys
from base import *
CORPO, OLHOS = 0, 1
class Bicho:
    """cada osso tem formas; a ultima forma que cobre um cubinho da a cor dele. cor(p) recebe os pontos (n,3) e devolve (n,3); fura = tira"""
    def __init__(s, v, seed): s.v, s.r, s.M, s.f = v, np.random.default_rng(seed), Modelo(64), {}; s.fino = ('cabe', 'quei', 'mao_')
    def osso(s, n, pai, p): s.M.osso(n, pai, p); s.f[n] = []
    def capsula(s, o, a, b, r1, r2=None, cor=None, g=CORPO, chato=(1, 1, 1)): s.f[o].append(("c", np.array(a, float), np.array(b, float), r1, r2 if r2 is not None else r1, cor, g, np.array(chato, float)))
    def caixa(s, o, c, m, r=.03, cor=None, g=CORPO): s.f[o].append(("b", np.array(c, float), np.array(m, float), r, 0, cor, g, np.ones(3)))
    def bola(s, o, c, m, cor=None, g=CORPO): s.f[o].append(("e", np.array(c, float), np.array(m, float), 0, 0, cor, g, np.ones(3)))
    def fura(s, o, c, m, fundo=(6, 5, 6)): s.f[o].append(("f", np.array(c, float), np.array(m, float), 0, 0, fundo, CORPO, np.ones(3)))
    def _dentro(s, f, p):
        t, a, b, r1, r2, *_ , ch = f
        if t == "c":
            d = b - a; k = np.clip(((p - a) @ d) / max(d @ d, 1e-9), 0, 1); q = (p - (a + k[:, None] * d)) / ch; return np.linalg.norm(q, axis=1) - (r1 + (r2 - r1) * k)
        if t == "b": q = np.abs(p - a) - (b - r1); return np.linalg.norm(np.maximum(q, 0), axis=1) + np.minimum(q.max(1), 0) - r1
        return (np.linalg.norm((p - a) / b, axis=1) - 1) * b.min()
    def salvar(s, nome):
        M = s.M; pal = {}; faces = []
        for o, fs in s.f.items():
            if not fs: continue
            v = s.v * (.5 if o[:4] in s.fino else 1)
            lo, hi = np.full(3, 9e9), np.full(3, -9e9)
            for t, a, b, r1, r2, c, g, ch in fs:
                if t == "f": continue
                l, h = (np.minimum(a, b) - max(r1, r2) * ch.max(), np.maximum(a, b) + max(r1, r2) * ch.max()) if t == "c" else (a - b, a + b); lo, hi = np.minimum(lo, l), np.maximum(hi, h)
            i0, i1 = np.floor(lo / v).astype(int) - 1, np.ceil(hi / v).astype(int) + 1; n = i1 - i0; g3 = np.stack(np.meshgrid(*[np.arange(k) for k in n], indexing="ij"), -1).reshape(-1, 3); p = (g3 + i0 + .5) * v
            ch = np.zeros(len(p), bool); cor = np.zeros((len(p), 3)); gr = np.zeros(len(p), int); furo = np.zeros(len(p), bool)
            for f in fs:
                d = s._dentro(f, p); m = d < 0
                if f[0] == "f": 
                    borda = (d >= 0) & (d < v * 1.05) & ch; ch &= ~m; furo |= m; cor[borda] = f[5]; continue
                c = f[5](p[m], s.r) if callable(f[5]) else np.tile(np.array(f[5], float), (m.sum(), 1)); cor[m] = c; gr[m] = f[6]; ch |= m
            C = ch.reshape(n); K = cor.reshape(*n, 3); Gr = gr.reshape(n); Z = np.pad(C, 2).astype(float)
            for eixo in range(3):
                for lado in (1, -1):
                    viz = np.roll(np.pad(C, 1), -lado, eixo)[1:-1, 1:-1, 1:-1]; sai = C & ~viz; ix = np.argwhere(sai); u, w = [e for e in range(3) if e != eixo]
                    if not len(ix): continue
                    q = ix + 2; q[:, eixo] += lado; oc = np.zeros(len(ix))                    # sombra nos cantos: vizinhos ocupados na frente da face
                    for a in (-1, 0, 1):
                        for b in (-1, 0, 1): z = q.copy(); z[:, u] += a; z[:, w] += b; oc += Z[z[:, 0], z[:, 1], z[:, 2]]
                    c = K[ix[:, 0], ix[:, 1], ix[:, 2]] * (1 - .085 * oc)[:, None]; gg = Gr[ix[:, 0], ix[:, 1], ix[:, 2]]; c = np.clip(np.round(c / 5) * 5, 0, 250).astype(int)
                    ordem = np.lexsort((ix[:, w], ix[:, u], ix[:, eixo])); ant = None
                    for k in ordem:
                        cc = tuple(c[k]); a = ix[k]
                        if ant and ant[0] == cc and ant[1][eixo] == a[eixo] and ant[1][u] == a[u] and ant[1][w] + ant[2] == a[w] and ant[3] == gg[k]: ant[2] += 1; continue
                        if ant: faces.append((o, eixo, lado, u, w, i0, ant, v))
                        ant = [cc, a, 1, gg[k]]
                    if ant: faces.append((o, eixo, lado, u, w, i0, ant, v))
        for f in faces: pal.setdefault(f[6][0], len(pal))
        L = 32 if len(pal) <= 1024 else 64; M.lado = L; M.im = np.zeros((L, L, 4))
        for c, k in pal.items(): M.im[k // L, k % L] = [*c, 255]
        for o, eixo, lado, u, w, i0, (c, a, t, g), v in faces:
            k = pal[c]; tu, tv = (k % L + .5) / L, (k // L + .5) / L; b = (a + i0).astype(float); b[eixo] += lado > 0; P = []
            for du, dw in ((0, 0), (1, 0), (1, t), (0, t)): z = b.copy(); z[u] += du; z[w] += dw; z = z * v; z[eixo] += lado * .0012 * (M.i(o) % 6); P.append((*z, tu, tv))
            sinal = np.cross(np.eye(3)[u], np.eye(3)[w])[eixo] * lado
            M.quad(o, int(g), tuple(float(x) for x in np.eye(3)[eixo] * lado), P if sinal < 0 else P[::-1])
        M.salvar(nome)
def mancha(base, var=.12, veio=None, forca=.35, esc=.09, seed=1):
    """cor com granulado e manchas maiores; veio = outra cor que aparece em manchas"""
    rr = np.random.default_rng(seed); fase = rr.random((4, 3)) * 6.28; dire = rr.normal(size=(4, 3))
    def f(p, r):
        k = sum(np.sin(p @ (dire[i] / np.linalg.norm(dire[i]) * (2 + i) / esc / 2) + fase[i, 0]) for i in range(4)) / 4; c = np.array(base, float) * (1 + var * (r.random(len(p)) - .5) * 1.6 + var * k)[:, None]
        if veio is not None: m = np.clip((k - .15) * 4, 0, 1)[:, None] * forca * 2; c = c * (1 - np.minimum(m, 1)) + np.array(veio, float) * np.minimum(m, 1)
        return c
    return f
def faixas(f, cor, onde):
    def g(p, r): c = f(p, r); m = onde(p); c[m] = np.array(cor, float) * (1 + .2 * (r.random(m.sum()) - .5))[:, None]; return c
    return g
def gente(nome, seed=1, h=1.8, pele=(150, 146, 136), veia=(96, 100, 98), roupa=(58, 62, 66), calca=(40, 40, 46), sapato=(24, 22, 22), cabelo=(26, 22, 20), modo="curto", olho="oco", saia=None, magro=1., braco=1., capa=None, dedos=0, boca="fenda", gravata=None, bone=None, molhado=None, v=1 / 26):
    B = Bicho(v, seed); e = h / 1.8; Y = lambda y: y * e; sk = mancha(pele, .10, veia, .45, .07, seed); ro = mancha(roupa, .12, tuple(k * .55 for k in roupa), .5, .16, seed + 1); ca = mancha(calca, .12, tuple(k * .6 for k in calca), .4, .16, seed + 2); hb = mancha(cabelo, .3, None, 0, .05, seed + 3); m = magro * e ** .5
    if molhado:
        r0, c0 = ro, ca; esc = lambda f, y: (lambda p, r: f(p, r) * (1 - .45 * np.clip((y - p[:, 1]) * 2.2, 0, 1))[:, None]); ro, ca = esc(r0, Y(1.25)), esc(c0, Y(1.0))
    B.osso("quadril", None, (0, Y(.92), 0)); B.osso("tronco", "quadril", (0, Y(1.0), 0)); B.osso("cabeca", "tronco", (0, Y(1.47), .01)); B.osso("queixo", "cabeca", (0, Y(1.585), .05))
    for s, l in ((1, "_d"), (-1, "_e")):
        B.osso("braco" + l, "tronco", (s * .225 * m, Y(1.38), 0)); B.osso("ante" + l, "braco" + l, (s * .265 * m, Y(1.38) - .29 * e * braco, 0)); B.osso("mao" + l, "ante" + l, (s * .275 * m, Y(1.38) - .57 * e * braco, -.02)); B.osso("perna" + l, "quadril", (s * .10 * m, Y(.90), 0)); B.osso("canela" + l, "perna" + l, (s * .105 * m, Y(.48), 0))
    B.caixa("quadril", (0, Y(.95), 0), (.165 * m, .10 * e, .105 * m), .05, ca if not saia else mancha(saia, .12, None, 0, .1, seed))
    R2 = capa and mancha(capa, .10, tuple(k * .6 for k in capa), .4, .2, seed) or ro
    B.capsula("tronco", (0, Y(1.02), 0), (0, Y(1.33), 0), .155 * m, .185 * m, R2, chato=(1.08, 1, .66)); B.caixa("tronco", (0, Y(1.35), .005), (.215 * m, .075 * e, .095 * m), .06, R2); B.capsula("tronco", (0, Y(1.40), .01), (0, Y(1.52), .0), .062 * m, .055 * m, sk)
    if gravata: B.caixa("tronco", (0, Y(1.36), -.10 * m), (.05, .07 * e, .035), .01, (186, 184, 172)); B.caixa("tronco", (0, Y(1.24), -.118 * m), (.026, .15 * e, .022), .008, gravata)
    if not capa: B.caixa("tronco", (0, Y(1.0), 0), (.17 * m, .03 * e, .112 * m), .03, tuple(k * .5 for k in calca))
    if saia or capa:
        s_ = mancha(saia or capa, .12, tuple(k * .55 for k in (saia or capa)), .5, .14, seed + 5); B.capsula("quadril", (0, Y(.98), 0), (0, Y(.52 if saia else .62), 0), .16 * m, .245 * m, s_, chato=(1, .3, .78)); B.fura("quadril", (0, Y(.44), 0), (.21 * m, .13 * e, .15 * m), tuple(k * .2 for k in (saia or capa)))
    for s, l in ((1, "_d"), (-1, "_e")):
        x = s * .245 * m; y0, y1, y2 = Y(1.38), Y(1.38) - .29 * e * braco, Y(1.38) - .57 * e * braco
        B.capsula("braco" + l, (x, y0, 0), (s * .265 * m, y1, 0), .068 * m, .054 * m, R2); B.capsula("ante" + l, (s * .265 * m, y1, 0), (s * .275 * m, y2 + .03, -.02), .054 * m, .046 * m, R2); B.capsula("ante" + l, (s * .274 * m, y2 + .045, -.018), (s * .275 * m, y2, -.02), .037 * m, .036 * m, sk)
        B.caixa("mao" + l, (s * .275 * m, y2 - .045 * e, -.025), (.026, .05 * e, .045), .02, sk)
        for k in range(4): B.capsula("mao" + l, (s * .278 * m, y2 - .08 * e, -.062 + k * .026), (s * (.278 - .02) * m, y2 - (.14 + dedos) * e, -.068 + k * .03), .015, .010, sk)
        B.capsula("mao" + l, (s * .268 * m, y2 - .03 * e, -.06), (s * .25 * m, y2 - (.09 + dedos * .5) * e, -.09), .014, .011, sk)
        perna = sk if saia else ca; B.capsula("perna" + l, (s * .10 * m, Y(.90), 0), (s * .105 * m, Y(.48), 0), .088 * m, .066 * m, perna); B.capsula("canela" + l, (s * .105 * m, Y(.48), 0), (s * .105 * m, Y(.10), .01), .064 * m, .048 * m, perna); B.caixa("canela" + l, (s * .105 * m, Y(.045), -.045), (.055 * m, .045 * e, .125 * e), .03, sapato)
    # cabeca
    c = np.array((0, Y(1.665), -.005)); K = e ** .6; B.bola("cabeca", c + (0, .02 * K, .01), np.array((.112, .145, .128)) * K, sk); B.caixa("cabeca", c + (0, -.055 * K, -.045 * K), np.array((.074, .05, .075)) * K, .03, sk)
    esc = (5, 4, 5); B.caixa("queixo", c + (0, -.125 * K, -.045 * K), np.array((.066, .036, .068)) * K, .025, sk); boca != "normal" and B.fura("cabeca", c + (0, -.092 * K, -.10 * K), np.array((.052, .016 if boca != "aberta" else .05, .06)) * K, esc)
    if boca == "normal": B.caixa("cabeca", c + (0, -.088 * K, -.122 * K), (.030, .006, .010), .001, tuple(k * .55 for k in pele))
    else:
        for k in range(-2, 3): B.caixa("queixo", c + (k * .021 * K, -.092 * K, -.102 * K), (.007, .012, .007), .001, (150, 140, 112)); B.caixa("cabeca", c + (k * .021 * K + .01, -.078 * K, -.105 * K), (.007, .010, .007), .001, (150, 140, 112))
    B.bola("cabeca", c + (0, -.03 * K, -.132 * K), np.array((.018, .03, .026)) * K, sk)
    for s in (-1, 1):
        o = c + (s * .046 * K, .012 * K, -.112 * K)
        if olho == "oco": B.bola("cabeca", o + (0, .004, .012), np.array((.036, .038, .03)) * K, tuple(k * .45 for k in pele)); B.fura("cabeca", o, np.array((.027, .030, .042)) * K, (3, 2, 3)); B.caixa("cabeca", o + (0, 0, .016 * K), (.013, .013, .012), .001, (228, 232, 214), OLHOS)
        elif olho == "normal": B.caixa("cabeca", o + (0, 0, -.004), np.array((.022, .014, .012)) * K, .001, (206, 202, 194)); B.caixa("cabeca", o + (0, 0, -.012), np.array((.010, .014, .012)) * K, .001, (44, 30, 22)); B.caixa("cabeca", o + (0, .036 * K, -.004), np.array((.026, .007, .012)) * K, .001, cabelo)
        B.bola("cabeca", c + (s * .112 * K, -.01 * K, .015), np.array((.016, .034, .024)) * K, sk)
    if modo != "nada":
        B.bola("cabeca", c + (0, .068 * K, .012 * K), np.array((.124, .112, .140)) * K, hb); B.bola("cabeca", c + (0, .0, .055 * K), np.array((.121, .13, .095)) * K, hb)
    if modo in ("longo", "coque"):
        for s in (-1, 1): B.capsula("cabeca", c + (s * .10 * K, .03 * K, .02), c + (s * .115 * K, (-.22 if modo == "longo" else -.06) * K, .02), .034, .022, hb)
    if modo == "longo": B.caixa("cabeca", c + (0, -.12 * K, .10 * K), np.array((.11, .19, .035)) * K, .02, hb)
    if modo == "coque": B.bola("cabeca", c + (0, .10 * K, .15 * K), (.06, .06, .055), hb)
    if modo == "molhado":                              # mechas coladas no rosto
        for k in (0, 1, 2, 5, 8, 9, 10): a = (k - 5) * .30 + (.12 if k == 5 else 0); x, z = np.sin(a) * .118 * K, -np.cos(a) * .125 * K; d = .13 + .16 * abs(np.sin(k * 2.3)) if abs(k - 5) > 1 else .05 + .05 * (k % 2); B.capsula("cabeca", c + (x, .08 * K, z), c + (x * 1.04, -d * K, z * 1.03), .020, .012, hb)
        B.caixa("cabeca", c + (0, -.16 * K, .09 * K), np.array((.115, .25, .035)) * K, .02, hb)
    if bone: bb = mancha(bone, .1, None, 0, .1, seed); B.caixa("cabeca", c + (0, .115 * K, .0), np.array((.132, .045, .14)) * K, .03, bb); B.caixa("cabeca", c + (0, .155 * K, -.01), np.array((.15, .025, .155)) * K, .02, bb); B.caixa("cabeca", c + (0, .078 * K, -.155 * K), np.array((.105, .010, .065)) * K, .005, (14, 14, 16)); B.caixa("cabeca", c + (0, .12 * K, -.142 * K), (.026, .02, .010), .002, (150, 124, 60))
    if capa: hd = mancha(capa, .1, None, 0, .1, seed); B.bola("cabeca", c + (0, .045 * K, .062 * K), np.array((.152, .165, .15)) * K, hd); B.caixa("tronco", (0, Y(1.46), .03), (.13, .05, .11), .04, hd)
    B.salvar(nome)
def observador():
    B = Bicho(1 / 17, 5); B.fino = ('mao_', 'cabe', 'face'); pt = mancha((27, 30, 32), .22, (12, 13, 15), .5, .22, 3); os_ = mancha((40, 43, 44), .2, (20, 21, 23), .5, .15, 4); carne = mancha((52, 14, 14), .3, (24, 5, 7), .5, .08, 6); E = 4.6
    B.osso("quadril", None, (0, 2.2, 0)); B.osso("tronco", "quadril", (0, 2.4, 0)); B.osso("cabeca", "tronco", (0, 3.75, 0)); B.osso("face_d", "cabeca", (.27, 4.15, .05)); B.osso("face_e", "cabeca", (-.27, 4.15, .05))
    B.capsula("quadril", (-.12, 2.2, 0), (.12, 2.2, 0), .15, None, pt); B.capsula("tronco", (0, 2.3, 0), (0, 2.9, .02), .13, .19, pt, chato=(1.15, 1, .8)); B.capsula("tronco", (0, 2.9, .02), (0, 3.45, .02), .25, .30, pt, chato=(1.2, 1, .66)); B.caixa("tronco", (0, 3.52, .02), (.58, .12, .15), .09, pt); B.capsula("tronco", (0, 3.55, .02), (0, 3.85, -.02), .10, .085, pt)
    for k in range(6):                                 # costelas saltadas
        for s in (-1, 1): B.capsula("tronco", (s * .03, 2.86 + k * .11, -.20 - .012 * k), (s * (.24 + .012 * k), 2.80 + k * .11, -.08), .022, .02, os_)
    for k in range(9): B.bola("tronco", (0, 2.4 + k * .13, .17 + .012 * k), (.04, .045, .05), os_)
    for s, l in ((1, "_d"), (-1, "_e")):
        B.osso("braco" + l, "tronco", (s * .56, 3.5, .02)); B.osso("ante" + l, "braco" + l, (s * .64, 2.62, .04)); B.osso("mao" + l, "ante" + l, (s * .64, 1.72, -.02)); B.osso("perna" + l, "quadril", (s * .16, 2.15, 0)); B.osso("canela" + l, "perna" + l, (s * .17, 1.12, -.03))
        B.capsula("braco" + l, (s * .56, 3.5, .02), (s * .64, 2.62, .04), .115, .07, pt); B.bola("braco" + l, (s * .56, 3.52, .02), (.15, .14, .14), pt); B.capsula("ante" + l, (s * .64, 2.62, .04), (s * .64, 1.74, -.02), .078, .052, pt); B.bola("ante" + l, (s * .64, 2.62, .06), (.085, .09, .085), os_); B.caixa("mao" + l, (s * .64, 1.62, -.02), (.045, .12, .10), .03, pt)
        for k in range(4): z = -.11 + k * .062; B.capsula("mao" + l, (s * .645, 1.54, z), (s * .66, 1.22, z * 1.5), .030, .026, pt); B.capsula("mao" + l, (s * .66, 1.22, z * 1.5), (s * .61, .92 + .03 * (k % 2), z * 1.7 - .05), .028, .012, os_)
        B.capsula("mao" + l, (s * .62, 1.64, -.10), (s * .56, 1.36, -.20), .028, .013, pt)
        B.capsula("perna" + l, (s * .16, 2.15, 0), (s * .17, 1.12, -.03), .115, .072, pt); B.bola("perna" + l, (s * .17, 1.13, -.05), (.085, .10, .09), os_); B.capsula("canela" + l, (s * .17, 1.12, -.03), (s * .17, .12, .05), .074, .048, pt); B.caixa("canela" + l, (s * .17, .06, -.09), (.075, .06, .24), .04, pt)
    # a cabeca: por fora, um bloco liso, sem rosto. Ela abre no meio.
    B.caixa("cabeca", (0, 4.18, .10), (.27, .40, .18), .05, pt); B.caixa("cabeca", (0, 4.18, -.06), (.22, .35, .07), .02, carne); ol = [(-.10, 4.42), (.08, 4.38), (-.02, 4.29), (-.15, 4.24), (.14, 4.22), (.03, 4.16), (-.08, 4.10), (.12, 4.05), (-.13, 3.99), (.02, 3.98)]
    for x, y in ol: B.bola("cabeca", (x, y, -.12), (.050, .045, .04), (30, 6, 8)); B.caixa("cabeca", (x, y, -.155), (.030, .030, .03), .001, (236, 240, 222), OLHOS)
    for s, l in ((1, "_d"), (-1, "_e")):
        B.caixa("face" + l, (s * .145, 4.18, -.13), (.145, .42, .15), .04, pt); B.fura("face" + l, (s * .12, 4.18, .0), (.15, .36, .12), (70, 18, 18))
        for k in range(8): y = 3.86 + k * .092; B.capsula("face" + l, (s * .035, y, -.20), (s * -.03 if k % 2 == (s > 0) else s * .0, y + .01, -.12), .022, .008, (172, 164, 136))
    B.salvar("observador")
if __name__ == "__main__":
    observador()
    gente("passageiro_a", 11, 1.84, roupa=(58, 62, 66), gravata=(70, 22, 22), molhado=1, dedos=.03, modo="molhado", cabelo=(22, 20, 19)); gente("passageiro_b", 12, 1.7, (158, 150, 142), roupa=(104, 96, 78), saia=(74, 54, 50), modo="longo", cabelo=(34, 24, 18), molhado=1, magro=.92, dedos=.03)
    gente("passageiro_c", 13, 1.76, roupa=(74, 58, 40), calca=(52, 50, 44), modo="curto", cabelo=(92, 90, 86), molhado=1, magro=1.08); gente("passageiro_d", 14, 1.36, (162, 156, 148), roupa=(92, 40, 36), calca=(44, 50, 62), modo="curto", cabelo=(30, 22, 16), molhado=1, magro=.86)
    gente("afogado", 21, 2.15, (92, 112, 98), (44, 66, 58), roupa=(50, 60, 52), calca=(36, 44, 42), cabelo=(12, 18, 15), modo="molhado", magro=1.02, braco=1.38, dedos=.12, boca="aberta", molhado=1)
    gente("motorista", 31, 1.92, (86, 84, 80), (44, 46, 46), roupa=(44, 54, 72), calca=(28, 32, 42), gravata=(22, 24, 30), modo="curto", cabelo=(20, 20, 20), bone=(34, 42, 58), molhado=1, magro=1.05, dedos=.02)
    gente("motorista_vivo", 32, 1.86, (176, 132, 104), (150, 104, 80), roupa=(78, 98, 130), calca=(38, 42, 54), gravata=(30, 32, 40), modo="curto", cabelo=(70, 66, 62), bone=(48, 60, 84), olho="normal", boca="normal")
    gente("lia", 42, 1.56, (204, 162, 136), (184, 136, 110), roupa=(196, 158, 40), capa=(204, 164, 38), calca=(54, 62, 82), modo="longo", cabelo=(40, 26, 18), olho="normal", boca="normal", magro=.88)
    gente("sem_rosto", 43, 1.7, (150, 128, 112), (96, 82, 74), roupa=(110, 62, 64), calca=(48, 50, 62), modo="coque", cabelo=(30, 22, 18), olho="oco", boca="aberta", magro=.98, dedos=.05)
