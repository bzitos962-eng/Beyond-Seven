"""Barro digital: escultura em volume -> malha lisa (Blender so para reduzir e abrir a pele) -> pintura. Quem usa: gerar_criaturas.py.
Medidas em centimetros; cima = +Y, frente = -Z, direita do bicho = +X. Mesma tecnica do homem do Ultimo Sinal, com varias partes e materiais.
Sai: assets/setealem/modelos/NOME.pele (lido por Pele.java) e modelos/NOME.jpg"""
import gzip, os, pathlib, struct, subprocess, sys, tempfile
import numpy as np
try:
    from PIL import Image
    from scipy import ndimage as nd
except ModuleNotFoundError: pass
R = pathlib.Path(__file__).resolve().parent.parent
A = R / "src/main/resources/assets/setealem"
BLENDER = os.environ.get("BLENDER", r"C:\Program Files\Blender Foundation\Blender 5.3\blender.exe")
TMP = pathlib.Path(tempfile.gettempdir()) / "sete_alem_barro"
v3 = lambda *a: np.array(a, float)
_G = {}
def ruido(p, escala, semente=0):
    """de -1 a 1"""
    if semente not in _G: _G[semente] = np.random.default_rng(semente).random((48, 48, 48)).astype(np.float32)
    return nd.map_coordinates(_G[semente], [np.mod(p[..., i] / escala + 23.5, 46) for i in range(3)], order=1, mode="wrap") * 2 - 1
def giro(x=0, y=0, z=0):
    x, y, z = np.radians((x, y, z)); cx, sx, cy, sy, cz, sz = np.cos(x), np.sin(x), np.cos(y), np.sin(y), np.cos(z), np.sin(z)
    return np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]])

class Barro:
    """uma parte: varios volumes (materiais) na mesma grade"""
    def __init__(s, lo, hi, vox):
        s.lo, s.hi, s.vox = v3(*lo), v3(*hi), vox; s.n = np.ceil((s.hi - s.lo) / vox).astype(int); s.m = {}
    def vol(s, nome):
        if nome not in s.m: s.m[nome] = np.full(s.n, 30, np.float32)
        return s.m[nome]
    def eixo(s, lo, hi):
        a = np.clip(((lo - s.lo) / s.vox).astype(int), 0, s.n - 1); b = np.clip(((hi - s.lo) / s.vox).astype(int) + 2, a + 1, s.n)
        return tuple(slice(i, j) for i, j in zip(a, b)), np.stack(np.meshgrid(*[(s.lo[i] + s.vox * np.arange(a[i], b[i])).astype(np.float32) for i in range(3)], indexing="ij"), -1)
    def poe(s, f, lo, hi, k, em="pele", tira=False):
        sl, p = s.eixo(np.asarray(lo) - k - 3, np.asarray(hi) + k + 3); c, d = s.vol(em), f(p); a = c[sl]
        if tira: h = np.maximum(k - np.abs(a + d), 0) / k; c[sl] = np.maximum(a, -d) + h * h * k / 4
        else: h = np.maximum(k - np.abs(a - d), 0) / k; c[sl] = np.minimum(a, d) - h * h * k / 4
    def cap(s, a, b, r0, r1=None, k=2., **kw):
        a, b = np.asarray(a, float), np.asarray(b, float); r1 = r0 if r1 is None else r1; m, ab = max(r0, r1), (b - a).astype(np.float32)
        def f(p): q = p - a.astype(np.float32); t = np.clip(q @ ab / max(ab @ ab, 1e-6), 0, 1); return np.linalg.norm(q - t[..., None] * ab, axis=-1) - (r0 + (r1 - r0) * t)
        s.poe(f, np.minimum(a, b) - m, np.maximum(a, b) + m, k, **kw)
    def linha(s, pts, raios, k=2., **kw):
        raios = np.broadcast_to(raios, len(pts))
        for i in range(len(pts) - 1): s.cap(pts[i], pts[i + 1], raios[i], raios[i + 1], k, **kw)
    def ovo(s, c, r, k=2., g=None, **kw):
        c, r = np.asarray(c, np.float32), np.asarray(r, np.float32); M = np.eye(3, dtype=np.float32) if g is None else g.astype(np.float32)
        def f(p): q = (p - c) @ M; a, b = np.linalg.norm(q / r, axis=-1), np.linalg.norm(q / (r * r), axis=-1); return a * (a - 1) / np.maximum(b, 1e-6)
        m = r.max() if g is not None else r; s.poe(f, c - m, c + m, k, **kw)
    def tudo(s):
        a = None
        for c in s.m.values(): a = c.copy() if a is None else np.minimum(a, c)
        return a
    def malha(s, c):
        """redes de superficie: um ponto por cubinho cortado, quatro pontos por aresta"""
        d = c < 0; n = np.array(c.shape) - 1; soma, conta = np.zeros((*n, 3), np.float32), np.zeros(n, np.uint8)
        corta = lambda o: tuple(slice(o[i], o[i] + n[i]) for i in range(3))
        for a in range(3):
            for o in [(i, j, k) for i in (0, 1) for j in (0, 1) for k in (0, 1)]:
                if o[a]: continue
                q = list(o); q[a] = 1; va, vb = c[corta(o)], c[corta(q)]; i = np.nonzero((va < 0) != (vb < 0)); t = va[i] / (va[i] - vb[i]); e = np.tile(np.array(o, np.float32), (len(t), 1)); e[:, a] = t; soma[i] += e; conta[i] += 1
        tem = np.nonzero(conta); num = np.full(n, -1, np.int64); num[tem] = np.arange(len(tem[0])); P = (np.stack(tem, -1) + soma[tem] / conta[tem][:, None]) * s.vox + s.lo; Q = []
        for a in range(3):
            u, w = (a + 1) % 3, (a + 2) % 3; s0, s1 = [slice(None)] * 3, [slice(None)] * 3; s0[a], s1[a] = slice(0, -1), slice(1, None); i = np.argwhere(d[tuple(s0)] != d[tuple(s1)])
            i = i[(i[:, u] > 0) & (i[:, w] > 0) & (i[:, u] < n[u]) & (i[:, w] < n[w])]; eu, ew = np.eye(3, dtype=int)[u], np.eye(3, dtype=int)[w]
            q = np.stack([num[tuple((i - eu - ew).T)], num[tuple((i - ew).T)], num[tuple(i.T)], num[tuple((i - eu).T)]], -1); de = d[tuple(i.T)]; q[~de] = q[~de][:, ::-1]; Q.append(q)
        return P.astype(np.float32), np.concatenate(Q)

