package setealem.cliente;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import setealem.Cidade;

/** O celular (E): mensagens, notas, mapa, fotos e ajuda. */
class Celular extends Screen {
	private static final String[] ABAS = { "mensagens", "notas", "mapa", "fotos", "ajuda" };
	private static int aba;
	private int t;
	private double rola;
	private int sobra;
	private int x, y, l, a;
	/** foto aberta em tela cheia */
	private int foto = -1;

	Celular() {
		super(Component.empty());
		if (Tela.novas > 0)
			aba = 0;
		Tela.novas = 0;
		Sons.tocar("clique", 0.35F, 1.6F);
		Tela.pedir("abriu");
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
		if (aba == 2 && t > 12 && t % 10 == 3 && Tela.etapa().equals("viagem"))                      // ja deu tempo de ver que nao ha nada
			Tela.pedir("mapa");
		if (Tela.etapa().equals("atender") && !Tela.pronta() && t > 8)                              // a ligacao: guarda o celular e escuta
			onClose();
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		float q = Mth.clamp((t + parte) / 7, 0, 1), s = 1 - (1 - q) * (1 - q) * (1 - q);
		a = Math.min(300, height - 24);
		l = Math.min(190, a * 7 / 12);
		x = width / 2 - l / 2;
		y = (int) (height / 2 - a / 2 + (1 - s) * height * 0.7F);
		g.fill(0, 0, width, height, (int) (110 * s) << 24 | 0x020404);
		for (int i = 6; i > 0; i--)                                                             // a sombra na mao, a beirada de metal e o vidro
			redondo(g, x - 7 - i, y - 7 - i + 3, x + l + 7 + i, y + a + 7 + i + 3, 20 + i, (int) (16 * s) << 24);
		redondo(g, x - 7, y - 7, x + l + 7, y + a + 7, 19, 0xFF4B5254);
		redondo(g, x - 6, y - 6, x + l + 6, y + a + 6, 18, 0xFF8A9294);
		redondo(g, x - 5, y - 6, x + l + 6, y + a + 6, 18, 0xFF2A2F31);
		redondo(g, x - 4, y - 4, x + l + 4, y + a + 4, 16, 0xFF050607);
		g.fill(x + l + 7, y + 52, x + l + 9, y + 78, 0xFF5B6264);                                // botoes do lado
		g.fill(x - 9, y + 44, x - 7, y + 60, 0xFF5B6264);
		g.fill(x - 9, y + 65, x - 7, y + 81, 0xFF5B6264);
		redondo(g, x, y, x + l, y + a, 12, 0xFF0D1517);
		redondo(g, x + l / 2 - 17, y + 4, x + l / 2 + 17, y + 13, 5, 0xFF000000);                    // a camera da frente
		g.fill(x + l / 2 + 8, y + 7, x + l / 2 + 11, y + 10, 0xFF1B2C3A);
		boolean depois = Tela.etapa().equals("sair") || Tela.etapa().equals("onibus") || Tela.etapa().equals("andar"), tem = Tela.etapa().equals("rua") || Tela.etapa().equals("esperar") || Tela.etapa().equals("embarcar");
		escreve(g, depois ? "23:48" : "23:47", x + 12, y + 5, 0xFFE9F2EC);
		int bx0 = x + l - 28;
		redondo(g, bx0, y + 5, bx0 + 15, y + 12, 2, 0xFF93A8A0);
		g.fill(bx0 + 1, y + 6, bx0 + 14, y + 11, 0xFF0D1517);
		g.fill(bx0 + 15, y + 7, bx0 + 16, y + 10, 0xFF93A8A0);
		g.fill(bx0 + 2, y + 7, bx0 + (tem ? 10 : 5), y + 10, tem ? 0xFFDCE8E0 : 0xFFD8483A);
		for (int i = 0; i < 4; i++)                                                              // barrinhas do sinal; longe de casa, nenhuma
			g.fill(bx0 - 15 + i * 3, y + 11 - i * 2, bx0 - 13 + i * 3, y + 12, tem && i < 3 ? 0xFFDCE8E0 : 0xFF3A4A4A);
		if (!tem) {
			for (int i = 0; i < 6; i++)
				g.fill(bx0 - 14 + i, y + 5 + i, bx0 - 13 + i, y + 6 + i, 0xFFD8483A);
		}
		redondo(g, x + 6, y + 18, x + 18, y + 30, 4, COR[aba]);
		g.pose().pushPose();
		g.pose().translate(x + 12, y + 24, 0);
		g.pose().scale(0.62F, 0.62F, 1);
		icone(g, aba, 0, 0, 0xFFFFFFFF);
		g.pose().popPose();
		escreve(g, I18n.get("celular.setealem." + ABAS[aba]), x + 23, y + 20, 0xFFFFFFFF);
		g.fill(x + 7, y + 33, x + l - 7, y + 34, 0xFF1D2A2B);
		int lado = l / ABAS.length;
		redondo(g, x + 4, y + a - 29, x + l - 4, y + a - 4, 9, 0xFF182324);
		for (int i = 0; i < ABAS.length; i++) {
			int meio = x + i * lado + lado / 2, by = y + a - 27, r0 = Math.min(10, lado / 2 - 1);
			boolean em = mx >= x + i * lado && mx < x + (i + 1) * lado && my >= by && my < y + a;
			redondo(g, meio - r0, by, meio + r0, by + 20, 6, i == aba ? COR[i] : em ? 0xFF324344 : 0xFF222F30);
			icone(g, i, meio, by + 10, i == aba ? 0xFFFFFFFF : 0xFF9DB2AA);
			if (i == 0 && Tela.novas > 0)
				redondo(g, meio + r0 - 4, by - 2, meio + r0 + 2, by + 4, 3, 0xFFD8483A);
		}
		g.fill(x + l / 2 - 18, y + a - 3, x + l / 2 + 18, y + a - 2, 0xFF5A6A68);
		int y0 = y + 38, y1 = y + a - 31;
		g.enableScissor(x, y0 - 3, x + l, y1);
		int fim = switch (aba) {
			case 0 -> mensagens(g, y0 - (int) rola);
			case 1 -> notas(g, y0 - (int) rola, mx, my);
			case 2 -> mapa(g, y0, y1);
			case 3 -> fotos(g, y0 - (int) rola, mx, my);
			default -> ajuda(g, y0 - (int) rola);
		};
		g.disableScissor();
		sobra = aba == 2 ? 0 : Math.max(0, fim + (int) rola - y1);
		rola = Math.min(rola, sobra);
		if (foto >= 0 && foto < Camara.FOTOS.size()) {
			int lf = Math.min(width - 40, (height - 40) * 16 / 9), af = lf * 9 / 16;
			g.fill(0, 0, width, height, 200, 0xE0020404);
			g.pose().pushPose();
			g.pose().translate(0, 0, 210);
			g.fill(width / 2 - lf / 2 - 6, height / 2 - af / 2 - 6, width / 2 + lf / 2 + 6, height / 2 + af / 2 + 6, 0xFFE6E2D6);
			g.blit(Camara.FOTOS.get(foto), width / 2 - lf / 2, height / 2 - af / 2, lf, af, 0, 0, 320, 180, 320, 180);
			g.pose().popPose();
		}
	}

