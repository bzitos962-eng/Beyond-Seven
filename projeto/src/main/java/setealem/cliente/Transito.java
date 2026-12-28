package setealem.cliente;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import setealem.Cidade;
import setealem.Coisas;

/** Os carros: os estacionados (Cidade.CARROS) e os que passam na rua de casa, enquanto o mundo ainda e o normal. */
class Transito {
	private static final int[] CORES = { 0xFFC9CCD0, 0xFF2F4A6E, 0xFF7A2226, 0xFF3C4348, 0xFFD8D2BE, 0xFF35584A };
	private static final float NORMAL = 0.62F;

	private static class Passa {
		int modelo, cor, sentido, buzinou;
		float x, z, zAntes, v = NORMAL, roda, rodaAntes;
		boolean tocou;
	}

	/** o barulho anda junto com o carro */
	private static class Barulho extends AbstractTickableSoundInstance {
		private final Passa c;

		Barulho(Passa c) {
			super(Coisas.som("carro_passa"), SoundSource.AMBIENT, SoundInstance.createUnseededRandom());
			this.c = c;
			volume = 0.8F;
			tick();
		}

		@Override
		public void tick() {
			x = c.x;
			y = Cidade.G + 0.6;
			z = c.z;
			if (!CARROS.contains(c))
				volume = Math.max(0, volume - 0.05F);
		}
	}

	private static final List<Passa> CARROS = new ArrayList<>();
	private static int falta = 60, vez;

	static void tique(Minecraft mc) {
		String e = Tela.etapa();
		boolean rua = e.equals("rua") || e.equals("esperar");
		if (!rua && !e.equals("embarcar")) {
			CARROS.clear();
			falta = 60;
			return;
		}
		Vec3 q = mc.player.position();
		if (rua && --falta < 0) {
			falta = 190 + mc.level.random.nextInt(170);
			Passa c = new Passa();
			c.modelo = vez % 3;
			c.cor = CORES[(vez * 5 + 1) % CORES.length];
			c.sentido = vez++ % 2 == 0 ? 1 : -1;
			c.x = 600 - c.sentido * 2;                                                         // mao direita
			c.z = c.zAntes = c.sentido > 0 ? -75 : 118;
			CARROS.add(c);
		}
		for (Passa c : CARROS) {
			double frente = (q.z - c.z) * c.sentido, lado = Math.abs(q.x - c.x);
			boolean tem = lado < 1.7 && frente > -2.8 && frente < 16;                              // alguem no meio da rua: freia, espera e buzina
			c.v = tem ? Math.max(0, Math.min(c.v, (float) Math.max(0, frente - 4.2) * 0.075F)) : Math.min(NORMAL, c.v + 0.018F);
			if (tem && c.buzinou-- <= 0 && frente < 12) {
				c.buzinou = 70;
				mc.level.playLocalSound(c.x, Cidade.G + 1, c.z, Coisas.som("buzina"), SoundSource.AMBIENT, 1, 0.95F + c.modelo * 0.05F, false);
			}
			c.zAntes = c.z;
			c.rodaAntes = c.roda;
			c.z += c.v * c.sentido;
			c.roda += c.v / 0.385F;
			if (!c.tocou && frente > 0 && frente < NORMAL * 32) {                                   // o ponto mais alto da gravacao cai quando ele passa
				c.tocou = true;
				mc.getSoundManager().play(new Barulho(c));
			}
			if (lado < 1.45 && Math.abs(q.z - c.z) < 2.9 && mc.player.getY() < Cidade.G + 1.6)         // ninguem atravessa a lataria
				mc.player.setPos(c.x + (q.x < c.x ? -1.46 : 1.46), mc.player.getY(), q.z);
		}
		CARROS.removeIf(c -> c.z < -80 || c.z > 122);
	}

