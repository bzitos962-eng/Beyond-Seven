"""O banco de ripas, inteiro: sozinho (0), ponta esquerda (1), meio (2) e ponta direita (3), de frente para o sul. So as pontas tem pe e braco."""
import json, os
os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), "../src/main/resources/assets/setealem"))


def peca(x0, y0, z0, x1, y1, z1, t, tira=()):
    c = lambda v: round(max(0, min(16, v)), 2)
    uv = {"north": (x0, 16 - y1, x1, 16 - y0), "south": (x0, 16 - y1, x1, 16 - y0), "east": (z0, 16 - y1, z1, 16 - y0), "west": (z0, 16 - y1, z1, 16 - y0), "up": (x0, z0, x1, z1), "down": (x0, z0, x1, z1)}
    return {"from": [x0, y0, z0], "to": [x1, y1, z1], "faces": {k: {"texture": t, "uv": [c(i) for i in v]} for k, v in uv.items() if k not in tira}}


def lado(x):
    f = "#ferro"
    return [peca(x, 0, 2, x + 1.6, 7, 3.6, f), peca(x, 0, 12.4, x + 1.6, 11, 14, f), peca(x, 5.6, 3.6, x + 1.6, 7, 12.4, f), peca(x, 7, .8, x + 1.6, 18, 2.4, f), peca(x, 11, 2.4, x + 1.6, 12.2, 14.6, f)]


for n, (e, d) in enumerate(((1, 1), (1, 0), (0, 0), (0, 1))):
    tira = ([] if e else ["west"]) + ([] if d else ["east"])               # entre um bloco e outro a ripa continua: sem emenda
    ripas = [peca(0, 7.05, z, 16, 8.3, z + 3, "#madeira_clara", tira) for z in (3, 6.8, 10.6)] + [peca(0, y, 2.45, 16, y + 2.6, 3.4, "#madeira_clara", tira) for y in (10, 14.2)]
    json.dump({"parent": "minecraft:block/block", "textures": {"ferro": "setealem:block/ferro", "madeira_clara": "setealem:block/madeira_clara", "particle": "setealem:block/ferro"}, "elements": (lado(.4) if e else []) + (lado(14) if d else []) + ripas}, open(f"models/block/banco_b_{n}.json", "w"))
json.dump({"variants": {f"facing={l},n={n}": {"model": f"setealem:block/banco_b_{n}", "y": y} for n in range(4) for l, y in (("south", 0), ("west", 90), ("north", 180), ("east", 270))}}, open("blockstates/banco_b.json", "w"))
