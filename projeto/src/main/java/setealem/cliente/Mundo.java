package setealem.cliente;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import setealem.Aparelho;
import setealem.Cidade;
import setealem.Coisas;
import setealem.Vulto;

/** O que se desenha por cima do mundo: letreiros, clarao dos postes, e o que so a camera ve (marcas nas paredes e os sete de 1987). */
class Mundo {
	private record Luz(BlockPos onde, Direction lado, boolean poste, boolean falha) {
	}

	private static List<Luz> luzes = new ArrayList<>();

	static void tique(Minecraft mc) {
		if (mc.player.tickCount % 15 != 0)
			return;
		List<Luz> l = new ArrayList<>();
		BlockPos c = mc.player.blockPosition(), q;
		for (int x = -44; x <= 44; x++)
			for (int z = -44; z <= 44; z++)
				for (int y = Cidade.G + 2; y <= Cidade.G + 5; y++) {
					var b = mc.level.getBlockState(q = new BlockPos(c.getX() + x, y, c.getZ() + z));
					if ((b.is(Coisas.POSTE_LUZ) || b.is(Coisas.LUMINARIA) || b.is(Coisas.LAMPADA)) && b.getValue(Aparelho.N) > 0)
						l.add(new Luz(q, b.getValue(Aparelho.LADO), b.is(Coisas.POSTE_LUZ), b.getValue(Aparelho.N) == 2));
				}
		luzes = l;
	}

	/** o passageiro escondido numero i esta na foto? (perto, na frente e sem parede no meio) */
	static boolean enquadra(int i) {
		Minecraft mc = Minecraft.getInstance();
		var a = Cidade.SETE[i];
		Vec3 o = new Vec3(a.x(), a.y() + 1.4, a.z()), de = mc.player.getEyePosition(), d = o.subtract(de);
		return d.length() < 24 && d.normalize().dot(mc.player.getViewVector(1)) > 0.9 && mc.level.clip(new ClipContext(de, o, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, mc.player)).getType() == HitResult.Type.MISS;
	}

	static boolean enquadra(Cidade.Escrito e) {
		Minecraft mc = Minecraft.getInstance();
		Vec3 d = new Vec3(e.x(), e.y(), e.z()).subtract(mc.player.getEyePosition());
		return d.length() < 16 && d.normalize().dot(mc.player.getViewVector(1)) > (e.chave().endsWith("parede") ? 0.78 : 0.88);
	}

	private static final net.minecraft.resources.ResourceLocation CHAPA = setealem.SeteAlem.id("textures/entity/letreiro.png");

