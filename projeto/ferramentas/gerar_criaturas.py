"""Quem mora em Sete Alem, esculpido liso. python ferramentas/gerar_criaturas.py [nomes]   (--ver pasta = previa)"""
import sys, time
from escultura import *
C = lambda *a: np.array(a, float)
mist = lambda a, b, k: a * (1 - k[:, None]) + b * k[:, None]
W0, H0 = 2048, 1024
D0 = 12.                                             # na escultura os bracos ficam abertos; depois voltam
def sm(a, b, x): t = np.clip((x - a) / (b - a), 0, 1); return t * t * (3 - 2 * t)

def pele_tinta(o, q, cor, veia, vivo, morte):
    """q em medidas de cabeca/corpo de 1,80; vivo = corado; morte 0..1"""
    r1, r2, r3 = o.r; b = np.array(cor, float) * (.86 + .16 * r1 + .10 * r2 + .06 * r3)[:, None]
    if vivo: return b
    v = np.clip(1 - np.abs(ruido(q * (1, .5, 1), 4.6, 14)) * 10, 0, 1) * (.35 + .65 * r1); b = mist(b, C(*veia), np.clip(v * .55 + .55 * sm(.5, .85, r1) * morte, 0, 1)); m = sm(.62, .8, ruido(q, 3.4, 31) * .5 + .5); return mist(b, C(82, 58, 62), m * .42 * morte)

def unha(j, p, dorso, r, comp, solta=.12, torta=0.):
    """plaquinha curva em cima da ponta do dedo: j = ultima junta, p = ponta; devolve pontos, normais, uv, faces"""
    t = p - j; L = np.linalg.norm(t); t = t / L; d = dorso - t * (dorso @ t); d /= np.linalg.norm(d); l = np.cross(t, d); base = p - t * (comp - solta); P, N, U = [], [], []; us, an = np.linspace(0, 1, 6), np.linspace(-1.12, 1.12, 7)
    for u in us:
        for a in an: k = 1 - .30 * np.clip((u - .72) / .28, 0, 1) ** 2 * (1 if torta else abs(np.sin(a)) * 1.6); P.append(base + t * comp * u + l * np.sin(a) * r * 1.0 * k + d * (np.cos(a) * r * .55 + r * .55 - torta * max(0, u - .5) ** 2 * comp * 1.2)); m = l * np.sin(a) * .7 + d * np.cos(a); N.append(m / np.linalg.norm(m)); U.append(((1363 + 38 * u) / W0, (952 + 28 * (a / 1.12 + 1)) / H0))
    k = np.arange(42).reshape(6, 7); return np.array(P), np.array(N), np.array(U), tri(np.stack([k[:-1, :-1], k[:-1, 1:], k[1:, 1:], k[1:, :-1]], -1).reshape(-1, 4))
def cor_unha(vivo, pele):
    u = np.linspace(0, 1, 42)[None, :, None]; v = np.abs(np.linspace(-1, 1, 60))[:, None, None]; c = np.ones((60, 42, 3)) * (np.array(pele, float) * .45 + C(236, 178, 168) * .55 if vivo else np.array(pele, float) * .5 + C(120, 104, 70) * .5)
    lua = np.clip(1 - np.hypot(u / .22, v / .75), 0, 1) ** .5; c = c * (1 - lua * .35) + 235 * lua * .35 * (1 if vivo else .6); ponta = np.clip((u - .80 + .05 * v ** 2) / .05, 0, 1); c = c * (1 - ponta) + (C(238, 230, 218) if vivo else C(58, 48, 34)) * ponta
    return c * (1 - .28 * np.clip((v - .75) / .25, 0, 1)) * (1 - .25 * np.clip((.06 - u) / .06, 0, 1))

