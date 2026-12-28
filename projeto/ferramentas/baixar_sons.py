"""Baixa da Openverse (so cc0/dominio publico) e prepara os sons: corta, tira silencio, iguala o volume, fecha os que repetem.
Uso: python ferramentas/baixar_sons.py   (o que ja foi baixado em sons_baixados/ nao baixa de novo)"""
import json, pathlib, subprocess, sys, urllib.request, concurrent.futures as cf
import numpy as np, soundfile as sf
from scipy.signal import resample_poly, butter, sosfilt
R = pathlib.Path(__file__).resolve().parent.parent
B, A = R / "sons_baixados", R / "src/main/resources/assets/setealem"
# nome: (busca, id, comeco, duracao, repete, volume, extra)
S = {
 "motor": ("bus engine", 721010, 4, 26, 1, .5, ""), "dentro": ("bus interior", 66792, 40, 30, 1, .55, ""), "freio": ("bus brakes", 54510, 0, 8, 0, .6, ""),
 "porta_onibus": ("bus door", 472605, 0, 5.8, 0, .6, ""), "parte": ("bus door", 263111, 2, 15, 0, .6, ""),
 "vento": ("forest night wind", 106134, 0, 22, 1, .4, ""), "grilos": ("crickets night", 453862, 2, 28, 1, .3, ""), "chuva": ("rain night", 700984, 10, 30, 1, .4, ""),
 "tensao": ("deep drone loop", 467026, 2, 60, 1, .5, ""), "escuro": ("dark drone", 579259, 5, 70, 1, .45, ""), "horror": ("horror ambience", 625467, 0, 67, 1, .45, ""), "sinistro": ("dark drone", 579262, 5, 70, 1, .45, ""),
 "tunel": ("tunnel ambience", 386997, 0, 30, 1, .5, ""), "lampada": ("fluorescent buzz", 383484, 1, 14, 1, .3, ""), "lago": ("underwater drone", 210996, 10, 40, 1, .45, ""),
 "piano": ("sad piano", 433929, 0, 31, 0, .6, ""), "final": ("sad piano", 530977, 0, 60, 0, .6, ""), "caixinha": ("music box creepy", 258174, 0, 36, 0, .5, ""),
 "susto1": ("jumpscare", 564950, 0, 2.7, 0, .95, "ataque"), "susto2": ("jumpscare", 608160, 0, 3.1, 0, .95, "ataque"), "susto3": ("jumpscare", 367158, 0, 1.4, 0, .95, "ataque"),
 "golpe1": ("horror sting", 578372, 0, 3.7, 0, .75, "ataque"), "golpe2": ("horror sting", 578371, 0, 3.7, 0, .75, "ataque"), "golpe3": ("orchestral horror hit", 578382, 0, 3.7, 0, .75, "ataque"),
 "grito": ("female scream", 398278, 0, 5, 0, .9, "ataque"), "fantasma": ("scream", 352508, 0, 7, 0, .9, "ataque"), "rosnado": ("monster growl", 222523, 0, 5.8, 0, .85, "ataque"),
 "afogado": ("gasp", 157835, 0, 9, 0, .8, "ataque"), "sussurro": ("whispers", 234044, 0, 4.1, 0, .6, "ataque"), "vozes": ("whispers", 207725, 0, 18, 1, .45, ""),
 "estatica": ("radio static", 35794, 1, 17, 1, .4, ""), "sintonia": ("shortwave radio tuning", 483329, 2, 24, 1, .45, ""),
 "orelhao": ("phone ring", 274289, 0, 6, 0, .6, "ataque"), "vibra": ("notification vibrate phone", 688629, 0, .9, 0, .6, "ataque"), "camera": ("camera shutter", 170229, 0, .3, 0, .6, "ataque"), "clique": ("light switch click", 278204, 0, .5, 0, .5, "ataque"),
 "range": ("wood door creak", 216878, 0, 2.7, 0, .6, "ataque"), "batida": ("door slam", 413274, 0, 2, 0, .85, "ataque"), "passos": ("footsteps gravel", 398777, 2, 7, 0, .6, "ataque"), "correndo": ("footsteps running", 365617, 0, 6, 0, .7, "ataque"),
 "molhados": ("wet footsteps", 553224, 0, 8, 0, .6, "ataque"), "coracao": ("heartbeat", 332806, 0, 8, 1, .7, ""), "respira": ("breathing", 189281, 1, 9, 0, .6, "ataque"), "folego": ("gasp", 344407, 0, .7, 0, .6, "ataque"),
 "metal1": ("metal creak", 119468, 0, 3.1, 0, .6, "ataque"), "metal2": ("metal creak", 119466, 0, 2.2, 0, .6, "ataque"), "gerador": ("generator engine", 417553, 10, 20, 1, .45, ""), "trem": ("train horn distant", 478080, 0, 22, 0, .5, ""),
 "sino": ("church bell toll", 611469, 0, 14, 0, .6, "ataque"), "uivo": ("dog howl distant", 380156, 0, 10, 0, .5, "ataque"), "coruja": ("owl", 415153, 0, 5.9, 0, .5, "ataque"),
 # ---- cada coisa que se faz tem o seu som
 "papel": ("unfold paper", 447931, 0, 1.4, 0, .5, "ataque"), "pega": ("backpack zipper", 566193, 0, .7, 0, .55, "ataque"), "chaves": ("keys jingle", 390324, 0, 1.6, 0, .5, "ataque"), "alicate": ("bolt cutter", 516591, 0, 1, 0, .5, "ataque"),
 "destranca": ("door unlock", 464294, 0, .8, 0, .6, "ataque"), "trancada": ("door handle", 330829, 0, 1.4, 0, .6, "ataque"), "corta": ("bolt cutter", 516590, 0, .6, 0, .7, "ataque"), "corrente": ("chain rattle", 593458, 0, 2.4, 0, .6, "ataque"),
 "gaveta": ("metal drawer", 553231, 0, 2.6, 0, .55, "ataque"), "lixo": ("trash rummage", 682459, 0, 2.4, 0, .5, "ataque"), "fone_tira": ("phone pick up", 531046, 0, 1.3, 0, .55, "ataque"), "fone_poe": ("phone hang up", 178441, 0, 1.6, 0, .6, "ataque"),
 "gravador": ("cassette button", 403247, 0, .9, 0, .6, "ataque"), "despeja": ("pour liquid", 706046, 0, 4, 0, .5, "ataque"), "porta_metal": ("metal door open", 457359, 0, 3.4, 0, .65, "ataque"), "acende": ("bulb pop", 624239, 0, 1.3, 0, .4, "ataque"),
 "vidro_bate": ("glass knock", 614846, 0, .8, 0, .85, "ataque"), "vidro_quebra": ("glass break", 378568, 0, 2.2, 0, .85, "ataque"), "bate_porta": ("knocking door", 194365, 0, 2.1, 0, .8, "ataque"),
 "ossos": ("bone crack", 215140, 0, 2.2, 0, .6, "ataque"), "ossos2": ("bone crack", 621977, 0, 2.2, 0, .7, "ataque"), "galho": ("twig snap", 437360, 0, .7, 0, .6, "ataque"), "arranha": ("scratching", 271318, 0, 3.6, 0, .55, "ataque"),
 "agua": ("water splash", 243519, 0, 3.4, 0, .75, "ataque"), "bafo": ("monster breath", 646412, 0, 4.5, 0, .65, "ataque"), "geme": ("moan zombie", 426628, 0, 4, 0, .65, "ataque"), "puxa": ("reverse riser", 503799, 0, 1.8, 0, .7, ""), "liga": ("engine start", 479351, 0, 3, 0, .6, "ataque"),
 "passo": ("footsteps gravel", 398777, 2, .42, 0, .55, "ataque"), "passo_agua": ("wet footsteps", 553224, 0, .55, 0, .65, "ataque"),
 "carro_passa": ("car passing by", 171447, 0, 6, 0, .5, ""), "buzina": ("car horn", 517673, 0, 1.6, 0, .55, "ataque")}