	/** a chapa do letreiro, ja na escala das letras (y para baixo): frente e quatro lados */
	private static void chapa(com.mojang.blaze3d.vertex.VertexConsumer v, PoseStack.Pose p, float x, float y, int luz, int cor, float fundo) {
		float z = -0.6F, t = z - fundo;
		float[][] q = { { -x, -y, z, 0, 0, -x, y, z, 0, 1, x, y, z, 1, 1, x, -y, z, 1, 0, 0, 0, 1 }, { -x, -y, t, 0, 0, -x, -y, z, 0, 0.06F, x, -y, z, 1, 0.06F, x, -y, t, 1, 0, 0, -1, 0 }, { -x, y, t, 0, 1, -x, y, z, 0, 0.94F, x, y, z, 1, 0.94F, x, y, t, 1, 1, 0, 1, 0 }, { -x, -y, t, 0, 0, -x, -y, z, 0.03F, 0, -x, y, z, 0.03F, 1, -x, y, t, 0, 1, -1, 0, 0 },
				{ x, -y, t, 1, 0, x, -y, z, 0.97F, 0, x, y, z, 0.97F, 1, x, y, t, 1, 1, 1, 0, 0 } };
		for (float[] f : q)
			for (int i = 0; i < 20; i += 5)
				v.addVertex(p.pose(), f[i], f[i + 1], f[i + 2]).setColor(cor).setUv(f[i + 3], f[i + 4]).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY).setLight(luz).setNormal(p, f[20], f[21], f[22]);
	}

	static void desenhar(WorldRenderContext c) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !setealem.SeteAlem.aqui(mc.level))
			return;
		float parte = c.tickCounter().getGameTimeDeltaPartialTick(false), t = mc.player.tickCount + parte;
		Vec3 cam = c.camera().getPosition();
		PoseStack p = new PoseStack();
		MultiBufferSource.BufferSource b = mc.renderBuffers().bufferSource();
		boolean lente = Camara.ligada();
		Transito.desenhar(p, b, cam, parte);
		for (Cidade.Escrito e : Cidade.ESCRITOS) {
			if (e.oculto() && !lente || cam.distanceToSqr(e.x(), e.y(), e.z()) > (e.oculto() ? 24 * 24 : 75 * 75))
				continue;
			p.pushPose();
			p.translate(e.x() - cam.x, e.y() - cam.y, e.z() - cam.z);
			p.mulPose(Axis.YP.rotationDegrees(-e.yaw()));
			p.translate(0, 0, e.oculto() ? 0 : 0.12F);
			float k = e.tamanho() * 0.075F * (e.oculto() ? 1 : 1.35F);
			p.scale(k, -k, k);
			boolean aceso = !e.oculto() && !e.chave().endsWith("igreja") && !e.chave().endsWith("posto") && !e.chave().endsWith("loja") && !e.chave().endsWith("garagem");
			float pisca = Math.floorMod((int) t + e.chave().hashCode(), 131) < 6 ? 0.25F : 1;
			int luz = aceso && pisca == 1 || e.oculto() ? LightTexture.FULL_BRIGHT : LevelRenderer.getLightColor(mc.level, BlockPos.containing(e.x(), e.y(), e.z()));
			String[] linhas = I18n.get(e.chave().replace(".", ".setealem.")).split("\\|");
			Font f = mc.font;
			if (!e.oculto() && !e.chave().endsWith("igreja")) {
				float larg = 0;
				for (String s : linhas)
					larg = Math.max(larg, f.width(Tela.letra(s, "leito")));
				chapa(b.getBuffer(RenderType.entityCutoutNoCull(CHAPA)), p.last(), larg / 2 + 5, linhas.length * 5.5F + 3.5F, LevelRenderer.getLightColor(mc.level, BlockPos.containing(e.x(), e.y(), e.z())), aceso && pisca == 1 ? 0xFFB8C0BC : 0xFFFFFFFF, 0.16F / k);
			}
			for (int i = 0; i < linhas.length; i++) {
				var l = Tela.letra(linhas[i], e.oculto() ? "maquina" : "leito");
				f.drawInBatch(l, -f.width(l) / 2F, -4 - (linhas.length - 1) * 5 + i * 11, 0xFF000000 | e.cor(), false, p.last().pose(), b, Font.DisplayMode.POLYGON_OFFSET, 0, luz);
			}
			p.popPose();
		}
		if (lente)
			for (int i = 0; i < 7; i++) {
				var a = Cidade.SETE[i];
				if ((Tela.fotos >> i & 1) != 0 || cam.distanceToSqr(a.x(), a.y(), a.z()) > 30 * 30)
					continue;
				Modelo m = Modelo.de(a.modelo());
				float[] j = new float[10];
				j[Vulto.PARADO] = 1;
				Vec3 d = cam.subtract(a.x(), a.y() + 1.5, a.z());
				float olha = Mth.clamp(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90 - a.yaw()), -95, 95);
				Desenhos.posar(m, a.modelo(), j, 0, t, olha, 0, false);
				p.pushPose();
				p.translate(a.x() - cam.x, a.y() - cam.y, a.z() - cam.z);
				p.mulPose(Axis.YP.rotationDegrees(180 - a.yaw()));
				float some = 0.75F + 0.2F * Mth.sin(t * 0.8F) * Mth.sin(t * 0.23F);
				m.desenhar(p.last(), b, g -> new int[] { LightTexture.pack(11, 11), 0xFFB9D8CC }, some);
				p.popPose();
			}
		b.endBatch();
		var v = b.getBuffer(RenderType.lightning());
		for (Luz l : luzes) {
			double x = l.onde.getX() + 0.5 - cam.x, y = l.onde.getY() - cam.y, z = l.onde.getZ() + 0.5 - cam.z;
			float f = l.falha && Mth.sin(t * 0.9F + l.onde.getX()) + Mth.sin(t * 2.3F) < 0.3F ? 0.15F : 1, longe = (float) Math.sqrt(x * x + y * y + z * z);
			f *= Mth.clamp((46 - longe) / 14, 0, 1) * Mth.clamp(longe / 3, 0.25F, 1);
			p.pushPose();
			p.translate(x, y, z);
			var k = p.last().pose();
			if (l.poste) {
				Desenhos.feixe(v, k, new Vector3f(0, 0.35F, 0), new Vector3f(0, -4, 0), 0.22F, 2.3F, 1, 0.82F, 0.5F, 0.1F * f);
				Desenhos.brilho(v, k, new Vector3f(0, 0.4F, 0), 1.7F, 1, 0.8F, 0.5F, 0.3F * f, true);
			} else
				Desenhos.brilho(v, k, new Vector3f(0, 0.8F, 0), 0.9F, 0.8F, 1, 0.86F, 0.16F * f, true);
			p.popPose();
		}
		b.endBatch();
	}
}