	private static final int[] COR = { 0xFF2E8B57, 0xFFC08A2E, 0xFF2F6FA8, 0xFF7A4A94, 0xFF5E6B70 };

	/** retangulo de cantos redondos */
	private static void redondo(GuiGraphics g, int x0, int y0, int x1, int y1, int r, int cor) {
		r = Math.min(r, Math.min(x1 - x0, y1 - y0) / 2);
		g.fill(x0, y0 + r, x1, y1 - r, cor);
		for (int i = 0; i < r; i++) {
			int d = r - (int) Math.round(Math.sqrt(r * r - (r - i - 0.5) * (r - i - 0.5)));
			g.fill(x0 + d, y0 + i, x1 - d, y0 + i + 1, cor);
			g.fill(x0 + d, y1 - i - 1, x1 - d, y1 - i, cor);
		}
	}

	private void escreve(GuiGraphics g, String t, int x, int y, int cor) {
		g.drawString(font, Tela.letra(t, "leito"), x, y, cor, false);
	}

	private static void icone(GuiGraphics g, int i, int x, int y, int c) {
		switch (i) {
			case 0 -> {
				g.fill(x - 6, y - 5, x + 6, y + 3, c);
				g.fill(x - 4, y + 3, x - 1, y + 6, c);
			}
			case 1 -> {
				g.fill(x - 5, y - 6, x + 5, y + 6, c);
				for (int k = -3; k < 5; k += 3)
					g.fill(x - 3, y + k, x + 3, y + k + 1, 0xFF101A1C);
			}
			case 2 -> {
				g.fill(x - 3, y - 6, x + 3, y, c);
				g.fill(x - 2, y, x + 2, y + 3, c);
				g.fill(x - 1, y + 3, x + 1, y + 6, c);
				g.fill(x - 1, y - 4, x + 1, y - 2, 0xFF101A1C);
			}
			case 3 -> {
				g.fill(x - 6, y - 4, x + 6, y + 5, c);
				g.fill(x - 2, y - 6, x + 2, y - 4, c);
				g.fill(x - 2, y - 2, x + 2, y + 3, 0xFF101A1C);
			}
			default -> {
				g.fill(x - 3, y - 6, x + 3, y - 4, c);
				g.fill(x + 1, y - 4, x + 3, y, c);
				g.fill(x - 1, y - 1, x + 1, y + 2, c);
				g.fill(x - 1, y + 4, x + 1, y + 6, c);
			}
		}
	}

