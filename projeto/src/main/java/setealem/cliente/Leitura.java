package setealem.cliente;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;

/** Um papel aberto na frente dos olhos. O mundo nao para. */
class Leitura extends Screen {
	private final String doc;
	private final Screen antes;
	private int t;
	private double rola;
	private int sobra;

	Leitura(String doc, Screen antes) {
		super(Component.empty());
		this.doc = doc;
		this.antes = antes;
		Sons.tocar("papel", 0.7F, 1);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mx, int my, float parte) {
	}

	@Override
	public void tick() {
		t++;
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		float q = Mth.clamp((t + parte) / 6, 0, 1), s = 1 - (1 - q) * (1 - q);
		g.pose().pushPose();
		g.pose().translate(0, 0, 1000);
		g.fill(0, 0, width, height, (int) (170 * s) << 24 | 0x020404);
		int l = Math.min(270, width - 50), x = width / 2 - l / 2, a = height - 46, y = (int) (18 + (1 - s) * 40), semente = doc.hashCode();
		g.fill(x + 3, y + 4, x + l + 3, y + a + 4, 0x60000000);
		g.fill(x, y, x + l, y + a, 0xFFCBC3A8);
		for (int i = 0; i < 46; i++) {                                                          // manchas e dobras do papel velho
			int px = Math.floorMod(semente * (i + 3) * 31, l - 14), py = Math.floorMod(semente * (i + 7) * 17, a - 12), k = 3 + Math.floorMod(semente + i * 5, 11);
			g.fill(x + px, y + py, x + px + k, y + py + k * 2 / 3, 0x0C5A4520);
		}
		g.fill(x, y + a / 2, x + l, y + a / 2 + 1, 0x22503C1A);
		for (int i = 0; i < 6; i++) {
			g.fill(x + i, y, x + i + 1, y + a, 0x14402C10);
			g.fill(x + l - i - 1, y, x + l - i, y + a, 0x14402C10);
		}
		String[] p = I18n.get("doc.setealem." + doc).split("\\|");
		var titulo = Tela.letra(p[0], "maquina");
		g.drawString(font, titulo, x + 18, y + 16, 0xFF3A1E16, false);
		g.fill(x + 18, y + 29, x + l - 18, y + 30, 0x803A1E16);
		List<FormattedCharSequence> linhas = new ArrayList<>();
		for (int i = 1; i < p.length; i++) {
			linhas.addAll(font.split(Tela.letra(p[i].isEmpty() ? " " : p[i], "maquina"), l - 36));
			linhas.add(FormattedCharSequence.EMPTY);
		}
		int cabe = a - 56, passo = 12;
		sobra = Math.max(0, linhas.size() * passo - passo - cabe);
		g.enableScissor(x, y + 34, x + l, y + a - 18);
		for (int i = 0; i < linhas.size(); i++)
			g.drawString(font, linhas.get(i), x + 18, (int) (y + 38 + i * passo - rola), 0xFF2A241A, false);
		g.disableScissor();
		if (sobra > 0) {
			int alto = cabe * cabe / (cabe + sobra);
			g.fill(x + l - 7, (int) (y + 36 + (cabe - alto) * rola / sobra), x + l - 4, (int) (y + 36 + (cabe - alto) * rola / sobra) + alto, 0x803A1E16);
		}
		var f = Tela.letra(I18n.get("tela.setealem.fechar"), "leito");
		g.drawString(font, f, width / 2 - font.width(f) / 2, height - 20, 0xFFB8CCC4);
		g.pose().popPose();
	}

	@Override
	public boolean mouseScrolled(double x, double y, double h, double v) {
		rola = Mth.clamp(rola - v * 18, 0, sobra);
		return true;
	}

	@Override
	public boolean mouseClicked(double x, double y, int b) {
		if (t > 6)
			onClose();
		return true;
	}

	@Override
	public boolean keyPressed(int k, int s, int m) {
		if (t > 6 && (minecraft.options.keyInventory.matches(k, s) || k == 256))
			onClose();
		return true;
	}

	@Override
	public void onClose() {
		minecraft.setScreen(antes);
	}
}
