"""junta fotos de teste numa folha: python folha.py saida.jpg largura colunas foto..."""
import sys
from PIL import Image
o, w, c, *f = sys.argv[1:]; w, c = int(w), int(c); h = w * 9 // 16
im = Image.new("RGB", (w * c, h * ((len(f) + c - 1) // c)))
for i, a in enumerate(f): im.paste(Image.open(a).convert("RGB").resize((w, h), Image.LANCZOS), (i % c * w, i // c * h))
im.save(o, quality=88)
