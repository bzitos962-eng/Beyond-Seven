"""Fundo do menu: a foto do onibus (./testar.sh menu), mais clara. Quem treme e a malha em cliente/Inicio: sem recorte, sem fresta."""
import os
from PIL import Image, ImageEnhance
os.chdir(os.path.join(os.path.dirname(os.path.abspath(__file__)), ".."))
S = "src/main/resources/assets/setealem/textures/gui/menu.png"
ImageEnhance.Brightness(Image.open("run_fotos/menu/fotos/m2.png").convert("RGB")).enhance(1.35).save(S, optimize=True)
open(S + ".mcmeta", "w").write('{ "texture": { "blur": true, "clamp": true } }\n')
