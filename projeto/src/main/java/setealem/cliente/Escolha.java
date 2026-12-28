package setealem.cliente;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

/** Na porta do onibus, no fim: subir, entregar a carta, ou nao subir. */
class Escolha extends Screen {
	private final int fotos;

	Escolha(int fotos) {
		super(Component.empty());
		this.fotos = fotos;
	}

	@Override
	protected void init() {
		int x = width / 2 - 120, y = height / 2 - 14;
		addRenderableWidget(new Botao(Component.translatable("escolha.setealem.sentar"), 0, x, y, 240, b -> pede("sentar")));
		var c = new Botao(Component.translatable(fotos == 127 ? "escolha.setealem.carta" : "escolha.setealem.carta_falta", Integer.bitCount(fotos)), 1, x, y + 26, 240, b -> pede("carta"));
		c.active = fotos == 127;
		addRenderableWidget(c);
		addRenderableWidget(new Botao(Component.translatable("escolha.setealem.nao"), 2, x, y + 52, 240, b -> onClose()));
	}

	private void pede(String o) {
		onClose();
		Tela.pedir(o);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public void renderBackground(GuiGraphics g, int mx, int my, float parte) {
		g.fill(0, 0, width, height, 0xA0020404);
		var t = font.split(Tela.letra(I18n.get("escolha.setealem.titulo"), "maquina"), 300);
		for (int i = 0; i < t.size(); i++)
			g.drawString(font, t.get(i), width / 2 - font.width(t.get(i)) / 2, height / 2 - 62 + i * 14, 0xFFE9EFE6);
	}
}
