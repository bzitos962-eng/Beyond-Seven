"""Desenha um .modelo numa imagem, sem abrir o jogo. python ferramentas/ver_modelo.py nome saida.png [giro altura] [osso:x,y,z ...]"""
import sys, gzip, struct
from base import *
def ler(nome):
    b = gzip.decompress((A / f"modelos/{nome}.modelo").read_bytes()); k = 4; ossos = []
    for _ in range(struct.unpack_from(">i", b)[0]):
        n = struct.unpack_from(">H", b, k)[0]; nm = b[k + 2:k + 2 + n].decode(); k += 2 + n; p = struct.unpack_from(">i3f", b, k); k += 16; ossos.append((nm, p[0], p[1:]))
    n = struct.unpack_from(">i", b, k)[0]; k += 4; d = np.frombuffer(b, np.uint8, offset=k).reshape(n, 94)
    return ossos, d[:, 0].astype(int), d[:, 1].astype("int8"), np.frombuffer(d[:, 2:14].tobytes(), ">f4").reshape(n, 3), np.frombuffer(d[:, 14:].tobytes(), ">f4").reshape(n, 4, 5)
def desenha(nome, giro=30, alt=10, giros={}, W=520, H=640, sem=(), foco=None, zoom=None):
    ossos, ob, gr, nn, q = ler(nome); tex = np.asarray(Image.open(A / f"textures/entity/{nome}.png").convert("RGBA"), float); L = tex.shape[0]
    m = []
    for n, pai, pv in ossos:
        rx, ry, rz = np.radians(giros.get(n, (0, 0, 0))); cx, sx, cy, sy, cz, sz = np.cos(rx), np.sin(rx), np.cos(ry), np.sin(ry), np.cos(rz), np.sin(rz)
        Rm = np.array([[cz, -sz, 0], [sz, cz, 0], [0, 0, 1]]) @ np.array([[cy, 0, sy], [0, 1, 0], [-sy, 0, cy]]) @ np.array([[1, 0, 0], [0, cx, -sx], [0, sx, cx]]); T = np.eye(4); T[:3, :3] = Rm; T[:3, 3] = np.array(pv) - Rm @ np.array(pv); m.append((m[pai] if pai >= 0 else np.eye(4)) @ T)
    m = np.array(m)[ob]; P = np.einsum("nij,nkj->nki", m[:, :3, :3], q[..., :3]) + m[:, None, :3, 3]; N = np.einsum("nij,nj->ni", m[:, :3, :3], nn)
    a, e = np.radians(giro), np.radians(alt); c = np.array([[-np.cos(a), 0, np.sin(a)], [0, 1, 0], [-np.sin(a), 0, -np.cos(a)]]); c = np.array([[1, 0, 0], [0, np.cos(e), -np.sin(e)], [0, np.sin(e), np.cos(e)]]) @ c
    S = P @ c.T; Ns = N @ c.T; lo, hi = S.reshape(-1, 3).min(0), S.reshape(-1, 3).max(0); f = zoom or min(W * .92 / (hi[0] - lo[0]), H * .92 / (hi[1] - lo[1])); mid = (lo + hi) / 2 if foco is None else np.array(foco) @ c.T
    X = (S[..., 0] - mid[0]) * f + W / 2; Y = H / 2 - (S[..., 1] - mid[1]) * f; Z = S[..., 2]; im = np.ones((H, W, 3)) * [52, 70, 70]; zb = np.full((H, W), -1e9)
    luz = .55 + .45 * np.clip(Ns @ np.array([.3, .7, .64]), 0, 1); luz[(gr >= 2) & (gr != 5) & (nome.startswith("onibus"))] = 1.1
    for vidro in (False, True):
        for i in range(len(X)):
            if ((gr[i] == 5) and nome.startswith("onibus")) != vidro or gr[i] in sem or Ns[i, 2] <= 0 and not vidro: continue
            for t in ((0, 1, 2), (0, 2, 3)):
                x, y, z, uv = X[i, t], Y[i, t], Z[i, t], q[i, t, 3:]; x0, x1, y0, y1 = max(0, int(x.min())), min(W - 1, int(x.max()) + 1), max(0, int(y.min())), min(H - 1, int(y.max()) + 1)
                if x1 < x0 or y1 < y0: continue
                yy, xx = np.mgrid[y0:y1 + 1, x0:x1 + 1]; d = (y[1] - y[2]) * (x[0] - x[2]) + (x[2] - x[1]) * (y[0] - y[2])
                if abs(d) < 1e-9: continue
                l0 = ((y[1] - y[2]) * (xx - x[2]) + (x[2] - x[1]) * (yy - y[2])) / d; l1 = ((y[2] - y[0]) * (xx - x[2]) + (x[0] - x[2]) * (yy - y[2])) / d; l2 = 1 - l0 - l1
                zz = l0 * z[0] + l1 * z[1] + l2 * z[2]; ok = (l0 >= -1e-6) & (l1 >= -1e-6) & (l2 >= -1e-6) & (zz > zb[y0:y1 + 1, x0:x1 + 1])
                if not ok.any(): continue
                u = np.clip((l0 * uv[0, 0] + l1 * uv[1, 0] + l2 * uv[2, 0]) * L, 0, L - 1).astype(int); v = np.clip((l0 * uv[0, 1] + l1 * uv[1, 1] + l2 * uv[2, 1]) * L, 0, L - 1).astype(int); co = tex[v, u]; al = co[..., 3:] / 255
                s = im[y0:y1 + 1, x0:x1 + 1]; s[ok] = (co[..., :3] * luz[i] * al + s * (1 - al))[ok]
                if not vidro: zb[y0:y1 + 1, x0:x1 + 1][ok] = zz[ok]
    return Image.fromarray(np.clip(im, 0, 255).astype("uint8"))
def folha(ims, saida):
    f = Image.new("RGB", (sum(i.width for i in ims), max(i.height for i in ims))); x = 0
    for i in ims: f.paste(i, (x, 0)); x += i.width
    f.save(saida)
if __name__ == "__main__": folha([desenha(sys.argv[1], *map(float, sys.argv[3:5]))], sys.argv[2])
