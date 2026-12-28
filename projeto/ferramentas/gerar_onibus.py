"""O onibus: por fora e por dentro, em caixas pintadas. Frente = -Z, direita = +X, 1 = um bloco. python ferramentas/gerar_onibus.py"""
import sys
from base import *
P = 32                                                # pontos por bloco
EXT, INT, FAROL, LAMPADA, LETREIRO, VIDRO, LANTERNA, RELOGIO = range(8)
def fazer(nome, morto, escrito=True):
    """escrito = ja da para ver de que onibus se trata; antes disso ele e um onibus comum, sem nome nem numero"""
    r = np.random.default_rng(7); M = Modelo(3072)
    M.osso("corpo", None, (0, 0, 0))
    for n, x, z in (("roda_fd", 1.47, -3.15), ("roda_fe", -1.47, -3.15), ("roda_td", 1.47, 2.75), ("roda_te", -1.47, 2.75)): M.osso(n, "corpo", (x, .5, z))
    M.osso("volante", "corpo", (-.85, 1.83, -4.25)); M.osso("porta_a", "corpo", (1.6, .5, -4.35)); M.osso("porta_b", "corpo", (1.6, .5, -3.45))
    fz = 1.6 if morto else 1 if escrito else .22
    T = dict(lata=lambda w, h: suja(w, h, (118, 122, 114) if escrito else (136, 140, 130), r, .10 if escrito else .06, .20 * fz, .35 if escrito else .18, .25 if escrito else .08, .12), faixa=lambda w, h: suja(w, h, (38, 74, 72), r, .12 if escrito else .07, .22 * fz, .3 if escrito else .16, .2 if escrito else .06, .1), teto_f=lambda w, h: suja(w, h, (84, 88, 84), r, .12, .30 * fz, .4, 0, .1),
      escuro=lambda w, h: suja(w, h, (30, 32, 33), r, .16, .10 * fz, .2, 0, .15), borracha=lambda w, h: suja(w, h, (19, 19, 21), r, .2), volante=lambda w, h: suja(w, h, (34, 32, 31), r, .08), aro=lambda w, h: suja(w, h, (86, 84, 80), r, .2, .35, .3), cromo=lambda w, h: suja(w, h, (124, 126, 122), r, .12, .28 * fz, .3, .2, .2),
      banco=lambda w, h: suja(w, h, (92, 40, 34), r, .12, 0, .35, 0, .22), casco=lambda w, h: suja(w, h, (66, 72, 72), r, .08, .08 * fz, .3, 0, .2), piso=lambda w, h: suja(w, h, (44, 45, 46), r, .10, 0, .45) * np.where((np.arange(w) % 4 == 0)[None, :, None], [.72, .72, .72, 1], 1),
      forro=lambda w, h: suja(w, h, (150, 143, 122), r, .05, .06 * fz, .38, .12, .06), parede=lambda w, h: suja(w, h, (128, 126, 108), r, .06, .06 * fz, .35, .3, .08), amarelo=lambda w, h: suja(w, h, (176, 138, 40), r, .10, .10 * fz, .25), painel=lambda w, h: suja(w, h, (38, 36, 34), r, .15, 0, .2, 0, .15),
      madeira=lambda w, h: suja(w, h, (86, 60, 40), r, .12, 0, .3, .1, .1), vermelho=lambda w, h: suja(w, h, (150, 24, 18), r, .1), preto=lambda w, h: suja(w, h, (9, 10, 11), r, .2), papel=lambda w, h: suja(w, h, (196, 186, 156), r, .05, 0, .3))
    def farol(w, h):
        y, x = np.mgrid[0:h, 0:w]; d = np.maximum(abs(x - (w - 1) / 2) / (w / 2), abs(y - (h - 1) / 2) / (h / 2)); q = r.random((h, w)) * .07
        c = np.dstack([255 - 25 * d ** 2 - 40 * q, 244 - 60 * d ** 2 - 60 * q, 205 - 110 * d ** 2 - 80 * q, np.full((h, w), 255.)]); return c
    def lampada(w, h): c = suja(w, h, (236, 238, 206), r, .03); c[:, ::max(4, w // 5)] *= [.8, .8, .8, 1]; return c
    def led(t, cor, fundo=(12, 11, 10)):
        def f(w, h):
            m = texto_px(t); c = np.ones((h, w, 4)) * [*fundo, 255]; e = max(1, min(w // m.shape[1], h // m.shape[0])); b = np.kron(m, np.ones((e, e), bool)); y, x = (h - b.shape[0]) // 2, max(0, (w - b.shape[1]) // 2); b = b[:h, :w - x]
            c[y:y + b.shape[0], x:x + b.shape[1]][b] = [*cor, 255]; return c
        return f
    def pintado(t, cor, base):
        def f(w, h):
            c = T[base](w, h); m = texto_px(t); e = max(1, min(w // m.shape[1], h // m.shape[0])); b = np.kron(m, np.ones((e, e), bool)); y, x = (h - b.shape[0]) // 2, (w - b.shape[1]) // 2
            gasto = r.random(b.shape) > (.30 if morto else .16); s = c[y:y + b.shape[0], x:x + b.shape[1]]; s[b & gasto] = [*cor, 255]; return c
        return f
    def vidro(w, h):
        c = np.ones((h, w, 4)) * [54, 70, 72, 92]; s = ruido(w, h, 8, r); c[..., 3] += s * 60; y, x = np.mgrid[0:h, 0:w]; c[((x + y) % 46 < 5) & (s < .6)] += [40, 46, 46, 14]; b = np.minimum(np.minimum(x, w - 1 - x), np.minimum(y, h - 1 - y)); c[b < 2] = [58, 58, 50, 190]; return c
    def farol_r(w, h):
        y, x = np.mgrid[0:h, 0:w]; d = np.hypot((x - (w - 1) / 2) / (w / 2), (y - (h - 1) / 2) / (h / 2)); q = r.random((h, w)) * .07 + (x % 3 == 0) * .10
        return np.dstack([255 - 30 * d ** 3 - 40 * q, 244 - 70 * d ** 3 - 60 * q, 205 - 120 * d ** 3 - 80 * q, np.full((h, w), 255.)])
    def pneu(w, h):
        y, x = np.mgrid[0:h, 0:w]; d = np.hypot(x - (w - 1) / 2, y - (h - 1) / 2) / (w / 2); c = suja(w, h, (24, 23, 23), r, .2); c[(d > .93) | (abs(d - .74) < .02)] *= [.5, .5, .5, 1]; c[abs(d - .83) < .03] *= [1.5, 1.45, 1.4, 1]; b = ruido(w, h, 9, r)[..., None]; c[..., :3] = c[..., :3] * (1 - b * .6) + np.array([58, 48, 37.]) * b * .6; return c
    def banda(w, h): c = suja(w, h, (20, 19, 19), r, .2); c[(np.arange(h) % 5 < 2)] *= [.45, .45, .45, 1]; return c
    def mancha(w, h):
        y, x = np.mgrid[0:h, 0:w]; d = np.hypot((x - w / 2) / (w / 2), (y - h / 2) / (h / 2)); n = ruido(w, h, 9, r) * .6 + ruido(w, h, 3, r) * .4; a = np.clip((1.05 - d - n * .7) * 3.2, 0, 1); return np.dstack([np.full((h, w), 48.) * (.7 + .5 * n), np.full((h, w), 11.), np.full((h, w), 9.), a * 225])
    def mao(w, h):
        """marca de mao no vidro, escorrida"""
        y, x = np.mgrid[0:h, 0:w]; X, Y = (x / w - .5) * 2, (y / h) * 2.4; a = np.zeros((h, w))
        def g_(cx_, cy, rx, ry, an=0): c_, s_ = np.cos(an), np.sin(an); dx, dy = X - cx_, Y - cy; return np.clip(1.5 - np.hypot((dx * c_ + dy * s_) / rx, (-dx * s_ + dy * c_) / ry), 0, 1)
        for q_ in ((0, 1.02, .36, .30, 0), (-.34, .52, .10, .30, .22), (-.11, .40, .10, .34, .06), (.13, .43, .10, .33, -.08), (.35, .56, .09, .27, -.24), (-.62, .98, .11, .26, .9)): a = np.maximum(a, g_(*q_))
        f_ = np.zeros((h, w)); 
        for cx_ in (-.2, .04, .24): f_ = np.maximum(f_, (abs(X - cx_ - .02 * np.sin(Y * 5)) < .05) * (Y > 1.1) * np.clip(1 - (Y - 1.1) / (.5 + abs(cx_) * 2.6), 0, 1))
        a = np.maximum(a * (.55 + .6 * r.random((h, w))), f_ * .8); cor = (96, 14, 10) if morto else (150, 156, 148); return np.dstack([np.full((h, w), float(v)) for v in cor] + [np.clip(a, 0, 1) * (210 if morto else 120)])
    def cartaz(linhas, fundo, cor, gente=False):
        def f_(w, h):
            c = suja(w, h, fundo, r, .06, 0, .45, .3, .2); xs = 0
            if gente:
                n_ = max(1, int(w * .36 / 9))
                for k_ in range(n_): x0 = 3 + k_ * 9; c[4:h - 4, x0:x0 + 8, :3] = (72, 66, 56); c[7:13, x0 + 2:x0 + 6, :3] = (128, 112, 92); c[13:h - 4, x0 + 1:x0 + 7, :3] = (34, 32, 32); c[8:11, x0 + 2:x0 + 6, :3] *= .35; xs = x0 + 8
            y0 = (h - len(linhas) * 9) // 2 + 1
            for l in linhas:
                m = texto_px(l); x0 = xs + max(1, (w - xs - m.shape[1]) // 2); hh, ww = min(m.shape[0], h - y0), min(m.shape[1], w - x0); s_ = c[y0:y0 + hh, x0:x0 + ww]; s_[m[:hh, :ww] & (r.random((hh, ww)) > .08)] = [*cor, 255]; y0 += 9
            y, x = np.mgrid[0:h, 0:w]; c[(x + y < 7) | (w - x + y < 4 + r.integers(0, 6))] *= [.4, .4, .4, 1]; return c
        return f_
    for k_, a_ in enumerate((((("CAFÉ SERRANO", "ACORDA QUALQUER UM"), (150, 96, 44), (40, 22, 14))), (("DESAPARECIDOS", "LINHA 007   AGOSTO DE 1987"), (190, 180, 150), (110, 20, 16), True), (("HOTEL CENTRAL", "FIQUE PARA SEMPRE"), (52, 70, 88), (206, 196, 160)), (("NÃO DURMA", "DURANTE A VIAGEM"), (170, 140, 50), (30, 24, 16)),
        (("CASA DOS RELÓGIOS", "SÃO SEMPRE 23:47"), (92, 40, 34), (210, 196, 158)), (("PROCURA-SE A MINHA MÃE", "ELA ESTAVA NO BANCO DO LADO"), (184, 178, 156), (40, 36, 34)), (("ESTE CARRO TEM", "SETE LUGARES"), (60, 78, 66), (204, 200, 168)))): T[f"p_{k_}"] = cartaz(*a_)
    if not escrito:
        for k_, a_ in enumerate((((("CAFÉ SERRANO", "BOM DIA COM CAFÉ"), (150, 96, 44), (40, 22, 14))), (("RESPEITE OS IDOSOS", "CEDA O SEU LUGAR"), (190, 180, 150), (30, 60, 90)), (("HOTEL CENTRAL", "CAFÉ DA MANHÃ INCLUSO"), (52, 70, 88), (206, 196, 160)), (("USE O CINTO", "EM TODA VIAGEM"), (170, 140, 50), (30, 24, 16)),
            (("CASA DOS RELÓGIOS", "CONSERTO NA HORA"), (92, 40, 34), (210, 196, 158)), (("CURSO DE VIOLÃO", "PRIMEIRA AULA GRÁTIS"), (184, 178, 156), (40, 36, 34)), (("NÃO FUME", "NO ÔNIBUS"), (60, 78, 66), (204, 200, 168)))): T[f"p_{k_}"] = cartaz(*a_)
    T.update(farol=farol, farol_r=farol_r, pneu=pneu, banda=banda, mancha=mancha, mao=mao, lampada=lampada, vidro=vidro, letreiro=led("007 SETE ALÉM" if not morto else "007", (255, 164, 40)) if escrito else T["preto"], relogio=led("23:47", (255, 60, 30)), nome=pintado("VIAÇÃO SETE ALÉM", (196, 190, 164), "faixa") if escrito else T["faixa"], num=pintado("007", (188, 182, 156), "lata") if escrito else T["lata"], aviso=pintado("FALE COM O MOTORISTA", (120, 24, 18), "papel"))
    FACES = {"n": ((0, 0, -1), lambda a, b: [(b[0], b[1], a[2]), (a[0], b[1], a[2]), (a[0], a[1], a[2]), (b[0], a[1], a[2])], 0, 1), "s": ((0, 0, 1), lambda a, b: [(a[0], b[1], b[2]), (b[0], b[1], b[2]), (b[0], a[1], b[2]), (a[0], a[1], b[2])], 0, 1),
      "l": ((1, 0, 0), lambda a, b: [(b[0], b[1], b[2]), (b[0], b[1], a[2]), (b[0], a[1], a[2]), (b[0], a[1], b[2])], 2, 1), "o": ((-1, 0, 0), lambda a, b: [(a[0], b[1], a[2]), (a[0], b[1], b[2]), (a[0], a[1], b[2]), (a[0], a[1], a[2])], 2, 1),
      "c": ((0, 1, 0), lambda a, b: [(a[0], b[1], a[2]), (b[0], b[1], a[2]), (b[0], b[1], b[2]), (a[0], b[1], b[2])], 0, 2), "b": ((0, -1, 0), lambda a, b: [(a[0], a[1], b[2]), (b[0], a[1], b[2]), (b[0], a[1], a[2]), (a[0], a[1], a[2])], 0, 2)}
    vez = [0]
    def gasta(c, m, y0, y1, g):
        """barro que sobe de baixo, fuligem perto do teto e mofo nos cantos: conforme a altura no onibus"""
        if m in ("farol", "lampada", "letreiro", "relogio", "vidro", "aviso", "mao", "mancha") or m[:2] == "p_": return c
        h, w = c.shape[:2]; alt = np.linspace(y1, y0, h)[:, None]; n = ruido(w, h, 14, r) if min(w, h) > 14 else np.full((h, w), .5); c = c.copy()
        if g == EXT:
            k = np.clip((1.25 - alt) / .75 + (n - .5) * 1.1, 0, 1)[..., None] * (.85 if morto else .66 if escrito else .34); c[..., :3] = c[..., :3] * (1 - k) + np.array([46, 38, 29.]) * (.75 + .5 * n[..., None]) * k; c[..., :3] *= (1 - np.clip((alt - 2.6) / .8, 0, 1) * .25)[..., None]
        else:
            c[..., :3] *= (1 - np.clip((1.15 - alt) / .5, 0, 1) * .45 - np.clip((alt - 2.75) / .4, 0, 1) * .22)[..., None] * (.82 + .3 * n[..., None])
        return c
    def tubo(mat, p0, p1, raio, n=8, osso="corpo", g=INT, tampa=False):
        """cano redondo de p0 a p1"""
        p0, p1 = np.array(p0, float), np.array(p1, float); d = p1 - p0; L = np.linalg.norm(d); d /= L; e = np.cross(d, (0, 1, 0) if abs(d[1]) < .9 else (1, 0, 0)); e /= np.linalg.norm(e); q = np.cross(d, e)
        w, h = max(2, round(2 * np.pi * raio * P)), max(2, round(L * P)); u = M.espaco(T[mat](w, h), (mat, "tubo", w, h)); a = np.linspace(0, 2 * np.pi, n + 1)
        for i in range(n):
            o = [np.cos(k) * e + np.sin(k) * q for k in (a[i], a[i + 1])]; m = o[0] + o[1]; m /= np.linalg.norm(m); us = [u[0] + (u[2] - u[0]) * k / n for k in (i, i + 1)]
            M.quad(osso, g, tuple(m), [(*(p1 + o[0] * raio), us[0], u[1]), (*(p1 + o[1] * raio), us[1], u[1]), (*(p0 + o[1] * raio), us[1], u[3]), (*(p0 + o[0] * raio), us[0], u[3])])
        if tampa: disco(mat, p0, -d, raio, n, osso, g); disco(mat, p1, d, raio, n, osso, g)
    def disco(mat, c, n, raio, k=16, osso="corpo", g=EXT, furo=0.):
        """disco ou anel virado para n"""
        c, n = np.array(c, float), np.array(n, float); e = np.cross(n, (0, 1, 0) if abs(n[1]) < .9 else (1, 0, 0)); e /= np.linalg.norm(e); q = np.cross(n, e); w = max(3, round(raio * 2 * P)); u = M.espaco(T[mat](w, w), (mat, "disco", w))
        a = np.linspace(0, 2 * np.pi, k + 1); pt = lambda t, s_: (*(c + (np.cos(t) * e + np.sin(t) * q) * raio * s_), u[0] + (u[2] - u[0]) * (.5 + .5 * np.cos(t) * s_), u[1] + (u[3] - u[1]) * (.5 + .5 * np.sin(t) * s_))
        if furo:
            for i in range(k): M.quad(osso, g, tuple(n), [pt(a[i], 1), pt(a[i + 1], 1), pt(a[i + 1], furo), pt(a[i], furo)])
        else:
            for i in range(0, k, 2): M.quad(osso, g, tuple(n), [pt(a[i], 1), pt(a[i + 1], 1), pt(a[min(i + 2, k)], 1), pt(0, 0)])
    def cx(mat, x1, y1, z1, x2, y2, z2, osso="corpo", g=EXT, f="nslocb", **outras):
        a, b = (min(x1, x2), min(y1, y2), min(z1, z2)), (max(x1, x2), max(y1, y2), max(z1, z2)); vez[0] += 1
        for k in f:
            n, v, i, j = FACES[k]; m = outras.get(k, mat); pt = {'nome': 64, 'num': 64, 'aviso': 120, 'letreiro': 44, 'relogio': 60}.get(m, 96 if m[:2] == 'p_' else P); w, h = max(1, round((b[i] - a[i]) * pt)), max(1, round((b[j] - a[j]) * pt))
            lado_ = k in "nslo"; u = M.espaco(gasta(T[m](w, h), m, a[1], b[1], g) if lado_ else T[m](w, h), (m, w, h, vez[0] % 4 if w * h < 2400 else 0, round(a[1], 1) if lado_ else -1)); p = v(a, b)
            M.quad(osso, g, n, [(*p[0], u[0], u[1]), (*p[1], u[2], u[1]), (*p[2], u[2], u[3]), (*p[3], u[0], u[3])])
    W, F, B = 1.6, -5.0, 5.0
    JB, JT = 1.72, 2.72                               # janelas: de baixo e de cima
    # ---- lataria dos lados: por fora e por dentro sao chapas diferentes
    def lateral(s, z1, z2):
        x = W * s; d, q = ("l", "o") if s > 0 else ("o", "l"); i = x - .07 * s
        cx("lata", x, .42, z1, x - .02 * s, 1.18, z2, f=d); cx("faixa", x + .012 * s, 1.18, z1, x, 1.44, z2, f=d + "cb"); cx("lata", x, 1.44, z1, x - .02 * s, JB, z2, f=d); cx("lata", x, JT, z1, x - .02 * s, 3.12, z2, f=d)
        cx("escuro", x + .02 * s, 1.44, z1, x, 1.49, z2, f=d + "cb"); cx("escuro", x + .025 * s, .40, z1, x, .5, z2, f=d + "cb")
        cx("parede", i, .82, z1, i + .02 * s, JB, z2, g=INT, f=q); cx("forro", i, JT, z1, i + .02 * s, 3.06, z2, g=INT, f=q); cx("madeira", i, JB - .05, z1, i - .05 * s, JB + .01, z2, g=INT, f=q + "cb")
    lateral(-1, F + .1, B - .1); lateral(1, -3.0, B - .1); lateral(1, F + .1, -4.8)
    cx("lata", W, 2.74, -4.8, W - .02, 3.12, -3.0, f="l"); cx("forro", W - .07, 2.74, -4.8, W - .05, 3.06, -3.0, g=INT, f="o")
    for s in (-1, 1):
        x = W * s; zs = [-3.0, -1.7, -.4, .9, 2.2, 3.5, 4.9] if s > 0 else [-4.9, -4.1, -3.0, -1.7, -.4, .9, 2.2, 3.5, 4.9]
        for k, z in enumerate(zs): cx("escuro", x, JB, max(F + .02, z - .07), x - .09 * s, JT, min(B - .02, z + .07), l="lata" if s > 0 else "parede", o="lata" if s < 0 else "parede")
        for a, b in zip(zs, zs[1:]):
            cx("vidro", x - .04 * s, JB, a + .07, x - .045 * s, JT, b - .07, g=VIDRO, f="l"); cx("escuro", x - .02 * s, JB + .62, a + .07, x - .07 * s, JB + .67, b - .07); cx("borracha", x, JB, a + .07, x - .03 * s, JB + .04, b - .07); cx("borracha", x, JT - .04, a + .07, x - .03 * s, JT, b - .07)
    cx("nome", -W - .02, 1.14, -1.6, -W - .014, 1.48, 2.2, f="o"); cx("nome", W + .02, 1.14, -.6, W + .014, 1.48, 3.2, f="l")
    cx("num", W + .008, 2.76, 2.6, W, 3.06, 3.6, f="l"); cx("num", -W - .008, 2.76, -4.6, -W, 3.06, -3.6, f="o")
    # ---- teto em degraus, com respiros
    perfil = [(1.6 * np.cos(a_) ** .72, 3.08 + .40 * np.sin(a_) ** .9) for a_ in np.linspace(0, np.pi / 2, 9)]; perfil += [(-x, y) for x, y in perfil[-2::-1]]
    aneis = [(F - .02, 0.), (F + .05, .42), (F + .16, .68), (F + .36, .88), (F + .7, 1.)] ; aneis += [(-z, k_) for z, k_ in aneis[::-1]]; u = M.espaco(T["teto_f"](10 * P, 4 * P)); nr = len(perfil) - 1
    for a_, b_ in zip(aneis, aneis[1:]):
        for i_ in range(nr):
            v_ = lambda an, q: (perfil[q][0] * (1 - .10 * (1 - an[1])), 3.08 + (perfil[q][1] - 3.08) * an[1], an[0]); uv = lambda an, q: (u[0] + (u[2] - u[0]) * (an[0] - F + .03) / 10.06, u[1] + (u[3] - u[1]) * q / nr)
            c_ = [(b_, i_), (a_, i_), (a_, i_ + 1), (b_, i_ + 1)]; p_ = [np.array(v_(*k)) for k in c_]; n_ = np.cross(p_[2] - p_[0], p_[1] - p_[3]); n_ = n_ * np.sign(n_[1] or 1); n_ /= np.linalg.norm(n_) or 1
            if n_[1] >= 0 and np.dot(np.cross(p_[1] - p_[0], p_[2] - p_[0]), n_) < 0: c_, p_ = c_[::-1], p_[::-1]
            M.quad("corpo", EXT, tuple(n_), [(*p, *uv(*k)) for p, k in zip(p_, c_)])
    for x in (-W + .09, W - .09):                       # quinas redondas
        for z in (F + .09, B - .09): tubo("lata", (x, .55, z), (x, 3.09, z), .122, 10, g=EXT)
    for x in (-1.0, 1.0): tubo("escuro", (x, 3.50, -3.4), (x, 3.50, 3.6), .025, 6, g=EXT)
    cx("escuro", -.42, 3.02, -.75, .42, 3.05, .05, g=INT); cx("forro", -.36, 3.0, -.69, .36, 3.03, -.01, g=INT); cx("vermelho", -.08, 2.97, -.12, .08, 3.0, -.06, g=INT)
    for z in (-2.6, .4, 3.2): cx("escuro", -.42, 3.40, z - .45, .42, 3.54, z + .45, f="nsloc"); cx("teto_f", -.36, 3.54, z - .38, .36, 3.57, z + .38, f="nsloc")
    for x in (-1.2, -.5, .5, 1.2): cx("farol" if not morto else "vermelho", x - .07, 3.30, F + .10, x + .07, 3.37, F + .2, g=LANTERNA, f="nslo")
    cx("forro", -W + .06, 3.05, F + .1, W - .06, 3.08, B - .1, g=INT, f="b"); cx("piso", -W + .05, .80, F + .1, W - .05, .84, B - .1, g=INT, f="c"); cx("escuro", -W + .02, .40, F + .05, W - .02, .42, B - .05, f="b")
    # ---- frente
    f = F
    cx("lata", -W, .62, f, W, 1.62, f + .1, f="nslo"); cx("parede", -W + .06, .82, f + .1, W - .06, 1.62, f + .12, g=INT, f="s"); cx("lata", -W, 2.78, f, W, 3.1, f + .1, f="nslob")
    cx("faixa", -W - .02, 1.42, f - .03, W + .02, 1.6, f + .06, f="nslocb"); cx("cromo", -W - .03, 1.60, f - .06, W + .03, 1.68, f + .08)
    for x in (-W, W - .14): cx("lata", x, 1.62, f, x + .14, 2.78, f + .14)
    cx("escuro", -.05, 1.66, f - .01, .05, 2.78, f + .08); cx("borracha", -W + .14, 1.68, f + .01, W - .14, 1.73, f + .05); cx("borracha", -W + .14, 2.73, f + .01, W - .14, 2.78, f + .05)
    for a, b in ((-W + .14, -.05), (.05, W - .14)): cx("vidro", a, 1.73, f + .04, b, 2.73, f + .045, g=VIDRO, f="n")
    cx("escuro", -1.0, 2.84, f - .05, 1.0, 3.18, f + .02); cx("letreiro", -.92, 2.88, f - .062, .92, 3.14, f - .05, g=LETREIRO, f="n")
    for s in (-1, 1):                                  # limpadores em V, farois com moldura, retrovisor
        for k in range(9): cx("borracha", s * (.72 - k * .055) - .02, 1.70 + k * .075, f - .035, s * (.72 - k * .055) + .02, 1.79 + k * .075, f - .015)
        cx("borracha", s * .30 - .012, 1.9, f - .04, s * .30 + .012, 2.55, f - .02)
        x = s * 1.13; cx("escuro", x - .30, .84, f - .06, x + .30, 1.24, f); cx("aro", x - .27, .87, f - .07, x + .27, 1.21, f - .06)
        for xx in (x - .13, x + .13): tubo("cromo", (xx, 1.04, f - .12), (xx, 1.04, f - .06), .125, 16, g=EXT); disco("cromo", (xx, 1.04, f - .12), (0, 0, -1), .125, 16, furo=.82); disco("farol_r", (xx, 1.04, f - .105), (0, 0, -1), .11, 16, g=FAROL)
        cx("vermelho" if morto else "amarelo", x + s * .33 - .05, .92, f - .04, x + s * .33 + .05, 1.16, f)
        cx("escuro", s * 1.55, 2.60, f - .10, s * 1.92, 2.66, f - .04); cx("escuro", s * 1.88, 2.30, f - .10, s * 1.94, 2.66, f - .04); cx("escuro", s * 1.78, 1.86, f - .14, s * 2.02, 2.36, f - .02); cx("cromo", s * 1.80, 1.89, f - .02, s * 2.0, 2.33, f - .01, f="s")
    cx("escuro", -.74, .78, f - .03, .74, 1.32, f)
    for k in range(6): cx("cromo", -.70, .82 + k * .08, f - .065, .70, .855 + k * .08, f - .03)
    cx("lata", -.17, 1.34, f - .045, .17, 1.42, f)
    cx("cromo", -W - .06, .46, f - .16, W + .06, .66, f + .1); cx("escuro", -W - .02, .34, f - .08, W + .02, .46, f + .1); cx("num", .55, .48, f - .17, 1.05, .65, f - .16, f="n"); cx("papel", -.3, .46, f - .185, .3, .62, f - .16)
    # ---- traseira
    b = B; cx("lata", -W, .5, b - .1, W, 1.75, b, f="slo"); cx("lata", -W, 2.6, b - .1, W, 3.1, b, f="slob")
    for x in (-W, W - .3): cx("lata", x, 1.75, b - .1, x + .3, 2.6, b)
    cx("vidro", -W + .3, 1.75, b - .06, W - .3, 2.6, b - .055, g=VIDRO, f="s"); cx("parede", -W + .06, .82, b - .12, W - .06, 1.75, b - .1, g=INT, f="n"); cx("cromo", -W - .05, .44, b - .05, W + .05, .62, b + .12)
    cx("escuro", -.8, .8, b, .8, 1.4, b + .02, f="s"); [cx("cromo", -.76, .86 + k * .09, b + .02, .76, .9 + k * .09, b + .045) for k in range(6)]
    for s in (-1, 1): cx("vermelho", s * 1.4 - .12, .85, b, s * 1.4 + .12, 1.35, b + .04, g=LANTERNA)
    # ---- rodas e para-lamas
    for n, x, z in (("roda_fd", 1.47, -3.15), ("roda_fe", -1.47, -3.15), ("roda_td", 1.47, 2.75), ("roda_te", -1.47, 2.75)):
        s = 1 if x > 0 else -1
        tubo("banda", (x - .16, .5, z), (x + .16, .5, z), .5, 24, osso=n, g=EXT); disco("pneu", (x + .16 * s, .5, z), (s, 0, 0), .5, 24, osso=n); disco("escuro", (x - .16 * s, .5, z), (-s, 0, 0), .5, 24, osso=n)
        tubo("aro", (x + .10 * s, .5, z), (x + .185 * s, .5, z), .30, 20, osso=n, g=EXT); disco("aro", (x + .185 * s, .5, z), (s, 0, 0), .30, 20, osso=n, furo=.8); disco("escuro", (x + .165 * s, .5, z), (s, 0, 0), .245, 20, osso=n)
        tubo("cromo", (x + .15 * s, .5, z), (x + .24 * s, .5, z), .10, 12, osso=n, g=EXT, tampa=True)
        for a_ in np.arange(8) * np.pi / 4: tubo("cromo", (x + .15 * s, .5 + .175 * np.sin(a_), z + .175 * np.cos(a_)), (x + .205 * s, .5 + .175 * np.sin(a_), z + .175 * np.cos(a_)), .022, 6, osso=n, g=EXT, tampa=True)
        cx("escuro", W * s + .015 * s, 1.06, z - .72, W * s + .06 * s, 1.16, z + .72); cx("preto", W * s + .006 * s, .40, z - .62, W * s + .004 * s, 1.08, z + .62, f="l" if s > 0 else "o")
        for q in (-1, 1): cx("escuro", W * s + .015 * s, .42, z + q * .72 - .05, W * s + .06 * s, 1.12, z + q * .72 + .05)
    # ---- porta: duas folhas
    for n, z1, z2 in (("porta_a", -4.8, -3.92), ("porta_b", -3.88, -3.0)):
        cx("lata", W - .05, .46, z1, W + .005, 1.1, z2, osso=n); cx("escuro", W - .05, 1.1, z1, W + .005, 1.2, z2, osso=n); cx("escuro", W - .05, 2.62, z1, W + .005, 2.74, z2, osso=n)
        for z in (z1, z2 - .1): cx("escuro", W - .05, 1.2, z, W + .005, 2.62, z + .1, osso=n)
        cx("vidro", W - .03, 1.2, z1 + .1, W - .025, 2.62, z2 - .1, osso=n, g=VIDRO, f="l")
    cx("piso", .75, .5, -4.75, W - .1, .56, -3.05, g=INT, f="c"); 
    # ---- por dentro: bancos, canos, catraca, motorista, luzes
    lug = []
    for z in (-1.35, -.2, .95, 2.1, 3.25):
        for s in (-1, 1):
            for x in (1.22, .66): lug.append((x * s, z))
    lug += [(x, 4.35) for x in (-1.2, -.6, 0, .6, 1.2)] + [(-1.22, -2.5), (-.66, -2.5)]
    for x, z in lug:
        cx("banco", x - .26, 1.20, z - .26, x + .26, 1.30, z + .24, g=INT); cx("banco", x - .26, 1.26, z + .18, x + .26, 1.80, z + .28, g=INT, s="casco"); cx("casco", x - .24, 1.12, z - .22, x + .24, 1.20, z + .22, g=INT)
        tubo("cromo", (x - .27, 1.86, z + .23), (x + .27, 1.86, z + .23), .026, 7, tampa=True); [tubo("cromo", (x + q, 1.74, z + .23), (x + q, 1.86, z + .23), .02, 6) for q in (-.25, .25)]; cx("banco", x - .235, 1.36, z + .165, x + .235, 1.74, z + .185, g=INT, f="n"); cx("escuro", x - .04, .84, z - .05, x + .04, 1.12, z + .05, g=INT)
        if r.random() < .3: cx("papel", x - .1, 1.301, z - .15, x + .08, 1.304, z + .05, g=INT, f="c")
    for s in (-1, 1):
        tubo("amarelo", (s * .56, 2.845, -2.9), (s * .56, 2.845, 4.6), .024)
        for z in (-2.05, .35, 2.75): tubo("amarelo", (s * .42, .84, z), (s * .42, 3.05, z), .024); tubo("escuro", (s * .42, .84, z), (s * .42, .88, z), .05); tubo("vermelho" if s > 0 else "escuro", (s * .42, 1.98, z), (s * .42, 2.08, z), .034, tampa=True)
        for k in range(12): z = -2.6 + k * .58; cx("borracha", s * .56 - .012, 2.66, z, s * .56 + .012, 2.83, z + .03, g=INT); m_ = z + .015; [tubo("escuro", (s * .56, *a_), (s * .56, *b_), .012, 5) for a_, b_ in (((2.66, m_), (2.53, m_ - .075)), ((2.66, m_), (2.53, m_ + .075)), ((2.53, m_ - .08), (2.53, m_ + .08)))]
    for z in (-3.6, -1.3, 1.0, 3.3): cx("escuro", -.20, 3.02, z - .52, .20, 3.05, z + .52, g=INT); cx("lampada", -.15, 2.99, z - .47, .15, 3.02, z + .47, g=LAMPADA, f="nslob")
    cx("painel", -1.5, .84, -4.88, 1.5, 1.60, -4.62, g=INT); cx("painel", -1.45, 1.6, -4.88, -.2, 1.84, -4.55, g=INT); cx("relogio", -.12, 1.66, -4.62, .34, 1.88, -4.60, g=RELOGIO, f="s"); cx("escuro", -.16, 1.62, -4.70, .38, 1.92, -4.621, g=INT)
    cx("escuro", .5, 1.6, -4.85, 1.1, 1.84, -4.62, g=INT); cx("cromo", .56, 1.66, -4.62, .74, 1.78, -4.60, g=INT); cx("farol", .8, 1.68, -4.62, 1.04, 1.76, -4.605, g=RELOGIO, f="s")
    for x in (-1.2, -.98, -.76): cx("cromo", x, 1.70, -4.55, x + .16, 1.82, -4.54, g=INT)
    VC, VR, k7 = np.array((-.85, 1.83, -4.25)), .235, np.sqrt(.5); roda_v = lambda a_, r_=VR, n_=0.: VC + np.array((np.cos(a_), np.sin(a_) * k7, -np.sin(a_) * k7)) * r_ + np.array((0, k7, k7)) * n_
    def anel_v(mat, raio, grosso, de=0., ate=2 * np.pi, n=36, m=10):
        """aro de secao redonda, com a luz seguindo a curva"""
        u = M.espaco(T[mat](96, 10), (mat, "aro_v", grosso)); A_ = np.linspace(de, ate, n + 1); B_ = np.linspace(0, 2 * np.pi, m + 1); pt = lambda i_, j_: roda_v(A_[i_], raio + grosso * np.cos(B_[j_]), grosso * np.sin(B_[j_]))
        for i_ in range(n):
            for j_ in range(m):
                c_ = pt(i_, j_) + pt(i_ + 1, j_) + pt(i_ + 1, j_ + 1) + pt(i_, j_ + 1); n_ = c_ / 4 - roda_v((A_[i_] + A_[i_ + 1]) / 2, raio); n_ /= np.linalg.norm(n_)
                U_ = [u[0] + (u[2] - u[0]) * q_ / n for q_ in (i_, i_ + 1)]; V_ = [u[1] + (u[3] - u[1]) * q_ / m for q_ in (j_, j_ + 1)]
                M.quad("volante", INT, tuple(n_), [(*pt(i_, j_), U_[0], V_[0]), (*pt(i_ + 1, j_), U_[1], V_[0]), (*pt(i_ + 1, j_ + 1), U_[1], V_[1]), (*pt(i_, j_ + 1), U_[0], V_[1])])
    anel_v("volante", VR, .0175)
    for a_ in (np.pi * .5 + np.pi, np.pi * .06, np.pi * .94):      # tres raios, dois de lado e um para baixo
        for d_ in (-.016, .016): q_ = np.array((-np.sin(a_), np.cos(a_) * k7, -np.cos(a_) * k7)) * d_; tubo("cromo", roda_v(a_, .04, -.02) + q_, roda_v(a_, VR - .008) + q_, .0075, 8, osso="volante")
    tubo("volante", roda_v(0, 0, -.05), roda_v(0, 0, .008), .062, 20, osso="volante", tampa=True); tubo("cromo", roda_v(0, 0, .008), roda_v(0, 0, .013), .034, 16, osso="volante", tampa=True)
    tubo("escuro", roda_v(0, 0, -.05), roda_v(0, 0, -.42), .036, 12, tampa=True); tubo("escuro", roda_v(0, 0, -.12), roda_v(0, 0, -.24), .055, 14, tampa=True)     # coluna de direcao
    tubo("escuro", (-.90, 1.76, -4.36), (-1.08, 1.80, -4.33), .009, 7, tampa=True); tubo("vermelho", (-1.08, 1.80, -4.33), (-1.105, 1.805, -4.326), .014, 8, tampa=True)       # alavanca da seta
    cx("banco", -1.16, 1.18, -3.95, -.54, 1.30, -3.38, g=INT); cx("banco", -1.16, 1.26, -3.42, -.54, 2.18, -3.30, g=INT); cx("escuro", -.98, .84, -3.8, -.72, 1.18, -3.5, g=INT)
    cx("parede", -1.5, .84, -3.12, -.42, 1.9, -3.06, g=INT); cx("amarelo", -.45, .84, -3.12, -.40, 3.05, -3.07, g=INT); cx("aviso", -1.3, 1.45, -3.055, -.62, 1.62, -3.05, g=INT, f="s"); cx("vidro", -1.5, 1.9, -3.09, -.45, 2.7, -3.085, g=VIDRO, f="s")
    cx("cromo", .30, .84, -2.62, .44, 1.75, -2.45, g=INT); [cx("cromo", *c, g=INT) for c in ((-.32, 1.55, -2.56, .30, 1.60, -2.51), (-.1, 1.2, -2.56, .30, 1.25, -2.51), (.30, 1.3, -2.8, .35, 1.35, -2.6))]; cx("casco", .50, .84, -2.70, 1.36, 1.36, -2.36, g=INT); cx("madeira", .46, 1.36, -2.76, 1.42, 1.41, -2.30, g=INT); cx("escuro", .56, 1.41, -2.66, .92, 1.47, -2.42, g=INT); [cx("amarelo", .60 + k * .08, 1.47, -2.60, .65 + k * .08, 1.485, -2.5, g=INT) for k in range(4)]; cx("papel", 1.02, 1.411, -2.62, 1.22, 1.44, -2.46, g=INT); cx("banco", .64, 1.02, -2.355, 1.22, 1.30, -2.345, g=INT, f="s")
    cx("cromo", 1.0, 1.0, -4.62, 1.04, 2.2, -4.58, g=INT); cx("amarelo", 1.36, 1.3, -3.02, 1.41, 2.6, -2.97, g=INT)
    n_ = 0
    for s in (-1, 1):                                  # propaganda em cima das janelas, e uma que ninguem deveria ter colado
        for z in (-2.95, -1.65, -.35, .95, 2.25, 3.55):
            if s > 0 and z < -2.9: continue
            cx(f"p_{(n_ * 3 + (s > 0)) % 7}", s * 1.512, 2.785, z + .12, s * 1.505, 3.025, z + 1.18, g=INT, f="o" if s > 0 else "l"); n_ += 1
        for z, y, l_ in ((-1.15, 1.95, 0), (.45, 2.02, 1), (1.6, 1.9, 0), (2.9, 2.05, 1)):
            if escrito and ((s > 0) == bool(l_) or morto): cx("mao", s * 1.548, y, z - .11, s * 1.547, y + .33, z + .11, g=VIDRO, f="lo")
    if escrito: cx("mao", -1.08, 1.98, B - .07, -.84, 2.32, B - .068, g=VIDRO, f="ns"); cx("mao", .2, 1.9, B - .07, .44, 2.24, B - .068, g=VIDRO, f="ns")
    for x, z, w_, h_ in (((0, 3.1, .7, 1.5), (.1, 1.2, .5, .9)) if escrito else ()) + (((-.05, -1.1, .6, 2.0), (-.9, -1.8, .8, .9)) if morto else ()): cx("mancha", x - w_ / 2, .846, z - h_ / 2, x + w_ / 2, .848, z + h_ / 2, g=VIDRO, f="c")
    for x, z in ((.2, -.7), (-.15, .6), (.05, 2.2), (.3, 3.7), (-.25, -1.9), (.9, -2.05))[:6 if escrito else 1]: cx("papel", x - .05, .842, z - .035, x + .05, .846, z + .035, g=INT, f="c")
    tubo("vermelho", (-1.38, .95, -2.95), (-1.38, 1.36, -2.95), .075, 12, tampa=True); tubo("escuro", (-1.38, 1.36, -2.95), (-1.38, 1.45, -2.95), .03, 8, tampa=True)     # extintor
    cx("vermelho", 1.44, 2.2, 2.12, 1.53, 2.42, 2.28, g=INT); cx("cromo", 1.42, 2.24, 2.18, 1.44, 2.38, 2.22, g=INT)                                                          # martelo de emergencia
    if morto:
        for x, z in ((-.9, -.2), (.95, 2.1), (.4, 4.35)): cx("mancha", x - .26, 1.302, z - .24, x + .26, 1.304, z + .2, g=VIDRO, f="c"); cx("mancha", x - .24, 1.35, z + .160, x + .24, 1.75, z + .162, g=VIDRO, f="n")
    M.salvar(nome)
from concurrent.futures import ProcessPoolExecutor
if __name__ == "__main__":
    with ProcessPoolExecutor(3) as e: [f.result() for f in [e.submit(fazer, *a) for a in (("onibus", False, False), ("onibus_nome", False), ("onibus_morto", True))]]