	private int mensagens(GuiGraphics g, int y) {
		if (Tela.mensagens == 0)
			escreve(g, I18n.get("celular.setealem.sem_mensagens"), x + 8, y + 4, 0xFF7F9890);
		for (int i = 1; i <= Tela.mensagens; i++) {
			String o = I18n.get("msg.setealem." + i);
			int c = o.indexOf('|');
			String quem = o.substring(0, c), hora = i == 1 ? "23:31" : i == 2 ? "23:46" : "23:47";      // balao de conversa, com o retrato redondo de quem mandou
			var l2 = font.split(Tela.letra(o.substring(c + 1), "leito"), l - 54);
			int alto = 22 + l2.size() * 12, larg = font.width(Tela.letra(quem + "   " + hora, "leito"));
			for (var li : l2)
				larg = Math.max(larg, font.width(li));
			redondo(g, x + 7, y, x + 23, y + 16, 8, quem.startsWith("N") || quem.startsWith("U") ? 0xFF4A3034 : 0xFF2E6B57);
			escreve(g, quem.startsWith("N") || quem.startsWith("U") ? "?" : quem.substring(0, 1), x + 12, y + 4, 0xFFFFFFFF);
			redondo(g, x + 27, y, x + 27 + larg + 14, y + alto - 2, 6, 0xFF1F3032);
			g.fill(x + 27, y, x + 33, y + 5, 0xFF1F3032);
			escreve(g, quem, x + 34, y + 4, 0xFF8FD0B4);
			escreve(g, hora, x + 27 + larg + 7 - font.width(Tela.letra(hora, "leito")), y + 4, 0xFF6F8680);
			for (int k = 0; k < l2.size(); k++)
				g.drawString(font, l2.get(k), x + 34, y + 17 + k * 12, 0xFFF1F6F2, false);
			y += alto + 5;
		}
		return y;
	}

	private int notas(GuiGraphics g, int y, int mx, int my) {
		if (Tela.docs.isEmpty())
			escreve(g, I18n.get("celular.setealem.sem_notas"), x + 8, y + 4, 0xFF7F9890);
		for (String d : Tela.docs) {
			boolean em = mx > x && mx < x + l && my >= y && my < y + 18;
			redondo(g, x + 7, y, x + l - 7, y + 18, 5, em ? 0xFF2F4646 : 0xFF1B2829);
			String n = I18n.get("doc.setealem." + d).split("\\|")[0];
			escreve(g, font.plainSubstrByWidth(n, l - 34), x + 13, y + 4, 0xFFE9EFE6);
			y += 20;
		}
		return y;
	}

