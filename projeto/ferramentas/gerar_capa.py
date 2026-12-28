"""Capa e logo do mod, a partir da foto do menu. Uso: python ferramentas/gerar_capa.py <pasta Publicacao>"""
import pathlib, sys
from PIL import Image, ImageDraw, ImageEnhance, ImageFilter, ImageFont
R = pathlib.Path(__file__).resolve().parent.parent; P = pathlib.Path(sys.argv[1]); F = R / "src/main/resources/assets/setealem/font"
base = ImageEnhance.Brightness(Image.open(R / "run_fotos/menu/fotos/m2.png").convert("RGB")).enhance(1.45)


def letra(im, t, x, y, tam, cor, f="maquina", meio=False):
    f = ImageFont.truetype(str(F / f"{f}.ttf"), tam); s = Image.new("RGBA", im.size); d = ImageDraw.Draw(s)
    if meio: x = (im.width - d.textlength(t, font=f)) / 2
    d.text((x, y), t, font=f, fill=(0, 0, 0, 255)); s = s.filter(ImageFilter.GaussianBlur(tam / 9)); im.paste(s, (0, 0), s); im.paste(s, (0, 0), s)
    ImageDraw.Draw(im).text((x, y), t, font=f, fill=cor)


b = base.copy(); letra(b, "Beyond Seven", 110, 120, 190, (233, 239, 230)); letra(b, "THE LAST RIDE", 122, 350, 74, (216, 72, 58), "maquina"); b.save(P / "prints/00-banner.png", optimize=True)
q = base.crop((880, 230, 1640, 990)).resize((1024, 1024), Image.LANCZOS); n = Image.new("RGB", (1024, 1024), (6, 12, 12)); n.paste(q, (0, 150))
g = Image.linear_gradient("L").resize((1024, 330)); n.paste(Image.composite(n.crop((0, 100, 1024, 430)), Image.new("RGB", (1024, 330), (6, 12, 12)), g), (0, 100))
letra(n, "Beyond", 0, 30, 190, (233, 239, 230), meio=True); letra(n, "Seven", 0, 200, 190, (233, 239, 230), meio=True); letra(n, "THE LAST RIDE", 0, 890, 84, (226, 82, 66), "maquina", True)
n.resize((512, 512), Image.LANCZOS).save(P / "logo/logo.png", optimize=True)