	static void desenhar(PoseStack p, MultiBufferSource.BufferSource b, Vec3 cam, float parte) {
		Minecraft mc = Minecraft.getInstance();
		for (Cidade.Carro c : Cidade.CARROS)
			if (cam.distanceToSqr(c.x(), Cidade.G, c.z()) < 110 * 110)
				um(mc, p, b, cam, c.modelo(), CORES[c.cor()], c.x(), c.z(), c.yaw(), 0, false, false);
		for (Passa c : CARROS)
			um(mc, p, b, cam, c.modelo, c.cor, c.x, Mth.lerp(parte, c.zAntes, c.z), c.sentido > 0 ? 0 : 180, Mth.lerp(parte, c.rodaAntes, c.roda), true, c.v < NORMAL * 0.9F);
		if (cam.distanceToSqr(Vec3.atCenterOf(Cidade.ORELHAO)) < 90 * 90) {
			Modelo m = Modelo.de("orelhao");
			BlockPos o = Cidade.ORELHAO;
			m.descansa();
			float t = mc.player.tickCount + parte;
			if (Tela.etapa().equals("telefone") && Tela.pronta() && t % 62 < 34)                     // tocando: o fone treme no gancho
				m.gira("fone", 0, 0, Mth.sin(t * 4.1F) * 2.2F);
			int luz = LevelRenderer.getLightColor(mc.level, o.above());
			p.pushPose();
			p.translate(o.getX() + 0.5 - cam.x, o.getY() - cam.y, o.getZ() + 0.5 - cam.z);
			p.mulPose(Axis.YP.rotationDegrees(-90));                                                // olha para a rua, a leste
			m.desenhar(p.last(), b, g -> new int[] { luz, -1 }, 1);
			p.popPose();
		}
	}

	private static void um(Minecraft mc, PoseStack p, MultiBufferSource.BufferSource b, Vec3 cam, int modelo, int cor, double x, double z, float yaw, float roda, boolean aceso, boolean freia) {
		Modelo m = Modelo.de("carro_" + modelo);
		m.descansa();
		for (String q : new String[] { "roda_fd", "roda_fe", "roda_td", "roda_te" })
			m.gira(q, -roda * Mth.RAD_TO_DEG % 360, 0, 0);
		int bl = 0, sk = 0;                                                                     // a barreira por dentro pode estar escura: vale a luz mais clara em volta
		for (int i = -1; i <= 1; i++) {
			int l = LevelRenderer.getLightColor(mc.level, BlockPos.containing(x + i * 2, Cidade.G + 2, z + i * 2));
			bl = Math.max(bl, LightTexture.block(l));
			sk = Math.max(sk, LightTexture.sky(l));
		}
		int luz = LightTexture.pack(bl, sk), dentro = LightTexture.pack(bl / 2, sk / 2);
		p.pushPose();
		p.translate(x - cam.x, Cidade.G - cam.y, z - cam.z);
		p.mulPose(Axis.YP.rotationDegrees(180 - yaw));
		m.desenhar(p.last(), b, g -> switch (g) {
			case 0 -> new int[] { luz, cor };
			case 1 -> new int[] { dentro, -1 };
			case 2, 3 -> new int[] { aceso ? LightTexture.FULL_BRIGHT : luz, -1 };
			default -> new int[] { luz, -1 };
		}, 1);
		if (aceso) {
			var v = b.getBuffer(RenderType.lightning());
			var k = p.last().pose();
			for (int l = -1; l <= 1; l += 2) {
				Desenhos.feixe(v, k, new Vector3f(l * 0.76F, 0.72F, -2.5F), new Vector3f(l * 1.1F, 0.15F, -15), 0.12F, 2.1F, 1, 0.95F, 0.8F, 0.11F);
				Desenhos.brilho(v, k, new Vector3f(l * 0.76F, 0.72F, -2.72F), 0.6F, 1, 0.95F, 0.8F, 0.55F, false);
				Desenhos.brilho(v, k, new Vector3f(l * 0.8F, 0.82F, 2.72F), freia ? 0.7F : 0.4F, 1, 0.1F, 0.05F, freia ? 0.8F : 0.45F, false);
			}
		}
		p.popPose();
	}
}