	/** o mapa: na estrada da vinda nao existe nada; depois, alguem ja tinha desenhado Sete Alem ali */
	private int mapa(GuiGraphics g, int y0, int y1) {
		Vec3 e = minecraft.player.position();
		int cx = x + l / 2, cy = (y0 + y1) / 2;
		g.fill(x, y0, x + l, y1, 0xFF0D1617);
		String lugar = Cidade.lugar(e);
		if (e.x > 300 || lugar.equals("garagem") || lugar.isEmpty()) {
			String s = I18n.get(lugar.equals("rua") && e.z > -30 ? "celular.setealem.mapa_casa" : "celular.setealem.mapa_nada");
			for (int i = 0; i < 9; i++)
				g.fill(x, y0 + i * 24 + t / 2 % 24, x + l, y0 + i * 24 + t / 2 % 24 + 1, 0x18DCE8E0);
			int k = cy + 16;
			for (var li : font.split(Tela.letra(s, "leito"), l - 30)) {
				g.drawString(font, li, cx - font.width(li) / 2, k, 0xFF8FA8A0, false);
				k += 12;
			}
			ponto(g, cx, cy);
			return y1;
		}
		float k = 0.55F;                                                                        // o mapa anda com quem joga; norte para cima
		for (Cidade.Area ar : Cidade.AREAS)
			if (!ar.nome().equals("rua") && !ar.nome().equals("garagem"))
				g.fill(cx + (int) ((ar.x0() - e.x) * k), cy + (int) ((ar.z0() - e.z) * k), cx + (int) ((ar.x1() - e.x) * k), cy + (int) ((ar.z1() - e.z) * k), ar.nome().equals("lago") ? 0xFF16323C : ar.nome().equals("floresta") ? 0xFF14261E : 0xFF1A2829);
		int[][] ruas = { { -4, 50, 4, 170 }, { -88, 82, -4, 86 }, { -4, -52, 4, 50 }, { -60, -4, 72, 4 }, { -14, -72, 14, -58 }, { 72, -13, 112, 13 }, { 22, 97, 33, 111 }, { -84, -11, -62, 11 }, { -76, 66, -65, 80 } };
		for (int[] r : ruas)
			g.fill(cx + (int) ((r[0] - e.x) * k), cy + (int) ((r[1] - e.z) * k), cx + (int) ((r[2] - e.x) * k), cy + (int) ((r[3] - e.z) * k), 0xFF3C5250);
		Object[][] nomes = { { "parada", 0, 150 }, { "posto", 24, 104 }, { "vila", -42, 90 }, { "lago", -112, 84 }, { "centro", 0, 12 }, { "hospital", 92, 0 }, { "cinema", -72, 0 }, { "estacao", 0, -65 }, { "floresta", 0, -130 } };
		for (Object[] n : nomes) {
			var li = Tela.letra(I18n.get("lugar.setealem." + n[0]), "leito");
			g.drawString(font, li, cx + (int) (((Integer) n[1] - e.x) * k) - font.width(li) / 2, cy + (int) (((Integer) n[2] - e.z) * k) - 4, 0xFFB8CCC4);
		}
		if (t % 20 < 13)
			for (var al : Tela.alvos()) {                                                     // para onde ir
				int ax = Mth.clamp(cx + (int) ((al.onde().getX() - e.x) * k), x + 4, x + l - 4), ay = Mth.clamp(cy + (int) ((al.onde().getZ() - e.z) * k), y0 + 4, y1 - 4);
				g.fill(ax - 2, ay - 2, ax + 2, ay + 2, 0xFFE9D9A8);
			}
		ponto(g, cx, cy);
		return y1;
	}

	private void ponto(GuiGraphics g, int cx, int cy) {
		float r = (float) Math.toRadians(minecraft.player.getYRot());
		g.fill(cx - 2, cy - 2, cx + 3, cy + 3, 0xFFD8483A);
		for (int i = 3; i < 8; i++)
			g.fill(cx + Math.round(-Mth.sin(r) * i), cy + Math.round(Mth.cos(r) * i), cx + Math.round(-Mth.sin(r) * i) + 1, cy + Math.round(Mth.cos(r) * i) + 1, 0xFFFFFFFF);
	}

