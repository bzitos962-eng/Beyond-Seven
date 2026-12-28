package setealem.cliente;

import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.util.Mth;

/** O filminho do comeco: a historia manda os planos, e a camera sai de quem joga e anda por eles. */
public class Filme {
	/** x y z yaw pitch do comeco e do fim do plano */
	private static float[] plano;
	private static int t, dura, desde;

	/** "x y z yaw pitch x y z yaw pitch tiques", ou "fim" */
	static void plano(String o) {
		if (o.equals("fim")) {
			plano = null;
			desde = 0;
			return;
		}
		String[] p = o.split(" ");
		float[] n = new float[10];
		for (int i = 0; i < 10; i++)
			n[i] = Float.parseFloat(p[i]);
		dura = Integer.parseInt(p[10]);
		plano = n;
		t = 0;
	}

	public static boolean ligado() {
		return plano != null;
	}

	static void tique(Minecraft mc) {
		if (plano == null)
			return;
		if (!Tela.etapa().equals("briga") && !Tela.etapa().equals("fim")) {
			plano("fim");
			return;
		}
		t++;
		desde++;
		boolean pula = desde > 20 && mc.options.keyJump.isDown();
		KeyMapping.releaseAll();                                                                // a camera e do filme: quem joga nao anda
		mc.player.setDeltaMovement(0, mc.player.getDeltaMovement().y, 0);
		if (pula && desde < 100000) {
			desde = 100000;
			Tela.pedir("pula");
		}
	}

	static boolean camera(Camera c, float parte) {
		if (plano == null)
			return false;
		float q = Mth.clamp((t + parte) / dura, 0, 1), a = t + parte;
		q = q * q * (3 - 2 * q);
		c.setRotation(Mth.rotLerp(q, plano[3], plano[8]) + Mth.sin(a * 0.043F) * 0.35F, Mth.lerp(q, plano[4], plano[9]) + Mth.sin(a * 0.061F) * 0.28F);       // camera na mao, quase parada
		c.setPosition(new net.minecraft.world.phys.Vec3(Mth.lerp(q, plano[0], plano[5]), Mth.lerp(q, plano[1], plano[6]), Mth.lerp(q, plano[2], plano[7])));
		return true;
	}

	/** as faixas pretas de cinema */
	static void desenhar(GuiGraphics g, int w, int h) {
		int f = h / 9;
		g.fill(0, 0, w, f, 0xFF000000);
		g.fill(0, h - f, w, h, 0xFF000000);
		if (desde > 40 && desde < 160)
			Tela.texto(g, Minecraft.getInstance().font, Tela.letra(I18n.get("tela.setealem.pular"), "leito").getVisualOrderText(), w - 62, h - f / 2F - 4, 0x7F9890, Math.min(1, Math.min((desde - 40) / 12F, (160 - desde) / 12F)));
	}
}
