package setealem.cliente;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.logging.LogUtils;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import setealem.Cidade;
import setealem.Onibus;
import setealem.Vulto;
import setealem.Rede;

/**
 * So para testar (.\gradle.ps1 runFotos): abre o jogo numa janela escondida e sem som e obedece a run_fotos/roteiro.txt, linha por linha.
 * A primeira linha pode ser "novo" (apaga o mundo de teste). Ordens: cmd, espera, foto, filme, olha, vai, tecla, usa, alvo, quem, ate, botao, fim.
 */
public class Fotografo implements ClientModInitializer {
	private static final Logger LOG = LogUtils.getLogger();
	private static final Path ROTEIRO = Path.of("roteiro.txt"), SAIDA = Path.of("fotos");
	private static int lidas, espera, falta, passo, conta, limite, mirando, acabou, voltas, saiu;
	private static boolean escondida, aberto;
	private static String foto, filme, ate;
	private static Vec3 mira;
	/** andando de verdade, com as teclas: atras do cachorro (segue), ate um ponto (anda) ou no barco (leme) */
	private static String rumo, rumoFim;
	private static Vec3 destino, onde;
	private static double chega;
	private static int parado;

	@Override
	public void onInitializeClient() {
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			try {
				tique(mc);
			} catch (IOException e) {
				throw new IllegalStateException(e);
			}
		});
	}

	/** errou uma vez, para: o resto so repetiria o erro */
	private static void falhou(Minecraft mc, String o, Object... q) {
		LOG.error("FALHOU: " + o, q);
		acabou = 3;
		foto = "falhou";
	}

	private static void tique(Minecraft mc) throws IOException {
		if (acabou > 0 && --acabou == 0)
			mc.stop();
		if (acabou > 0 && foto == null)
			return;
		if (!escondida) {
			escondida = true;
			GLFW.glfwSetWindowTitle(mc.getWindow().getWindow(), "Sete Alem: teste automatico (fecha sozinho)");
			GLFW.glfwHideWindow(mc.getWindow().getWindow());
			mc.options.pauseOnLostFocus = false;
		}
		if (foto != null) {
			Files.createDirectories(SAIDA);
			try (NativeImage n = Screenshot.takeScreenshot(mc.getMainRenderTarget())) {
				n.writeToFile(SAIDA.resolve(foto + ".png"));
			}
			foto = null;
		}
		List<String> l = Files.readAllLines(ROTEIRO);
		if (!aberto) {
			if (!(mc.screen instanceof TitleScreen) || mc.getOverlay() != null)
				return;
			if (l.get(0).equals("novo")) {
				Path m = Path.of("saves/sete_alem");
				if (Files.exists(m))
					try (var a = Files.walk(m)) {
						a.sorted(Comparator.reverseOrder()).forEach(p -> p.toFile().delete());
					}
			}
			if (++espera == 20)
				foto = "menu";
			if (espera < 25)
				return;
			espera = 0;
			aberto = true;
			Entrada.abrir(mc);
			return;
		}
		if (saiu > 0) {                                                                // "sair": salvar e voltar ao menu, como no botao da pausa
			if (++saiu == 30)
				foto = "de_volta";
			if (saiu > 60 && saiu <= 90 && saiu % 3 == 0)
				foto = "treme" + saiu;
			if (saiu % 100 == 0)
				motor(mc);
			if (saiu == 650)
				mc.stop();
			return;
		}
		if (mc.player == null || mc.level == null) {
			if (++limite % 600 == 0)
				LOG.info("PARADO na tela {}", mc.screen);
			if (limite > 700 && mc.screen instanceof Inicio)                                  // a historia acabou e voltou ao menu
				mc.stop();
			return;
		}
		if (mira != null) {                                                            // vira a cabeca, espera um instante e clica de verdade
			olhar(mc, mira);
			if (--mirando == 0) {
				LOG.info("CLICA em {}", mc.hitResult == null ? null : mc.hitResult.getType() == HitResult.Type.BLOCK ? ((net.minecraft.world.phys.BlockHitResult) mc.hitResult).getBlockPos() : mc.hitResult.getLocation());
				KeyMapping.click(mc.options.keyUse.getDefaultKey());
				mira = null;
				espera = 6;
			}
			return;
		}
		if (filme != null) {
			if (conta % passo == 0)
				foto = filme + "_" + String.format("%03d", conta);
			if (++conta >= falta)
				filme = null;
			return;
		}
		if (rumo != null) {
			rumar(mc);
			return;
		}
		if (ate != null) {
			if (!Tela.etapa().equals(ate)) {
				if (--limite > 0)
					return;
				falhou(mc, "esperava a etapa {} e esta em {}", ate, Tela.etapa());
			} else
				LOG.info("CHEGOU em {}", ate);
			ate = null;
		}
		if (espera > 0) {
			espera--;
			return;
		}
		while (lidas < l.size() && espera == 0 && filme == null && foto == null && mira == null && ate == null && rumo == null)
			faz(mc, l2.isEmpty() ? l.get(lidas++).trim() : l2.poll());
	}

	private static void solta(Minecraft mc) {
		for (String k : List.of("forward", "left", "right", "jump"))
			tecla(mc, k).setDown(false);
		rumo = null;
	}

	private static void rumar(Minecraft mc) {
		if (Tela.etapa().equals(rumoFim)) {
			LOG.info("CHEGOU em {}", rumoFim);
			solta(mc);
			return;
		}
		if (--limite < 0) {
			String q = rumo;
			solta(mc);
			falhou(mc, "{} nao chegou em {} (etapa {}), parou em {}", q, rumoFim == null ? destino : rumoFim, Tela.etapa(), mc.player.position());
			return;
		}
		Vec3 eu = mc.player.position();
		double d = Math.hypot(destino.x - eu.x, destino.z - eu.z);
		if (!rumo.equals("segue") && d < chega) {
			LOG.info("CHEGOU ao ponto {}", destino);
			solta(mc);
			return;
		}
		boolean anda = d > (rumo.equals("segue") ? 2.6 : chega);
		mc.player.setYRot((float) Math.toDegrees(Math.atan2(destino.z - eu.z, destino.x - eu.x)) - 90);
		mc.player.setXRot(12);
		tecla(mc, "forward").setDown(anda);
		tecla(mc, "jump").setDown(anda && mc.player.horizontalCollision);
		parado = anda && onde != null && onde.subtract(eu).horizontalDistance() < 0.03 ? parado + 1 : 0;
		onde = eu;
		if (parado > 50) {
			LOG.info("EMPACOU em {} indo para {}", eu, destino);
			ir(mc, destino);
			parado = 0;
		}
	}

	private static void olhar(Minecraft mc, Vec3 v) {
		Vec3 d = v.subtract(mc.player.getEyePosition());
		mc.player.setYRot((float) Math.toDegrees(Math.atan2(d.z, d.x)) - 90);
		mc.player.setXRot((float) -Math.toDegrees(Math.atan2(d.y, d.horizontalDistance())));
	}

	private static void ir(Minecraft mc, Vec3 v) {
		mc.player.connection.sendCommand(String.format(Locale.ROOT, "tp @s %.2f %.2f %.2f", v.x, v.y, v.z));
	}

	/** acha um lugar de pe, perto, de onde da para ver e alcancar o alvo; se nao houver, o jogador tambem nao teria */
	private static int calma;

	/** a conversa ainda nao acabou: tenta de novo daqui a pouco */
	private static boolean cedo(boolean sim) {
		if (!sim || ++calma > 160) {
			calma = 0;
			return false;
		}
		lidas--;
		espera = 5;
		return true;
	}

	/** de cada letreiro e placa saem linhas ate quem estaria lendo; bloco no caminho = ninguem le */
	private static void placas(Minecraft mc) {
		var srv = mc.getSingleplayerServer();
		srv.execute(() -> {
			var m = srv.overworld();
			var quem = srv.getPlayerList().getPlayers().get(0);
			for (Cidade.Escrito e : Cidade.ESCRITOS)
				ver(m, quem, (e.oculto() ? "marca " : "letreiro ") + e.chave(), new Vec3(e.x(), e.y(), e.z()), e.yaw(), e.oculto() ? 0.7 : e.tamanho() * 2.2, e.oculto() ? 3 : 9);
			for (Cidade.Placa p : Cidade.PLACAS)
				ver(m, quem, "placa " + m.getBlockState(p.onde()).getBlock().getDescriptionId(), Vec3.atCenterOf(p.onde()).add(Vec3.atLowerCornerOf(p.lado().getNormal()).scale(0.1)), p.lado().toYRot(), 0.4, 3.6);
		});
	}

	private static void ver(net.minecraft.server.level.ServerLevel m, Entity quem, String nome, Vec3 c, float yaw, double meia, double longe) {
		double a = Math.toRadians(yaw);
		Vec3 f = new Vec3(-Math.sin(a), 0, Math.cos(a)), l = new Vec3(Math.cos(a), 0, Math.sin(a));
		int mal = 0, total = 0;
		String em = "";
		for (int i = -2; i <= 2; i++)
			for (double d : new double[] { longe * 0.6, longe }) {
				Vec3 t = c.add(l.scale(meia * i / 2)).add(f.scale(0.14)), o = c.add(f.scale(d));
				o = new Vec3(o.x, c.y > 68 && nome.startsWith("marca") ? 70.6 : 65.6, o.z);
				var h = m.clip(new ClipContext(t, o, ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, quem));
				total++;
				if (h.getType() != HitResult.Type.MISS && !m.getBlockState(h.getBlockPos()).is(net.minecraft.world.level.block.Blocks.LIGHT)) {
					mal++;
					em += " " + m.getBlockState(h.getBlockPos()).getBlock().getDescriptionId() + h.getBlockPos().toShortString();
				}
			}
		LOG.info("{} {} {}/{}{}", mal > 2 ? "FALHOU COBERTO" : "PLACA CHEGOU", nome, mal, total, em);
	}

	private static void alvo(Minecraft mc, int qual) {
		var alvos = Tela.alvos();
		if (cedo(!Tela.pronta() || alvos.size() <= qual))
			return;
		if (alvos.size() <= qual) {
			falhou(mc, "sem alvo {} na etapa {}", qual, Tela.etapa());
			return;
		}
		Rede.Alvo a = alvos.get(qual);
		clicar(mc, a.onde(), a.faz());
	}

	private static final java.util.ArrayDeque<String> l2 = new java.util.ArrayDeque<>();

	private static void clicar(Minecraft mc, BlockPos b, String faz) {
		var forma = mc.level.getBlockState(b).getShape(mc.level, b);
		Vec3 c = forma.isEmpty() ? Vec3.atCenterOf(b) : forma.bounds().getCenter().add(Vec3.atLowerCornerOf(b));
		double piso = b.getY() > 68 ? 69 : 64;
		for (double r = 1.2; r < 3; r += 0.4)
			for (int g = 0; g < 360; g += 30) {
				Vec3 p = new Vec3(c.x + r * Math.cos(Math.toRadians(g)), piso, c.z + r * Math.sin(Math.toRadians(g)));
				if (!mc.level.noBlockCollision(mc.player, new AABB(p.x - 0.3, piso + 0.01, p.z - 0.3, p.x + 0.3, piso + 1.8, p.z + 0.3)))
					continue;
				var h = mc.level.clip(new ClipContext(p.add(0, 1.62, 0), c.add(c.subtract(p.add(0, 1.62, 0)).scale(0.15)), ClipContext.Block.OUTLINE, ClipContext.Fluid.NONE, mc.player));
				if (h.getType() != HitResult.Type.BLOCK || !Cidade.principal(h.getBlockPos()).equals(b))
					continue;
				ir(mc, p);
				mira = c;
				mirando = 8;
				LOG.info("ALVO {} em {}", faz, b);
				return;
			}
		falhou(mc, "nao da para alcancar {} em {}", faz, b);
	}

	private static void faz(Minecraft mc, String o) {
		if (o.isEmpty() || o.startsWith("#") || o.equals("novo"))
			return;
		LOG.info("ROTEIRO {}  [{}]", o, Tela.etapa());
		String[] p = o.split(" ");
		switch (p[0]) {
			case "cmd" -> mc.player.connection.sendCommand(o.substring(4));
			case "espera" -> espera = Integer.parseInt(p[1]);
			case "foto" -> foto = p[1];
			case "filme" -> {                                                          // filme nome tiques passo
				filme = p[1];
				falta = Integer.parseInt(p[2]);
				passo = Integer.parseInt(p[3]);
				conta = 0;
			}
			case "olha" -> {
				mc.player.setYRot(Float.parseFloat(p[1]));
				mc.player.setXRot(Float.parseFloat(p[2]));
			}
			case "vai" -> ir(mc, new Vec3(Double.parseDouble(p[1]), Double.parseDouble(p[2]), Double.parseDouble(p[3])));
			case "segue" -> {                                                          // segue etapa tiques
				rumo = "segue";
				rumoFim = p[1];
				limite = Integer.parseInt(p[2]);
			}
			case "anda", "leme" -> {                                                   // anda x z raio tiques; leme = o mesmo, remando
				rumo = p[0];
				rumoFim = null;
				destino = new Vec3(Double.parseDouble(p[1]), 64, Double.parseDouble(p[2]));
				chega = Double.parseDouble(p[3]);
				limite = Integer.parseInt(p[4]);
			}
			case "tecla" -> tecla(mc, p[1]).setDown(p[2].equals("1"));
			case "usa" -> KeyMapping.click(mc.options.keyUse.getDefaultKey());
			case "alvo" -> alvo(mc, p.length > 1 ? Integer.parseInt(p[1]) : 0);
			case "enquanto" -> {                                                       // enquanto etapa: vai fazendo o que houver para fazer nela
				if (Tela.etapa().equals(p[1])) {
					if (mc.screen instanceof Leitura)
						mc.setScreen(null);
					if (cedo(!Tela.pronta() || Tela.alvos().isEmpty()))
						return;
					if (++voltas > 40)
						falhou(mc, "{} nao acaba", p[1]);
					lidas--;
					alvo(mc, 0);
				}
			}
			case "ate" -> {                                                            // ate etapa tiques: espera a historia chegar la
				ate = p[1];
				limite = Integer.parseInt(p[2]) + 700;                                    // o objetivo espera a conversa acabar
			}
			case "botao" -> mc.screen.children().stream().filter(Button.class::isInstance).findFirst().ifPresent(b -> ((Button) b).onPress());
			case "placas" -> placas(mc);
			case "diante" -> {                                                         // diante n: fica na frente do letreiro n
				int n = Integer.parseInt(p[1]);
				var e = Cidade.ESCRITOS[Math.min(n, Cidade.ESCRITOS.length - 1)];
				var q = n >= 100 ? Cidade.PLACAS[n - 100] : null;
				Vec3 c = q != null ? Vec3.atCenterOf(q.onde()) : new Vec3(e.x(), e.y(), e.z());
				double a = Math.toRadians(q != null ? q.lado().toYRot() : e.yaw()), d = q != null ? 2.4 : e.oculto() ? 3 : 8;
				Vec3 v = new Vec3(c.x - Math.sin(a) * d, c.y > 68 && e.oculto() && q == null && !e.chave().endsWith("cinema") ? 69 : 64, c.z + Math.cos(a) * d);
				ir(mc, v);
				Vec3 w = c.subtract(v.add(0, 1.62, 0));
				mc.player.setYRot((float) Math.toDegrees(Math.atan2(w.z, w.x)) - 90);
				mc.player.setXRot((float) -Math.toDegrees(Math.atan2(w.y, w.horizontalDistance())));
			}
			case "pega" -> {                                                           // pega n: anda ate a pilha n e clica nela, como quem joga
				BlockPos b = Cidade.PILHAS[Integer.parseInt(p[1])];
				if (p.length == 2) {
					ir(mc, Vec3.atBottomCenterOf(b).add(0, 3, 0));
					l2.add("pega " + p[1] + " 1");
					espera = 30;
				} else if (p[2].equals("1")) {
					if (!mc.level.getBlockState(b).is(setealem.Coisas.PILHA))
						falhou(mc, "sem pilha {} em {}", p[1], b);
					clicar(mc, b, "pilha");
					l2.add("pega " + p[1] + " 2");
				} else if (mc.level.getBlockState(b).is(setealem.Coisas.PILHA))
					falhou(mc, "a pilha {} nao saiu", p[1]);
				else
					LOG.info("CHEGOU pilha {} pega", p[1]);
			}
			case "clicabloco" -> clicar(mc, new BlockPos(Integer.parseInt(p[1]), Integer.parseInt(p[2]), Integer.parseInt(p[3])), "bloco");
			case "onibus" -> {                                                         // clica no onibus
				if (cedo(!Tela.pronta()))
					return;
				for (Entity e : mc.level.entitiesForRendering())
					if (e instanceof Onibus b) {
						mira = b.ponto(1.6, 1.4, -2.5);
						mirando = 8;
						return;
					}
				falhou(mc, "sem onibus");
			}
			case "semonibus" -> {                                                      // tira o onibus: o cenario vazio, para o fundo do menu
				var sv = mc.getSingleplayerServer();
				sv.execute(() -> sv.getAllLevels().forEach(l -> {
					l.getEntities(setealem.Coisas.VULTO, e -> true).forEach(Entity::discard);
					l.getEntities(setealem.Coisas.ONIBUS, e -> true).forEach(Entity::discard);
				}));
			}
			case "camera" -> Camara.trocar();
			case "bate" -> Camara.bater();
			case "celular" -> mc.setScreen(new Celular());
			case "clica" -> mc.screen.mouseClicked(mc.screen.width * Double.parseDouble(p[1]), mc.screen.height * Double.parseDouble(p[2]), 0);
			case "fecha" -> mc.setScreen(null);
			case "aperta" -> {
				int k = Integer.parseInt(p[1]);
				int[] i = { 0 };
				java.util.List.copyOf(mc.screen.children()).forEach(w -> {
					if (w instanceof Button b && i[0]++ == k)
						b.onPress();
				});
			}
			case "susto" -> Susto.dar(p[1]);
			case "freq" -> {
				if (mc.screen instanceof RadioPx r)
					r.freq = RadioPx.ESTACOES[Integer.parseInt(p[1])];
			}
			case "quieto" -> mc.player.connection.sendCommand("gamerule sendCommandFeedback false");
			case "fala" -> LOG.info("ESPERA tela {}", mc.screen);
			case "onde" -> {
				LOG.info("EU {} {} fps {}", mc.player.position(), mc.level.getDayTime(), mc.getFps());
				for (Entity e : mc.level.entitiesForRendering())
					if (e instanceof setealem.Vulto v)
						LOG.info("EU ({} em {} pose {} some {})", v.quem(), v.position(), v.pose(), v.some);
				mc.level.entitiesForRendering().forEach(e -> LOG.info("  {} {}", e.getType(), e.position()));
			}
			case "gui" -> mc.options.hideGui = p[1].equals("0");
			case "pausa" -> mc.pauseGame(false);
			case "motor" -> motor(mc);
			case "sair" -> {
				mc.level.disconnect();
				mc.disconnect();
				mc.setScreen(new TitleScreen());
				saiu = 1;
			}
			case "fim" -> mc.stop();
			default -> falhou(mc, "nao entendi {}", o);
		}
	}

	private static void motor(Minecraft mc) {
		var s = mc.getSoundManager();
		LOG.info("CHEGOU motor: toca {} volume {}, musica do menu {}, tela {}", Sons.motor != null && s.isActive(Sons.motor), Sons.motor == null ? 0 : Sons.motor.getVolume(), mc.getMusicManager().isPlayingMusic(net.minecraft.sounds.Musics.MENU), mc.screen);
	}

	private static KeyMapping tecla(Minecraft mc, String n) {
		for (KeyMapping k : mc.options.keyMappings)
			if (k.getName().endsWith(n))
				return k;
		throw new IllegalArgumentException(n);
	}
}