# gravacoes que so entram misturadas nos sons de FEITOS
CRUS = {"bruxa": ("horror scream", 333832), "agudo": ("horror scream", 221547), "monstro": ("monster scream", 416049), "monstro2": ("monster scream", 463720), "fantasmao": ("monster scream", 546507), "guincho": ("screech horror", 518297), "tigre": ("creature roar", 546516), "rugido": ("creature roar", 347410),
 "estouro": ("big water splash", 506157), "estouro2": ("big water splash", 316744), "tapas": ("big water splash", 637974)}
def cru(n, tom=1., sr=44100):
    """a gravacao inteira, comecando no ataque, na mesma forca; tom < 1 = mais grave e mais lenta"""
    y, q = sf.read(B / f"{CRUS[n][1]}.mp3", always_2d=True); y = y.mean(1); y = resample_poly(y, int(sr / tom / 100), int(q / 100)); y = sosfilt(butter(2, 45, "hp", fs=sr, output="sos"), y)
    a = np.abs(y); y = y[max(0, int(np.argmax(a > a.max() * .22)) - 220):]; e = np.convolve(y ** 2, np.ones(4410) / 4410, "same"); return y / np.sqrt(e.max() + 1e-9)
def berro(n, sr=44100):
    """o som do susto: grito, rugido e pancada juntos, no talo desde o primeiro instante"""
    D_ = 2.7; N_ = int(D_ * sr); t = np.arange(N_) / sr; q = np.random.default_rng(9); o = np.zeros(N_)
    for nome, tom, f, de in {"berro_passageiro": (("bruxa", 1., 1., 0), ("monstro", .82, .8, 0), ("agudo", 1.12, .45, .03)), "berro_observador": (("fantasmao", .74, 1., 0), ("tigre", .7, .8, 0), ("bruxa", .66, .75, .02)),
        "berro_afogado": (("monstro2", .8, 1., 0), ("rugido", .85, .7, 0), ("tapas", 1., .5, 0)), "berro_sem_rosto": (("guincho", 1.05, 1., 0), ("agudo", 1.3, .8, 0), ("bruxa", 1.25, .6, .02))}[n]:
        y = cru(nome, tom)[:N_ - int(de * sr)]; o[int(de * sr):int(de * sr) + len(y)] += y * f
    soco = np.sin(2 * np.pi * np.cumsum(34 + 120 * np.exp(-t * 9)) / sr) * np.exp(-t * 2.6); serra = sum(np.sign(np.sin(2 * np.pi * f * t * (1 + .006 * np.sin(2 * np.pi * 7 * t)))) for f in (466, 494, 698, 740, 1109, 1175)) / 6 * np.exp(-t * 1.7)
    o = o * (.55 + .45 * np.exp(-t * .8)) + soco * 1.5 + serra * .55 + q.normal(size=N_) * np.exp(-t * 22) * 1.4; o = np.tanh(o * 1.9); c = int(.7 * sr); o[-c:] *= np.linspace(1, 0, c) ** 1.6; return o * .985