def pessoa(nome, h=1.8, pele=(150, 146, 136), veia=(96, 100, 98), camisa=(58, 62, 66), calca=(40, 40, 46), sapato=(22, 20, 20), cabelo=(26, 22, 20), modo="curto", tipo="morto", mulher=False, saia=None, capa=None, magro=1., braco=1., garras=0., gravata=None, bone=None, molhado=0., boca=1., seco=.5, rasga=0., xadrez=None, idade=0., casaco=False, seed=1, sangue=0., alga=0., crianca=False):
    """tipo: morto, vivo, liso (sem rosto)"""
    t0 = time.time(); e = h / 1.8; K = 1.09 * e ** .55 * (1.07 if crianca else 1); m = magro * e ** (.5 if not crianca else .72); morto = tipo != "vivo"; rnd = np.random.default_rng(seed); S = v3(m, e, m)
    cy = 164.6 * e; ce = v3(0, cy, -.5); OM, L1, L2 = v3(20, 138, 0), 29 * braco, 28 * braco; a = np.radians(D0); D = v3(np.sin(a), -np.cos(a), 0); LA = v3(np.cos(a), np.sin(a), 0); CO, PU = OM + D * L1, OM + D * (L1 + L2)
    ossos = [("quadril", None, (0, 92, 0)), ("tronco", "quadril", (0, 100, 0)), ("cabeca", "tronco", (0, 148, 2)), ("queixo", "cabeca", None)]
    baixo = v3(0, -1, 0); fica = np.radians(4.); BX = v3(np.sin(fica), -np.cos(fica), 0)
    for s, l in ((1, "_d"), (-1, "_e")):
        g = v3(s, 1, 1); ossos += [("braco" + l, "tronco", OM * g), ("ante" + l, "braco" + l, (OM + BX * L1) * g), ("mao" + l, "ante" + l, (OM + BX * (L1 + L2)) * g), ("perna" + l, "quadril", v3(9.5, 90, 0) * g), ("canela" + l, "perna" + l, v3(10, 48, -.5) * g)]
    ossos = [(n, p, tuple(ce + v3(0, -3.4, 1.2) * K) if n == "queixo" else tuple(np.array(v, float) * S)) for n, p, v in ossos]; X = Escultura(nome, ossos); ix = X.i
    UN = []
    # ------------------------------------------------------------ corpo (em 1,80; no fim e esticado para a altura certa)
    b = Barro((-48, -1, -22), (48, 152, 22), .42); z = lambda q: v3(0, 0, q); pano = "camisa"; w = capa or camisa
    largo = 1.12 if capa or casaco else 1.
    b.ovo((0, 124, .8), (16.6 * largo, 20, 10.6 * largo), 4, em=pano); b.ovo((0, 104, .3), (13.6 * largo, 18, 9.2 * largo), 6, em=pano); b.ovo((0, 89, .3), (18.0 * largo, 12, 11.6 * largo), 5, em=pano); b.ovo((0, 138, 2), (13, 6, 8), 5, em=pano)
    if mulher:
        for s in (1, -1): b.ovo((s * 6.6, 123, -7.4), (6.6, 7, 5.6), 5, em=pano)
    if idade: b.ovo((0, 104, -4.5), (12, 12, 9), 6, em=pano)
    for s in (1, -1):
        g = v3(s, 1, 1); om, co, pu, d, l = OM * g, CO * g, PU * g, D * g, LA * g; mg = largo * (1.1 if capa else 1)
        b.linha([(s * 6, 141, 2), (s * 12, 138.6, 1.2), om + (-s * 1.4, -2.8, 0)], [3.4, 3.9, 4.7 * mg], 4, em=pano); b.linha([om, om + d * 14, co, co + d * 14 + z(-.5), pu - d * 1.5 + z(-1)], np.array([4.8, 4.9, 4.3, 4.1, 3.6]) * mg, 2.5, em=pano); b.ovo(co + z(2.2), (4 * mg, 3.6, 3.4), 2, em=pano)
        b.linha([pu - d * 4, pu, pu + d * 3.4], [2.6, 2.2, 2.4], 1.5); b.ovo(pu + d * 5.4 + z(-1), (1.75, 5, 4.1), 1.6, g=giro(z=D0 * s))
        for i, (zz, a0, c) in enumerate(((-4.0, 9.4, 7.6), (-1.9, 10.2, 8.6), (.2, 10, 8), (2.1, 9, 6.4))):
            c = c + garras * (1 + .12 * (i == 1)); f = pu + d * a0 + z(zz - .6); dob = -l * (1.6 + garras * .10); j1 = f + d * c * .42 + dob * .22 + z(zz * .06); j2 = f + d * c * .74 + dob * .9 + z(zz * .10); p = f + d * c + dob * 1.9 + z(zz * .12); r = .92 if not garras else .86
            b.linha([pu + d * 4 + z(zz * .7 - .6), f], [1.15, 1.08], 1); b.linha([f, f * .5 + j1 * .5, j1, j1 * .5 + j2 * .5, j2, p * .6 + j2 * .4], [r * 1.12, r * .92, r * 1.05, r * .82, r * .92, r * .72], .7)
            b.cap(p * .55 + j2 * .45, p + (d * garras * .16), r * .7, .5 if not garras else .22, .5)
            UN.append((s, unha(j2, p, l, r * .74, 1.25 * (1 if not garras else 1.5 + garras * .1), .22 if not garras else .9 + garras * .12, .5 if garras else 0.)))
        q0, q1, q2 = pu + d * 2 + z(-3), pu + d * 6.4 + z(-6) - l * .8, pu + d * (9.6 + garras * .4) + z(-7.2) - l * 1.6; b.linha([q0, q1, q1 * .5 + q2 * .5, q2], [1.7, 1.25, 1.0, .75], 1.2)
        UN.append((s, unha(q1, q2, z(-1) + l * .55, .86, 1.45 if not garras else 2.4, .3 if not garras else .9)))
        # pernas, sapatos
        q, j, t = v3(s * 8.7, 91, 0), v3(s * 10, 48, -.6), v3(s * 10.2, 8, 1.2); mat = "calca" if not saia else "pele"; u = 1 if not saia else .82
        b.linha([q, q * .6 + j * .4, j, j + (0, -14, 1.4), t + (0, 3, 0)], np.array([8.0, 7.6, 5.9, 5.9 if saia else 6.1, 5.4 if not saia else 3.4]) * u, 3, em=mat)
        if not saia: b.ovo(t + (0, 2, 0), (5.7, 4, 6.4), 2, em="calca")
        b.linha([t + (0, 0, .6), (s * 10.6, 4.6, -4), (s * 11.4, 3.6, -13.5)], [4.3, 4.2, 3.7], 3, em="sapato"); b.linha([(s * 10.3, 1.4, 3.4), (s * 10.9, 1.2, -5), (s * 11.5, 1.1, -14.5)], [4.2, 4.1, 4.2], 1, em="sapato")
    if not saia: b.ovo((0, 92, .4), (15, 8.5, 9.6), 5, em="calca")
    else:
        sl, p = b.eixo(b.lo, b.hi); an = np.arctan2(p[..., 2], p[..., 0]); y = p[..., 1]; k = np.clip((99 - y) / 47, 0, 1); rai = 13.6 + 9.5 * k ** .8 + np.sin(an * 11 + 2 * np.sin(an * 3)) * 1.3 * k; f = np.hypot(p[..., 0], p[..., 2] * 1.35) - rai; c = b.vol("calca"); barra = 52 + 2 * ruido(p, 6, 8) + 3.5 * rasga * np.sin(an * 7)
        c[:] = np.minimum(c, np.maximum(np.maximum(f, y - 100), np.maximum(barra - y, np.where(y < 66, -(f + 1.5), -9)))).astype(np.float32); del p, an, y, k, rai, f
    if capa:
        sl, p = b.eixo(b.lo, b.hi); an = np.arctan2(p[..., 2], p[..., 0]); y = p[..., 1]; k = np.clip((104 - y) / 44, 0, 1); f = np.hypot(p[..., 0], p[..., 2] * 1.3) - (15.6 + 6.5 * k + np.sin(an * 7 + 1) * .9 * k); c = b.vol(pano); c[:] = np.minimum(c, np.maximum(np.maximum(f, y - 106), np.maximum(60 - y, np.where(y < 72, -(f + 1.4), -9)))).astype(np.float32); del p, an, y, k, f
    # roupa: dobras, barra solta, gola
    sl, p = b.eixo(b.lo, b.hi); y = p[..., 1]; c = b.vol(pano)
    if not capa: hem = (79 if casaco else 84) + 1.6 * ruido(p * (1, 0, 1), 7, 9) + rasga * 5 * np.abs(ruido(p * (1, 0, 1), 3, 19)); c[:] = np.where(np.abs(p[..., 0]) < 21 + (y > 100) * 40, np.maximum(c, hem - y), c)
    if not (capa or saia): b.vol("calca")[:] = np.maximum(b.vol("calca"), y - hem - 2)
    for n, forca in ((pano, 1. if not capa else .5), ("calca", 1.)):
        c = b.vol(n); perto = np.abs(c) < 3; pp = p[perto]; q = pp + 2.2 * np.stack([ruido(pp, 9, 41), ruido(pp, 9, 42), ruido(pp, 9, 43)], -1); dob = (1 - 2 * np.abs(ruido(q * (.8, .42, .8), 5.6, 44))) * .42 + ruido(q * (1, .5, 1), 3.2, 45) * .24
        ax = np.abs(pp[..., 0]); cot = np.exp(-(((ax - CO[0]) / 7) ** 2 + ((pp[..., 1] - CO[1]) / 9) ** 2)) + np.exp(-((pp[..., 1] - 46) / 9) ** 2) * (n == "calca") + .7 * np.exp(-((pp[..., 1] - 14) / 7) ** 2) * (n == "calca") + .7 * np.exp(-((pp[..., 1] - 100) / 8) ** 2) * (n == pano); dob += cot * .5 * np.sin(pp[..., 1] * 1.15 + ax * .5 + 3 * ruido(pp, 8, 46)); dob *= forca * (1 - .5 * np.exp(-((pp[..., 1] - 134) / 8) ** 2)); c[perto] += (-dob).astype(np.float32)
        if rasga and n == pano: c[perto] = np.maximum(c[perto], (rasga * 1.4 - 1.05 + 1.0 * ruido(pp, 5, 47) + .5 * ruido(pp, 1.6, 48)) * 2.2)
    if rasga: b.ovo((0, 122, .6), (15.2, 19, 9.6), 4); [b.linha([OM * (s, 1, 1), CO * (s, 1, 1), PU * (s, 1, 1)], [4.4, 3.6, 2.6], 2) for s in (1, -1)]
    b.linha([(9.4 * np.cos(t), 144.4 + 1.8 * np.sin(t), 1.2 + 8.2 * np.sin(t)) for t in np.linspace(-1.35, 4.49, 17)], 1.25, .8, em=pano)
    if gravata: b.ovo((0, 141.6, -9.0), (1.9, 1.9, 1.5), .4, em="gravata"); b.linha([(0, 139.5, -9.9), (0.4, 128, -11.2), (.9, 113, -10.6)], [1.2, 1.9, 2.7], .4, em="gravata"); q = b.vol("gravata"); q[:] = np.maximum(q, -(b.m[pano] + .9))
    for c in b.m.values(): c[:] = np.maximum(c, .25 - y)
    b.m["pele"][:] = np.maximum(b.vol("pele"), y - 147)
    def tinta_corpo(o):
        q, y = o.q, o.q[:, 1]; r1, r2, r3 = o.r; ax = np.abs(q[:, 0]); trama = 1 + .05 * np.sin(q[:, 1] * 9) + .05 * np.sin((q[:, 0] + q[:, 2]) * 9); T = np.zeros((len(q), 3)); peito = (ax < 17) & (q[:, 2] < 0)
        def tecido(cor, xad=None):
            c = np.array(cor, float) * ((.74 + .28 * r1 + .22 * r2) * trama)[:, None]
            if xad: k = ((np.floor((q[:, 0] + 200) / 3.2) % 2) + (np.floor(y / 3.2) % 2)) / 2; c = mist(c, np.array(xad, float) * (.8 + .3 * r1)[:, None], k * .75)
            if molhado: c *= (1 - molhado * (.25 + .35 * np.clip((116 - y) / 60, 0, 1) + .25 * sm(.4, .7, r2)))[:, None]
            lama = np.clip((44 - y) / 44, 0, 1) * (.3 + .7 * r2) * (.75 if morto else .1); return mist(c, C(44, 36, 26) * (.7 + .5 * r3)[:, None], lama)
        T = tecido(w, xadrez); T[o.mat == "calca"] = tecido(saia or calca)[o.mat == "calca"]; s_ = np.array(sapato, float) * (.8 + .5 * r1)[:, None]; T[o.mat == "sapato"] = s_[o.mat == "sapato"]
        if gravata: T[o.mat == "gravata"] = (np.array(gravata, float) * (.8 + .4 * r1)[:, None] * np.where(np.sin((q[:, 0] + y) * 1.7) > .55, 1.5, 1)[:, None])[o.mat == "gravata"]
        meio = peito & (np.abs(q[:, 0] - .3) < .22) & (o.mat == pano) & (y < 142); T[meio] *= .42
        for yb in range(90, 142, 9): bt = peito & (np.hypot(q[:, 0] - .3 + .9, y - yb) < .55) & (o.mat == pano); T[bt] = C(150, 144, 128) * (.7 if morto else 1.1)
        sk = pele_tinta(o, q, pele, veia, not morto, .8); mao = sm(3, 14, (np.abs(q[:, 0]) * D[0] + y * D[1]) - (PU @ D)); 
        if morto: sk = mist(sk, C(40, 34, 36) * (.7 + .5 * r2)[:, None], mao * .75)
        else: sk = mist(sk, sk * (1.02, .84, .8), mao * .5)
        k = o.mat == "pele"; T[k] = sk[k]
        if sangue: s_ = np.clip(sm(.25, .9, ruido(q * (1, .16, 1), 2.2, 51) * .5 + .5 + sangue * .3) * np.exp(-(q[:, 0] / 9) ** 2) * sm(96, 140, y) * (q[:, 2] < 0) * sangue * 1.5, 0, .85); T = mist(T, C(46, 9, 8) * (.6 + .6 * r2)[:, None], s_)
        if alga: s_ = sm(.6, .72, ruido(q * (1, .3, 1), 5, 52) * .5 + .5) * alga; T = mist(T, C(30, 46, 24) * (.6 + .8 * r3)[:, None], s_)
        return T
    def pesos_corpo(P):
        ax, y, sd = np.abs(P[:, 0]), P[:, 1], P[:, 0] > 0; ds = (np.stack([ax, y, P[:, 2]], -1) - OM) ; ao = ds @ D; la = ds @ LA; bra = sm(-4.5, 4.5, la + .35 * np.clip(ao, -6, 14)) * (y > 40) * (ax > 13); bra = np.where(ao > 16, (la > -7.5) & (ax > 17) & (y > 12), bra).astype(float); o0 = np.full(len(P), ix["tronco"]); o1 = np.full(len(P), ix["quadril"]); w = 1 - sm(94, 106, y)
        B = lambda n: np.where(sd, ix[n + "_d"], ix[n + "_e"]); k = bra > 0; o0 = np.where(k, B("braco"), o0); o1 = np.where(k, ix["tronco"], o1); w = np.where(k, 1 - bra, w); k = (bra > .5) & (ao > L1 - 7); o1 = np.where(k, B("ante"), o1); w = np.where(k, sm(L1 - 6, L1 + 6, ao), w); k = (bra > .5) & (ao > L1 + L2 - 5); o0 = np.where(k, B("mao"), o0); o1 = np.where(k, B("ante"), o1); w = np.where(k, 1 - sm(L1 + L2 - 4, L1 + L2 + 2, ao), w)
        k = (y < 94) & (bra < .5); des = sm(76, 95, y) if not (saia or capa) else sm(60, 100, y); divide = np.clip(ax / 5, 0, 1) if (saia or capa) else 1.; o0 = np.where(k, B("perna"), o0); o1 = np.where(k, ix["quadril"], o1); w = np.where(k, 1 - (1 - des) * (.5 + .5 * divide if saia or capa else 1), w); k = (y < 58) & (bra < .5) & ~((o0 == -1)); o1 = np.where(k, B("canela"), o1); w = np.where(k, 1 - sm(41, 56, y), w); return o0, o1, w
    BR = {ix[n + l] for n in ("braco", "ante", "mao") for l in ("_d", "_e")}
    def arruma(P, N, o0, o1, w):
        f = np.isin(o0, list(BR)) * (1 - w) + np.isin(o1, list(BR)) * w
        for s in (1, -1):
            k = P[:, 0] * s > 0; Rm = giro(z=-s * (D0 - 4)); q = (P[k] - OM * (s, 1, 1)) @ Rm.T + OM * (s, 1, 1); P[k] += f[k][:, None] * (q - P[k]); n = N[k] @ Rm.T; N[k] = N[k] + f[k][:, None] * (n - N[k])
        N = N / S; return P * S, N / np.linalg.norm(N, axis=1, keepdims=True)
    X.parte(b, tinta_corpo, pesos_corpo, (6200, 1700), (.5, 0, .86), arruma, lambda P: np.where((np.abs(P[:, 0]) > 27) & (P[:, 1] < 84), .3, 1)); del p, y
    for s, (P, N, U, F) in UN:
        Rm = giro(z=-s * (D0 - 4)); om = OM * (s, 1, 1); X.peca(((P - om) @ Rm.T + om) * S, N @ Rm.T, U, F, "mao_d" if s > 0 else "mao_e")
    # ------------------------------------------------------------ cabeca (centro em 0; no fim vai para o lugar)
    menina = mulher; mulher = mulher or crianca
    b = Barro((-14, -34, -16), (14, 17, 17), .2); se = seco; Z = lambda s, *p: v3(s * p[0], p[1], p[2])
    b.ovo((0, 4, 2.4), (7.5, 8.6, 9.4), 3); b.ovo((0, 3.5, -2.5), (6.5, 7.2, 7), 4); b.ovo((0, -2.4, -3), (6. - .5 * se, 8, 6.4), 3); b.ovo((0, -6.9, -3.2), (4.8 - .4 * se - .4 * mulher, 4.6, 6.), 2.5); b.ovo((0, -9.9, -7.6), (2.1 - .5 * mulher, 1.6, 1.7), 2)
    b.linha([(0, -5, 3.2), (0, -14, 3), (0, -22, 3.4), (0, -32, 4)], [5.0 - .8 * se - .5 * mulher, 4.4 - .8 * se - .6 * mulher, 4.8 - .7 * se - .3 * mulher, 6.4], 3); cranio = b.m['pele'].copy()
    for s in (1, -1):
        b.linha([Z(s, .9, 3.3, -8.9), Z(s, 3.4, 3.9, -8.5), Z(s, 6., 2.4, -5.6)], [.6, .85 + .25 * se, .7], 1.6); b.linha([Z(s, 6.4, -1.4, 0), Z(s, 5.2, -2.0, -4.6), Z(s, 3.6, -2.7, -7.3)], [.8, 1.25, 1.1], 2.6 - se); b.linha([Z(s, 6.5, -2, 1.4), Z(s, 5.0 + .3 * se - .4 * mulher, -7.2, -.4), Z(s, 3.0, -9.9, -5.4), (0, -10.4, -7.4)], np.array([1., 1.05, 1, 1.1]) * (.7 + .3 * se), 2.6)
        b.linha([Z(s, 5.6, -5, 4.4), Z(s, 3.7, -15, .6), Z(s, 1.3, -24, -2.6)], np.array([1.1, .95, .8]) * (.55 + .5 * se), 2); 
        b.ovo(Z(s, 7.1, -.6, 1.4), (.75, 3.0, 1.8), .8, g=giro(x=-10, y=22 * s)); b.linha([Z(s, 7.6, -2.8, .6), Z(s, 8.4, -.4, 2.8), Z(s, 8.3, 1.9, 2.2), Z(s, 7.5, 2.0, .4)], [.42, .4, .42, .35], .5); b.ovo(Z(s, 8.1, -.4, 1.2), (.6, 1.5, .8), .5, tira=True)
        b.ovo(Z(s, 6.6, -6.2, -4.4), (1.0 + 1.1 * se, 3.6, 3.2), 2.2, tira=se > .2) if se > .2 else b.ovo(Z(s, 4.2, -4.8, -6.0), (2.4, 2.8, 2.4), 2.5)
        if se > .5: b.ovo(Z(s, 7.4, 3.6, -4.4), (1.1, 3, 2.6), 1.8, tira=True)
    liso = tipo == "liso"
    b.linha([(0, 2.8, -8.8), (0, .2, -9.6), (0, -2.3, -10.7 + .5 * se)], [.75, .7, .85], 1.4 if not liso else 3)
    if not liso:
        b.ovo((0, -2.9, -10.4 + .5 * se), (1.15, .9, 1.1), .9)
        for s in (1, -1): b.ovo(Z(s, 1.15, -3.0, -9.4 + .4 * se), (.72, .75, 1.05), .7); b.ovo(Z(s, .62, -3.6, -10.1 + .4 * se), (.34, .5, .75), .25, tira=True)
    OL = [Z(s, 3.15, .7, -7.05 + (.5 * se if morto else 0)) for s in (1, -1)]
    for s, c in zip((1, -1), OL):
        if liso: b.ovo(c + (0, 0, -1.9), (2.1, 1.5, 1.6), 2.2, tira=True); continue
        b.ovo(c + (0, .1, -1.8), (2.3 + .3 * se, 1.7 + .5 * se, 1.7 + .7 * se), 1.4, tira=True); b.ovo(c, 1.5 + .02, .5)
        if morto: b.ovo(c + (0, -.05, -1.4), (1.62, .86, 1.4), .3, g=giro(z=-7 * s), tira=True); b.ovo(c, 1.27, .15, tira=True); b.linha([c + (-1.7 * s, -1.0, -.9), c + (0, -1.75, -1.2), c + (1.8 * s, -1.1, -.5)], .32, .9); b.linha([c + (-1.5 * s, .9, -.9), c + (0, 1.15, -1.25), c + (1.7 * s, .6, -.6)], .24, .5)
        else: b.ovo(c + (0, -.08, -1.4), (1.5, .62, 1.2), .25, g=giro(z=-5 * s), tira=True); b.ovo(c, 1.27, .15, tira=True); b.linha([c + (-1.5 * s, .45, -.75), c + (-.3 * s, .85, -1.3), c + (1.5 * s, .35, -.7)], .22, .4); b.ovo(c + (0, 2.5, -1.6), (2.2, .5, .5), .8)
    # boca
    aberta = {"vivo": 0, "morto": 1, "liso": 1}[tipo] * boca; cur = -.5 if morto else .28; cor_ = lambda x: -6.3 + cur * (np.abs(x) / 3) ** 2; lb = 3.0 + .8 * aberta * (boca > 1.5) + 1.2 * liso; arco = lambda t, rx, rz, y=0.: v3(rx * np.sin(t), cor_(rx * np.sin(t)) + y, -5.1 - rz * np.cos(t)); T_ = np.linspace(-1.35, 1.35, 15)
    if not liso:
        b.linha([arco(t, lb * .84, 4.7, .5 + .6 * aberta * boca) for t in T_], [max(.18, .52 * np.cos(t)) for t in T_], .7); b.linha([arco(t, lb * .82, 4.65, -.55 - .6 * aberta * boca) for t in T_], [max(.18, .62 * np.cos(t)) for t in T_], .7); b.ovo((0, -4.6, -9.9 + .3 * se), (.45, 1., .5), .5, tira=True)
    if aberta:
        ab = .45 + .55 * boca; b.ovo((0, -6.5, -5.0), (3.0, 1.9 + .6 * boca, 4.3), .6, tira=True); b.linha([arco(t, lb * .9, 4.4) for t in np.linspace(-1.2, 1.2, 13)], [ab * np.cos(t * .95) ** .6 for t in np.linspace(-1.2, 1.2, 13)], .35, tira=True); b.linha([arco(t, lb, 5.4) for t in np.linspace(-1.45, 1.45, 17)], [max(.16, ab * np.cos(t * .95) ** .6) for t in np.linspace(-1.45, 1.45, 17)], .35, tira=True); b.ovo((0, -8.6, -4.8), (1.9, .8, 3.0), .5); b.cap((0, -4, .4), (0, -10, .4), 2.6, 2.2, 1)
        for lado_, y in ((1, 1.2 + .55 * boca), (-1, -1.25 - .55 * boca)): b.linha([arco(t, 2.75, 3.9, y) for t in T_[1:-1]], .48, .3)
        if liso:                       # fios de pele que ainda seguram a boca
            for x in rnd.uniform(-lb * .85, lb * .85, 9): t = np.arcsin(x / lb); b.linha([arco(t, lb, 5.0, 1.1), arco(t + rnd.normal() * .05, lb, 4.85), arco(t, lb, 5.0, -1.2)], [.28, .12, .28], .35)
        com = (.95 + .32 * boca) * (1.25 if garras else 1)
        for cima, n in ((1, 13), (0, 11)):
            for t in np.linspace(-1.12, 1.12, n):
                if rnd.random() < .10: continue
                c = com * (1 - .3 * abs(t)) * rnd.uniform(.72, 1.15) * (1.35 if garras and cima and abs(abs(t) - .5) < .1 else 1); r = arco(t, 2.72, 3.95, (.95 + .5 * boca) * (1 if cima else -1)); p = r + v3(rnd.uniform(-.12, .12), -c if cima else c, rnd.uniform(-.14, .06)); fo = v3(np.sin(t), 0, -np.cos(t)); P, N, U, F = dente(r, p, rnd.uniform(.25, .31), fo, (1100 / W0, 1356 / W0, (960 + rnd.integers(0, 40)) / H0)); X.peca(ce + P * K, N, U, F, "cabeca" if cima else "queixo")
    if not liso:
        for s, c in zip((1, -1), OL): P, N, F = esfera(ce + c * K, 1.3 * K); U = np.stack([.5 - N[:, 0] * .5, .5 - N[:, 1] * .5], -1); U[N[:, 2] > 0] = .02; X.peca(P, N, (U * 124 + (1410, 898)) / (W0, H0), F, "cabeca", 1 if morto else 0)
    # cabelo e chapeu
    H = lambda f, lo, hi, k=1., **kw: b.poe(f, lo, hi, k, em="cabelo", **kw); fio = lambda pts, r: b.linha(pts, r, .5, em="cabelo")
    testa = 6.3 if not idade else 8.2
    if modo != "nada": b.vol("cabelo")[:] = cranio - (.75 if modo != "curto" else .6) - .25 * mulher
    if modo != "nada" and not capa:
        b.ovo((0, 4.7, 2.9), (8.15, 8.7, 9.7), 1, em="cabelo"); b.ovo((0, -.5, 5.6), (7.4, 8 if modo != "curto" else 6.6, 6.6), 2, em="cabelo"); c = b.vol("cabelo"); sl, p = b.eixo(b.lo, b.hi); linha_ = (testa + .7 - 1.5 * sm(2, 6.5, np.abs(p[..., 0])) if not menina else 9.4 - .95 * np.abs(p[..., 0])) - 9.5 * sm(-5.0, 1.2, p[..., 2]) + .5 * ruido(p, 1.6, 61) + .7 * ruido(p * (1, .2, .2), .5, 64); c[:] = np.maximum(c, linha_ - p[..., 1])
        if idade: c[:] = np.maximum(c, 6.2 - np.linalg.norm((p - v3(0, 12, 0)) / (1, 1, 1.4), axis=-1))
        perto = np.abs(c) < 2; pp = p[perto]; an = np.arctan2(pp[:, 0], pp[:, 2] - 2); c[perto] += (.32 * ruido(np.stack([an * 9, pp[:, 1] * .22, pp[:, 2] * .3], -1), 1, 62) + .16 * ruido(np.stack([an * 26, pp[:, 1] * .3, pp[:, 2] * .5], -1), 1, 63)).astype(np.float32); del p
    if modo in ("longo", "molhado"):
        comp = 25 if modo == "longo" else 21
        for i in range(34): t = np.radians(-150 + 300 * i / 33 + rnd.uniform(-4, 4)); x, zz = 7.6 * np.sin(t), 2.6 + 8.2 * np.cos(t); d_ = comp * rnd.uniform(.75, 1.05) * (1 if zz > 1 else .72); aa = rnd.uniform(-.6, .6); fio([(x * .8, 8.6, zz * .8 + .4), (x * 1.04, 2.5, zz * 1.02), (x * 1.06 + aa, -d_ * .45, zz * .95 + .8), (x * (.95 if zz < 5 else 1.0) + aa * 2, -d_, zz * .92 + 1.4)], [1.3, 1.15, .95, .22])
    if modo == "molhado":                            # mechas coladas no rosto
        cp = np.minimum(b.m['pele'], b.m['cabelo'] + .5); rai = lambda x, y: next((k for k in range(b.n[2]) if cp[int((x - b.lo[0]) / .2), int((y - b.lo[1]) / .2), k] < 0), 40) * .2 + b.lo[2]
        for i, x0 in enumerate((-5.6, -5.0, -4.7, -1.9, -1.5, -.7, .4, 1.3, 1.8, 2.7, 4.8, 5.3, 5.7)):
            x0 += rnd.uniform(-.2, .2); x1 = x0 * rnd.uniform(1.0, 1.2) + rnd.uniform(-.3, .3); y1 = rnd.uniform(-3, 2) if abs(x0) < 1.8 else rnd.uniform(-11, -1); r = rnd.uniform(.17, .3); K_ = np.linspace(0, 1, 12); xs = np.clip(x0 * .75 * (1 - K_) + x1 * K_ + .3 * np.sin(K_ * 6 + i), -6.6, 6.6); ys = 7 + (y1 - 7) * K_; zs = np.array([rai(x, y) for x, y in zip(xs, ys)]); zs = nd.gaussian_filter1d(np.minimum(zs, nd.minimum_filter1d(zs, 3) + .8), .8); fio(list(np.stack([xs, ys, zs - .05], 1)), np.append(np.linspace(r * 1.15, r * .8, 11), .14))
            cp = nd.minimum_filter(np.minimum(b.m['pele'], b.m['cabelo']), 1); rai = lambda x, y: next((k for k in range(b.n[2]) if cp[int((x - b.lo[0]) / .2), int((y - b.lo[1]) / .2), k] < 0), 40) * .2 + b.lo[2]; pr = lambda x, y: v3(x, y, min(rai(x, y), rai(x + .3, y) + .2, rai(x, y - .5) + .2) - r * .35); cam = [(x0 * .6, 9.4), (x0 * .85, 7.2), (x0, 5), (x0 * .75 + x1 * .25, 3.4)] + [(x0 * .5 * (1 - k) + x1 * (.5 + .5 * k) + .25 * np.sin(k * 5 + x0), 2.4 + (y1 - 2.4) * k) for k in (.1, .35, .6, .8, 1)]; fio([pr(*c) for c in cam], np.append(np.linspace(r * 1.2, r * .6, len(cam) - 1), .12))
    if modo == "coque":
        b.ovo((0, 6.5, 12.2), (4.1, 3.9, 3.4), 1.2, em="cabelo")
        for s in (1, -1): fio([(s * 6.6, 6.4, -3.6), (s * 7.5, 2, -2.9), (s * 7.2, -3.4, -2.2), (s * 6.4, -7.4, -2.8)], [.35, .32, .24, .12])
    if bone:
        sl, p = b.eixo(b.lo, b.hi); d1 = np.linalg.norm((p - v3(0, 5.6, 2.2)) / (8.9, 9.6, 10.6), axis=-1) - 1; topo = np.linalg.norm((p - v3(0, 10.6, .8)) / (10.4, 3.6, 12), axis=-1) - 1; copa = np.minimum(np.maximum(np.minimum(d1 * 9, cranio - 1.), 6. + .06 * p[..., 2] - p[..., 1]), topo * 3.4); aba = np.maximum(np.abs(p[..., 1] - 6.5 + .14 * (p[..., 2] + 6) * -1 + .035 * p[..., 0] ** 2 - .2) - .35, np.linalg.norm((p[..., [0, 2]] - v3(0, -7.0)[:2] if False else np.stack([p[..., 0], p[..., 2] + 7.2], -1)) / (7.6, 7.2), axis=-1) * 7 - 7); b.vol("bone")[:] = np.minimum(b.vol("bone"), np.minimum(copa, np.maximum(aba, p[..., 2] + 5))).astype(np.float32); del p
    if capa:
        sl, p = b.eixo(b.lo, b.hi); f = np.linalg.norm((p - v3(0, 1.0, 3.2)) / (9.5, 12.0, 11.2), axis=-1) * 10 - 10; buraco = np.linalg.norm((p - v3(0, -.8, -12)) / (6.5, 9.4, 14.5), axis=-1) * 8 - 8; f = np.maximum(np.maximum(f + .3 * ruido(p, 4, 65), -(f + 1.1)), -buraco); b.vol("bone")[:] = np.minimum(b.vol("bone"), f).astype(np.float32); b.linha([(9.5 * np.cos(t), -14.5 - 2.4 * np.sin(-t), 3 + 8.6 * np.sin(t)) for t in np.linspace(0, 6.28, 17)], 1.5, 1.5, em="bone"); del p; c = b.vol("cabelo"); sl, p = b.eixo(b.lo, b.hi); c[:] = np.maximum(c, 6.4 - 1.5 * sm(1, 6, np.abs(p[..., 0])) - 9.5 * sm(-6, -1, p[..., 2]) + .4 * ruido(p, 1.6, 61) - p[..., 1]); c[:] = np.maximum(c, p[..., 2] - .5); del p
        for s in (1, -1): fio([(s * 5.8, 6, -5.2), (s * 6.7, 1, -4.4), (s * 6.4, -6, -4.6), (s * 5.4, -13, -6.2), (s * 4.6, -19, -7.6)], [.5, .8, .9, .7, .2])
    c = b.vol("pele"); perto = np.abs(c) < 1.2; sl, p = b.eixo(b.lo, b.hi); pp = p[perto]; c[perto] += (ruido(pp, 2.4, 71) * (.06 + .10 * morto) + ruido(pp, .7, 72) * (.02 + .05 * morto)).astype(np.float32); del p
    def tinta_cabeca(o):
        q, y = o.q, o.q[:, 1]; r1, r2, r3 = o.r; T = pele_tinta(o, q * 1.3, pele, veia, not morto, .7 if morto else 0); ax = np.abs(q[:, 0]); fr = q[:, 2] < -3; bo = np.clip(1 - np.abs(y - cor_(q[:, 0])) / ((.95 + .7 * aberta) * np.sqrt(np.clip(1 - (ax / (lb * .98 + .3 * aberta)) ** 2, .001, 1))), 0, 1) * (q[:, 2] < -5.5)
        ol = np.maximum.reduce([np.exp(-(((q[:, 0] - c[0]) / 2.5) ** 2 + ((y - c[1]) / 2.0) ** 2) ** 1.5) for c in OL]) * fr
        if morto:
            if not liso: T = mist(T, C(34, 22, 26), np.clip(ol * 1.05, 0, .94))
            else: T = mist(T, T * .62, ol * .8)
            T = mist(T, C(58, 34, 38) * (.7 + .5 * r3)[:, None], sm(0, .8, bo) * .8); esc = np.clip(ruido(q * (1, .12, 1), 1.0, 81) * 1.5 + .3, 0, 1) * np.exp(-(q[:, 0] / 2.6) ** 2) * sm(-24, -7, y) * (y < -6) * fr; T = mist(T, C(40, 10, 10) if sangue else C(30, 34, 32), np.clip(esc * (.35 + .6 * sangue), 0, .85)); ns = np.exp(-((ax - .6) / .5) ** 2 - ((y + 3.8) / .8) ** 2) * fr * (not liso); T = mist(T, C(18, 10, 12), ns * .8)
            fio_ = np.maximum.reduce([np.clip(ruido(q * (1, .08, 1), .7, 82) * 1.8 + .1, 0, 1) * np.exp(-((q[:, 0] - c[0]) / 1.5) ** 2) for c in OL]) * sm(-9, -.5, y) * (y < .8) * fr * (not liso); T = mist(T, C(26, 20, 22), fio_ * .6)
        else:
            T = mist(T, np.array(pele) * (1.05, .74, .68), np.clip(.55 * np.exp(-((ax - 4.6) / 2.2) ** 2 - ((y + 3.2) / 2.2) ** 2) + .5 * np.exp(-(q[:, 0] / 1.4) ** 2 - ((y + 2.6) / 1.4) ** 2) * fr + .35 * (ax > 7.2), 0, 1) * .8); bo = bo * (ax < lb * .97); T = mist(T, C(150, 74, 70) if menina else np.array(pele) * (.86, .62, .58), sm(.1, .7, bo) * .85); T[(np.abs(y - cor_(q[:, 0])) < .16) & (ax < lb * .8) & (q[:, 2] < -7)] = C(70, 30, 30)
            T = mist(T, np.array(pele) * (.78, .68, .66), np.clip(ol * .32, 0, 1)); s_ = np.exp(-((y - 3.25 - .25 * np.sin(ax * .9)) / (.24 if mulher else .38)) ** 2) * sm(1.1, 1.8, ax) * (1 - sm(4.8, 6, ax)) * (.85 + .15 * np.sin(ax * 14 + y * 6)) * fr; T = mist(T, np.array(cabelo, float), np.clip(s_, 0, .92)); cil = np.maximum.reduce([np.exp(-(np.hypot((q[:, 0] - c[0]) / 1.5, (y - c[1] - .1) / .82) - 1) ** 2 / .012) * (y > c[1]) for c in OL]) * fr; T = mist(T, C(30, 20, 18), cil * .9)
            if not mulher: T = mist(T, T * (.74, .76, .80), (.55 + .45 * sm(.35, .7, r3)) * sm(-3.2, -6.2, y) * sm(-15, -10, y) * sm(-1, -5, q[:, 2]) * .5)
            if idade: T = mist(T, T * .74, np.clip(np.abs(np.sin(y * 3.6)) ** 14 * np.exp(-((y - 6) / 1.8) ** 2) * fr + .0, 0, 1) * .6)
        den = (np.hypot(q[:, 0] / 3.0, (q[:, 2] + 5) / 4.1) < 1) & (y < -3.4) & (y > -10) & (aberta > 0); T[den] = (C(70, 18, 20) * ((.35 + .5 * r2) * (1 - .8 * np.clip((q[:, 2] + 8) / 4, 0, 1)))[:, None])[den]
        an = np.arctan2(q[:, 0], q[:, 2] - 2); f_ = ruido(np.stack([an * 24, y * .25, q[:, 2] * .4], -1), 1, 91) * .5 + .5; k = o.mat == "cabelo"; hb = np.array(cabelo, float) * (.55 + .9 * f_)[:, None]; hb += (C(34, 38, 40) if morto else np.array(cabelo) * .7 + 14) * (np.clip(o.n @ v3(.1, .8, -.55), 0, 1) ** 5 * (.4 + .8 * f_))[:, None]; T[k] = hb[k]; k = o.mat == "bone"; cb = capa or bone or (0, 0, 0); hb = np.array(cb, float) * (.75 + .25 * r1 + .2 * r2)[:, None]
        if bone: hb = np.where(((q[:, 2] < -7) & (y < 7.6))[:, None], C(15, 15, 17), hb); em = (np.hypot(q[:, 0] / 1.5, (y - 8.) / .9) < 1) & (q[:, 2] < -6); hb[em] = C(150, 124, 60) * (.6 if morto else 1)
        T[k] = hb[k]
        if alga: s_ = sm(.62, .75, ruido(q * (1, .4, 1), 2.4, 93) * .5 + .5) * alga; T = mist(T, C(30, 46, 24) * (.6 + .8 * r3)[:, None], s_)
        brilho = np.clip(o.n @ v3(.15, .7, -.69), 0, 1) ** 12 * (.5 * molhado + .15) * (o.mat == "pele"); return T + C(70, 74, 76) * (brilho * o.ao)[:, None]
    def pesos_cabeca(P):
        y = P[:, 1]; o0 = np.full(len(P), ix["cabeca"]); o1 = np.full(len(P), ix["tronco"]); w = 1 - sm(-27, -15, y); fr = np.clip((1.2 - P[:, 2]) / 4, 0, 1) * (y > -14.5); q = fr * np.clip((cor_(P[:, 0]) - y) / .25 + 2.4 * np.maximum(sm(lb - .2, lb + 2.6, np.abs(P[:, 0])), sm(-5, -2, P[:, 2])), 0, 1) * sm(-14.5, -12.4, y); k = q > 0; return o0, np.where(k, ix["queixo"], o1), np.where(k, q, w)
    X.parte(b, tinta_cabeca, pesos_cabeca, (6200, 1700), (0, 0, 1.), lambda P, N, *_: (ce + P * K, N), lambda P: np.where((P[:, 2] < -3) & (P[:, 1] > -12) & (P[:, 1] < 6), .25, 1))
    # remendos do atlas: dentes e olhos
    k = np.linspace(0, 1, 256)[None, :, None]; de = (C(70, 44, 30) * (1 - np.clip(k / .3, 0, 1)) + C(178, 164, 128) * np.clip(k / .3, 0, 1)) * (.9 + .2 * np.random.default_rng(4).random((60, 1, 1))) * (.75 if garras else .95); yy, xx = np.mgrid[0:124, 0:124] / 61.5 - 1; rr = np.hypot(xx, yy); an = np.arctan2(yy, xx); olho = np.ones((124, 124, 3)) * [206, 200, 190] if not morto else np.ones((124, 124, 3)) * [168, 172, 160]
    veias = np.clip(np.abs(np.sin(an * 9 + 3 * np.sin(rr * 7))) ** 26 * sm(.45, .95, rr), 0, 1)[..., None]; olho = olho * (1 - veias * .7) + np.array([130, 40, 36]) * veias * .7
    if morto: ir = sm(.52, .30, rr)[..., None]; olho = olho * (1 - ir) + np.array([146, 156, 148]) * ir; pu_ = sm(.17, .07, rr)[..., None]; olho = olho * (1 - pu_) + 40 * pu_; olho *= (1 - .55 * sm(.35, 1, rr))[..., None]
    else: ir = sm(.46, .42, rr)[..., None]; cor_i = np.array([74, 48, 30]) * (.8 + .5 * np.abs(np.sin(an * 22)))[..., None]; olho = olho * (1 - ir) + cor_i * ir * (1 - .5 * sm(.3, .45, rr)[..., None]); pu_ = sm(.2, .16, rr)[..., None]; olho = olho * (1 - pu_) + 8 * pu_; g = np.exp(-(((xx + .16) / .07) ** 2 + ((yy + .18) / .07) ** 2))[..., None]; olho = olho * (1 - g) + 250 * g; olho *= (1 - .35 * np.clip(-yy, 0, 1))[..., None]
    X.salvar([(1100, 950, np.repeat(de, 1, 0)), (1361, 951, cor_unha(not morto, pele)), (1410, 898, olho)]); print("   ", round(time.time() - t0), "s", flush=True)

