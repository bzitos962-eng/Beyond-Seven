package setealem.cliente;

import java.io.IOException;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.logging.LogUtils;

import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import setealem.SeteAlem;

/** A tela inicial, no lugar da do Minecraft: o onibus parado na nevoa, continuar, jogo novo, opcoes e sair. */
public class Inicio extends TitleScreen {
	private static final ResourceLocation FUNDO = SeteAlem.id("textures/gui/menu.png");
	/** perguntando se quer mesmo recomecar */
	boolean certeza;

	@Override
	protected void init() {
		int x = Math.max(24, width / 14), y = height / 2 - 6, i = 0;
		if (certeza) {
			addRenderableWidget(new Botao("nao", 0, x, y + 26, 190, b -> perguntar(false)));
			addRenderableWidget(new Botao("sim", 1, x, y + 50, 190, b -> recomecar()));
			return;
		}
		if (Entrada.tem(minecraft))
			addRenderableWidget(new Botao("continuar", i, x, y + 24 * i++, 190, b -> Entrada.abrir(minecraft)));
		addRenderableWidget(new Botao("novo", i, x, y + 24 * i++, 190, b -> {
			if (Entrada.tem(minecraft))
				perguntar(true);
			else
				Entrada.abrir(minecraft);
		}));
		addRenderableWidget(new Botao(Component.translatable("menu.options"), i, x, y + 24 * i++, 190, b -> minecraft.setScreen(new OptionsScreen(this, minecraft.options))));
		addRenderableWidget(new Botao(Component.translatable("menu.quit"), i, x, y + 24 * i, 190, b -> minecraft.stop()));
	}

	private void perguntar(boolean sim) {
		certeza = sim;
		rebuildWidgets();
	}

	private void recomecar() {
		try (var a = minecraft.getLevelSource().createAccess(Entrada.PASTA)) {
			a.deleteLevel();
		} catch (IOException e) {
			LogUtils.getLogger().error("Nao foi possivel recomecar a historia", e);
			SystemToast.onWorldDeleteFailure(minecraft, Entrada.PASTA);
			perguntar(false);
			return;
		}
		Entrada.abrir(minecraft);
	}

	/** a foto e uma malha de quadradinhos: CX por CY. PESO diz quanto cada ponta treme: tudo no onibus, nada no resto, e entre um e outro vai sumindo aos poucos (por isso nao abre fresta) */
	private static final int CX = 96, CY = 54;
	private static final float[][] PESO = new float[CX + 1][CY + 1];
	/** o contorno do onibus na foto, em 1280 por 720 */
	private static final float[][] ONIBUS = { { 634, 328 }, { 772, 298 }, { 800, 300 }, { 1040, 362 }, { 1052, 490 }, { 805, 542 }, { 630, 508 } };

	static {
		for (int i = 0; i <= CX; i++)
			for (int j = 0; j <= CY; j++) {
				float x = i * 1280F / CX, y = j * 720F / CY, longe = 1e9F;
				boolean dentro = false;
				for (int a = 0, b = ONIBUS.length - 1; a < ONIBUS.length; b = a++) {
					float ax = ONIBUS[a][0], ay = ONIBUS[a][1], bx = ONIBUS[b][0], by = ONIBUS[b][1];
					if (ay > y != by > y && x < (bx - ax) * (y - ay) / (by - ay) + ax)
						dentro = !dentro;
					float k = Mth.clamp(((x - ax) * (bx - ax) + (y - ay) * (by - ay)) / ((bx - ax) * (bx - ax) + (by - ay) * (by - ay)), 0, 1);
					longe = Math.min(longe, (float) Math.hypot(x - ax - k * (bx - ax), y - ay - k * (by - ay)));
				}
				float chao = 556 - 0.3F * (x - 876);                                              // onde os pneus encostam: ali nada se mexe
				PESO[i][j] = suave(dentro ? 1 : 1 - longe / 50) * suave((chao - y) / 60);
			}
	}

	private static float suave(float q) {
		q = Mth.clamp(q, 0, 1);
		return q * q * (3 - 2 * q);
	}

	/** um retangulo com uma cor em cada canto: cima-esquerda, baixo-esquerda, baixo-direita, cima-direita */
	private static void tinta(GuiGraphics g, float x0, float y0, float x1, float y1, int a, int b, int c, int d) {
		var v = g.bufferSource().getBuffer(RenderType.gui());
		var m = g.pose().last().pose();
		v.addVertex(m, x0, y0, 0).setColor(a);
		v.addVertex(m, x0, y1, 0).setColor(b);
		v.addVertex(m, x1, y1, 0).setColor(c);
		v.addVertex(m, x1, y0, 0).setColor(d);
	}

