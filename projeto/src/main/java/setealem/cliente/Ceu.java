package setealem.cliente;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import setealem.Cidade;
import setealem.SeteAlem;

/** Nevoa e ceu de cada lugar. A nevoa e um pouco mais clara que as coisas sem luz: por isso elas viram silhueta. */
public class Ceu {
	/** vermelho, verde, azul, onde comeca, onde acaba, quanto se ve da lua, alto do ceu (r g b) */
	private static int naViagem;

	static void zerar() {
		naViagem = 0;
	}

	private static float[] c(double... v) {
		float[] f = new float[v.length];
		for (int i = 0; i < f.length; i++)
			f[i] = (float) v[i];
		return f;
	}

	private static float[] entre(float t, float[] a, float[] b) {
		float[] f = new float[a.length];
		for (int i = 0; i < f.length; i++)
			f[i] = Mth.lerp(t, a[i], b[i]);
		return f;
	}

	private static final float[] NORMAL = c(0.055, 0.072, 0.115, 12, 105, 0.7, 0.012, 0.018, 0.045), ALEM = c(0.095, 0.158, 0.155, 2, 50, 1, 0.015, 0.035, 0.04), AURORA = c(0.78, 0.56, 0.44, 30, 170, 0, 0.28, 0.36, 0.52);
	private static float[] atual = NORMAL, antes = atual;

	private static float[] lugar(Vec3 q, String etapa) {
		if (q == null)
			return NORMAL;
		if (Cidade.lugar(q).equals("rua") || q.x > 400) {
			if (etapa.equals("andar") || etapa.equals("fim")) {
				float t = Mth.clamp((float) (q.z + 120) / 150, 0, 1);
				return t < 0.5F ? entre(t * 2, ALEM, c(0.3, 0.3, 0.36, 8, 90, 0.4, 0.08, 0.12, 0.2)) : entre(t * 2 - 1, c(0.3, 0.3, 0.36, 8, 90, 0.4, 0.08, 0.12, 0.2), AURORA);
			}
			return entre(Mth.clamp((naViagem - 300) / 1100F, 0, 1), NORMAL, ALEM);
		}
		return switch (Cidade.lugar(q)) {
			case "lago" -> c(0.09, 0.15, 0.16, 1, 42, 1, 0.012, 0.03, 0.04);
			case "cidade" -> c(0.085, 0.128, 0.13, 3, 62, 1, 0.012, 0.026, 0.032);
			case "estacao" -> c(0.09, 0.14, 0.14, 2, 48, 1, 0.012, 0.03, 0.035);
			case "floresta" -> c(0.115, 0.185, 0.175, 1, 36, 1, 0.02, 0.045, 0.045);
			case "garagem" -> q.z > -299 ? c(0.012, 0.02, 0.02, 1, 34, 0, 0, 0, 0) : q.z > -331 ? c(0.018, 0.024, 0.022, 3, 48, 0, 0, 0, 0) : c(0.03, 0.02, 0.014, 2, 24, 0, 0, 0, 0);
			default -> ALEM;
		};
	}

	static void tique(Minecraft mc) {
		antes = atual;
		if (Tela.etapa().equals("viagem"))
			naViagem++;
		else if (Tela.etapa().equals("rua"))
			naViagem = 0;
		float[] alvo = lugar(mc.player.position(), Tela.etapa());
		atual = Tela.escura() ? alvo : entre(0.035F, atual, alvo);
	}

	public static float[] nevoa(float parte) {
		return entre(parte, antes, atual);
	}

	public static void desenhar(Matrix4f m, float parte) {
		float[] n = nevoa(parte);
		RenderSystem.depthMask(false);
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getPositionColorShader);
		BufferBuilder b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		int voltas = 24, faixas = 6;
		for (int i = 0; i < voltas; i++)
			for (int k = 0; k < faixas; k++)
				for (int s = 0; s < 4; s++) {
					float a = Mth.TWO_PI * (i + (s == 1 || s == 2 ? 1 : 0)) / voltas, e = (k + (s > 1 ? 1 : 0)) / (float) faixas, h = -0.12F + e * (Mth.HALF_PI + 0.12F), f = Mth.clamp((h - 0.1F) / 0.9F, 0, 1);
					b.addVertex(m, Mth.cos(a) * Mth.cos(h) * 90, Mth.sin(h) * 90, Mth.sin(a) * Mth.cos(h) * 90).setColor(Mth.lerp(f, n[0], n[6]), Mth.lerp(f, n[1], n[7]), Mth.lerp(f, n[2], n[8]), 1);
				}
		BufferUploader.drawWithShader(b.buildOrThrow());
		RenderSystem.enableBlend();
		float forca = n[5];
		if (forca > 0.02F) {
			RenderSystem.blendFuncSeparate(GlStateManager.SourceFactor.SRC_ALPHA, GlStateManager.DestFactor.ONE, GlStateManager.SourceFactor.ONE, GlStateManager.DestFactor.ZERO);
			// ao norte, um pouco a esquerda: sempre no fim da estrada
			Matrix4f l = new Matrix4f(m).rotateY(0.34F).rotateX(0.47F);
			b = Tesselator.getInstance().begin(VertexFormat.Mode.TRIANGLES, DefaultVertexFormat.POSITION_COLOR);
			for (int c = 0; c < 2; c++)                                                          // o clarao em volta da lua
				for (int i = 0; i < 40; i++) {
					float r = c == 0 ? 46 : 20, a0 = Mth.TWO_PI * i / 40, a1 = Mth.TWO_PI * (i + 1) / 40;
					b.addVertex(l, 0, 0, -88).setColor(0.45F, 0.62F, 0.58F, 0.3F * forca);
					b.addVertex(l, Mth.cos(a0) * r, Mth.sin(a0) * r, -88).setColor(0.3F, 0.5F, 0.5F, 0F);
					b.addVertex(l, Mth.cos(a1) * r, Mth.sin(a1) * r, -88).setColor(0.3F, 0.5F, 0.5F, 0F);
				}
			BufferUploader.drawWithShader(b.buildOrThrow());
			RenderSystem.defaultBlendFunc();
			RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
			RenderSystem.setShaderTexture(0, SeteAlem.id("textures/lua.png"));
			b = Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
			float t = Mth.lerp(Mth.clamp((n[4] - 50) / 50, 0, 1), 11, 7);                          // la, a lua e maior
			for (int[] q : new int[][] { { -1, -1 }, { 1, -1 }, { 1, 1 }, { -1, 1 } })
				b.addVertex(l, q[0] * t, q[1] * t, -87).setUv((q[0] + 1) / 2F, (1 - q[1]) / 2F).setColor(0.92F, 1, 0.93F, 0.85F * forca);
			BufferUploader.drawWithShader(b.buildOrThrow());
		}
		RenderSystem.disableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.enableCull();
		RenderSystem.depthMask(true);
	}
}