def observador():
    """4,6 blocos: um corpo comprido demais e um rosto que e uma porta"""
    t0 = time.time(); rnd = np.random.default_rng(77); ossos = [("quadril", None, (0, 220, 0)), ("tronco", "quadril", (0, 240, 0)), ("cabeca", "tronco", (0, 375, 0)), ("queixo", "cabeca", (0, 386, 2))]
    for s, l in ((1, "_d"), (-1, "_e")): ossos += [("face" + l, "cabeca", (27 * s, 415, 5)), ("braco" + l, "tronco", (56 * s, 350, 0)), ("ante" + l, "braco" + l, (64 * s, 262, 0)), ("mao" + l, "ante" + l, (64 * s, 172, 0)), ("perna" + l, "quadril", (16 * s, 215, 0)), ("canela" + l, "perna" + l, (17 * s, 112, 0))]
    X = Escultura("observador", ossos); ix = X.i; b = Barro((-92, -1, -46), (92, 385, 44), .9); L = lambda *a, **k: b.linha(*a, **k)
    b.ovo((0, 318, 2), (30, 42, 19), 12); b.ovo((0, 268, 3), (17, 40, 11), 14); b.ovo((0, 224, 2), (23, 17, 14), 10); L([(0, 335, 3), (0, 362, 0), (0, 384, -2)], [15, 10, 11], 12)
    for k in range(9):                              # costelas
        y = 344 - k * 8.6; w = 29 - abs(k - 3) * 1.6
        for s in (1, -1): L([(s * w * np.sin(a) * 1.02, y - 9 * (1 - np.cos(a)) * .5 - (a > 1.5) * -2, 2 - 19.5 * np.cos(a)) for a in np.linspace(.22, 2.7, 11)], 1.7, 2.2)
    b.ovo((0, 282, -13), (16, 22, 9), 9, tira=True)
    for k in range(17): b.ovo((0, 372 - k * 9.4, 13 + 7 * np.exp(-((k - 5) / 5) ** 2) - (k > 11) * (k - 11) * .8), (2.6, 3.2, 5.2), 3.5)
    for s in (1, -1):
        g = v3(s, 1, 1); L([(s * 5, 352, -9), (s * 28, 357, -10), (s * 50, 356, -3)], [2.4, 2.6, 4], 4); L([(s * 6, 362, 4), (s * 30, 352, 5), (s * 54, 350, 2)], [7, 9, 9], 9); b.ovo((s * 24, 326, 15), (13, 22, 4), 5)
        L([(s * 55, 350, 0), (s * 58, 318, 1), (s * 62, 280, 0), (s * 64, 262, 1), (s * 65, 240, 0), (s * 64.5, 200, 0), (s * 64, 174, 0)], [9, 7.4, 5, 6.2, 6, 4.2, 4], 5); b.ovo((s * 65, 262, 6), (5, 6, 5), 3)
        for k in range(4): L([(s * (62 + k), 256, -4 + k * 2.6), (s * (62.5 + k * .8), 176, -3.4 + k * 2.2)], [1.1, .9], 1.6)
        L([(s * 64, 176, 0), (s * 65, 158, 0)], [4.4, 5.6], 4); b.ovo((s * 65, 152, 0), (3.6, 13, 9.5), 4)
        for i, (z, c) in enumerate(((-7.6, 38), (-2.8, 47), (2.4, 45), (7.2, 34))): p = [(s * 65.5, 146, z * .8), (s * 67, 146 - c * .42, z * 1.35), (s * 64.5, 146 - c * .78, z * 1.7), (s * 58, 146 - c * 1.1, z * 1.75)]; L(p, [2.7, 2.7, 2.2, .7], 1.6); [b.ovo(q, (2.9, 2.6, 2.9), 1.4) for q in p[1:3]]
        L([(s * 63, 164, -6), (s * 60, 146, -14), (s * 56, 128, -17)], [2.8, 2.4, .7], 2)
        L([(s * 14, 216, 1), (s * 17, 170, -1), (s * 17, 122, -1), (s * 17, 110, -2), (s * 17.4, 84, 2), (s * 17, 40, 1), (s * 17, 12, 1)], [11.5, 8.6, 6.4, 7.6, 6.6, 4.4, 4.4], 6); b.ovo((s * 17, 112, -7), (5.4, 7, 4), 3); L([(s * 17, 10, 3), (s * 18.5, 6, -14), (s * 20, 4, -30)], [5.4, 5, 4], 4); b.ovo((s * 17, 6, 7), (5, 6, 6), 3)
        for k in range(4): L([(s * (15 + k * 3.2), 4, -28), (s * (15 + k * 4), 2.6, -40 + k * 2.2)], [2.4, 1.1], 1.5)
    for _ in range(26):                             # pele que escorre
        s = rnd.choice((-1, 1)); x, y, z, c = [(s * rnd.uniform(58, 64), rnd.uniform(190, 330), rnd.uniform(1, 5), rnd.uniform(9, 26)), (s * rnd.uniform(4, 26), rnd.uniform(262, 300), rnd.uniform(-9, 4), rnd.uniform(12, 34)), (s * rnd.uniform(11, 22), rnd.uniform(120, 214), 3, rnd.uniform(9, 24))][rnd.integers(0, 3)]; L([(x, y, z), (x * 1.01, y - c * .5, z + 2), (x, y - c, z + 1.4)], [2.6, 1.5, .5], 3)
    c = b.vol("pele"); perto = np.abs(c) < 4; _, p = b.eixo(b.lo, b.hi); pp = p[perto]; c[perto] += (ruido(pp, 9, 71) * .7 + (1 - 2 * np.abs(ruido(pp * (1, .3, 1), 7, 72))) * .6 + ruido(pp, 2.8, 73) * .3).astype(np.float32); c[:] = np.maximum(c, .4 - p[..., 1]); del p
    def carne(o, corpo=True):
        q = o.q; r1, r2, r3 = o.r; T = C(146, 134, 124) * (.70 + .28 * r1 + .14 * r2)[:, None]; v = np.clip(1 - np.abs(ruido(q * (1, .45, 1), 15, 14)) * 9, 0, 1) * (.3 + .7 * r1); T = mist(T, C(70, 60, 78), v * .6); T = mist(T, C(104, 52, 48), sm(.52, .8, ruido(q * (1, .6, 1), 22, 31) * .5 + .5) * .55); T = mist(T, C(40, 32, 32), sm(.6, .8, ruido(q, 11, 33) * .5 + .5) * .5)
        if corpo: ponta = np.maximum(sm(185, 120, q[:, 1]) * (np.abs(q[:, 0]) > 45), sm(60, 5, q[:, 1])); T = mist(T, C(26, 21, 21) * (.7 + .7 * r3)[:, None], ponta * .9)
        return T + C(80, 78, 76) * (np.clip(o.n @ v3(.15, .7, -.69), 0, 1) ** 10 * .5 * o.ao)[:, None]
    def pesos(P):
        ax, y, sd = np.abs(P[:, 0]), P[:, 1], P[:, 0] > 0; B = lambda n: np.where(sd, ix[n + "_d"], ix[n + "_e"]); bra = np.where(y > 300, sm(42, 58, ax), (ax > 44) * 1.); o0 = np.full(len(P), ix["tronco"]); o1 = np.full(len(P), ix["quadril"]); w = 1 - sm(228, 256, y); k = y > 355; o1 = np.where(k, ix["cabeca"], o1); w = np.where(k, sm(360, 384, y), w)
        k = bra > 0; o0 = np.where(k, B("braco"), o0); o1 = np.where(k, ix["tronco"], o1); w = np.where(k, 1 - bra, w); k = (bra > .9) & (y < 285); o1 = np.where(k, B("ante"), o1); w = np.where(k, 1 - sm(250, 274, y), w); k = (bra > .9) & (y < 192); o0 = np.where(k, B("mao"), o0); w = np.where(k, sm(164, 178, y), w); k = (bra < .5) & (y < 224); o0 = np.where(k, B("perna"), o0); o1 = np.where(k, ix["quadril"], o1); w = np.where(k, sm(192, 222, y), w); k = (bra < .5) & (y < 130); o1 = np.where(k, B("canela"), o1); w = np.where(k, 1 - sm(100, 124, y), w); return o0, o1, w
    X.parte(b, carne, pesos, (11000, 3000), (0, 0, 1.), None, lambda P: np.where((np.abs(P[:, 0]) > 50) & (P[:, 1] < 180), .4, 1))
    # o miolo: carne viva, a garganta em pe, olhos
    b = Barro((-26, 360, -30), (26, 466, 34), .5); b.ovo((0, 416, 7), (19, 46, 23), 4); b.ovo((0, 412, -4), (14.5, 38, 15), 6); L = b.linha; L([(0, 384, 2), (0, 364, 0)], [12, 11], 8)
    for i in range(46): a = rnd.uniform(0, 6.28); y = rnd.uniform(384, 448); x = rnd.uniform(-13, 13); L([(x, y, -13), (x * 1.05, y - 8, -14.5), (x * .95, y - 18, -13)], [.9, 1.5, .6], 1.8)
    b.ovo((0, 408, -15), (5.6, 25, 13), 3, tira=True); b.ovo((0, 404, -6), (4, 17, 12), 3, tira=True); L([(0, 390, -6), (.5, 398, -14), (-1, 392, -23), (0, 380, -25)], [2.6, 2.4, 1.9, .6], 2, em="lingua")
    ol = [(-9.5, 432, 3.3), (9, 435, 2.8), (-4, 441, 2.2), (4.5, 443, 2.7), (11, 424, 2.0), (-11.5, 420, 2.4), (-10.5, 407, 2.0), (10.8, 411, 2.9), (9.4, 398, 2.0), (-9.8, 396, 2.6), (8.2, 386, 1.8), (-7.5, 385, 1.6), (0, 436.5, 2.4), (-13, 429, 1.4), (13, 418, 1.4), (-6.2, 447, 1.5)]; cp = b.m["pele"].copy(); sup = lambda x, y: next((k for k in range(b.n[2]) if cp[int((x - b.lo[0]) / b.vox), int((y - b.lo[1]) / b.vox), k] < 0), 30) * b.vox + b.lo[2]; OL = []
    for x, y, r in ol: z = sup(x, y) + r * .35; OL.append((v3(x, y, z), r)); b.ovo((x, y, z), (r * 1.35, r * 1.3, r * 1.25), 1.4); b.ovo((x, y, z - r * 1.3), (r * 1.05, r * .85, r * 1.2), .5, tira=True); b.ovo((x, y, z), (r, r, r), .2, tira=True); P, N, F = esfera((x, y, z), r * .98); U = np.stack([.5 - N[:, 0] * .5, .5 - N[:, 1] * .5], -1); U[N[:, 2] > 0] = .02; X.peca(P, N, (U * 124 + (1410, 898)) / (W0, H0), F, "cabeca", 1)
    for s in (1, -1):
        for k in range(17): y = 386 + k * 2.7 + rnd.uniform(-.5, .5); u = (y - 408) / 25; x = 5.4 * np.sqrt(max(.05, 1 - u * u)) + .3; z = sup(s * (x + 1), y) + 1.4; P, N, U, F = dente(v3(s * x, y, z), v3(s * rnd.uniform(-.5, 1.4), y + rnd.uniform(-1, 1), z - rnd.uniform(1.5, 4)), rnd.uniform(.7, 1.05), v3(0, 0, -1.), (1100 / W0, 1356 / W0, (960 + rnd.integers(0, 40)) / H0)); X.peca(P, N, U, F, "cabeca")
    c = b.vol("pele"); perto = np.abs(c) < 2; _, p = b.eixo(b.lo, b.hi); pp = p[perto]; c[perto] += (ruido(pp, 3.4, 81) * .5 + ruido(pp, 1.3, 82) * .25).astype(np.float32); del p
    def viva(o):
        r1, r2, r3 = o.r; T = C(134, 34, 30) * (.55 + .5 * r1 + .25 * r3)[:, None]; T = mist(T, C(196, 128, 108), sm(.55, .8, ruido(o.q * (1, .4, 1), 4, 83) * .5 + .5) * .55); T = mist(T, C(40, 6, 10), sm(.6, .8, ruido(o.q, 5, 84) * .5 + .5) * .7); T = mist(T, carne(o, False), sm(-2, 8, o.q[:, 2])); g = np.exp(-(o.q[:, 0] / 5) ** 2 - ((o.q[:, 1] - 407) / 22) ** 2) * sm(-9, -2, o.q[:, 2]); T = mist(T, C(8, 2, 3), np.clip(g * 1.4, 0, .97)); return T + C(190, 170, 160) * (np.clip(o.n @ v3(.2, .55, -.8), 0, 1) ** 16 * .55 * o.ao)[:, None]
    X.parte(b, viva, lambda P: (np.full(len(P), ix["cabeca"]), np.full(len(P), ix["tronco"]), 1 - sm(364, 382, P[:, 1])), (5000, 1500), (.5, 0, .5))
    # as duas metades do rosto
    for s, l, lugar in ((1, "_d", (.75, 0, .5)), (-1, "_e", (.5, .5, .37))):
        b = Barro((-1 if s > 0 else -30, 362, -36), (30 if s > 0 else 1, 468, 18), .45); L = b.linha; b.ovo((0, 416, 0), (22, 47, 27), 3); L([(s * 3, 432, -25), (s * 11, 434, -22.5), (s * 18, 428, -13)], [2.4, 2.8, 2], 5); L([(s * 17.5, 414, -10), (s * 12, 411, -19), (s * 5, 407, -24)], [2.2, 2.8, 2], 5); L([(0, 428, -26), (0, 416, -28), (0, 405, -29.5)], [1.8, 2, 2.6], 4); L([(s * 17, 405, -6), (s * 11, 382, -13), (0, 373, -17)], [2, 2.6, 3], 6); b.ovo((s * 9.4, 421.5, -27), (6.4, 5.6, 9), 4, tira=True); b.ovo((s * 14.5, 396, -17), (6, 14, 7), 6, tira=True)
        for k in range(7): y = 398 - k * 3.4; L([(s * 1, y, -27 + k * 1.2), (s * (8 + k * .3), y + 2.6, -23 + k * 1.1), (s * 13, y + 7, -18 + k)], [.5, .9, .3], 1.4, tira=k % 2 == 0)
        b.ovo((0, 414, 3), (18.4, 43.5, 23.8), 1.5, tira=True); c = b.vol("pele"); _, p = b.eixo(b.lo, b.hi); borda = .5 + .7 * ruido(p, 5, 85) * 1 + .5; c[:] = np.maximum(np.maximum(c, borda - s * p[..., 0]), p[..., 2] - 7 - 2 * ruido(p, 6, 86)); perto = np.abs(c) < 2; pp = p[perto]; c[perto] += (ruido(pp, 6, 87) * .45 + ruido(pp, 1.6, 88) * .22 + (1 - 2 * np.abs(ruido(pp * (1, .3, 1), 4, 89))) * .25).astype(np.float32); del p; cp = c.copy(); sup = lambda x, y: next((k for k in range(b.n[2]) if cp[int((x - b.lo[0]) / b.vox), int((y - b.lo[1]) / b.vox), k] < 0), 30) * b.vox + b.lo[2]
        for k in range(25): y = 382 + k * 2.6 + (s > 0) * 1.3; z = sup(s * 3.4, y) + 1.5; c_ = rnd.uniform(2.6, 5.2) * (.6 + .4 * np.sin(np.pi * k / 24)); P, N, U, F = dente(v3(s * 2.0, y, z), v3(s * (2.0 - c_), y + rnd.uniform(-.8, .8), z - rnd.uniform(-.2, 1.2)), rnd.uniform(.6, .95), v3(0, 0, -1.), (1100 / W0, 1356 / W0, (960 + rnd.integers(0, 40)) / H0)); X.peca(P, N, U, F, "face" + l)
        def tinta(o, s=s):
            T = carne(o, False); q = o.q; oc = np.exp(-(((q[:, 0] - s * 9.4) / 6) ** 2 + ((q[:, 1] - 421.5) / 5) ** 2) ** 1.5) * (q[:, 2] < -8); T = mist(T, C(14, 9, 11), np.clip(oc * 1.1, 0, .96)); esc = np.clip(ruido(q * (1, .1, 1), 2.4, 90) * 1.6 + .3, 0, 1) * np.exp(-((q[:, 0] - s * 9) / 4) ** 2) * sm(372, 416, q[:, 1]) * (q[:, 1] < 420); T = mist(T, C(30, 12, 13), esc * .75); r1, r2, r3 = o.r; den = np.linalg.norm((q - v3(0, 414, 3)) / (18.4, 43.5, 23.8), axis=1); T = mist(T, C(126, 30, 28) * (.5 + .6 * r1 + .3 * r3)[:, None], np.maximum(sm(1.09, 1.03, den), sm(4.2, 1.2, np.abs(q[:, 0])) * .85)); return T
        X.parte(b, tinta, lambda P, l=l: (np.full(len(P), ix["face" + l]),) * 2 + (np.zeros(len(P)),), (3400, 1000), lugar)
    k = np.linspace(0, 1, 256)[None, :, None]; de = (C(80, 40, 30) * (1 - np.clip(k / .35, 0, 1)) + C(186, 168, 126) * np.clip(k / .35, 0, 1)) * (.9 + .2 * np.random.default_rng(4).random((60, 1, 1))); yy, xx = np.mgrid[0:124, 0:124] / 61.5 - 1; rr = np.hypot(xx, yy); an = np.arctan2(yy, xx); olho = np.ones((124, 124, 3)) * [214, 200, 176]; ve = np.clip(np.abs(np.sin(an * 9 + 3 * np.sin(rr * 7))) ** 18 * sm(.4, .95, rr), 0, 1)[..., None]; olho = olho * (1 - ve * .85) + np.array([140, 20, 16]) * ve * .85; ir = sm(.5, .44, rr)[..., None]; olho = olho * (1 - ir) + (np.array([176, 104, 24]) * (.6 + .6 * np.abs(np.sin(an * 17)))[..., None]) * ir; pu = sm(.24, .2, rr)[..., None]; olho = olho * (1 - pu) + 5 * pu; g = np.exp(-(((xx + .2) / .09) ** 2 + ((yy + .22) / .09) ** 2))[..., None]; olho = (olho * (1 - g) + 255 * g) * (1 - .5 * sm(.6, 1, rr))[..., None]
    X.salvar([(1100, 950, de), (1410, 898, olho)]); print("   ", round(time.time() - t0), "s", flush=True)