def reduzir(pasta):
    """dentro do Blender: menos faces e a pele aberta num plano, para cada parte, em dois tamanhos"""
    import bpy
    for arq in sorted(pathlib.Path(pasta).glob("alto_*.npz")):
        a = np.load(arq); bpy.ops.wm.read_factory_settings(use_empty=True); P, Q = a["P"], a["Q"]; m = bpy.data.meshes.new("a"); m.from_pydata(P.tolist(), [], Q.tolist()); o = bpy.data.objects.new("a", m); bpy.context.collection.objects.link(o); bpy.context.view_layer.objects.active = o; o.select_set(True)
        g = o.vertex_groups.new(name="g"); fino = a["fino"]
        for val in np.unique(fino): g.add(np.nonzero(fino == val)[0].tolist(), float(val), "REPLACE")
        saida = {}
        for k, faces in enumerate(a["faces"]):
            d = o.modifiers.new("d", "DECIMATE"); d.ratio = min(1, float(faces) / (2 * len(Q) if k == 0 else len(o.data.polygons)))
            if k == 0: d.vertex_group = "g"; d.vertex_group_factor = 1
            bpy.ops.object.modifier_apply(modifier="d")
            if k == 0: bpy.ops.object.mode_set(mode="EDIT"); bpy.ops.mesh.select_all(action="SELECT"); bpy.ops.uv.smart_project(angle_limit=1.15, island_margin=.003, area_weight=.3); bpy.ops.object.mode_set(mode="OBJECT")
            o.data.calc_loop_triangles(); t = o.data.loop_triangles; C = np.array([f.loops for f in t]); uv = np.array([l.uv for l in o.data.uv_layers.active.data], np.float32)
            saida |= {f"P{k}": np.array([v.co for v in o.data.vertices], np.float32), f"F{k}": np.array([f.vertices for f in t]), f"UV{k}": uv[C]}
        np.savez(str(arq).replace("alto_", "baixo_"), **saida); print("REDUZIDO", arq.name, len(saida["F0"]), len(saida["F1"]))

class Ponto:
    """o que se sabe de cada ponto da pele na hora de pintar"""
