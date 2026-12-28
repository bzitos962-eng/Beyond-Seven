package setealem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

import com.mojang.brigadier.arguments.StringArgumentType;

import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.AttackBlockCallback;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.locale.Language;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import setealem.Rede.Alvo;

/** O motor da historia: o que esta salvo, quem fala, o que da para tocar e o tempo. O que acontece em cada etapa esta em Roteiro. */
public class Historia {
	private record Tarefa(long quando, int vez, Runnable faz) {
	}

	/** a tela diz se aquele bloco e um alvo (so para o braco nao balancar a toa) */
	public static Predicate<BlockPos> alvoNaTela = p -> false;
	private static final List<Tarefa> DEPOIS = new ArrayList<>();
	static long agora;
	/** ate quando a conversa que ja comecou vai durar */
	private static long fimFala;
	/** muda a cada etapa: o que estava marcado para a etapa velha nao acontece mais */
	private static int vez;
	/** o objetivo ja esta na tela; enquanto se conversa, nada responde */
	static boolean pronta;
	/** quem esta em cena agora */
	static final List<Vulto> ELENCO = new ArrayList<>();
	static Onibus onibus;
	private static Vec3 bom = Vec3.ZERO;
	private static float bomOlha;
	private static long aparicao;
	private static int molhado;

	static Dados dados(MinecraftServer s) {
		return s.overworld().getDataStorage().computeIfAbsent(new SavedData.Factory<>(Dados::new, Dados::ler, null), "setealem");
	}