def feito(n, sr=44100):
    """sons montados aqui mesmo, sem gravacao: a luz que cai, o pe do Observador no chao, a pancada do susto"""
    q = np.random.default_rng(5); grave = lambda f0, f1, d, q_: np.sin(2 * np.pi * np.cumsum(f1 + (f0 - f1) * np.exp(-np.arange(int(d * sr)) / sr * q_)) / sr)
    if n.startswith("berro"): return berro(n)
    if n == "sai_agua":
        N_ = int(4.2 * sr); t = np.arange(N_) / sr; y = np.zeros(N_)
        for nome, tom, f, de in (("estouro", .8, 1., 0), ("estouro2", .7, 1., .02), ("tapas", .85, .6, .35), ("estouro2", .9, .5, .9)): u = cru(nome, tom)[:N_ - int(de * sr)]; y[int(de * sr):int(de * sr) + len(u)] += u * f
        y += np.sin(2 * np.pi * np.cumsum(30 + 60 * np.exp(-t * 6)) / sr) * np.exp(-t * 3) * 1.1; y *= np.clip((4.2 - t) / 1.4, 0, 1); return np.tanh(y * 1.4) * .95
    if n == "apaga": d = 1.1; t = np.arange(int(d * sr)) / sr; y = grave(118, 40, d, 5) * np.exp(-t * 4) * .8 + np.sign(np.sin(2 * np.pi * 120 * t)) * np.exp(-t * 9) * .22 + q.normal(size=len(t)) * np.exp(-t * 160) * .9
    elif n == "pisada": d = .9; t = np.arange(int(d * sr)) / sr; y = grave(95, 34, d, 14) * np.exp(-t * 6) + sosfilt(butter(2, 900, "lp", fs=sr, output="sos"), q.normal(size=len(t))) * np.exp(-t * 18) * 2.2 + sosfilt(butter(2, 2400, "lp", fs=sr, output="sos"), q.normal(size=len(t))) * np.exp(-abs(t - .09) * 40) * .5
    else: d = 2.6; t = np.arange(int(d * sr)) / sr; y = grave(170, 28, d, 7) * np.exp(-t * 2.2) * 1.3 + sum(np.sign(np.sin(2 * np.pi * f * t * (1 + .004 * np.sin(31 * t)))) for f in (311, 330, 467, 495, 659, 699, 988)) * np.exp(-t * 2.6) * .16 + q.normal(size=len(t)) * np.exp(-t * 9) * .8
    return np.tanh(y * 1.5) * .92
FEITOS = ("apaga", "pisada", "pancada", "sai_agua", "berro_passageiro", "berro_observador", "berro_afogado", "berro_sem_rosto")
MUSICA = {"tensao", "escuro", "horror", "sinistro", "piano", "final", "tunel", "lago"}