# os sete do onibus: cada um tem o jeito normal (vivo_x, na hora de subir) e o que sobra dele (passageiro_x)
_P = dict(
    a=dict(h=1.82, pele=(188, 138, 108), camisa=(74, 88, 104), calca=(40, 42, 50), gravata=(120, 34, 34), modo="curto", cabelo=(34, 26, 22), casaco=True, magro=1.14),
    b=dict(h=1.68, pele=(150, 104, 78), camisa=(150, 116, 66), calca=(66, 46, 48), modo="longo", cabelo=(36, 24, 18), mulher=True, magro=1.08),
    c=dict(h=1.74, pele=(202, 154, 126), camisa=(122, 74, 50), xadrez=(56, 40, 36), calca=(70, 64, 54), cabelo=(150, 148, 142), idade=1, magro=1.22),
    d=dict(h=1.30, pele=(176, 124, 94), camisa=(176, 60, 48), calca=(56, 66, 92), cabelo=(34, 24, 18), crianca=True, magro=1.12),
    e=dict(h=1.78, pele=(112, 76, 56), camisa=(66, 104, 82), calca=(52, 58, 76), cabelo=(20, 16, 14), magro=1.18),
    f=dict(h=1.62, pele=(198, 148, 120), camisa=(120, 84, 124), calca=(62, 58, 72), modo="coque", cabelo=(120, 114, 108), mulher=True, magro=1.22),
    g=dict(h=1.22, pele=(206, 160, 134), camisa=(214, 172, 70), calca=(78, 92, 126), modo="longo", cabelo=(74, 48, 30), crianca=True, magro=1.12))
