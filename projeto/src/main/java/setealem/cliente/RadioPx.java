package setealem.cliente;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** O radio PX do posto: girar o botao ate a voz ficar limpa. Sao tres estacoes. */
class RadioPx extends Screen {
	static final float[] ESTACOES = { 0.21F, 0.52F, 0.84F };
	float freq = 0.05F;
	private float mostra = 0.05F;
	private final int[] ouviu = new int[3];
	private int t, achadas, fim;
	private static final int PRECISA = 150;

	RadioPx() {
		super(Component.empty());
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mx, int my, float parte) {
	}

	private int qual() {
		for (int i = 0; i < 3; i++)
			if (Math.abs(freq - ESTACOES[i]) < 0.055F)
				return i;
		return -1;
	}

	/** 0 = so chiado, 1 = limpo */
	private float limpo() {
		int q = qual();
		return q < 0 ? 0 : Mth.clamp(1.25F - Math.abs(freq - ESTACOES[q]) / 0.04F, 0, 1);
	}

	@Override
	public void tick() {
		t++;
		mostra += (freq - mostra) * 0.4F;
		if (t % 26 == 1)
			Sons.tocar("sintonia", 0.35F * (1 - limpo()) + 0.05F, 0.8F + freq * 0.5F);
		int q = qual();
		if (q >= 0 && limpo() > 0.6F && ouviu[q] < PRECISA) {
			if (ouviu[q] % 50 == 0)
				Sons.tocar(q == 0 ? "vozes" : q == 1 ? "sussurro" : "estatica", 0.5F, q == 0 ? 1.1F : 0.9F);
			if (++ouviu[q] == PRECISA) {
				achadas++;
				Sons.tocar("clique", 0.8F, 1.4F);
			}
		}
		if (achadas == 3 && ++fim > 40) {
			Tela.pedir("radio");
			onClose();
		}
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		int l = Math.min(330, width - 30), a = 176, x = width / 2 - l / 2, y = height / 2 - a / 2;
		g.fill(0, 0, width, height, 0x90020404);
		g.fill(x - 3, y - 3, x + l + 3, y + a + 3, 0xFF0B0C0B);
		g.fillGradient(x, y, x + l, y + a, 0xFF3B3A33, 0xFF24231F);
		for (int i = 0; i < 9; i++)
			g.fill(x + 10, y + 12 + i * 6, x + 60, y + 14 + i * 6, 0xFF141412);
		// o mostrador
		int dx = x + 72, dl = l - 86;
		g.fill(dx - 2, y + 10, dx + dl + 2, y + 66, 0xFF0A0A08);
		g.fillGradient(dx, y + 12, dx + dl, y + 64, 0xFFB98A3A, 0xFF7E5A22);
		for (int i = 0; i <= 40; i++) {
			int px = dx + 6 + i * (dl - 12) / 40;
			g.fill(px, y + 44, px + 1, y + (i % 5 == 0 ? 58 : 52), 0xFF2A1A08);
		}
		for (int i = 0; i < 5; i++)
			g.drawString(font, Tela.letra(String.format("26.9%d", i * 20 + 10), "leito"), dx + 4 + i * (dl - 42) / 4, y + 16, 0xFF2A1A08, false);
		int ag = dx + 6 + (int) (mostra * (dl - 12)) + (limpo() < 0.5F ? t % 3 - 1 : 0);
		g.fill(ag, y + 28, ag + 2, y + 62, 0xFFC02A1A);
		// a onda
		int oy = y + 92;
		g.fill(x + 10, oy - 18, x + l - 10, oy + 18, 0xFF07100B);
		for (int i = 0; i < l - 22; i += 2) {
			float som = Mth.sin(i * 0.09F + t * 0.5F) * Mth.sin(i * 0.021F + t * 0.13F) * 13, ch = (Math.floorMod((i * 7919 ^ t * 104729) * 31 >> 5, 25) - 12);
			int v = (int) Mth.lerp(limpo(), ch, som);
			g.fill(x + 11 + i, oy + Math.min(0, v), x + 13 + i, oy + Math.max(0, v) + 1, 0xFF58D890);
		}
		int q = qual();
		if (q >= 0 && limpo() > 0.6F) {                                                         // a voz vai saindo do chiado
			String o = I18n.get("radio.setealem." + (q + 1));
			int ate = o.length() * Math.min(ouviu[q] + 6, PRECISA) / PRECISA;
			int k = y + 116;
			for (var li : font.split(Tela.letra(o.substring(0, Math.min(o.length(), ate)), "maquina"), l - 28)) {
				g.drawString(font, li, x + 14, k, 0xFFE6DFC4, false);
				k += 12;
			}
		} else
			g.drawString(font, Tela.letra(I18n.get("radio.setealem.chiado"), "maquina"), x + 14, y + 116, 0xFF8A8672, false);
		for (int i = 0; i < 3; i++)
			g.fill(x + l - 44 + i * 11, y + a - 14, x + l - 36 + i * 11, y + a - 6, ouviu[i] >= PRECISA ? 0xFFE05030 : 0xFF14130F);
		var d = Tela.letra(I18n.get("radio.setealem.dica"), "leito");
		g.drawString(font, d, width / 2 - font.width(d) / 2, y + a + 9, 0xFFB8CCC4);
	}

	private void mudar(double v) {
		freq = (float) Mth.clamp(freq + v, 0, 1);
	}

	@Override
	public boolean mouseScrolled(double x, double y, double h, double v) {
		mudar(v * 0.012);
		return true;
	}

	@Override
	public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
		mudar(dx / 620);
		return true;
	}

	@Override
	public boolean keyPressed(int k, int s, int m) {
		if (k == 263 || k == 65)
			mudar(-0.008);
		else if (k == 262 || k == 68)
			mudar(0.008);
		else
			return super.keyPressed(k, s, m);
		return true;
	}
}
