package setealem.cliente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import setealem.Cidade;
import setealem.Onibus;
import setealem.Rede;
import setealem.SeteAlem;

/** A camera do celular (R): mostra o que os olhos nao veem. O clique tira a foto, que fica guardada na galeria. */
public class Camara {
	private static boolean ligada;
	private static float abre, abreAntes;
	private static int clarao = 100, mostra = 100;
	private static boolean tirar;
	/** as fotos tiradas, da mais nova para a mais velha */
	static final List<ResourceLocation> FOTOS = new ArrayList<>();
	private static int numero;
	private static final int L = 320, A = 180;

	static boolean ligada() {
		return ligada;
	}

	public static boolean semMao() {
		Minecraft mc = Minecraft.getInstance();
		return SeteAlem.aqui(mc.level) && (ligada || Filme.ligado() || Susto.dando() || mc.player != null && mc.player.getVehicle() instanceof Onibus);
	}

	public static double lente(double f, float parte) {
		float a = Mth.lerp(parte, abreAntes, abre);
		return f * (1 - 0.3 * a);
	}

	static void desligar() {
		if (ligada)
			trocar();
	}

	static void trocar() {
		Minecraft mc = Minecraft.getInstance();
		ligada = !ligada;
		Sons.tocar("clique", 0.4F, ligada ? 1.5F : 1.2F);
		if (mc.player == null)
			return;
		if (ligada)
			mc.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 1000000, 0, false, false, false));
		else
			mc.player.removeEffect(MobEffects.NIGHT_VISION);
	}

	/** antes do jogo ler as teclas: com a camera ligada, o clique e da camera */
	static void antes(Minecraft mc) {
		if (!ligada)
			return;
		boolean foto = false;
		while (mc.options.keyAttack.consumeClick())
			foto = true;
		if (foto && clarao > 14 && mc.screen == null)
			bater();
	}

	static void bater() {
		tirar = true;
		Minecraft mc = Minecraft.getInstance();
		Sons.tocar("camera", 0.9F, 1);
		for (int i = 0; i < 7; i++)
			if ((Tela.fotos >> i & 1) == 0 && Mundo.enquadra(i))
				ClientPlayNetworking.send(new Rede.Pedido("foto:" + i));
		for (Cidade.Escrito e : Cidade.ESCRITOS)
			if (e.oculto() && Mundo.enquadra(e))
				ClientPlayNetworking.send(new Rede.Pedido("marca:" + e.chave().substring(6)));
		ClientPlayNetworking.send(new Rede.Pedido("flash"));
		mc.player.swinging = false;
	}

	static void tique(Minecraft mc) {
		clarao++;
		mostra++;
		abreAntes = abre;
		abre = Mth.approach(abre, ligada ? 1 : 0, 0.2F);
	}

	/** o mundo ja esta desenhado e a tela por cima ainda nao: e a hora da foto */
	static void fimDoMundo() {
		if (!tirar)
			return;
		tirar = false;
		clarao = 0;
		mostra = 0;
		Minecraft mc = Minecraft.getInstance();
		try (NativeImage n = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
			int w = n.getWidth(), h = Math.min(n.getHeight(), w * A / L), y = (n.getHeight() - h) / 2;
			NativeImage p = new NativeImage(L, A, false);
			n.resizeSubRectTo(0, y, w, h, p);
			guardar(p);
			Path d = pasta();
			Files.createDirectories(d);
			p.writeToFile(d.resolve(String.format("%04d.png", numero)));
		} catch (IOException e) {
			LogUtils.getLogger().warn("a foto nao foi guardada", e);
		}
	}

	private static Path pasta() {
		return Minecraft.getInstance().gameDirectory.toPath().resolve("saves").resolve(Entrada.PASTA).resolve("fotos");
	}

	private static void guardar(NativeImage p) {
		ResourceLocation l = SeteAlem.id("foto/" + ++numero);
		Minecraft.getInstance().getTextureManager().register(l, new DynamicTexture(p));
		FOTOS.add(0, l);
		if (FOTOS.size() > 12)
			Minecraft.getInstance().getTextureManager().release(FOTOS.remove(FOTOS.size() - 1));
	}

	/** entrou no mundo: as ultimas fotos voltam para a galeria */
	static void carregar() {
		ligada = false;
		abre = 0;
		FOTOS.forEach(Minecraft.getInstance().getTextureManager()::release);
		FOTOS.clear();
		numero = 0;
		if (!Files.isDirectory(pasta()))
			return;
		try (var s = Files.list(pasta())) {
			List<Path> l = s.filter(f -> f.toString().endsWith(".png")).sorted().toList();
			int pula = Math.max(0, l.size() - 12);
			numero = l.isEmpty() ? 0 : Integer.parseInt(l.get(l.size() - 1).getFileName().toString().substring(0, 4)) - (l.size() - pula);
			for (Path f : l.subList(pula, l.size()))
				try (var e = Files.newInputStream(f)) {
					guardar(NativeImage.read(e));
				}
		} catch (IOException | NumberFormatException e) {
			LogUtils.getLogger().warn("nao deu para ler as fotos", e);
		}
	}

	static void desenhar(GuiGraphics g, Font f, int w, int h, float parte, int tempo) {
		float a = Mth.lerp(parte, abreAntes, abre);
		if (a > 0) {
			int b = (int) (h * 0.085F * a), l = (int) (w * 0.06F * a);
			g.fill(0, 0, w, h, (int) (38 * a) << 24 | 0x3FB98A);
			for (int y = tempo * 2 % 6; y < h; y += 6)
				g.fill(0, y, w, y + 1, (int) (16 * a) << 24);
			for (int i = 0; i < 90 * a; i++) {                                                   // chuvisco, mais forte perto deles
				int x = (int) (Math.floorMod(i * 7919L + tempo * 104729L, w)), y = (int) (Math.floorMod(i * 6151L + tempo * 75403L, h));
				if (i < 18 + 72 * Sons.chiado)
					g.fill(x, y, x + 1 + i % 3 * (int) (1 + 7 * Sons.chiado), y + 1, 0x30D8FFE8);
			}
			g.fill(0, 0, w, b, 0xF0060808);
			g.fill(0, h - b, w, h, 0xF0060808);
			g.fill(0, 0, l, h, 0xF0060808);
			g.fill(w - l, 0, w, h, 0xF0060808);
			boolean achou = false;
			for (int i = 0; i < 7; i++)
				achou |= (Tela.fotos >> i & 1) == 0 && Mundo.enquadra(i);
			for (Cidade.Escrito e : Cidade.ESCRITOS)
				achou |= e.oculto() && Mundo.enquadra(e);
			int c = achou ? 0xFFE2483A : 0xB0CFE8DC, k = achou ? 34 : 44, x = w / 2, y = h / 2;
			for (int sx = -1; sx <= 1; sx += 2)
				for (int sy = -1; sy <= 1; sy += 2) {
					g.fill(Math.min(x + sx * k, x + sx * (k - 12)), y + sy * k * 2 / 3, Math.max(x + sx * k, x + sx * (k - 12)), y + sy * k * 2 / 3 + 1, c);
					g.fill(x + sx * k, Math.min(y + sy * k * 2 / 3, y + sy * (k * 2 / 3 - 10)), x + sx * k + 1, Math.max(y + sy * k * 2 / 3, y + sy * (k * 2 / 3 - 10)), c);
				}
			if (tempo % 20 < 12)
				g.fill(l + 8, b + 9, l + 13, b + 14, 0xFFE2483A);
			g.drawString(f, Tela.letra("23:47", "leito"), l + 18, b + 6, 0xFFE8F4EE);
			var t = Tela.letra(I18n.get("tela.setealem.camera"), "leito");
			g.drawString(f, t, w / 2 - f.width(t) / 2, h - b + (b - 9) / 2, 0xFFB8CCC4);
		}
		if (clarao < 9) {
			float q = 1 - (clarao + parte) / 9;
			g.fill(0, 0, w, h, (int) (235 * q * q) << 24 | 0xFFFFFF);
		}
		if (mostra < 62 && !FOTOS.isEmpty()) {                                                  // a foto que saiu, num canto
			float q = Math.min(1, Math.min((mostra + parte) / 8, (62 - mostra - parte) / 8));
			int lf = Math.min(150, w / 4), af = lf * A / L, x = w - lf - 16, y = (int) (h - (af + 34) * q);
			g.pose().pushPose();
			g.pose().translate(x + lf / 2F, y + af / 2F, 50);
			g.pose().mulPose(com.mojang.math.Axis.ZP.rotationDegrees(3));
			g.fill(-lf / 2 - 5, -af / 2 - 5, lf / 2 + 5, af / 2 + 16, 0xFFE6E2D6);
			g.blit(FOTOS.get(0), -lf / 2, -af / 2, lf, af, 0, 0, L, A, L, A);
			g.pose().popPose();
		}
	}
}
