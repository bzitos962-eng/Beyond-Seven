"""O orelhao: concha de fibra redonda, aparelho com teclas, fone no gancho e fio enrolado. Frente = -Z, 1 = um bloco. python ferramentas/gerar_orelhao.py"""
from base import *
r = np.random.default_rng(5); M = Modelo(512); M.osso("corpo", None, (0, 0, 0)); M.osso("fone", "corpo", (.115, 1.40, .02))
def cor(c, w=24, h=24, var=.05, **k): return suja(w, h, c, r, var, **k)
T = {k: M.espaco(cor(c, var=v)) for k, (c, v) in dict(fibra=((206, 96, 26), .05), dentro=((214, 196, 158), .05), ferro=((104, 108, 108), .10), caixa=((58, 72, 84), .05), preto=((24, 24, 26), .08), borda=((236, 226, 204), .04), metal=((168, 172, 174), .05), base=((92, 92, 88), .10)).items()}
f = np.ones((112, 80, 4)) * [66, 82, 96, 255]                                                    # a frente do aparelho
f[[0, 1, -1, -2]] = f[:, [0, 1, -1, -2]] = [40, 50, 60, 255]; f[8:22, 34:74] = [22, 34, 26, 255]; m = texto_px("LIGUE 23:47")
f[11:19, 36:36 + min(37, m.shape[1])][m[:, :37]] = [128, 214, 120, 255]
for i, c in enumerate("123456789*0#"):
    x, y = 36 + i % 3 * 13, 30 + i // 3 * 11; f[y:y + 9, x:x + 11] = [150, 156, 156, 255]; f[y + 8, x:x + 11] = f[y:y + 9, x + 10] = [92, 96, 98, 255]
    if c in LETRAS: g = texto_px(c)[2:7]; f[y + 2:y + 7, x + 4:x + 4 + g.shape[1]][g] = [24, 26, 28, 255]