	static void registrar() {
		ServerLifecycleEvents.SERVER_STARTED.register(Historia::comecou);
		ServerPlayConnectionEvents.JOIN.register((c, r, s) -> {
			if (SeteAlem.aqui(c.player.level()))
				DEPOIS.add(new Tarefa(agora + 5, -1, () -> chegou(c.player)));
		});
		ServerTickEvents.END_SERVER_TICK.register(Historia::tique);
		ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, d, q) -> !SeteAlem.aqui(e.level()));
		AttackBlockCallback.EVENT.register((j, m, h, p, d) -> SeteAlem.aqui(m) && !j.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
		AttackEntityCallback.EVENT.register((j, m, h, e, r) -> SeteAlem.aqui(m) && !j.isCreative() ? InteractionResult.FAIL : InteractionResult.PASS);
		UseBlockCallback.EVENT.register((j, m, h, r) -> {
			if (!SeteAlem.aqui(m) || j.isSpectator() || j.isCreative() && j.isShiftKeyDown())
				return InteractionResult.PASS;
			BlockPos p = r.getBlockPos();
			BlockState b = m.getBlockState(p);
			boolean abre = b.is(Blocks.SPRUCE_DOOR) && Math.abs(p.getX()) < 300;
			if (h != InteractionHand.MAIN_HAND)
				return abre ? InteractionResult.PASS : InteractionResult.FAIL;
			BlockPos q = Cidade.principal(p);
			if (m.isClientSide && !abre && b.getBlock() instanceof DoorBlock && !b.getValue(DoorBlock.OPEN))
				return InteractionResult.SUCCESS;                                                    // sem isto o clique nunca chega ao servidor, e a porta trancada fica muda
			if (m.isClientSide ? alvoNaTela.test(q) : j instanceof ServerPlayer s && usar(s, q))
				return InteractionResult.SUCCESS;
			if (!m.isClientSide && !abre && b.getBlock() instanceof DoorBlock && !b.getValue(DoorBlock.OPEN) && j instanceof ServerPlayer s) {
				som(s, "trancada", 0.6F, 1);
				comentar(s, "trancada");
			}
			return abre || j.isCreative() ? InteractionResult.PASS : InteractionResult.FAIL;
		});
		// para testar: /alem 0 ate /alem 7 comeca aquele capitulo; /alem nome_da_etapa vai direto para ela
		CommandRegistrationCallback.EVENT.register((d, r, a) -> d.register(Commands.literal("alem").then(Commands.argument("qual", StringArgumentType.word())
				.suggests((c, b) -> SharedSuggestionProvider.suggest(Arrays.stream(Etapa.values()).map(Etapa::nome), b)).executes(c -> {
					ServerPlayer j = c.getSource().getPlayerOrException();
					String q = StringArgumentType.getString(c, "qual");
					if (!SeteAlem.aqui(j.level()))
						return 0;
					if (q.equals("fotos")) {
						dados(j.server).fotos = 127;
						contar(j);
						return 1;
					}
					for (Etapa e : Etapa.values())
						if (e.nome().equals(q) || String.valueOf(e.capitulo).equals(q)) {
							Dados x = dados(j.server);
							x.lanterna = e.depoisDe(Etapa.PILHAS);
							x.feitos = 0;
							Rede.avisar(j, "zera:");
							ir(j, e, true);
							return 1;
						}
					return 0;
				}))));
	}

	private static void comecou(MinecraftServer s) {
		DEPOIS.clear();
		ELENCO.clear();
		onibus = null;
		fimFala = 0;
		pronta = false;
		vez++;
		ServerLevel m = s.overworld();
		if (!SeteAlem.aqui(m))
			return;
		GameRules g = m.getGameRules();
		for (var r : List.of(GameRules.RULE_DAYLIGHT, GameRules.RULE_WEATHER_CYCLE, GameRules.RULE_DOMOBSPAWNING, GameRules.RULE_DOINSOMNIA, GameRules.RULE_DO_PATROL_SPAWNING, GameRules.RULE_DO_TRADER_SPAWNING, GameRules.RULE_ANNOUNCE_ADVANCEMENTS))
			g.getRule(r).set(false, s);
		g.getRule(GameRules.RULE_RANDOMTICKING).set(0, s);
		g.getRule(GameRules.RULE_KEEPINVENTORY).set(true, s);
		m.setDefaultSpawnPos(BlockPos.containing(Cidade.CASA_FORA), 90);
		Dados d = dados(s);
		if (d.versao < Cidade.VERSAO) {                                                          // mapa novo: o mundo guardado ganha a obra, e a historia continua de onde estava
			if (d.versao > 0)
				Cidade.limpar(m);
			d.versao = Cidade.VERSAO;
			d.setDirty();
			Cidade.construir(m);
		}
	}

	private static void chegou(ServerPlayer j) {
		if (j.gameMode.getGameModeForPlayer() != GameType.CREATIVE)
			j.setGameMode(GameType.ADVENTURE);
		j.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ENTITY_INTERACTION_RANGE).setBaseValue(4.5);     // para alcancar o onibus da calcada
		contar(j);
		Etapa e = dados(j.server).etapa;
		ir(j, e == Etapa.FIM ? Etapa.ONIBUS : e, true);
	}

	// ---- ferramentas

	/** faz daqui a pouco, se a historia ainda estiver na mesma etapa */
	static void depois(int tiques, Runnable r) {
		DEPOIS.add(new Tarefa(agora + tiques, vez, r));
	}

	/** comentario sobre o que acabou de acontecer: sai na hora, mas nunca corta uma conversa */
	static void comentar(ServerPlayer j, String chave) {
		if (fimFala > agora)
			return;
		falar(j, chave);
	}

	static void falar(ServerPlayer j, String... chaves) {
		for (String c : chaves) {
			Rede.avisar(j, "fala:" + c);
			fimFala = Math.max(agora, fimFala) + dura(c) + 1;
		}
	}

	static void calar(ServerPlayer j) {
		Rede.avisar(j, "cala:");
		fimFala = agora;
	}

	static void quandoCalar(Runnable r) {
		if (fimFala <= agora)
			r.run();
		else
			depois((int) (fimFala - agora) + 4, () -> quandoCalar(r));
	}

	/** quantos tiques uma fala fica na tela: as compridas ficam mais */
	public static int dura(String chave) {
		return 45 + (int) (Language.getInstance().getOrDefault("fala.setealem." + chave).length() * 1.35);
	}

	/** som para quem joga, sem lugar certo */
	static void som(ServerPlayer j, String s, float volume, float tom) {
		Rede.avisar(j, "som:" + s + ";" + volume + ";" + tom);
	}

	/** som que vem de um lugar */
	static void somEm(ServerPlayer j, Vec3 v, String s, float volume, float tom) {
		j.serverLevel().playSound(null, v.x, v.y, v.z, Coisas.som(s), SoundSource.PLAYERS, volume, tom);
	}

	static void tirar(ServerPlayer j, BlockPos p) {
		j.serverLevel().setBlock(p, Blocks.AIR.defaultBlockState(), 3);
	}

	static void abrir(ServerLevel m, BlockPos p, boolean aberta) {
		for (BlockPos q : new BlockPos[] { p, p.east(), p.south() }) {
			BlockState b = m.getBlockState(q);
			if (b.getBlock() instanceof DoorBlock)
				for (BlockPos k : new BlockPos[] { q, q.above() })
					m.setBlock(k, m.getBlockState(k).setValue(DoorBlock.OPEN, aberta), 10);
		}
	}

	static Vulto entra(ServerPlayer j, String quem, int pose, double x, double y, double z, float yaw) {
		Vulto v = Vulto.novo(j.serverLevel(), quem, pose, new Vec3(x, y, z), yaw);
		ELENCO.add(v);
		return v;
	}

	/** esta na frente dos olhos, e nada no meio? */
	static boolean ve(ServerPlayer j, Vec3 o, double cone) {
		Vec3 de = j.getEyePosition(), d = o.subtract(de);
		return d.normalize().dot(j.getViewVector(1)) > cone && j.level().clip(new ClipContext(de, o, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, j)).getType() == HitResult.Type.MISS;
	}

	static boolean ve(ServerPlayer j, Vulto v) {
		return ve(j, v.position().add(0, v.altura() * 0.75, 0), 0.62) || ve(j, v.position().add(0, v.altura() * 0.4, 0), 0.62);
	}

	/** um lugar a tantos blocos, tantos graus para o lado de onde se olha (0 = na frente, 180 = nas costas) */
	static Vec3 perto(ServerPlayer j, double longe, double graus) {
		double a = Math.toRadians(j.getYRot() + graus);
		return new Vec3(j.getX() - Math.sin(a) * longe, Cidade.G, j.getZ() + Math.cos(a) * longe);
	}

	static void levar(ServerPlayer j, Vec3 v, float yaw) {
		if (j.isPassenger())
			j.stopRiding();
		j.teleportTo(j.serverLevel(), v.x, v.y, v.z, yaw, 0);
		bom = v;
		bomOlha = yaw;
	}

	static void contar(ServerPlayer j) {
		dados(j.server).setDirty();
		Rede.avisar(j, dados(j.server).texto());
	}

	/** chegou mensagem no celular */
	static void mensagem(ServerPlayer j, int n) {
		Dados d = dados(j.server);
		if (d.mensagens >= n)
			return;
		d.mensagens = n;
		contar(j);
		Rede.avisar(j, "msg:" + n);
	}

	static void documento(ServerPlayer j, String o) {
		Dados d = dados(j.server);
		if (!d.docs.contains(o))
			d.docs.add(o);
		contar(j);
		Rede.avisar(j, "ler:" + o);
	}

	/** passa para a etapa seguinte sem mexer em quem joga */
	static void ir(ServerPlayer j, Etapa e) {
		ir(j, e, false);
	}

	/** volta = recomecar dali: leva a pessoa para o lugar da etapa */
	static void ir(ServerPlayer j, Etapa e, boolean volta) {
		Dados d = dados(j.server);
		Etapa era = d.etapa;
		d.etapa = e;
		if (era != e)
			d.feitos = 0;
		contar(j);
		vez++;
		pronta = false;
		aparicao = agora + 700;
		for (Vulto v : ELENCO)
			if (!v.isRemoved() && !v.isPassenger())
				v.sumir(volta ? 1 : 12);
		ELENCO.clear();
		Rede.mandar(j, new Rede.Estado(e.nome(), 0, -1, List.of(), ""));
		if (volta) {
			fimFala = agora;
			calar(j);
			if (onibus != null)
				onibus.discard();
			onibus = null;
			j.serverLevel().getEntities(Coisas.VULTO, v -> true).forEach(Entity::discard);
			j.serverLevel().getEntities(Coisas.ONIBUS, v -> true).forEach(Entity::discard);
			levar(j, e.onde, e.olha);
		}
		Roteiro.arrumar(j.serverLevel(), d);
		if (volta || era.capitulo != e.capitulo)
			Rede.avisar(j, "titulo:" + e.capitulo);
		Roteiro.entrar(j, d, volta);
	}

	/** o objetivo aparece quando a conversa acabar */
	static void mostrar(ServerPlayer j) {
		quandoCalar(() -> {
			pronta = true;
			estado(j);
		});
	}

	static void estado(ServerPlayer j) {
		Dados d = dados(j.server);
		List<Alvo> l = Roteiro.alvos(d);
		Rede.mandar(j, new Rede.Estado(d.etapa.nome(), Integer.bitCount(d.feitos), Roteiro.total(d.etapa), l, Roteiro.quem(d.etapa)));
	}

	/** pegaram: susto, escuro, e a etapa recomeca */
	static void pego(ServerPlayer j, String quem) {
		vez++;
		pronta = false;
		for (Vulto v : ELENCO)
			v.discard();
		ELENCO.clear();
		Rede.avisar(j, "susto:" + quem);
		Etapa e = dados(j.server).etapa;
		depois(22, () -> {
			Rede.avisar(j, "tela:corta");
			depois(30, () -> {
				boolean lago = quem.equals("afogado") && (e == Etapa.CORRER || e == Etapa.PIER);        // de volta ao deque, sem a chave
				ir(j, lago ? Etapa.PIER : e, true);
				if (lago) {
					levar(j, new Vec3(-94.5, Cidade.G, 84.5), 90);
					falar(j, "lago_volta");
				}
				Rede.avisar(j, "titulo:-1");                                                         // a mesma parte de novo: sem o nome do capitulo
				Rede.avisar(j, "tela:volta");
			});
		});
	}

	/** esquece o que estava marcado para acontecer */
	static void parar() {
		vez++;
	}

	// ---- o que se toca

	private static boolean usar(ServerPlayer j, BlockPos p) {
		Dados d = dados(j.server);
		for (int i = 0; i < Cidade.PILHAS.length; i++)
			if (Cidade.PILHAS[i].equals(p) && (d.pegas >> i & 1) == 0 && j.level().getBlockState(p).is(Coisas.PILHA)) {
				d.pegas |= 1 << i;
				d.pilha = Math.min(100, d.pilha + 60);
				tirar(j, p);
				contar(j);
				som(j, "pega", 0.9F, 1.1F);
				comentar(j, "pilha");
				return true;
			}
		if (Cidade.extra(p)) {
			documento(j, p.equals(Cidade.DOC_IGREJA) ? "igreja" : "cinema");
			if (p.equals(Cidade.DOC_CINEMA))
				Roteiro.plateia(j);
			return true;
		}
		if (!pronta)
			return false;
		for (Alvo a : Roteiro.alvos(d))
			if (a.onde().equals(p)) {
				j.swing(InteractionHand.MAIN_HAND, true);
				Roteiro.agir(j, d, p);
				return true;
			}
		return false;
	}

	static void tocar(ServerPlayer j, String quem) {
		if (pronta && quem.equals(Roteiro.quem(dados(j.server).etapa)))
			Roteiro.pedido(j, dados(j.server), "toca");
	}

	/** a tela respondeu */
	static void pediu(ServerPlayer j, String o) {
		Dados d = dados(j.server);
		if (o.startsWith("foto:")) {
			int n = Mth.clamp(o.charAt(5) - '0', 0, 6);
			Cidade.Alguem a = Cidade.SETE[n];
			if ((d.fotos >> n & 1) == 0 && j.position().distanceTo(new Vec3(a.x(), a.y(), a.z())) < 26) {
				d.fotos |= 1 << n;
				contar(j);
				som(j, "sussurro", 0.45F, 0.8F);
				Rede.avisar(j, "achou:" + Integer.bitCount(d.fotos));
				comentar(j, d.fotos == 127 ? "fotos_todas" : "foto_" + Integer.bitCount(d.fotos));
			}
			return;
		}
		if (o.startsWith("luz:")) {
			Roteiro.luz = o.endsWith("1");
			return;
		}
		Roteiro.pedido(j, d, o);
	}

	// ---- o tempo passando

	private static void tique(MinecraftServer s) {
		agora++;
		ServerLevel m = s.overworld();
		if (!SeteAlem.aqui(m))
			return;
		for (Tarefa t : List.copyOf(DEPOIS))
			if (t.quando <= agora && DEPOIS.remove(t) && (t.vez == -1 || t.vez == vez))
				t.faz.run();
		if (s.getPlayerList().getPlayers().isEmpty())
			return;
		ServerPlayer j = s.getPlayerList().getPlayers().get(0);
		Dados d = dados(s);
		Roteiro.tique(j, d);
		if (agora % 10 == 0)
			cerca(j, d);
		if (d.lanterna && Roteiro.luz && d.pilha > 0 && agora % 110 == 0) {                          // cheia, dura uns nove minutos
			d.pilha = Math.max(0, d.pilha - 1);
			contar(j);
			if (d.pilha == 15)
				comentar(j, "pilha_fraca");
		}
		if (agora % 20 != 0)
			return;
		m.setDayTime(d.etapa.desde(Etapa.ANDAR) ? (long) Mth.clampedLerp(18000, 23600, (j.getZ() + 130) / 170) : 18000);
		j.getFoodData().setFoodLevel(20);
		var inv = j.getInventory();
		boolean tem = inv.getItem(0).is(Coisas.LANTERNA);
		if (!j.isCreative() && tem != d.lanterna) {
			inv.clearContent();
			if (d.lanterna)
				inv.setItem(0, new ItemStack(Coisas.LANTERNA));
		}
		m.getEntities(EntityType.ITEM, i -> true).forEach(Entity::discard);
		ELENCO.removeIf(Entity::isRemoved);
		if (agora > aparicao)
			aparecer(j, d);
	}

	/** saiu do caminho: a mata devolve. Na agua funda, alguem puxa */
	private static void cerca(ServerPlayer j, Dados d) {
		if (j.isCreative() || j.isSpectator() || j.isPassenger() || d.etapa == Etapa.VIAGEM || d.etapa == Etapa.DESCER)
			return;
		String l = Cidade.lugar(j.position());
		if (j.isInWater() && l.equals("lago") && !d.etapa.equals(Etapa.FIM)) {
			if (++molhado == 3)
				som(j, "agua", 0.8F, 0.8F);
			if (molhado > 5) {
				molhado = 0;
				pego(j, "afogado");
			}
			return;
		}
		molhado = 0;
		boolean fora = l.isEmpty() || j.getY() < Cidade.G - 3 || l.equals("rua") != (d.etapa.capitulo == 0 || d.etapa.desde(Etapa.ANDAR)) || d.etapa.capitulo == 0 && j.getZ() < -14;
		if (fora && l.equals("rua") && d.etapa == Etapa.ONIBUS)                                     // o onibus do fim ja esta na estrada de casa
			return;
		if (!fora) {
			if (agora % 40 == 0 && j.onGround()) {
				bom = j.position();
				bomOlha = j.getYRot();
			}
			return;
		}
		Rede.avisar(j, "pisca:14");
		som(j, "sussurro", 0.5F, 0.8F);
		Vec3 v = bom == Vec3.ZERO || Cidade.lugar(bom).isEmpty() ? d.etapa.onde : bom;
		j.teleportTo(j.serverLevel(), v.x, v.y, v.z, bomOlha + 180, 0);
		comentar(j, d.etapa.capitulo == 0 ? "longe" : agora % 3 == 0 ? "mata2" : "mata1");
	}

	/** de vez em quando, alguem parado ao longe. Se olhar bastante, some */
	private static void aparecer(ServerPlayer j, Dados d) {
		aparicao = agora + 900 + j.getRandom().nextInt(1100);
		if (d.etapa.capitulo < 2 || d.etapa.capitulo > 5 || d.etapa == Etapa.CORRER || d.etapa == Etapa.FLORESTA || d.etapa == Etapa.FUGIR || d.etapa == Etapa.VIDRO || !ELENCO.isEmpty() || !j.level().canSeeSky(j.blockPosition().above()))
			return;
		for (int k = 0; k < 24; k++) {
			Vec3 v = perto(j, 24 + j.getRandom().nextInt(10), j.getRandom().nextInt(90) - 45);
			BlockPos b = BlockPos.containing(v);
			if (!Caminho.cabe(j.level(), b.getX(), b.getY(), b.getZ()) || !Caminho.folga(j.level(), v, 5) || !ve(j, v.add(0, 3.4, 0), 0.6))
				continue;
			Vulto o = entra(j, j.getRandom().nextInt(4) == 0 ? "passageiro_" + "abcd".charAt(j.getRandom().nextInt(4)) : "observador", Vulto.PARADO, v.x, v.y, v.z, 0).olha(true);
			o.virar(j.position());
			o.vida = () -> {
				if (o.distanceTo(j) < 15 || o.idade > 60 && ve(j, o) && ++o.visto > 45 || o.idade > 700) {
					o.visto = 0;
					o.sumir(10);
				}
			};
			return;
		}
	}
}