def info():
    f = B / "info.json"; d = json.loads(f.read_text("utf8")) if f.exists() else {}
    falta = {q for n, (q, i, *_) in (S | CRUS).items() if str(i) not in d}
    def busca(q):
        return subprocess.run([sys.executable, __import__("os").path.expanduser("~/.openverse/buscar.py"), "audio", q, "license=cc0,pdm"], capture_output=True, text=True, encoding="utf8").stdout
    with cf.ThreadPoolExecutor(5) as e:
        for o in e.map(busca, falta):
            for l in o.splitlines():
                p = l.split(" | ")
                if "freesound" in l and len(p) >= 6: d[p[-2].split("/")[-1]] = dict(titulo=" | ".join(p[:-5])[2:], autor=p[-5], licenca=p[-4].strip(), pagina=p[-2], url=p[-1])
    f.write_text(json.dumps(d, ensure_ascii=False, indent=1), "utf8"); return d

D = info()
def baixa(n):
    i = str((S | CRUS)[n][1]); f = B / f"{i}.mp3"
    if i not in D: return print("SEM INFO", n, i)
    if not f.exists():
        with urllib.request.urlopen(urllib.request.Request(D[i]["url"], headers={"User-Agent": "game-asset-search/1.0"}), timeout=60) as r: f.write_bytes(r.read())
with cf.ThreadPoolExecutor(6) as e: list(e.map(baixa, S | CRUS))

def faz(n):
    q, i, de, dur, rep, vol, extra = S[n]
    y, sr = sf.read(B / f"{i}.mp3", always_2d=True); y = y.mean(1)
    if sr != 44100: y = resample_poly(y, 44100, sr); sr = 44100
    y = sosfilt(butter(2, 30, "hp", fs=sr, output="sos"), y)
    if extra == "ataque":                                       # comeca exatamente onde o som comeca: susto atrasado nao assusta
        a = np.abs(y); k = np.argmax(a > a.max() * .06); y = y[max(0, k - int(sr * .01)):]
    else: y = y[int(de * sr):]
    y = y[:int(dur * sr)].copy()
    if rep:                                                     # emenda o fim no comeco
        c = min(int(sr * 2.5), len(y) // 4); s = np.linspace(0, 1, c); y[:c] = y[:c] * np.sqrt(s) + y[-c:] * np.sqrt(1 - s); y = y[:-c]
    else:
        c = min(int(sr * .6), len(y) // 3); y[-c:] *= np.linspace(1, 0, c) ** 1.5; c = int(sr * .004); y[:c] *= np.linspace(0, 1, c)
    e = np.sqrt(np.mean(y ** 2)) if rep or n in MUSICA else np.sqrt(np.sort(np.convolve(y ** 2, np.ones(4410) / 4410, "same"))[int(len(y) * .9)])
    alvo = vol * (.28 if not (rep or n in MUSICA) else .2)
    y = np.tanh(y / max(e, 1e-5) * alvo * 1.1) * .98
    o = A / "sounds" / f"{n}.ogg"; o.parent.mkdir(parents=True, exist_ok=True)
    with sf.SoundFile(o, "w", sr, 1, format="OGG", subtype="VORBIS") as w:
        for k in range(0, len(y), 8192): w.write(y[k:k + 8192])
    return f"{n:13} {len(y)/sr:5.1f}s pico {np.abs(y).max():.2f} {D[str(i)]['licenca']} {D[str(i)]['titulo'][:50]}"
if __name__ == "__main__" and len(sys.argv) > 1:                # so alguns: python ferramentas/baixar_sons.py nome nome
    for n in sys.argv[1:]: print(faz(n)) if n in S else sf.write(A / "sounds" / f"{n}.ogg", feito(n), 44100, format="OGG", subtype="VORBIS")
else:
    for n in S: print(faz(n))
    for n in FEITOS: sf.write(A / "sounds" / f"{n}.ogg", feito(n), 44100, format="OGG", subtype="VORBIS")
(A / "sounds.json").write_text(json.dumps({n: {"sounds": [{"name": f"setealem:{n}", "stream": S[n][3] > 12}]} for n in S} | {n: {"sounds": [f"setealem:{n}"]} for n in FEITOS}, indent=1), "utf8")
(R / "CREDITOS_SONS.txt").write_text("Sons usados em Sete Alem (todos CC0 / dominio publico, achados pela Openverse)\n\n" + "\n".join(f"{n}: \"{D[str(v[1])]['titulo']}\", {D[str(v[1])]['autor']}, {D[str(v[1])]['licenca']}, {D[str(v[1])]['pagina']}" for n, v in (S | CRUS).items()), "utf8")
