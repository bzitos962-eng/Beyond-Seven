package setealem.cliente;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import setealem.Cidade;
import setealem.Coisas;
import setealem.Onibus;
import setealem.Vulto;

/** Tudo o que toca sem parar: o ambiente de cada lugar se mistura aos poucos, e nada corta. */
class Sons {
	/** um som que da a volta e muda de volume devagar */
	private static class Laco extends AbstractTickableSoundInstance {
		float quer;

		Laco(String nome, SoundSource s) {
			super(Coisas.som(nome), s, SoundInstance.createUnseededRandom());
			looping = true;
			delay = 0;
			volume = 0.001F;
			relative = true;
			attenuation = Attenuation.NONE;
		}

		float getVolumeAgora() {
			return volume;
		}

		@Override
		public boolean canStartSilent() {
			return true;
		}

		@Override
		public void tick() {
			volume += Mth.clamp(quer - volume, -0.02F, 0.02F);
			if (volume < 0.001F)
				volume = 0.001F;
			if (Minecraft.getInstance().level == null)
				stop();
		}
	}

	/** o motor do onibus parado na tela inicial, baixinho; some devagar quando a historia abre */
	static class Motor extends Laco {
		Motor() {
			super("motor", SoundSource.AMBIENT);
		}

		@Override
		public void tick() {
			boolean menu = Minecraft.getInstance().level == null;
			volume = Mth.clamp(volume + (menu ? 0.006F : -0.012F), 0.001F, 0.2F);
			if (!menu && volume <= 0.001F)
				stop();
		}
	}

	static Motor motor;

	static void menu(Minecraft mc) {
		if (mc.level == null && mc.getOverlay() == null && mc.screen instanceof Inicio && (motor == null || !mc.getSoundManager().isActive(motor)))
			mc.getSoundManager().play(motor = new Motor());
	}

	private static final Map<String, Laco> LACOS = new HashMap<>();
	private static final Map<String, Float> QUER = new HashMap<>();
	static int perigo;
	/** o radio do celular chia: perto de quem a camera ve */
	static float chiado;
	private static double perto = 99;

	static void zerar() {
		LACOS.clear();
		perigo = 0;
	}

	/** distancia ate a criatura mais proxima */
	static double perto() {
		return perto;
	}

	static void tocar(String o) {
		String[] p = o.split(";");
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Coisas.som(p[0]), Float.parseFloat(p[2]), Float.parseFloat(p[1])));
	}

	static void tocar(String nome, float volume, float tom) {
		Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(Coisas.som(nome), tom, volume));
	}

	private static void quer(String n, double v) {
		QUER.merge(n, (float) v, Math::max);
	}

	static void tique(Minecraft mc) {
		QUER.clear();
		Vec3 q = mc.player.position();
		String l = Cidade.lugar(q), e = Tela.etapa();
		boolean dentro = !mc.level.canSeeSky(mc.player.blockPosition().above());
		perto = 99;
		Onibus bus = null;
		for (var x : mc.level.entitiesForRendering())
			if (x instanceof Vulto v && !v.isPassenger() && !v.quem().equals("mae"))
				perto = Math.min(perto, v.distanceTo(mc.player));
			else if (x instanceof Onibus o && !o.morto())
				bus = o;
		double abafa = dentro ? 0.35 : 1;
		if (mc.player.getVehicle() instanceof Onibus o) {
			quer("dentro", 0.35 + o.vel());
			quer("escuro", e.equals("viagem") ? 0.3 : 0.1);
			if (o.luz() == Onibus.QUENTE)
				quer("final", 0.6);
		} else
			switch (l) {
				case "rua" -> {
					double t = Mth.clamp((q.z + 120) / 150, 0, 1);
					boolean volta = e.equals("andar") || e.equals("fim");
					quer("grilos", volta ? t * 0.4 : 0.4);
					quer(volta ? "final" : "piano", volta ? 0.15 + t * 0.6 : 0.32);
					if (volta)
						quer("vento", 0.18 * (1 - t));
				}
				case "estrada" -> {
					quer("vento", 0.18 * abafa);
					quer("escuro", 0.35);
				}
				case "posto" -> {
					quer("vento", 0.16 * abafa);
					quer(e.equals("radio") ? "piano" : "sinistro", 0.3);
					if (e.equals("radio"))
						quer("lampada", dentro ? 0.12 : 0);
				}
				case "vila" -> {
					quer("vento", 0.18 * abafa);
					quer("sinistro", 0.35);
				}
				case "lago" -> {
					quer("lago", 0.6);
					quer("vento", 0.13);
					quer("escuro", 0.35);
				}
				case "cidade" -> {
					quer("vento", 0.14 * abafa);
					quer(q.x > 71 && dentro ? "horror" : q.x < -61 && dentro ? "caixinha" : "escuro", q.x < -61 && dentro ? 0.22 : 0.35);
				}
				case "estacao" -> {
					quer("vento", 0.14 * abafa);
					quer("sinistro", 0.35);
				}
				case "floresta" -> {
					quer("vento", 0.22);
					quer("tensao", 0.25);
					quer("horror", 0.2);
				}
				case "garagem" -> {
					quer("tunel", q.z > -331 ? 0.5 : 0.15);
					quer(q.z > -331 ? "escuro" : "caixinha", q.z > -331 ? 0.35 : 0.3);
				}
				default -> quer("vento", 0.14);
			}
		if (perigo > 0) {
			quer("tensao", 0.8);
			quer("coracao", 0.9);
			quer("folego", 0.35);
		} else if (perto < 6)                                                                    // so quando ja esta em cima: antes disso, quem avisa sao os olhos
			quer("coracao", 0.7 * (1 - perto / 6.5));
		boolean fora = !(mc.player.getVehicle() instanceof Onibus);
		if (bus != null && fora && bus.luz() != Onibus.APAGADA) {
			quer("motor", Mth.clamp(1.1 - bus.distanceTo(mc.player) / 60, 0, 1) * (0.6 + bus.vel() * 0.7));
		}
		chiado = 0;
		for (int i = 0; i < 7; i++)
			if (Camara.ligada() && (Tela.fotos >> i & 1) == 0 && !e.equals("viagem")) {               // so a camera chia: andando na rua, silencio
				var a = Cidade.SETE[i];
				chiado = Math.max(chiado, (float) (1 - q.distanceTo(new Vec3(a.x(), a.y(), a.z())) / 17));
			}
		if (perto < 14 && perigo == 0 && Camara.ligada())
			chiado = Math.max(chiado, (float) (1 - perto / 14) * 0.8F);
		if (chiado > 0)
			quer("estatica", chiado * 0.13);
		if (Tela.preta())
			QUER.replaceAll((k, v) -> v * 0.4F);
		var s = mc.getSoundManager();
		QUER.forEach((n, v) -> {
			if (v > 0.01F && (!LACOS.containsKey(n) || !s.isActive(LACOS.get(n)))) {
				Laco a = new Laco(n, n.equals("motor") || n.equals("dentro") || n.equals("vento") || n.equals("grilos") || n.equals("lago") ? SoundSource.AMBIENT : SoundSource.MASTER);
				LACOS.put(n, a);
				s.play(a);
			}
		});
		LACOS.entrySet().removeIf(a -> {
			a.getValue().quer = QUER.getOrDefault(a.getKey(), 0F);
			if (a.getValue().quer == 0 && a.getValue().getVolumeAgora() < 0.003F) {
				s.stop(a.getValue());
				return true;
			}
			return false;
		});
		mc.getMusicManager().nextSongDelay = 9999;                                              // aqui nao toca musica do Minecraft
	}
}