f[80:84, 38:72] = [14, 14, 16, 255]; f[86:89, 38:72] = [176, 172, 160, 255]; f[94:106, 36:74] = [226, 218, 196, 255]; m = texto_px("190 193"); f[96:104, 39:39 + m.shape[1]][m] = [150, 36, 26, 255]
T["frente"] = M.espaco(f)
pl = np.ones((26, 84, 4)) * [236, 226, 204, 255]; m = texto_px("TELEFONE"); m = m.repeat(2, 0).repeat(2, 1); m = m[:, :80]; pl[5:5 + 16, 42 - m.shape[1] // 2:42 - m.shape[1] // 2 + m.shape[1]][m] = [40, 58, 74, 255]; T["placa"] = M.espaco(pl)
def q4(mat, p, fora, uv=None, osso="corpo", n=None):
    p = [np.array(a, float) for a in p]
    if n is None: n = np.cross(p[2] - p[0], p[3] - p[1]); n = n / (np.linalg.norm(n) or 1)
    n = np.array(n, float); n = n if np.dot(n, fora) >= 0 else -n; u = T[mat]; uv = uv or ((0, 0), (1, 0), (1, 1), (0, 1))
    M.quad(osso, 0, tuple(n), [(*a, u[0] + (u[2] - u[0]) * b[0], u[1] + (u[3] - u[1]) * b[1]) for a, b in zip(p, uv)])
def cx(mat, x0, y0, z0, x1, y1, z1, osso="corpo", frente=None):
    F = dict(n=((x1, y1, z0), (x0, y1, z0), (x0, y0, z0), (x1, y0, z0), (0, 0, -1)), s=((x0, y1, z1), (x1, y1, z1), (x1, y0, z1), (x0, y0, z1), (0, 0, 1)), l=((x1, y1, z0), (x1, y1, z1), (x1, y0, z1), (x1, y0, z0), (1, 0, 0)), o=((x0, y1, z0), (x0, y1, z1), (x0, y0, z1), (x0, y0, z0), (-1, 0, 0)), c=((x0, y1, z0), (x1, y1, z0), (x1, y1, z1), (x0, y1, z1), (0, 1, 0)), b=((x0, y0, z0), (x1, y0, z0), (x1, y0, z1), (x0, y0, z1), (0, -1, 0)))
    for k in F: q4(frente if frente and k == "n" else mat, F[k][:4], F[k][4], osso=osso)
def tubo(mat, P, raio, lados=10, osso="corpo"):
    """cano redondo por uma linha de pontos; raio pode mudar"""
    P = [np.array(p, float) for p in P]; R = raio if hasattr(raio, "__len__") else [raio] * len(P); an = []
    for i, p in enumerate(P):
        d = P[min(i + 1, len(P) - 1)] - P[max(i - 1, 0)]; d /= np.linalg.norm(d); a = np.cross(d, (1, 0, 0) if abs(d[0]) < .8 else (0, 1, 0)); a /= np.linalg.norm(a); b = np.cross(d, a)
        an.append([p + R[i] * (np.cos(t) * a + np.sin(t) * b) for t in np.linspace(0, 2 * np.pi, lados + 1)])
    for i in range(len(P) - 1):
        for k in range(lados): q = (an[i][k], an[i][k + 1], an[i + 1][k + 1], an[i + 1][k]); q4(mat, q, sum(q) / 4 - (P[i] + P[i + 1]) / 2, osso=osso)
    for i, s in ((0, -1), (-1, 1)):
        for k in range(lados): q4(mat, (P[i], an[i][k], an[i][k + 1], P[i]), (P[-1] - P[0]) * s, osso=osso)
# ---- a concha: um arco redondo que fecha atras, com a boca inclinada
NU, NA, AB = 14, 30, np.radians(128)
def casca(u, a, d=0.):
    k = np.sqrt(max(0, 1 - max(0, 1 - u / .62) ** 2.2)); X, Y = .56 - d, .60 - d; c = np.cos(a); y = 1.55 + Y * k * (c if c > 0 else c * .95); boca = -.50 + .30 * max(0, (1.62 - y)) ** 1.2 * 1.3
    return np.array((X * k * np.sin(a), y, (.44 - d) + (boca - .44 + d) * u))
us, an = np.linspace(.0, 1, NU + 1), np.linspace(-AB, AB, NA + 1); meio = np.array((0, 1.5, 0))
for d, mat, s in ((0, "fibra", 1), (.03, "dentro", -1)):
    G_ = [[casca(u, a, d) for a in an] for u in us]
    for i in range(NU):
        for k in range(NA):
            q = (G_[i][k], G_[i][k + 1], G_[i + 1][k + 1], G_[i + 1][k]); c = sum(q) / 4; q4(mat, q, (c - meio) * s, uv=((k % 6 / 6, i / NU), ((k % 6 + 1) / 6, i / NU), ((k % 6 + 1) / 6, (i + 1) / NU), (k % 6 / 6, (i + 1) / NU)))
for k in range(NA): a, b = (casca(1, an[k + e], 0) for e in (0, 1)); c, e = (casca(1, an[k + e], .03) for e in (1, 0)); q4("borda", (a, b, c, e), (0, 0, -1))
for k in (0, NA):
    for i in range(NU): q4("borda", (casca(us[i], an[k]), casca(us[i + 1], an[k]), casca(us[i + 1], an[k], .03), casca(us[i], an[k], .03)), (0, -1, 0))
P0 = [casca(.80, a, -.004) for a in np.linspace(-.42, .42, 9)]; P1 = [casca(.58, a, -.004) for a in np.linspace(-.42, .42, 9)]
for k in range(8): q4("placa", (P1[k], P1[k + 1], P0[k + 1], P0[k]), (0, 1, 0), uv=((1 - k / 8, 0), (1 - (k + 1) / 8, 0), (1 - (k + 1) / 8, 1), (1 - k / 8, 1)))
# ---- poste, pe e o aparelho
tubo("ferro", [(0, 0, .30), (0, 1.75, .30)], .055, 14); tubo("base", [(0, 0, .30), (0, .05, .30), (0, .07, .30)], [.17, .17, .08], 16)
cx("caixa", -.19, 1.16, .10, .19, 1.70, .30, frente="frente"); cx("metal", -.20, 1.70, .09, .20, 1.715, .31); cx("metal", -.20, 1.145, .09, .20, 1.16, .31)
cx("preto", .075, 1.555, .055, .155, 1.60, .10); cx("preto", .075, 1.235, .055, .155, 1.27, .10); cx("caixa", -.05, 1.085, .02, .17, 1.10, .30); cx("metal", .02, 1.175, .085, .12, 1.21, .10)
# fone: punho curvo e as duas conchas
t = np.linspace(0, 1, 9); tubo("preto", [(.115, 1.27 + .30 * a, .045 - .035 * np.sin(a * np.pi)) for a in t], [.022 + .004 * abs(a - .5) for a in t], 10, "fone")
for y in (1.275, 1.565): tubo("preto", [(.115, y, .0), (.115, y, .035), (.115, y, .06)], [.03, .044, .046], 14, "fone")
# fio enrolado: sai do fone, cai e volta para a caixa
w = np.linspace(0, 1, 170); C = np.stack([.115 - .13 * w, 1.25 - .30 * np.sin(w * np.pi) ** .8 - .07 * w, .04 + .06 * w], 1); C[:, 0] += np.cos(w * 150) * .011; C[:, 2] += np.sin(w * 150) * .011; tubo("preto", C, .0045, 4)
M.salvar("orelhao")