def _morto(c):
    """a mesma pessoa, depois de anos naquele onibus: a pele perde o sangue, mas nao fica branca nem seca"""
    p = np.array(c["pele"], float); cz = p.mean(); return c | dict(pele=tuple(p * .52 + C(cz * .96, cz, cz * .86) * .40), veia=tuple(p * .42 + C(10, 16, 18)), molhado=.55, seco=.30, boca=.9, camisa=tuple(k * .62 for k in c["camisa"]))
SEM = {l: 11 + i for i, l in enumerate("abcdefg")}
GENTE = {f"vivo_{l}": c | dict(seed=SEM[l], tipo="vivo", seco=0. if l in "dg" else .06) for l, c in _P.items()} | {f"passageiro_{l}": _morto(c) | dict(seed=SEM[l]) | (dict(sangue=.5) if l == "a" else dict(boca=1.3) if l == "b" else {}) for l, c in _P.items()} | dict(
    eu=dict(seed=51, h=1.70, pele=(196, 148, 120), camisa=(50, 60, 78), calca=(48, 58, 82), sapato=(150, 148, 142), cabelo=(38, 26, 20), casaco=True, tipo="vivo", seco=.05, magro=1.04),
    afogado=dict(seed=21, h=2.15, pele=(100, 118, 104), veia=(44, 66, 58), camisa=(52, 62, 52), calca=(36, 44, 42), cabelo=(12, 18, 15), modo="molhado", magro=1.0, braco=1.38, garras=7, boca=2.4, molhado=1, seco=.95, rasga=.55, alga=.8),
    motorista=dict(seed=31, h=1.90, pele=(126, 112, 98), veia=(52, 54, 54), camisa=(46, 58, 78), calca=(26, 30, 40), gravata=(20, 22, 28), cabelo=(20, 20, 20), bone=(34, 42, 58), molhado=.6, magro=1.2, seco=.45, boca=.6),
    sem_rosto=dict(seed=43, h=1.7, pele=(158, 132, 116), veia=(104, 82, 76), camisa=(112, 62, 64), calca=(48, 50, 62), modo="coque", cabelo=(30, 22, 18), tipo="liso", mulher=True, magro=.98, garras=3, seco=.4, boca=1.3, sangue=.7),
    motorista_vivo=dict(seed=32, h=1.86, pele=(192, 144, 114), camisa=(86, 108, 142), calca=(38, 42, 54), gravata=(30, 32, 40), cabelo=(74, 70, 66), bone=(48, 60, 84), tipo="vivo", seco=.08, magro=1.18),
    mae=dict(seed=41, h=1.7, pele=(206, 158, 128), camisa=(138, 74, 76), calca=(60, 62, 78), modo="coque", cabelo=(48, 32, 24), tipo="vivo", mulher=True, seco=.05, magro=1.08),
    lia=dict(seed=42, h=1.56, pele=(210, 166, 140), camisa=(196, 158, 40), capa=(206, 166, 40), calca=(54, 62, 82), modo="longo", cabelo=(44, 28, 20), tipo="vivo", mulher=True, seco=0, magro=.9))
def fazer(x): observador() if x == 'observador' else pessoa(x, **GENTE[x])
if __name__ == "__main__":
    from concurrent.futures import ProcessPoolExecutor
    n = sys.argv[1:] or ['observador', *GENTE]
    with ProcessPoolExecutor(4) as e: list(e.map(fazer, n))