	private int fotos(GuiGraphics g, int y, int mx, int my) {
		escreve(g, I18n.get("celular.setealem.sete", Integer.bitCount(Tela.fotos)), x + 8, y + 2, 0xFF8FB8AA);
		for (int i = 0; i < 7; i++) {
			boolean tem = (Tela.fotos >> i & 1) != 0;
			int px = x + 8 + i * ((l - 16) / 7), k = (l - 16) / 7 - 3;
			g.fill(px, y + 15, px + k, y + 15 + k, tem ? 0xFFCBC3A8 : 0xFF1B2829);
			g.fill(px + k / 2 - 3, y + 18, px + k / 2 + 3, y + 24, tem ? 0xFF3A1E16 : 0xFF2C3D3E);
			g.fill(px + k / 2 - 5, y + 25, px + k / 2 + 5, y + 13 + k, tem ? 0xFF3A1E16 : 0xFF2C3D3E);
		}
		y += 22 + (l - 16) / 7;
		int lf = (l - 22) / 2, af = lf * 9 / 16;
		if (Camara.FOTOS.isEmpty())
			for (var li : font.split(Tela.letra(I18n.get("celular.setealem.sem_fotos"), "leito"), l - 18)) {
				g.drawString(font, li, x + 8, y + 2, 0xFF7F9890, false);
				y += 12;
			}
		for (int i = 0; i < Camara.FOTOS.size(); i++) {
			int px = x + 8 + i % 2 * (lf + 6), py = y + i / 2 * (af + 6);
			boolean em = mx >= px && mx < px + lf && my >= py && my < py + af;
			g.fill(px - 1, py - 1, px + lf + 1, py + af + 1, em ? 0xFFE9EFE6 : 0xFF2C3D3E);
			g.blit(Camara.FOTOS.get(i), px, py, lf, af, 0, 0, 320, 180, 320, 180);
		}
		return y + (Camara.FOTOS.size() + 1) / 2 * (af + 6);
	}

	private int ajuda(GuiGraphics g, int y) {
		String o = I18n.get("celular.setealem.texto_ajuda", Tela.LANTERNA.getTranslatedKeyMessage().getString().toUpperCase(), Tela.CAMERA.getTranslatedKeyMessage().getString().toUpperCase());
		for (String p : o.split("\\|")) {
			for (var li : font.split(Tela.letra(p, "leito"), l - 18)) {
				g.drawString(font, li, x + 8, y, 0xFFD5E0D9, false);
				y += 12;
			}
			y += 6;
		}
		return y;
	}

	@Override
	public boolean mouseScrolled(double mx, double my, double h, double v) {
		rola = Mth.clamp(rola - v * 18, 0, sobra);
		return true;
	}

	@Override
	public boolean mouseClicked(double mx, double my, int b) {
		if (foto >= 0) {
			foto = -1;
			return true;
		}
		if (my >= y + a - 26 && my < y + a && mx >= x && mx < x + l) {
			aba = Mth.clamp((int) ((mx - x) / (l / ABAS.length)), 0, ABAS.length - 1);
			rola = 0;
			Sons.tocar("clique", 0.25F, 1.8F);
			return true;
		}
		int y0 = y + 38 - (int) rola;
		if (mx < x || mx > x + l || my < y + 38 || my > y + a - 30)
			return true;
		if (aba == 1) {
			int i = (int) (my - y0) / 20;
			if (i < Tela.docs.size())
				minecraft.setScreen(new Leitura(Tela.docs.get(i), this));
		} else if (aba == 3) {
			int lf = (l - 22) / 2, af = lf * 9 / 16, i = (int) ((my - y0 - 22 - (l - 16) / 7) / (af + 6)) * 2 + (mx > x + 8 + lf + 3 ? 1 : 0);
			if (i >= 0 && i < Camara.FOTOS.size() && my > y0 + 22 + (l - 16) / 7)
				foto = i;
		}
		return true;
	}

	@Override
	public boolean keyPressed(int k, int s, int m) {
		if (foto >= 0) {
			foto = -1;
			return true;
		}
		if (minecraft.options.keyInventory.matches(k, s)) {
			onClose();
			return true;
		}
		return super.keyPressed(k, s, m);
	}
}
