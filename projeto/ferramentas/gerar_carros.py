"""Os carros: lataria curva, vidro de verdade, bancos e volante. Frente = -Z, 1 = um bloco. python ferramentas/gerar_carros.py
grupos: 0 pintura (recebe a cor), 1 por dentro, 2 farol, 3 lanterna, 4 borracha e cromado, 5 vidro"""
from base import *
PT, DENTRO, FAROL, LANT, FORA, VIDRO = range(6); D = 40
def liso(a, b, t): t = np.clip(t, 0, 1); t = t * t * (3 - 2 * t); return a + (b - a) * t
def fazer(nome, L, zf0, zf1, zt0, zt1, capo, traseira, coluna, alt=1.84):
    """L = meio comprimento; zf/zt = para-brisa e vidro de tras embaixo e em cima; capo, traseira = altura da lataria nas pontas"""
    r = np.random.default_rng(11); M = Modelo(1024); M.osso("corpo", None, (0, 0, 0)); ZR = (-L + .92, L - .98); RR, YR, AR = .385, .385, .47; W = 1.10; CINTO = 1.13
    for n, x, z in (("roda_fd", .95, ZR[0]), ("roda_fe", -.95, ZR[0]), ("roda_td", .95, ZR[1]), ("roda_te", -.95, ZR[1])): M.osso(n, "corpo", (x, YR, z))
    def cor(c, w=16, h=16, var=.05): return suja(w, h, c, r, var)
    MAT = {k: M.espaco(cor(c, var=v)) for k, (c, v) in dict(pint=((236, 236, 236), .015), preto=((22, 22, 24), .10), borr=((26, 26, 27), .14), cromo=((176, 178, 180), .05), banco=((86, 78, 70), .08), painel=((44, 43, 42), .08), piso=((34, 33, 32), .12), forro=((158, 152, 138), .04), aro=((150, 152, 154), .06), verm=((168, 22, 18), .05), laran=((214, 120, 30), .05)).items()}
    f = np.zeros((24, 36, 4)); y, x = np.mgrid[0:24, 0:36]; f[...] = [250, 244, 222, 255]; f[..., :3] *= (1 - .12 * ((x % 5) == 0) - .10 * (np.hypot((x - 17.5) / 18, (y - 11.5) / 12) ** 2))[..., None]; MAT["farol"] = M.espaco(f)
    t = np.zeros((20, 36, 4)); t[...] = [176, 20, 16, 255]; t[:, :10] = [224, 128, 40, 255]; t[:, 10:15] = [214, 208, 196, 255]; t[::4, :, :3] *= .82; MAT["lant"] = M.espaco(t)
    v = np.zeros((32, 32, 4)); y, x = np.mgrid[0:32, 0:32]; v[...] = [40, 54, 60, 104]; v[(x + y) % 40 < 6] = [56, 72, 78, 110]; MAT["vidro"] = M.espaco(v)
    pl = np.ones((20, 60, 4)) * [206, 206, 200, 255]; m = texto_px("SAL-0747"); e = 1; pl[6:6 + m.shape[0], 30 - m.shape[1] // 2:30 - m.shape[1] // 2 + m.shape[1]][m] = [24, 24, 26, 255]; pl[[0, -1]] = pl[:, [0, -1]] = [70, 70, 70, 255]; pl[1:4, 1:-1] = [40, 70, 130, 255]; MAT["placa"] = M.espaco(pl)
    def q4(mat, g, p, fora, uv=None, osso="corpo"):
        p = [np.array(a, float) for a in p]; n = np.cross(p[2] - p[0], p[3] - p[1]); n = n / (np.linalg.norm(n) or 1); n = n if np.dot(n, fora) >= 0 else -n
        u = MAT[mat]; uv = uv or ((0, 0), (1, 0), (1, 1), (0, 1)); M.quad(osso, g, tuple(n), [(*a, u[0] + (u[2] - u[0]) * b[0], u[1] + (u[3] - u[1]) * b[1]) for a, b in zip(p, uv)])
    def cx(mat, x0, y0, z0, x1, y1, z1, g=FORA, f="nslocb", osso="corpo"):
        F = dict(n=((x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0), (0, 0, -1)), s=((x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1), (0, 0, 1)), l=((x1, y1, z0), (x1, y1, z1), (x1, y0, z1), (x1, y0, z0), (1, 0, 0)), o=((x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0), (-1, 0, 0)), c=((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1), (0, 1, 0)), b=((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), (0, -1, 0)))
        for k in f: q4(mat, g, F[k][:4], F[k][4], osso=osso)
    def malha(mat, g, P, fora, UV=None):
        """P[i][j] = pontos; vira quadrados"""
        for i in range(len(P) - 1):
            for j in range(len(P[0]) - 1): q4(mat, g, (P[i][j], P[i + 1][j], P[i + 1][j + 1], P[i][j + 1]), fora, UV and (UV[i][j], UV[i + 1][j], UV[i + 1][j + 1], UV[i][j + 1]))
    # ---- formas
    larg = lambda z: W * (1 - .17 * np.clip((abs(z) - L + .55) / .55, 0, 1) ** 2.4)
    def topo(z):
        if z < zf0: return liso(capo, CINTO - .02, (z + L) / (zf0 + L) * 1.1) - .10 * np.clip((-L + .16 - z) / .16, 0, 1) ** 2
        if z > zt0: return liso(CINTO, traseira, (z - zt0) / max(.1, L - zt0)) - .08 * np.clip((z - L + .14) / .14, 0, 1) ** 2
        return CINTO
    def baixo(z):
        b = .33 + .05 * np.clip((abs(z) - L + .4) / .4, 0, 1)
        for c in ZR:
            if abs(z - c) < AR: b = max(b, YR + np.sqrt(AR ** 2 - (z - c) ** 2))
        return b
    zs = sorted(set(np.round(np.concatenate([np.linspace(-L, L, 41), *[c + AR * np.cos(np.linspace(0, np.pi, 15)) for c in ZR], [-L + .03, -L + .08, L - .03, L - .08, zf0, zt0], *[(c - AR - .004, c + AR + .004) for c in ZR]]), 3)))
    PERF = ((0, .955), (.18, .985), (.40, 1.), (.62, 1.), (.80, .985), (.93, .955), (1, .90))
    # a lateral numa imagem so: portas, friso, macaneta, sombra embaixo
    h_, w_ = int(1.0 * D), int(2 * L * D); LT = cor((236, 236, 236), w_, h_, .012); yy = 1.28 - np.arange(h_) / D; zz = np.arange(w_) / D - L
    LT[..., :3] *= (1 - .30 * np.clip((.52 - yy) / .2, 0, 1))[:, None, None]; LT[(yy < .40), :, :3] = 34
    LT[abs(yy - .74) < .024, int((ZR[0] + AR + L + .06) * D):int((ZR[1] - AR + L - .06) * D), :3] = 40
    portas = [zf0 + .06, (zf1 + zt1) / 2 - .02, min(zt0 - .22, ZR[1] - AR * .55)]
    for k, z in enumerate(portas):
        c = int((z + L) * D); LT[(yy < 1.2) & (yy > (.42 if z < ZR[1] - AR else .9)), c:c + 1, :3] = 60
    LT[abs(yy - .42) < .013, int((portas[0] + L) * D):int((min(portas[2], ZR[1] - AR) + L) * D), :3] = 60
    MAT["lado"] = M.espaco(LT); uvl = lambda z, y: (np.clip((z + L) / (2 * L), 0, 1), np.clip((1.28 - y) / 1.0, 0, 1))
    for s in (-1, 1):
        P = [[(s * larg(z) * k, baixo(z) + (topo(z) - .015 - baixo(z)) * t, z) for t, k in PERF] for z in zs]; malha("lado", PT, P, (s, .1, 0), [[uvl(p[2], p[1]) for p in l] for l in P])
        for a, b in zip(zs, zs[1:]):                                                     # borda de borracha da caixa da roda
            for c in ZR:
                if abs((a + b) / 2 - c) < AR: q4("preto", FORA, ((s * larg(a) * 1.004, baixo(a) + .035, a), (s * larg(b) * 1.004, baixo(b) + .035, b), (s * larg(b) * .60, baixo(b), b), (s * larg(a) * .60, baixo(a), a)), (0, -1, 0)); q4("preto", FORA, ((s * larg(a) * 1.006, baixo(a) + .035, a), (s * larg(b) * 1.006, baixo(b) + .035, b), (s * larg(b) * .97, baixo(b), b), (s * larg(a) * .97, baixo(a), a)), (s, 0, 0))
        for k in (0, 1): z = portas[k + 1] - .30; cx("cromo", s * W * .985, .955, z, s * (W + .035), .995, z + .19)
        z = zf0 + .18; cx("preto", s * .98, 1.14, z + .02, s * 1.14, 1.19, z + .07); cx("pint", s * 1.10, 1.12, z - .04, s * 1.34, 1.29, z + .07, g=PT, f="nlocb"); cx("cromo", s * 1.115, 1.135, z + .07, s * 1.325, 1.275, z + .072, f="s")      # retrovisor
    def deque(a, b):
        z = [k for k in zs if a <= k <= b]; xs = np.linspace(-1, 1, 11); malha("pint", PT, [[(x * larg(k) * .90, topo(k) - .015 + .05 * (1 - abs(x) ** 2.6), k) for x in xs] for k in z], (0, 1, 0))
        return z
    deque(-L, zf0 + .02); 
    if L - zt0 > .2: deque(zt0 - .02, L)
    for s in (-1, 1):                                                                    # vinco do capo e da mala; soleira da janela
        for a, b in ((-L + .12, zf0 - .04),) + (((zt0 + .06, L - .10),) if L - zt0 > .3 else ()):
            z = [k for k in zs if a <= k <= b]
            for i, j in zip(z, z[1:]): q4("preto", FORA, [(s * larg(k) * e, topo(k) - .010 + .05 * (1 - e ** 2.6 / .9 ** 2.6), k) for k, e in ((i, .80), (j, .80), (j, .812), (i, .812))], (0, 1, 0))
        z = [k for k in zs if zf0 - .02 <= k <= zt0 + .02]
        for a, b in zip(z, z[1:]): q4("pint", PT, ((s * larg(a) * .905, CINTO - .015, a), (s * larg(b) * .905, CINTO - .015, b), (s * .90, CINTO + .02, b), (s * .90, CINTO + .02, a)), (0, 1, 0))
    for e in (-1, 1):                                                                    # frente e traseira
        z = e * L; xs = np.linspace(-1, 1, 9); malha("pint", PT, [[(x * larg(z) * k, baixo(z) + (topo(z) + (.05 * (1 - abs(x) ** 2.6) if t == 1 else 0) - .015 - baixo(z)) * t, z) for x in xs] for t, k in PERF], (0, 0, e))
        q = larg(z) * .97                                                                # para-choque que abraca as quinas
        an = [(-1.0, .5), (-1, .12), (-.93, .02), (-.8, -.03), (0, -.055), (.8, -.03), (.93, .02), (1, .12), (1.0, .5)]
        for y0, y1, mt, o in ((.36, .60, "preto", .05), (.60, .635, "cromo", .058)):
            pt = [(x * (W + o - .02) if abs(d) >= .12 else x * (q + o + .06), z - e * d + e * o * .6) for x, d in an]
            for a, b in zip(pt, pt[1:]):
                m = ((a[0] + b[0]) / 2, 0, e * .6 + 0); q4(mt, FORA, ((a[0], y1, a[1]), (b[0], y1, b[1]), (b[0], y0, b[1]), (a[0], y0, a[1])), m); q4(mt, FORA, ((a[0], y1, a[1]), (b[0], y1, b[1]), (b[0] * .9, y1, b[1] - e * .08), (a[0] * .9, y1, a[1] - e * .08)), (0, 1, 0))
        cx("placa", -.27, .43, z + e * .092, .27, .56, z + e * .096, f="n" if e < 0 else "s")
    T = topo(-L); f = -L
    cx("preto", -.44, .665, f - .012, .44, T - .05, f + .02)
    for k in range(4): y = .69 + k * (T - .77) / 3.3; cx("cromo", -.43, y, f - .022, .43, y + .014, f - .01)
    cx("cromo", -.05, (.665 + T - .05) / 2 - .035, f - .032, .05, (.665 + T - .05) / 2 + .035, f - .02)
    for s in (-1, 1):
        cx("cromo", s * .46, .655, f - .014, s * .885, T - .035, f + .03); cx("farol", s * .475, .67, f - .024, s * .80, T - .05, f - .013, g=FAROL); cx("laran", s * .81, .67, f - .024, s * .875, T - .05, f - .013)
        b = topo(L) - .10; y0 = .70 if traseira < 1.1 else .80; cx("preto", s * .48, y0 - .012, L - .02, s * .905, b + .012, L + .012)
        u = MAT["lant"]; q4("lant", LANT, ((s * .895, b, L + .02), (s * .49, b, L + .02), (s * .49, y0, L + .02), (s * .895, y0, L + .02)), (0, 0, 1))
    cx("preto", .50, .30, L - .1, .57, .36, L + .06); cx("preto", -W + .16, .30, -L + .1, W - .16, .32, L - .1, f="b")
    # ---- cabine: vidro, colunas, teto
    X = lambda h: .99 - .19 * h ** 1.35; Y = lambda h: CINTO + (alt - .06 - CINTO) * h; ZF = lambda h: zf0 + (zf1 - zf0) * h; ZT = lambda h: zt0 + (zt1 - zt0) * h
    HS = (0, .06, .35, .65, .90, 1.); zm = (zf1 + zt1) / 2
    for s in (-1, 1):
        def pano(mat, g, za, zb, hs, dx=0.): malha(mat, g, [[(s * (X(h) + dx), Y(h), z(h)) for h in hs] for z in (za, zb)], (s, .2, 0))
        pano("pint", PT, ZF, lambda h: ZF(h) + .10, HS); pano("preto", FORA, lambda h: zm - .05, lambda h: zm + .05, HS); pano("pint", PT, lambda h: ZT(h) - coluna, ZT, HS)
        if zt0 - zf0 > 3.4:                                                              # perua: mais uma coluna e uma janela
            z3 = zm + 1.02; pano("pint", PT, lambda h: z3 - .06, lambda h: z3 + .06, HS); vd = ((lambda h: ZF(h) + .10, lambda h: zm - .05), (lambda h: zm + .05, lambda h: z3 - .06), (lambda h: z3 + .06, lambda h: ZT(h) - coluna))
        else: vd = ((lambda h: ZF(h) + .10, lambda h: zm - .05), (lambda h: zm + .05, lambda h: ZT(h) - coluna))
        for a, b in vd: pano("preto", FORA, a, b, (0, .06), .003); pano("pint", PT, a, b, (.90, 1.)); pano("vidro", VIDRO, a, b, (.06, .35, .65, .90), -.012)
        pano("cromo", FORA, lambda h: zf0 + .05, lambda h: zt0 - .05, (0, .025), .008)
        pano("forro", DENTRO, lambda h: ZT(h) - coluna, ZT, HS, -.03); pano("forro", DENTRO, ZF, lambda h: ZF(h) + .10, HS, -.03)
    xs = np.linspace(-1, 1, 11); bojo = lambda x: .13 * (1 - x * x)
    for Z, e in ((ZF, -1), (ZT, 1)):
        p = lambda x, h, k=0.: (x * X(h), Y(h), Z(h) + e * bojo(x) * .8 + e * k)
        malha("preto", FORA, [[p(x, h, .004) for x in xs] for h in (0, .07)], (0, .3, e)); malha("preto", FORA, [[p(x, h, .004) for x in xs] for h in (.92, 1.)], (0, .3, e))
        for a in ((-1, -.93), (.93, 1)): malha("pint", PT, [[p(x, h, .003) for x in a] for h in HS], (0, .3, e))
        malha("vidro", VIDRO, [[p(x, h) for x in np.linspace(-.93, .93, 9)] for h in (.07, .35, .65, .92)], (0, .3, e))
    teto = lambda x, t, d=0.: (x * X(1), Y(1) + .062 * (1 - abs(x) ** 3.2) * (1 - .55 * abs(2 * t - 1) ** 4) - d, (ZF(1) - .8 * bojo(x)) * (1 - t) + (ZT(1) + .8 * bojo(x)) * t)
    ts = np.linspace(0, 1, 11); xt = (-1, -.97, -.88, -.7, -.4, 0, .4, .7, .88, .97, 1); malha("pint", PT, [[teto(x, t) for x in xt] for t in ts], (0, 1, 0)); malha("forro", DENTRO, [[teto(x, t, .05) for x in (-.97, 0, .97)] for t in (0.02, .5, .98)], (0, -1, 0))
    for k in range(9):                                                                   # limpadores
        for x0 in (-.62, .12): h = .015 + k * .022; x = x0 + k * .062; cx("borr", x, Y(h) + .005, ZF(h) - .8 * bojo(x) - .022, x + .066, Y(h) + .02, ZF(h) - .8 * bojo(x) - .008)
    cx("preto", -.72, alt - .02, zt1 - .12, -.70, alt + .52, zt1 - .10)                      # antena
    # ---- por dentro
    cx("piso", -.92, .40, zf0 - .1, .92, .42, zt0, g=DENTRO, f="c")
    for s in (-1, 1): cx("painel", s * .90, .42, zf0 - .1, s * .925, 1.16, zt0, g=DENTRO, f="o" if s > 0 else "l"); cx("banco", s * .885, .66, zf0 + .35, s * .90, .98, zt0 - .3, g=DENTRO, f="oc" if s > 0 else "lc")
    cx("painel", -.92, .80, zf0 - .04, .92, 1.15, zf0 + .34, g=DENTRO, f="scb"); cx("preto", -.66, 1.15, zf0 + .10, -.22, 1.22, zf0 + .36, g=DENTRO); cx("aro", -.60, 1.03, zf0 + .342, -.28, 1.14, zf0 + .345, g=DENTRO, f="s"); cx("aro", -.09, .92, zf0 + .342, .12, .99, zf0 + .345, g=DENTRO, f="s")
    c = np.array((-.44, 1.08, zf0 + .56)); e1, e2 = np.array((1., 0, 0)), np.array((0, .90, -.42)); a = np.linspace(0, 2 * np.pi, 15); ax = np.cross(e1, e2)
    for i in range(14):                                                                  # volante
        for k0, k1, d0, d1, fo in ((.20, .20, -.02, .02, 1), (.165, .20, .02, .02, 0), (.165, .165, -.02, .02, -1)):
            pt = lambda t, k, d: c + (np.cos(t) * e1 + np.sin(t) * e2) * k + ax * d; o = np.cos(a[i]) * e1 + np.sin(a[i]) * e2; q4("preto", DENTRO, (pt(a[i], k0, d0), pt(a[i + 1], k0, d0), pt(a[i + 1], k1, d1), pt(a[i], k1, d1)), o * fo if fo else ax)
    cx("preto", -.62, 1.055, zf0 + .53, -.26, 1.095, zf0 + .57, g=DENTRO); cx("preto", -.475, 1.0, zf0 + .30, -.405, 1.07, zf0 + .56, g=DENTRO)
    def banco(x0, x1, z, enc=1):
        cx("banco", x0, .44, z, x1, .74, z + .56, g=DENTRO, f="nslocb")
        for k in range(4): y = .72 + k * .155; d = .50 + k * .045; cx("banco", x0 + .015 * k, y, z + d, x1 - .015 * k, y + .158, z + d + .15, g=DENTRO)
        for k in range(enc): m = (x0 + x1) / 2 + (k - (enc - 1) / 2) * .82; cx("banco", m - .16, 1.36, z + .69, m + .16, 1.54, z + .79, g=DENTRO)
    zb = zf0 + .82
    for s in (-1, 1): banco(s * .44 - .31, s * .44 + .31, zb)
    banco(-.84, .84, min(zm + .42, zt0 - .95), 2); cx("preto", -.05, .42, zb - .1, .05, .72, zb - .05, g=DENTRO); cx("painel", -.10, .42, zb, .10, .60, zb + .7, g=DENTRO)
    cx("preto", -.13, 1.62, zf1 - .02, .13, 1.70, zf1 + .02, g=DENTRO)
    # ---- rodas
    a = np.linspace(0, 2 * np.pi, 21)
    for n, s, zc in (("roda_fd", 1, ZR[0]), ("roda_fe", -1, ZR[0]), ("roda_td", 1, ZR[1]), ("roda_te", -1, ZR[1])):
        x0, x1 = s * .82, s * 1.065; pt = lambda x, t, k: (x, YR + np.sin(t) * k, zc + np.cos(t) * k)
        for i in range(20):
            o = (0, np.sin(a[i]), np.cos(a[i])); q = lambda mt, xa, ka, xb, kb, fo: q4(mt, FORA, (pt(xa, a[i], ka), pt(xa, a[i + 1], ka), pt(xb, a[i + 1], kb), pt(xb, a[i], kb)), fo, osso=n)
            q("borr", x0, RR, x1 - s * .03, RR, o); q("borr", x1 - s * .03, RR, x1, RR - .035, (s, o[1], o[2])); q("borr", x1, RR - .035, x1, .27, (s, 0, 0)); q("aro", x1, .27, x1 - s * .035, .245, (s, -o[1], -o[2])); q("aro" if i % 4 < 3 else "preto", x1 - s * .035, .245, x1 - s * .02, .09, (s, 0, 0)); q("cromo", x1 - s * .02, .09, x1 + s * .005, .05, (s, o[1], o[2])); q("cromo", x1 + s * .005, .05, x1 + s * .005, 0, (s, 0, 0))
            q("preto", x0, RR, x0, .0, (-s, 0, 0))
    M.salvar(nome)
fazer("carro_0", 2.62, -1.22, -.52, 1.62, 1.02, .92, 1.08, .34)                                # sedan
fazer("carro_1", 2.36, -1.10, -.42, 2.02, 1.52, .92, 1.10, .46)                                # hatch
fazer("carro_2", 2.66, -1.20, -.50, 2.44, 2.10, .94, 1.12, .20, 1.90)                          # perua