	/** a foto do onibus, viva: o motor ligado balanca a lataria bem de leve, e a nevoa passa */
	public static void fundo(GuiGraphics g) {
		int w = g.guiWidth(), h = g.guiHeight();
		double t = Util.getMillis() / 1000.0 % 10000;
		float e = Math.max(w / 1280F, h / 720F) * 1.04F;
		float treme = (float) (Math.sin(t * 71) * 0.30 + Math.sin(t * 53 + 1) * 0.16) * (float) (0.85 + 0.15 * Math.sin(t * 1.9)), lado = (float) Math.sin(t * 61) * 0.10F;
		g.flush();
		g.pose().pushPose();
		g.pose().translate(w / 2F + Math.sin(t * 0.13) * w * 0.008, h / 2F + Math.cos(t * 0.1) * h * 0.006, 0);
		g.pose().scale(e, e, 1);
		var m = g.pose().last().pose();
		RenderSystem.setShaderTexture(0, FUNDO);
		RenderSystem.setShader(GameRenderer::getPositionTexShader);
		RenderSystem.setShaderColor(1, 1, 1, 1);
		var v = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
		for (int i = 0; i < CX; i++)
			for (int j = 0; j < CY; j++)
				for (int k = 0; k < 4; k++) {
					int a = i + (k > 1 ? 1 : 0), b = j + (k == 1 || k == 2 ? 1 : 0);
					v.addVertex(m, a * 1280F / CX - 640 + lado * PESO[a][b], b * 720F / CY - 360 + treme * PESO[a][b], 0).setUv(a / (float) CX, b / (float) CY);
				}
		BufferUploader.drawWithShader(v.buildOrThrow());
		g.pose().popPose();
		for (int i = 0; i < 4; i++) {                                                          // a nevoa: manchas largas, sem beirada
			float raio = w * 0.42F, alto = h * 0.13F, x = (float) ((t * (5 + i) + i * w * 0.61) % (w + 2 * raio)) - raio, y = h * (0.60F + i * 0.07F);
			int c = 0x14A8D0C4, n = 0x00A8D0C4;
			tinta(g, x - raio, y - alto, x, y, n, n, c, n);
			tinta(g, x, y - alto, x + raio, y, n, c, n, n);
			tinta(g, x - raio, y, x, y + alto, n, n, n, c);
			tinta(g, x, y, x + raio, y + alto, c, n, n, n);
		}
		tinta(g, 0, 0, w * 0.62F, h, 0xC8020404, 0xC8020404, 0x00020404, 0x00020404);              // atras do titulo e dos botoes
		g.fillGradient(0, 0, w, h / 5, 0x70020404, 0x00020404);
		g.fillGradient(0, h * 2 / 3, w, h, 0x00020404, 0xB0020404);
	}

	@Override
	public void render(GuiGraphics g, int mx, int my, float parte) {
		fundo(g);
		int x = Math.max(24, width / 14), y = height / 2 - 78;
		float e = Mth.clamp(width / 420F, 0.8F, 1.5F);
		g.pose().pushPose();
		g.pose().translate(x, y, 0);
		g.pose().scale(e, e, 1);
		g.drawString(font, Tela.letra(Component.translatable("tela.setealem.menu.titulo").getString(), "titulo"), 0, 0, 0xFFE9EFE6);
		g.pose().popPose();
		g.drawString(font, Tela.letra(Component.translatable("tela.setealem.menu.subtitulo").getString(), "maquina"), x + 2, (int) (y + 36 * e), 0xFFD8483A);
		if (certeza) {
			int k = height / 2 - 14;
			for (var l : font.split(Tela.letra(Component.translatable("tela.setealem.menu.certeza").getString(), "leito"), 230)) {
				g.drawString(font, l, x, k, 0xFFE9EFE6);
				k += 13;
			}
		}
		for (var b : Screens.getButtons(this))
			b.render(g, mx, my, parte);
		var r = Tela.letra("Minecraft 1.21.1 - Mojang AB", "leito");
		g.drawString(font, r, width - font.width(r) - 6, height - 13, 0x807F9890);
		var f = Tela.letra(Component.translatable("tela.setealem.menu.fones").getString(), "leito");
		g.drawString(font, f, x, height - 20, 0xFF8FB8AA);
	}
}