class Escultura:
    def __init__(s, nome, ossos):
        """ossos: (nome, pai ou None, pivo em cm)"""
        s.nome, s.ossos, s.partes, s.pecas = nome, ossos, [], []; s.i = {o[0]: k for k, o in enumerate(ossos)}
    def parte(s, barro, tinta, pesos, faces, lugar, arruma=None, fino=None):
        """lugar = x, y, lado no atlas (em fracoes de 2048 x 1024); arruma(P, N) = volta da pose de escultura para a do jogo"""
        s.partes.append((barro, tinta, pesos, faces, lugar, arruma, fino))
    def peca(s, P, N, UV, F, osso, grupo=0, arruma=None): s.pecas.append((P, N, UV, F, osso, grupo, arruma))
    def salvar(s, remendos=()):
        W, H = 2048, 1024; atlas = np.zeros((H, W, 3), np.float32); pasta = TMP / s.nome; pasta.mkdir(parents=True, exist_ok=True); [f.unlink() for f in pasta.glob("*.npz")]; vols = []
        for k, (b, _, _, faces, _, _, fino) in enumerate(s.partes):
            c = b.tudo(); vols.append(c); P, Q = b.malha(c); np.savez(pasta / f"alto_{k}.npz", P=P, Q=Q, faces=faces, fino=np.round(fino(P), 1) if fino else np.ones(len(P)))
        r = subprocess.run([BLENDER, "-b", "--factory-startup", "-P", str(pathlib.Path(__file__)), "--", "--reduzir", str(pasta)], capture_output=True, text=True, encoding="utf-8", errors="replace")
        if (r.stdout + r.stderr).count("REDUZIDO") < len(s.partes): raise SystemExit(r.stdout[-1500:] + r.stderr[-1500:])
        niveis = [[], []]
        for k, (b, tinta, pesos, faces, (ax, ay, al), arruma, _) in enumerate(s.partes):
            z = np.load(pasta / f"baixo_{k}.npz"); c = vols[k]; pega = lambda vol, q: nd.map_coordinates(vol, ((q - b.lo) / b.vox).T, order=1, mode="nearest"); lado = int(al * H)
            def normal(q, h):
                g = np.stack([pega(c, q + e) - pega(c, q - e) for e in np.eye(3) * h], -1); return g / np.maximum(np.linalg.norm(g, axis=1, keepdims=True), 1e-6)
            onde = np.full((lado, lado, 3), np.nan, np.float32); P, F, UV = z["P0"], z["F0"], z["UV0"]
            for f, t in zip(F, UV * lado):
                x0, y0 = np.maximum(np.floor(t.min(0)).astype(int) - 1, 0); x1, y1 = np.minimum(np.ceil(t.max(0)).astype(int) + 2, lado); X, Y = np.meshgrid(np.arange(x0, x1) + .5, np.arange(y0, y1) + .5); e1, e2 = t[1] - t[0], t[2] - t[0]; det = e1[0] * e2[1] - e1[1] * e2[0]
                if abs(det) < 1e-9: continue
                u = ((X - t[0, 0]) * e2[1] - (Y - t[0, 1]) * e2[0]) / det; w = ((Y - t[0, 1]) * e1[0] - (X - t[0, 0]) * e1[1]) / det; m = (u >= -.04) & (w >= -.04) & (u + w <= 1.04)
                if m.any(): onde[y0:y1, x0:x1][m] = P[f[0]] + u[m][:, None] * (P[f[1]] - P[f[0]]) + w[m][:, None] * (P[f[2]] - P[f[0]])
            cheio = ~np.isnan(onde[..., 0]); q = onde[cheio].astype(float); q = q - normal(q, b.vox * 1.2) * pega(c, q)[:, None]; o = Ponto(); o.q, o.n, o.larga = q, normal(q, b.vox * 1.1), normal(q, b.vox * 6)
            ao = np.ones(len(q)); e = b.vox / .42
            for d, f in ((.8, .5), (1.8, .4), (3.6, .3), (6.5, .22)): ao -= f * np.clip(d * e - pega(c, q + o.n * d * e), 0, d * e) / (d * e)
            o.ao = np.clip(ao, 0, 1); nomes = list(b.m); o.mat = np.array(nomes)[np.argmin([pega(b.m[n], q) for n in nomes], 0)]; o.fundo = lambda n, b=b, q=q, pega=pega: pega(b.m[n], q)
            o.r = [ruido(q, 9, 11) * .5 + .5, ruido(q * (1, .4, 1), 2.6, 12) * .5 + .5, ruido(q, .8, 13) * .5 + .5]
            cor = tinta(o); luz = np.clip(.80 + .30 * (o.n[:, 1] * .7 - o.n[:, 2] * .35) + .55 * ((o.n - o.larga) @ v3(0, .8, -.5)), .3, 1.6); cor = cor * (luz * (.2 + .9 * o.ao ** 1.3))[:, None]
            im = np.zeros((lado, lado, 3), np.float32); im[cheio] = np.clip(cor, 0, 255); im = im[tuple(nd.distance_transform_edt(~cheio, return_distances=False, return_indices=True))]; X, Y = int(ax * W), int(ay * H); atlas[Y:Y + lado, X:X + lado] = im
            for l in (0, 1):
                P, F, UV = z[f"P{l}"].astype(float), z[f"F{l}"], z[f"UV{l}"]; N = normal(P, b.vox * 2.4); o0, o1, w = pesos(P)
                if arruma: P, N = arruma(P, N, o0, o1, w)
                chave = np.concatenate([F.reshape(-1, 1), np.round(UV.reshape(-1, 2) * 65536)], 1); _, um, volta = np.unique(chave, axis=0, return_index=True, return_inverse=True); f = F.reshape(-1)[um]; uv = UV.reshape(-1, 2)[um] * (al * H / W, al) + (ax, ay)
                niveis[l].append((np.concatenate([P[f], N[f], uv, w[f, None], o0[f, None], o1[f, None], np.zeros((len(f), 1))], 1), volta.reshape(-1)))
        for P, N, UV, F, osso, grupo, arruma in s.pecas:
            k = np.full(len(P), s.i[osso]); V = np.concatenate([P, N, UV, np.zeros((len(P), 1)), k[:, None], k[:, None], np.full((len(P), 1), grupo)], 1)
            for l in (0, 1): niveis[l].append((V, F.reshape(-1)))
        for (x, y, im) in remendos: atlas[y:y + im.shape[0], x:x + im.shape[1]] = im[..., :3]
        t = lambda n: struct.pack(">H", len(n.encode())) + n.encode(); dados = struct.pack(">i", len(s.ossos)) + b"".join(t(n) + struct.pack(">i3f", -1 if p is None else s.i[p], *(c / 100 for c in v)) for n, p, v in s.ossos)
        for l in (0, 1):
            V, I, tot = [], [], 0
            for a, b_ in niveis[l]: V.append(a); I.append(b_ + tot); tot += len(a)
            V, I = np.concatenate(V).astype(np.float32), np.concatenate(I); V[:, :3] /= 100; dados += struct.pack(">ii", len(V), len(I)) + V.astype(">f4").tobytes() + I.astype(">i4").tobytes()
            if l == 0: np.savez(pasta / "pronto.npz", V=V, I=I)
        (A / f"modelos/{s.nome}.pele").write_bytes(gzip.compress(dados, 9, mtime=0)); f = A / f"modelos/{s.nome}.jpg"; Image.fromarray(np.clip(atlas, 0, 255).astype(np.uint8)).save(f, quality=90, optimize=True)
        print(s.nome, "faces", len(niveis[0]) and sum(len(i) for _, i in niveis[0]) // 3, sum(len(i) for _, i in niveis[1]) // 3, (A / f"modelos/{s.nome}.pele").stat().st_size // 1024, "KB +", f.stat().st_size // 1024, "KB", flush=True)

def esfera(c, r, n=9):
    a, t = np.meshgrid(np.linspace(0, 2 * np.pi, n * 2 + 1), np.linspace(0, np.pi, n + 1)); N = np.stack([np.sin(t) * np.cos(a), np.sin(t) * np.sin(a), -np.cos(t)], -1).reshape(-1, 3); k = np.arange((n + 1) * (2 * n + 1)).reshape(n + 1, -1)
    q = np.stack([k[:-1, :-1], k[:-1, 1:], k[1:, 1:], k[1:, :-1]], -1).reshape(-1, 4); return np.asarray(c) + N * r, N, tri(q)
def tri(q): return np.concatenate([q[:, [0, 1, 2]], q[:, [0, 2, 3]]])
def dente(raiz, ponta, larg, fora, uv, lados=6, chato=.62):
    """um dente: uv = u0, u1, v (faixa da raiz a ponta no atlas)"""
    e = ponta - raiz; c = np.linalg.norm(e); e = e / c; lado = np.cross(e, fora); lado /= np.linalg.norm(lado); fr = np.cross(lado, e); g = np.linspace(0, 2 * np.pi, lados + 1); p, n, u = [], [], []
    for k, l in ((0, .9), (.35, 1.05), (.7, .85), (.92, .5), (1, .12)): p.append(raiz + e * c * k + np.cos(g)[:, None] * lado * larg * l + np.sin(g)[:, None] * fr * larg * chato * l); m = np.cos(g)[:, None] * lado + np.sin(g)[:, None] * fr + e * (.2 + .5 * k); n.append(m / np.linalg.norm(m, axis=1, keepdims=True)); u.append(np.stack([np.full(lados + 1, uv[0] + (uv[1] - uv[0]) * (.03 + .94 * k)), np.full(lados + 1, uv[2])], -1))
    k = np.arange(5 * (lados + 1)).reshape(5, -1); return np.concatenate(p), np.concatenate(n), np.concatenate(u), tri(np.stack([k[:-1, :-1], k[:-1, 1:], k[1:, 1:], k[1:, :-1]], -1).reshape(-1, 4))
def ver(nome, saida, vistas, lado=520, giros={}):
    """previa sem abrir o jogo: vistas = (giro, altura, foco em blocos, tamanho em blocos)"""
    b = gzip.decompress((A / f"modelos/{nome}.pele").read_bytes()); k = 4; ossos = []
    for _ in range(struct.unpack_from(">i", b)[0]): n = struct.unpack_from(">H", b, k)[0]; nm = b[k + 2:k + 2 + n].decode(); k += 2 + n; p = struct.unpack_from(">i3f", b, k); k += 16; ossos.append((nm, p[0], v3(*p[1:])))
    nv, ni = struct.unpack_from(">ii", b, k); k += 8; V = np.frombuffer(b, ">f4", nv * 12, k).reshape(nv, 12).astype(float); I = np.frombuffer(b, ">i4", ni, k + nv * 48).reshape(-1, 3); M = []
    for n, pai, pv in ossos: T = np.eye(4); Rm = giro(*giros.get(n, (0, 0, 0))); T[:3, :3] = Rm; T[:3, 3] = pv - Rm @ pv; M.append((M[pai] if pai >= 0 else np.eye(4)) @ T)
    M = np.array(M); m = M[V[:, 9].astype(int)] * (1 - V[:, 8])[:, None, None] + M[V[:, 10].astype(int)] * V[:, 8][:, None, None]; P = np.einsum("nij,nj->ni", m[:, :3, :3], V[:, :3]) + m[:, :3, 3]; N = np.einsum("nij,nj->ni", m[:, :3, :3], V[:, 3:6]); tex = np.asarray(Image.open(A / f"modelos/{nome}.jpg").convert("RGB"), float); H, W = tex.shape[:2]; ims = []
    for g, alt, foco, tam in vistas:
        a, e = np.radians(g), np.radians(alt); c = np.array([[1, 0, 0], [0, np.cos(e), -np.sin(e)], [0, np.sin(e), np.cos(e)]]) @ np.array([[-np.cos(a), 0, np.sin(a)], [0, 1, 0], [-np.sin(a), 0, -np.cos(a)]]); S = (P - v3(*foco)) @ c.T * lado / tam; Ns = N @ c.T; luz = np.where(V[:, 11] > 0, 1.3, .45 + .85 * np.clip(Ns @ v3(-.35, .6, .72), 0, 1)); im = np.ones((lado, lado, 3)) * [40, 52, 54]; zb = np.full((lado, lado), -1e9); X, Y, Z = S[:, 0] + lado / 2, lado / 2 - S[:, 1], S[:, 2]
        for t in I:
            x, y = X[t], Y[t]; x0, x1, y0, y1 = max(0, int(x.min())), min(lado - 1, int(x.max()) + 1), max(0, int(y.min())), min(lado - 1, int(y.max()) + 1)
            if x1 < x0 or y1 < y0: continue
            d = (y[1] - y[2]) * (x[0] - x[2]) + (x[2] - x[1]) * (y[0] - y[2])
            if abs(d) < 1e-9: continue
            yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1]; l0 = ((y[1] - y[2]) * (xx - x[2]) + (x[2] - x[1]) * (yy - y[2])) / d; l1 = ((y[2] - y[0]) * (xx - x[2]) + (x[0] - x[2]) * (yy - y[2])) / d; l2 = 1 - l0 - l1; zz = l0 * Z[t[0]] + l1 * Z[t[1]] + l2 * Z[t[2]]; s = zb[y0:y1 + 1, x0:x1 + 1]; ok = (l0 >= -1e-6) & (l1 >= -1e-6) & (l2 >= -1e-6) & (zz > s)
            if not ok.any(): continue
            L = np.stack([l0[ok], l1[ok], l2[ok]], -1); uv = L @ V[t, 6:8]; im[y0:y1 + 1, x0:x1 + 1][ok] = tex[np.clip((uv[:, 1] * H).astype(int), 0, H - 1), np.clip((uv[:, 0] * W).astype(int), 0, W - 1)] * (L @ luz[t])[:, None]; s[ok] = zz[ok]
        ims.append(np.clip(im, 0, 255))
    Image.fromarray(np.hstack(ims).astype(np.uint8)).save(saida)
if __name__ == "__main__" and "--reduzir" in sys.argv: reduzir(sys.argv[-1])
