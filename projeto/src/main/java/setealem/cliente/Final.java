package setealem.cliente;

import java.io.IOException;
import java.nio.file.Files;

import net.fabricmc.loader.api.FabricLoader;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;

/** O fim: umas linhas no escuro, o nome do final, os creditos, e o menu. */
class Final extends Screen {
	private final String qual;
	private int t;
	private final int vistos;
	private final String[] linhas;

	Final(String qual) {
		super(Component.empty());
		this.qual = qual;
		linhas = I18n.get("final.setealem." + qual).split("\\|");
		vistos = guardar(Tela.finais | (qual.equals("novo") ? 1 : qual.equals("volta") ? 2 : 4));
	}

	/** os finais ja vistos ficam num arquivo fora do mundo: "Novo jogo" apaga o mundo, e sem isso nunca daria 3 de 3 */
	private static int guardar(int f) {
		var a = FabricLoader.getInstance().getConfigDir().resolve("setealem-finais.txt");
		try {
			if (Files.exists(a))
				f |= Integer.parseInt(Files.readString(a).trim());
			Files.writeString(a, "" + f);
		} catch (IOException | NumberFormatException e) {
			com.mojang.logging.LogUtils.getLogger().warn("Nao deu para guardar os finais vistos", e);
		}
		return f & 7;
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	@Override
	public boolean shouldCloseOnEsc() {
		return t > 60;
	}

	@Override
	public void tick() {
		if (++t > 40 + linhas.length * 95 + 420)
			onClose();
	}

	@Override
	public void renderBackground(GuiGraphics g, int mx, int my, float parte) {
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		float a = t + parte;
		g.fill(0, 0, width, height, (int) (255 * Math.min(1, a / 30)) << 24 | 0x020404);
		for (int i = 0; i < linhas.length; i++) {
			float k = a - 40 - i * 95;
			var l = font.split(Tela.letra(linhas[i], "maquina"), Math.min(360, width - 40));
			for (int n = 0; n < l.size(); n++)
				Tela.texto(g, font, l.get(n), width / 2F, height * 0.45F + n * 15, 0xE9EFE6, Math.min(k / 16, (92 - k) / 14));
		}
		float k = a - 40 - linhas.length * 95, q = Math.min(k / 30, (400 - k) / 30);
		Tela.texto(g, font, Tela.letra(I18n.get("final.setealem.nome." + qual), "titulo").getVisualOrderText(), width / 2F, height * 0.24F, qual.equals("novo") ? 0xD8483A : 0xE9D9A8, q);
		Tela.texto(g, font, Tela.letra(I18n.get("final.setealem.finais", Integer.bitCount(vistos)), "leito").getVisualOrderText(), width / 2F, height * 0.24F + 40, 0x8FB8AA, q);
		String[] c = I18n.get("final.setealem.creditos").split("\\|");
		for (int i = 0; i < c.length; i++)
			Tela.texto(g, font, Tela.letra(c[i], "leito").getVisualOrderText(), width / 2F, height * 0.5F + i * 14, 0xB8CCC4, Math.min(q, (k - 40) / 30));
		if (k > 60)
			Tela.texto(g, font, Tela.letra(I18n.get("final.setealem.sair"), "leito").getVisualOrderText(), width / 2F, height - 22, 0x7F9890, q);
	}

	@Override
	public void onClose() {
		var mc = minecraft;
		mc.level.disconnect();
		mc.disconnect();
		mc.setScreen(new TitleScreen());
	}
}
