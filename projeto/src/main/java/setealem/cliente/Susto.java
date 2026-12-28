package setealem.cliente;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import setealem.Onibus;
import setealem.Vulto;

/** O susto: a criatura pula na cara de quem joga. Tambem guarda o tremor da camera. */
public class Susto {
	private static String quem;
	private static int t = 1000;
	private static final int DURA = 30;
	private static float tremor;

	static void dar(String o) {
		quem = o;
		t = 0;
		tremor = 30;
		Camara.desligar();
		if (Minecraft.getInstance().screen != null)
			Minecraft.getInstance().setScreen(null);
		String b = switch (o) {
			case "observador", "afogado", "sem_rosto" -> o;
			default -> "passageiro";
		};
		Sons.tocar("berro_" + b, 1, 1);                                                         // duas vezes, uma mais grave: enche o som sem estourar
		Sons.tocar("berro_" + b, 1, 0.79F);
		Sons.tocar("pancada", 1, 0.8F);
	}

	static void tremer(float n) {
		tremor = Math.max(tremor, n);
	}

	static boolean dando() {
		return t < DURA;
	}

	static void tique() {
		t++;
		tremor = tremor < 0.05F ? 0 : tremor * 0.87F;
	}

	public static double lente(double f, float parte) {
		return dando() ? f - 34 * Math.min(1, (t + parte) / 2) : f;
	}

	public static void camera(Camera c, Entity e, float parte) {
		if (!setealem.SeteAlem.aqui(Minecraft.getInstance().level))
			return;
		Filme.camera(c, parte);
		float x = 0, y = 0, a = (e.tickCount + parte);
		if (tremor > 0) {
			x += Mth.sin(a * 5.3F) * tremor * 0.32F + Mth.sin(a * 9.1F) * tremor * 0.16F;
			y += Mth.cos(a * 6.1F) * tremor * 0.32F + Mth.sin(a * 8.3F) * tremor * 0.16F;
		}
		if (e.getVehicle() instanceof Onibus o && o.vel() > 0.02F) {                             // o balanco da estrada
			x += Mth.sin(a * 0.41F) * 0.16F + Mth.sin(a * 1.13F) * 0.09F;
			y += Mth.sin(a * 0.23F) * 0.14F;
		}
		if (x != 0 || y != 0)
			c.setRotation(c.getYRot() + y, c.getXRot() + x);
	}

	static void desenhar(GuiGraphics g, int w, int h, float parte) {
		if (!dando() || quem == null)
			return;
		// sem aviso: ja na cara, no talo. Tres cortes (o rosto, os olhos, a boca) e o bote que atravessa a tela
		float a = t + parte;
		if (t == 17 || t >= DURA - 2) {
			g.fill(0, 0, w, h, 2000, 0xFF000000);
			return;
		}
		int corte = t < 8 ? 0 : t < 13 ? 1 : t < 17 ? 2 : 3;
		float c0 = a - new float[] { 0, 8, 13, 18 }[corte], bate = 1 - (float) Math.exp(-c0 * 1.5F);
		boolean alto = quem.equals("observador"), clarao = t == 0;
		int topo = clarao ? 0xFFE9EFE9 : t % 6 < 2 ? 0xFF4A0206 : 0xFF080203;
		g.fillGradient(0, 0, w, h, topo, clarao ? topo : 0xFF020001);
		g.flush();
		Modelo m = Modelo.de(quem);
		float[] j = new float[10];
		j[alto || quem.equals("sem_rosto") ? Vulto.ABERTO : Vulto.ENCARA] = 1;
		float abre = corte == 3 ? 1.15F : Math.min(1, 0.45F + a / 9), solta = Mth.sin(a * 6.1F);
		Desenhos.posar(m, quem, j, 0, a * 3, 0, 0, false);
		m.gira("queixo", (quem.startsWith("motorista") || quem.startsWith("passageiro") ? -42 : -32) * abre + solta * 5, 0, solta * 4);
		m.gira("cabeca", alto ? 0 : 4, Mth.sin(a * 7.3F) * 5, Mth.sin(a * 5.3F) * 9 + (corte == 1 ? 17 : corte == 2 ? -21 : 0));
		m.gira("braco_d", 100, 0, 30);
		m.gira("braco_e", 100, 0, -30);
		var c = m.onde("cabeca");
		float e = h * (alto ? 0.33F : quem.equals("afogado") ? 0.68F : 0.8F) * switch (corte) {
			case 0 -> 1.9F + 2.5F * bate + c0 * 0.07F;
			case 1 -> 6.2F + c0 * 0.28F;
			case 2 -> 4.9F + c0 * 0.34F;
			default -> 2.6F + 2.2F * bate + c0 * c0 * 0.16F;
		};
		float olho = alto ? 0.42F : corte == 1 ? 0.21F : corte == 2 ? 0.09F : 0.15F, treme = h * (0.045F + 0.03F * (1 - bate));
		PoseStack p = g.pose();
		p.pushPose();
		p.translate(w / 2F + Mth.sin(a * 11.7F) * treme, h * 0.5F + Mth.cos(a * 13.9F) * treme, 1500);
		p.mulPose(Axis.ZP.rotationDegrees(Mth.sin(a * 8.1F) * 6));
		p.scale(e, -e, h * 0.3F);
		p.mulPose(Axis.YP.rotationDegrees(180 + (corte == 1 ? 14 : corte == 2 ? -12 : 0)));
		p.mulPose(Axis.XP.rotationDegrees(corte == 2 ? 10 : alto ? -6 : -2));
		p.translate(-c.x, -c.y - olho, -c.z);
		Lighting.setupForEntityInInventory();
		var b = Minecraft.getInstance().renderBuffers().bufferSource();
		int cor = clarao ? 0xFF060404 : t % 6 < 2 ? 0xFFFF8A78 : 0xFFF6F8F2;
		Modelo.frente = true;
		m.desenhar(p.last(), b, k -> new int[] { LightTexture.FULL_BRIGHT, k == 1 && !clarao ? -1 : cor }, 1);
		Modelo.frente = false;
		b.endBatch();
		Lighting.setupFor3DItems();
		p.popPose();
	}
}
