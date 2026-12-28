package setealem;

import net.minecraft.world.entity.Entity;
import static setealem.Historia.*;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import setealem.Rede.Alvo;

/** O que acontece em cada etapa: como o lugar fica, o que se diz, o que da para tocar e o que vem depois. */
class Roteiro {
	/** a lanterna esta acesa na mao de quem joga */
	static boolean luz = true;
	private static final int G = Cidade.G;
	private static int conta;
	private static Vulto outro;

	// ---- como o mundo fica em cada etapa (vale tambem para quem sai e volta)

	private static void coisa(ServerLevel m, BlockPos p, Block b, Direction d, int n, boolean tem) {
		boolean ha = m.getBlockState(p).is(b);
		if (tem != ha)
			m.setBlock(p, tem ? Cidade.estado(b, d, n) : Blocks.AIR.defaultBlockState(), 3);
	}

	static void arrumar(ServerLevel m, Dados d) {
		Etapa e = d.etapa;
		Cidade.portao(m, e.depoisDe(Etapa.PORTAO));
		Cidade.barreira(m, e.desde(Etapa.CIDADE));
		coisa(m, Cidade.ALICATE, Coisas.ALICATE, Direction.EAST, 0, !e.depoisDe(Etapa.ALICATE));
		coisa(m, Cidade.CHAVE, Coisas.CHAVE, Direction.EAST, 0, !e.depoisDe(Etapa.PIER));
		coisa(m, Cidade.GALAO, Coisas.GALAO, Direction.WEST, 0, !e.depoisDe(Etapa.GALAO));
		coisa(m, Cidade.MOCHILA, Coisas.MOCHILA, Direction.WEST, 0, true);
		for (int i = 0; i < Cidade.PILHAS.length; i++)
			coisa(m, Cidade.PILHAS[i], Coisas.PILHA, Direction.SOUTH, 0, (d.pegas >> i & 1) == 0);
		abrir(m, Cidade.PORTA_POSTO, e.depoisDe(Etapa.POSTO) && e != Etapa.VIDRO);
		abrir(m, Cidade.PORTA_HOSPITAL, e.depoisDe(Etapa.HOSPITAL));
		abrir(m, Cidade.PORTA_ESTACAO, e.depoisDe(Etapa.ESTACAO));
		for (int z = 99; z <= 101; z++)                                                         // a vitrine que ele quebra
			for (int y = 1; y < 3; y++)
				if (m.getBlockState(Cidade.p(22, G + y, z)).isAir() != e.depoisDe(Etapa.VIDRO))
					m.setBlock(Cidade.p(22, G + y, z), (e.depoisDe(Etapa.VIDRO) ? Blocks.AIR : Coisas.VIDRO_SUJO).defaultBlockState(), 3);
		if (!e.depoisDe(Etapa.TUNEL))
			for (int z = -296; z < -259; z += 6)
				Cidade.n(m, Cidade.p(0, G + 4, z), 1);
		Cidade.luzDoPosto(m, e == Etapa.RADIO || e.capitulo == 4);
		if (e == Etapa.CIDADE || e.capitulo < 4)
			postes(m, 1);
		Cidade.n(m, Cidade.p(5, G + 4, 153), 1);
		if (e == Etapa.CASA) {
			Cidade.n(m, Cidade.p(-4, G, -336), 1);
			Cidade.n(m, Cidade.p(4, G + 3, -343), 1);
			Cidade.n(m, Cidade.p(0, G + 3, -335), 1);
		}
		abrir(m, Cidade.PORTA_CASA, e == Etapa.PORTA && false || e == Etapa.CASA);
	}

	private static void postes(ServerLevel m, int n) {
		for (int z : Cidade.POSTES)
			for (int l = -1; l <= 1; l += 2)
				Cidade.n(m, Cidade.p(l * 5, G + 4, z), n);
	}

	// ---- o que da para tocar

	private static final BlockPos[] CASAS = { Cidade.JORNAL, Cidade.BILHETE, Cidade.FOTO }, FICHAS = { Cidade.FICHA1, Cidade.FICHA2, Cidade.FICHA3 }, GARAGEM = { Cidade.REGISTRO, Cidade.GRAVADOR, Cidade.MOCHILA };

	static int total(Etapa e) {
		return e == Etapa.CASAS || e == Etapa.FICHAS || e == Etapa.GARAGEM ? 3 : 0;
	}

	static String quem(Etapa e) {
		return e == Etapa.EMBARCAR || e == Etapa.ONIBUS ? "onibus" : "";
	}

	private static List<Alvo> um(BlockPos p, String faz) {
		return List.of(new Alvo(p, faz));
	}

	static List<Alvo> alvos(Dados d) {
		return switch (d.etapa) {
			case ESPERAR -> um(Cidade.HORARIO0, "ler");
			case HORARIO -> um(Cidade.HORARIO, "ler");
			case PILHAS -> um(Cidade.LIXEIRA, "revirar");
			case TELEFONE -> um(Cidade.ORELHAO, "atender");
			case ALICATE -> um(Cidade.ALICATE, "pegar");
			case PORTAO -> um(Cidade.CORRENTE, "cortar");
			case CASAS -> faltam(d, CASAS, "ler", "ler", "ler");
			case PIER -> um(Cidade.CHAVE, "pegar");
			case POSTO -> um(Cidade.PORTA_POSTO, "destrancar");
			case GALAO -> um(Cidade.GALAO, "pegar");
			case BOMBA -> um(Cidade.BOMBA, "encher");
			case GERADOR -> um(Cidade.GERADOR, "abastecer");
			case RADIO -> um(Cidade.RADIO, "radio");
			case HOSPITAL -> um(Cidade.PORTA_HOSPITAL, "abrir");
			case FICHAS -> faltam(d, FICHAS, "ler", "ler", "ler");
			case ARQUIVO -> um(Cidade.ARQUIVO, "revirar");
			case ESTACAO -> um(Cidade.PORTA_ESTACAO, "destrancar");
			case MAPA -> um(Cidade.MAPA, "ler");
			case FUGIR -> um(Cidade.ALCAPAO, "entrar");
			case GARAGEM -> faltam(d, GARAGEM, "ler", "ouvir", "revirar");
			case PORTA -> um(Cidade.PORTA_CASA, "abrir");
			case CASA -> um(Cidade.RETRATO, "ler");
			case SAIR -> um(Cidade.PORTA_CASA, "sair");
			default -> List.of();
		};
	}

	private static List<Alvo> faltam(Dados d, BlockPos[] l, String... faz) {
		List<Alvo> a = new ArrayList<>();
		for (int i = 0; i < l.length; i++)
			if (!d.fez(i))
				a.add(new Alvo(l[i], faz[i]));
		return a;
	}

	private static boolean feito(ServerPlayer j, Dados d, BlockPos[] l, BlockPos p) {
		for (int i = 0; i < l.length; i++)
			if (l[i].equals(p))
				d.feitos |= 1 << i;
		contar(j);
		estado(j);
		return Integer.bitCount(d.feitos) >= l.length;
	}

	// ---- a etapa comeca

	static void entrar(ServerPlayer j, Dados d, boolean volta) {
		ServerLevel m = j.serverLevel();
		conta = 0;
		outro = null;
		switch (d.etapa) {
			case BRIGA -> {
				Rede.avisar(j, "tela:corta");
				Cidade.n(m, Cidade.LUZ_NOSSA, 1);
				bater(m, false);
				depois(24, () -> filme(j));
			}
			case RUA -> {
				depois(45, () -> falar(j, "rua1", "rua2"));
				depois(60, () -> mostrar(j));
				depois(300, () -> mensagem(j, 1));
			}
			case ESPERAR -> {
				falar(j, "ponto1");
				mostrar(j);
			}
			case EMBARCAR -> {
				onibus = Onibus.novo(m, Cidade.ONIBUS_PONTO.x, volta ? Cidade.ONIBUS_PONTO.z : 118, 180, Onibus.ACESA, true, false);
				lotar(j, onibus, "vivo_", "motorista_vivo");
				if (volta)
					onibus.porta(true);
				else {
					onibus.velJa(0.62F);
					falar(j, "ponto3");
				}
				if (volta)
					mostrar(j);
			}
			case VIAGEM -> viagem(j, d);
			case DESCER -> {
				if (volta) {
					onibus = Onibus.novo(m, Cidade.ONIBUS_PARADA.x, Cidade.ONIBUS_PARADA.z, 180, Onibus.ACESA, true, false).nome(true);
					entra(j, "motorista", Vulto.DIRIGE, 0, G, 0, 180).lugar(onibus, 0);
					j.startRiding(onibus, true);
				}
				depois(30, () -> {
					onibus.porta(true);
					somEm(j, onibus.ponto(1.6, 1, -3.9), "porta_onibus", 1, 1);
					falar(j, "fimdalinha");
				});
				depois(50, () -> mostrar(j));
			}
			case HORARIO -> {
				if (!volta) {
					Onibus o = onibus;
					falar(j, "parada0");                                                          // agora da para ler o nome na lataria
					depois(75, () -> {
						o.vel(0.42F);
						somEm(j, o.position(), "parte", 1.4F, 1);
					});
					depois(160, () -> {
						o.luz(Onibus.APAGADA);
						o.farol(false);
						som(j, "apaga", 0.8F, 1);
					});
					depois(185, () -> {
						o.getPassengers().forEach(net.minecraft.world.entity.Entity::discard);
						o.discard();
						falar(j, "parada1", "parada2");
						mostrar(j);
					});
				} else
					mostrar(j);
			}
			case PILHAS -> {
				falar(j, "horario1", "horario2");
				mostrar(j);
			}
			case TELEFONE -> {
				depois(90, () -> falar(j, "orelhao1"));
				depois(100, () -> mostrar(j));
			}
			case ALICATE -> mostrar(j);
			case PORTAO -> {
				falar(j, "alicate");
				mostrar(j);
			}
			case VILA -> {
				falar(j, "portao1");
				mostrar(j);
				depois(260, () -> mensagem(j, 3));
			}
			case CASAS -> {
				if (!volta)
					falar(j, "vila1", "vila2");
				mostrar(j);
				perseguidor(j);
			}
			case PAREDE -> {
				falar(j, "parede1", "parede2");
				mostrar(j);
			}
			case PIER -> {
				if (!volta)
					falar(j, "pier1");
				mostrar(j);
			}
			case CORRER -> {
				Rede.avisar(j, "perigo:1");
				Vulto a = entra(j, "afogado", Vulto.PARADO, -109.6, G - 2.6, 84.5, -90);              // no fundo, na ponta do deque
				a.vida = () -> {
					if (a.idade < 12)
						return;
					if (a.idade == 12) {                                                              // ja levantando: a agua escorre dele
						somEm(j, a.position().add(0, 3, 0), "rosnado", 1.8F, 0.75F);
						Rede.avisar(j, "treme:10");
					}
					if (a.idade < 60 && a.idade % 2 == 0)
						m.sendParticles(net.minecraft.core.particles.ParticleTypes.FISHING, a.getX(), G - 0.2, a.getZ(), 14, 0.6, 0.2, 0.6, 0.2);
					if (a.getY() < G - 0.2)                                                           // sobe devagar, em pe, olhando
						a.setPos(a.getX(), a.getY() + 0.085, a.getZ());
					else if (a.getX() < -106.4) {                                                     // sobe no deque
						a.pose(Vulto.RASTEJA);
						a.setPos(a.getX() + 0.16, G, a.getZ());
					} else
						Caminho.andar(a, j, 0.175 + Math.min(0.03, a.idade * 0.0001));
					if (a.idade % 13 == 0)
						somEm(j, a.position(), "passo_agua", 1.3F, 0.75F + j.getRandom().nextFloat() * 0.15F);
					if (a.idade % 95 == 40)
						somEm(j, a.position(), "geme", 1.5F, 0.7F);
					if (a.distanceTo(j) < 1.7)
						pego(j, "afogado");
				};
				falar(j, "correr");
				pronta = true;
				estado(j);
			}
			case POSTO -> {
				Rede.avisar(j, "perigo:0");
				if (!volta)
					falar(j, "chave1", "chave2");
				mostrar(j);
			}
			case GALAO -> {
				falar(j, "posto1", "posto2");
				mostrar(j);
			}
			case BOMBA, GERADOR -> mostrar(j);
			case RADIO -> {
				falar(j, "luz1", "luz2");
				mostrar(j);
			}
			case VIDRO -> vidro(j);
			case CIDADE -> {
				falar(j, "cidade1");
				mostrar(j);
				depois(400, () -> mensagem(j, 5));
			}
			case HOSPITAL -> {
				falar(j, "praca1", "praca2");
				mostrar(j);
			}
			case FICHAS -> {
				if (!volta)
					falar(j, "hospital1");
				mostrar(j);
				doentes(j);
				depois(500, () -> mensagem(j, 6));
			}
			case ARQUIVO -> {
				falar(j, "fichas1", "fichas2");
				mostrar(j);
				doentes(j);
			}
			case ESTACAO -> {
				if (!volta)
					falar(j, "hoje1", "hoje2");
				mostrar(j);
				corredor(j);
			}
			case MAPA -> {
				falar(j, "estacao1");
				mostrar(j);
			}
			case FLORESTA -> {
				if (!volta)
					falar(j, "floresta1");
				mostrar(j);
				anjo(j);
			}
			case FUGIR -> {
				Rede.avisar(j, "perigo:2");
				Vec3 v = chao(j, 16, volta ? 90 : 180);
				Vulto o = entra(j, "observador", Vulto.ABERTO, v.x, G, v.z, 0);
				somEm(j, v, "grito", 2, 0.7F);
				Rede.avisar(j, "treme:16");
				o.vida = () -> {
					if (o.idade < 26) {
						o.virar(j.position());
						return;
					}
					o.pose(Vulto.CORRE);
					Caminho.andar(o, j, 0.222);
					if (o.idade % 9 == 0) {
						somEm(j, o.position(), "pisada", 1.8F, 0.9F + j.getRandom().nextFloat() * 0.2F);
						Rede.avisar(j, "treme:3");
					}
					if (o.idade % 90 == 0)
						somEm(j, o.position(), "rosnado", 1.5F, 0.7F);
					if (o.distanceTo(j) < 1.9)
						pego(j, "observador");
				};
				falar(j, "fugir");
				pronta = true;
				estado(j);
			}
			case TUNEL -> {
				Rede.avisar(j, "perigo:0");
				falar(j, "tunel1");
				mostrar(j);
				for (int i = 0; i < 5; i++) {                                                     // gente parada nos vaos, que so mexe a cabeca
					Vulto v = entra(j, "passageiro_" + "abcda".charAt(i), Vulto.CABISBAIXO, i % 2 == 0 ? -3.5 : 4.5, G, -269 - i * 6, i % 2 == 0 ? -90 : 90);
					v.vida = () -> v.olha(v.distanceTo(j) < 5);
				}
			}
			case GARAGEM -> {
				onibus = Onibus.novo(m, 8.5, -315, 180, Onibus.APAGADA, false, true);
				if (!volta)
					falar(j, "garagem1", "garagem2");
				mostrar(j);
			}
			case PORTA -> {
				if (onibus == null)
					onibus = Onibus.novo(m, 8.5, -315, 180, Onibus.APAGADA, false, true);
				falar(j, "porta1", "porta2");
				mostrar(j);
				depois(140, () -> {                                                             // o onibus morto acende sozinho, um instante
					onibus.farol(true);
					somEm(j, onibus.position(), "liga", 1.3F, 0.7F);
					depois(46, () -> {
						onibus.farol(false);
						somEm(j, onibus.position(), "apaga", 0.8F, 1);
					});
				});
			}
			case CASA -> {
				if (!volta)
					falar(j, "casa1", "casa2");
				mostrar(j);
			}
			case ATENDER -> {
				mostrar(j);
				toca(j);
			}
			case SAIR -> {
				Rede.avisar(j, "relogio:1");
				falar(j, "sair1");
				mostrar(j);
			}
			case ONIBUS -> {
				comLia = false;
				onibus = Onibus.novo(m, Cidade.ONIBUS_PARADA.x, Cidade.ONIBUS_PARADA.z, 180, Onibus.ACESA, true, false).nome(true);
				onibus.porta(true);
				lotar(j, onibus, "passageiro_", "motorista");
				depois(50, () -> {
					falar(j, "volta1", "volta2", d.fotos == 127 ? "volta4" : "volta3");
					mostrar(j);
				});
			}
			case ANDAR -> {
				falar(j, comLia ? "chegou" : "andar1");
				mostrar(j);
				if (!comLia)
					depois(170, () -> mensagem(j, 7));
				Vulto a = entra(j, "mae", Vulto.PARADO, 608.2, G, 46.5, 90).olha(true);
				a.vida = () -> a.pose(a.distanceTo(j) < 30 ? Vulto.ACENA : Vulto.PARADO);
			}
			case FIM -> {
				if (!creditos) {
					if (volta)                                                                     // pelo comando: com as sete fotos, e o final da verdade
						comLia = d.fotos == 127;
					abraco(j, d);
				}
			}
		}
	}

	private static void lotar(ServerPlayer j, Onibus o, String quem, String motorista) {
		entra(j, motorista, Vulto.DIRIGE, 0, G, 0, 180).lugar(o, 0);
		for (int i = 0; i < 7; i++)
			entra(j, quem + "abcdefg".charAt(i), Vulto.SENTADO, 0, G, 0, 180).lugar(o, 3 + i);
	}

	/** no escuro, os passageiros normais dao lugar ao que eles sao */
	private static void trocar(ServerPlayer j, Onibus o, int pose) {
		for (var e : List.copyOf(o.getPassengers()))
			if (e instanceof Vulto)
				e.discard();
		lotar(j, o, "passageiro_", "motorista");
		for (var e : o.getPassengers())
			if (e instanceof Vulto v && v.lugar() > 0)
				v.pose(pose);
	}

	/** toca o celular ate alguem atender */
	private static void toca(ServerPlayer j) {
		som(j, "vibra", 0.9F, 1);
		depois(44, () -> toca(j));
	}

	// ---- o onibus

	/** apaga tudo por um instante; no escuro, r acontece */
	private static void apagao(ServerPlayer j, int tiques, Runnable r) {
		som(j, "acende", 0.9F, 0.8F);
		onibus.luz(Onibus.PISCA);
		depois(16, () -> {
			onibus.luz(Onibus.APAGADA);
			som(j, "apaga", 0.9F, 1);
			Rede.avisar(j, "pisca:" + (tiques + 26));
			depois(5, r);
			depois(tiques + 16, () -> {                                                        // o cliente leva uns instantes para ver o onibus no lugar novo
				onibus.luz(Onibus.ACESA);
				som(j, "acende", 0.5F, 1);
			});
		});
	}

	/** deixa a estrada em volta de z pronta por 15 segundos */
	private static void carrega(ServerLevel m, int z) {
		BlockPos p = Cidade.p(602, G, z);
		for (int k = -2; k <= 2; k++)
			m.getChunkSource().addRegionTicket(net.minecraft.server.level.TicketType.PORTAL, new net.minecraft.world.level.ChunkPos(p.offset(0, 0, k * 32)), 4, p);
	}

	private static void bater(ServerLevel m, boolean aberta) {
		for (BlockPos q : new BlockPos[] { Cidade.PORTA_NOSSA, Cidade.PORTA_NOSSA.above() })
			if (m.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.DoorBlock)
				m.setBlock(q, m.getBlockState(q).setValue(net.minecraft.world.level.block.DoorBlock.OPEN, aberta), 10);
	}

	private static void plano(ServerPlayer j, String de, String ate, int tiques) {
		Rede.avisar(j, "plano:" + de + " " + ate + " " + tiques);
	}

	/** o filminho: a briga dentro de casa, ele sai, a porta bate, e ela fica */
	private static void filme(ServerPlayer j) {
		ServerLevel m = j.serverLevel();
		Vulto mae = entra(j, "mae", Vulto.PARADO, 615.2, G, 48.3, 70), eu = entra(j, "eu", Vulto.PARADO, 612.9, G, 47.3, -65);
		mae.vida = () -> mae.virar(eu.isRemoved() ? new Vec3(610, G, 46.5) : eu.position());
		plano(j, "617.1 66.3 44.6 38 14", "616.7 66.1 45.0 40 12", 130);                              // a sala toda
		depois(10, () -> Rede.avisar(j, "tela:volta"));
		depois(26, () -> {
			falar(j, "briga1");
			quandoCalar(() -> {
				plano(j, "614.35 65.62 47.97 115 1", "614.15 65.62 47.88 115 1", 110);                        // o rosto de quem vai embora
				falar(j, "briga2");
				quandoCalar(() -> {
					plano(j, "613.75 65.62 47.77 -70 0", "613.95 65.62 47.84 -70 0", 100);                   // o dela
					falar(j, "briga3");
					quandoCalar(() -> {
						plano(j, "617.5 66.0 47.5 88 7", "617.1 65.95 47.45 89 6", 120);                      // por cima do ombro dela: ele vira as costas
						falar(j, "briga4");
						eu.vida = () -> {
							Vec3 v = eu.getX() > 611.9 && Math.abs(eu.getZ() - 46.5) > 0.12 ? new Vec3(611.8, G, 46.5) : new Vec3(607.6, G, 46.5), d = v.subtract(eu.position());
							if (d.horizontalDistance() < 0.12 && v.x < 608)
								return;
							eu.virar(v);
							eu.pose(Vulto.ANDA);
							d = d.normalize().scale(0.075);
							eu.setPos(eu.getX() + d.x, G, eu.getZ() + d.z);
						};
						depois(14, () -> {
							bater(m, true);
							somEm(j, Cidade.PORTA_NOSSA.getCenter(), "range", 1, 1.1F);
						});
						depois(62, () -> {
							bater(m, false);
							som(j, "batida", 1, 0.8F);
							Rede.avisar(j, "treme:14");
							eu.discard();
							depois(4, () -> Cidade.n(m, Cidade.LUZ_NOSSA, 0));
							depois(9, () -> Cidade.n(m, Cidade.LUZ_NOSSA, 1));
						});
						depois(80, () -> {
							plano(j, "612.7 65.6 46.9 -61 2", "613.7 65.5 47.45 -61 1", 120);                // ela, parada, olhando a porta
							falar(j, "briga5");
							quandoCalar(() -> naRua(j));
						});
					});
				});
			});
		});
	}

	private static void naRua(ServerPlayer j) {
		bater(j.serverLevel(), false);
		Cidade.n(j.serverLevel(), Cidade.LUZ_NOSSA, 1);
		calar(j);
		Rede.avisar(j, "tela:corta");
		Rede.avisar(j, "plano:fim");
		levar(j, Cidade.CASA_FORA, 90);
		ir(j, Etapa.RUA);
		depois(14, () -> Rede.avisar(j, "tela:volta"));
	}

	/** quem joga pode trocar de lugar no banco do fundo */
	private static boolean solto;
	/** ja falou do mapa; ja olhou o mapa */
	private static boolean procura, olhou;

	private static void viagem(ServerPlayer j, Dados d) {
		ServerLevel m = j.serverLevel();
		Rede.avisar(j, "tela:corta");
		if (onibus == null) {
			onibus = Onibus.novo(m, Cidade.ONIBUS_PONTO.x, Cidade.ONIBUS_PONTO.z, 180, Onibus.ACESA, true, false);
			lotar(j, onibus, "vivo_", "motorista_vivo");
		}
		Onibus o = onibus;
		solto = true;
		procura = olhou = false;
		depois(12, () -> {
			o.porta(false);
			som(j, "porta_onibus", 0.7F, 1);
			o.setPos(602, G, -44);
			levar(j, new Vec3(602, G, -44), 180);
			o.sentarJa(0);
			j.startRiding(o, true);
			o.velJa(0.25F);
			o.vel(0.38F);
		});
		depois(50, () -> {
			Rede.avisar(j, "tela:volta");
			falar(j, "viagem1", "viagem2");
		});
		depois(440, () -> carrega(m, -100));                                                 // sem isso o onibus salta para um pedaco que nao existe ainda, e some
		depois(300, () -> mensagem(j, 2));
		depois(370, () -> falar(j, "viagem3"));
		depois(560, () -> apagao(j, 26, () -> {                                              // a primeira queda de luz: quando volta, ninguem mais e normal
			o.pular(602, -100);
			trocar(j, o, Vulto.CABISBAIXO);
		}));
		depois(660, () -> falar(j, "viagem4"));
		depois(860, () -> {
			falar(j, "viagem5");
			procura = true;
			quandoCalar(() -> {
				if (olhou)
					semMapa(j);
				else
					mostrar(j);
			});
			// abrir o celular no mapa. A viagem espera
		});
	}

	/** olhou o mapa: nao ha nada nele. Dai em diante a viagem segue sozinha */
	private static void semMapa(ServerPlayer j) {
		ServerLevel m = j.serverLevel();
		Onibus o = onibus;
		procura = false;
		pronta = false;
		conta = 1;
		Rede.mandar(j, new Rede.Estado("viagem", 0, -1, List.of(), ""));
		depois(24, () -> falar(j, "viagem6"));
		depois(200, () -> som(j, "sintonia", 0.6F, 0.9F));
		depois(230, () -> falar(j, "viagem7"));
		depois(300, () -> carrega(m, -240));
		depois(430, () -> apagao(j, 30, () -> {                                              // no escuro: todos se viram, e quem joga esta no meio do banco
			solto = false;
			o.pular(602, -240);
			o.sentarJa(0);
			Rede.avisar(j, "vira:180;4");
			for (var e : o.getPassengers())
				if (e instanceof Vulto v && v.lugar() > 0)
					v.pose(Vulto.ENCARA).olha(true);
			som(j, "ossos2", 0.9F, 0.75F);
		}));
		depois(494, () -> {
			som(j, "golpe2", 0.7F, 0.9F);
			som(j, "sussurro", 0.7F, 0.9F);
		});
		depois(530, () -> falar(j, "viagem8"));
		depois(640, () -> carrega(m, -230));
		depois(660, () -> apagao(j, 22, () -> {
			gente(o, 0);
			entra(j, "passageiro_c", Vulto.ENCARA, 0, G, 0, 180).lugar(o, 2).olha(true);
			som(j, "bafo", 1, 0.9F);
		}));
		depois(790, () -> {
			Rede.avisar(j, "susto:passageiro_c");
			depois(18, () -> apagao(j, 16, () -> {
				o.pular(602, -230);
				gente(o, 0);
			}));
		});
		depois(930, () -> {
			solto = true;
			falar(j, "viagem9", "viagem10");
		});
		depois(1140, () -> {
			o.vel(0.1F);
			som(j, "freio", 0.8F, 1);
			Rede.avisar(j, "tela:some");
			depois(45, () -> {
				o.velJa(0);
				o.nome(true);                                                              // so aqui ele mostra de onde e
				o.sentarJa(0);
				levar(j, Cidade.ONIBUS_PARADA, 180);                                       // longe: primeiro quem joga, para o mapa carregar; depois o onibus
				o.pular(Cidade.ONIBUS_PARADA.x, Cidade.ONIBUS_PARADA.z);
				depois(25, () -> j.startRiding(o, true));
				depois(42, () -> {
					Rede.avisar(j, "tela:volta");
					ir(j, Etapa.DESCER);
				});
			});
		});
	}

	/** deixa so tantos passageiros no onibus */
	private static void gente(Onibus o, int quantos) {
		for (var e : List.copyOf(o.getPassengers()))
			if (e instanceof Vulto v && v.lugar() > 0 && quantos-- <= 0)
				v.discard();
	}

	// ---- quem persegue, quem espera

	/** um lugar no chao, alcancavel a pe; se nao houver nenhum, vale a conta simples */
	private static Vec3 chao(ServerPlayer j, double longe, double graus) {
		Vec3 v = Caminho.lugar(j, longe, graus);
		return v == null ? perto(j, longe, graus) : v;
	}

	/** na vila: toda vez que se vira de costas, ele esta mais perto */
	private static void perseguidor(ServerPlayer j) {
		depois(420, () -> {
			Vec3 v = chao(j, 22, 180);
			Vulto p = entra(j, "passageiro_b", Vulto.CABISBAIXO, v.x, G, v.z, 0);
			outro = p;
			p.vida = () -> {
				p.virar(j.position());
				double longe = p.distanceTo(j);
				boolean v2 = ve(j, p);
				if (v2) {
					p.visto = Math.max(1, p.visto);
					if (longe < 3.2) {
						p.discard();
						Rede.avisar(j, "susto:passageiro_b");
						depois(70, () -> comentar(j, "sumiu"));
					}
				} else if (p.visto > 0 && p.idade % 50 == 0 && longe > 2.4) {                       // so anda depois de ter sido visto uma vez
					Caminho.andar(p, j, Math.min(5, longe - 2));                                      // pela porta e pela rua, nunca por dentro da parede
					p.virar(j.position());
					Vec3 onde = p.position();                                                    // os passos sao dos blocos que ele andou agora
					for (int k = 0; k < 3; k++)
						depois(k * 7, () -> somEm(j, onde, "passo", 0.9F, 0.8F));
					if (longe < 12)
						p.pose(Vulto.PARADO).olha(true);
				} else if (p.visto == 0 && p.idade % 200 == 0) {
					Vec3 w = chao(j, 16, 25);
					p.setPos(w.x, G, w.z);
				}
			};
		});
	}

	/** no hospital: de cara para a parede; a cabeca vira quando se chega perto */
	private static void doentes(ServerPlayer j) {
		double[][] l = { { 86, 0, -2.3, 180 }, { 97.5, 0, 2.4, 0 }, { 109.8, 0, 0.5, -90 }, { 80, 5, 2.4, 0 }, { 90.5, 5, -2.3, 180 }, { 100.5, 5, 2.4, 0 } };
		for (int i = 0; i < l.length; i++) {
			double[] a = l[i];
			Vulto v = entra(j, "passageiro_" + "bcdacb".charAt(i), Vulto.CABISBAIXO, a[0], G + a[1], a[2] + (a[3] == 0 ? 0 : 0.4), (float) a[3]);
			v.vida = () -> {
				boolean perto = v.distanceTo(j) < 4.5;
				if (perto && !v.olha())
					somEm(j, v.position(), "ossos", 0.7F, 1);
				v.olha(perto);
				if (perto)
					v.pose(Vulto.PARADO);
			};
		}
	}

	/** depois da ficha de hoje: a luz cai e ele esta na porta */
	private static void corredor(ServerPlayer j) {
		som(j, "apaga", 1, 0.8F);
		ServerLevel m = j.serverLevel();
		for (int x = 76; x < 111; x += 8)
			for (int y : new int[] { G + 3, G + 8 })
				Cidade.n(m, new BlockPos(x, y, 0), 0);
		Rede.avisar(j, "pisca:10");
		if (j.getY() > G + 3)
			depois(50, () -> {
				Vulto s = entra(j, "sem_rosto", Vulto.PARADO, 100.5, G + 5, 0.5, 0).olha(true);
				som(j, "sinistro", 0.5F, 0.8F);
				s.vida = () -> {
					s.virar(j.position());
					if (ve(j, s) && s.distanceTo(j) < 9 && ++s.visto > 7) {
						s.discard();
						Rede.avisar(j, "susto:sem_rosto");
						depois(60, () -> comentar(j, "correr2"));
					} else if (s.idade > 100 && s.idade % 40 == 0 && !ve(j, s) && s.distanceTo(j) > 5)
						Caminho.andar(s, j, Math.max(0, s.distanceTo(j) - 4));
				};
			});
		for (int i = 0; i < 6; i++) {
			Vulto v = entra(j, "passageiro_" + "abcdab".charAt(i), Vulto.PARADO, 77 + i * 5, G, i % 2 == 0 ? -1.6 : 2.5, i % 2 == 0 ? 0 : 180).olha(true);
			v.vida = () -> {
			};
		}
	}

	/** na floresta: so anda quando ninguem olha */
	private static void anjo(ServerPlayer j) {
		depois(160, () -> {
			Vec3 v = chao(j, 30, 160);
			Vulto o = entra(j, "observador", Vulto.PARADO, v.x, G, v.z, 0).olha(true);
			o.vida = () -> {
				double longe = o.distanceTo(j);
				if (ve(j, o)) {
					if (longe < 9 && ++conta > 30) {
						conta = 0;
						Rede.avisar(j, "pisca:9");
						som(j, "fantasma", 0.9F, 0.7F);
						Vec3 w = chao(j, 32, 170);
						o.setPos(w.x, G, w.z);
					}
					return;
				}
				if (longe > 5.5) {
					if (!Caminho.andar(o, j, longe > 34 ? 0.5 : 0.17)) {                                       // ficou para tras, fora do alcance: da a volta e reaparece longe
						Vec3 w = chao(j, 32, 170);
						o.setPos(w.x, G, w.z);
					}
					if (++o.visto > 70 && longe < 26) {                                                 // andou de verdade: um galho quebra onde ele pisou
						o.visto = 0;
						somEm(j, o.position(), "galho", 1.4F, 0.7F + j.getRandom().nextFloat() * 0.3F);
					}
				}
				if (longe < 6 && ++conta > 90) {
					conta = 0;
					Rede.avisar(j, "treme:8");
					somEm(j, o.position(), "bafo", 1.4F, 0.7F);
				}
			};
		});
	}

	private static void vidro(ServerPlayer j) {
		ServerLevel m = j.serverLevel();
		som(j, "apaga", 1, 0.8F);
		Vulto p = entra(j, "passageiro_c", Vulto.ENCARA, 21.6, G + 0.6, 100.5, -90).olha(true);      // mais alto que o chao: de dentro so se ve da cintura para cima
		BlockPos claro = Cidade.p(21, G + 2, 100);                                              // a luz do posto pisca em cima dele: da para ver o rosto
		for (int t : new int[] { 14, 20, 26, 58, 88, 128, 148, 164 }) {
			depois(t, () -> m.setBlock(claro, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 15), 3));
			if (t != 164)
				depois(t + (t == 26 ? 28 : 4), () -> m.setBlock(claro, Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 13), 3));
		}
		depois(200, () -> m.setBlock(claro, Blocks.AIR.defaultBlockState(), 3));
		depois(24, () -> falar(j, "vidro1"));
		int[] vezes = { 60, 90, 130, 150, 166 };
		for (int t : vezes)
			depois(t, () -> {
				somEm(j, new Vec3(22, G + 1, 100), "vidro_bate", 1.8F, 0.75F);
				Rede.avisar(j, "treme:5");
			});
		List<Vulto> outros = new ArrayList<>();                                                 // a cada pancada chega mais um
		depois(90, () -> outros.add(entra(j, "passageiro_b", Vulto.ENCARA, 21.5, G + 0.6, 98.5, -90).olha(true)));
		depois(130, () -> outros.add(entra(j, "sem_rosto", Vulto.ENCARA, 21.5, G + 0.6, 102.4, -90).olha(true)));
		depois(150, () -> outros.add(entra(j, "passageiro_a", Vulto.ENCARA, 21.4, G + 0.7, 99.6, -90).olha(true)));
		depois(200, () -> {
			outros.forEach(Entity::discard);
			p.discard();
			somEm(j, new Vec3(22, G + 1, 100), "arranha", 1.4F, 0.8F);
		});
		depois(262, () -> {
			for (int z = 99; z <= 101; z++)
				for (int y = 1; y < 3; y++)
					m.destroyBlock(Cidade.p(22, G + y, z), false);
			somEm(j, new Vec3(22, G + 1, 100), "vidro_quebra", 2, 1);
		});
		depois(268, () -> Rede.avisar(j, "susto:passageiro_c"));
		depois(330, () -> {
			abrir(m, Cidade.PORTA_POSTO, true);
			somEm(j, new Vec3(22, G + 1, 104), "porta_metal", 1, 1);
			falar(j, "vidro2", "vidro3");
			Cidade.barreira(m, true);
			mostrar(j);
		});
	}

	// ---- o que se faz

	static void agir(ServerPlayer j, Dados d, BlockPos p) {
		ServerLevel m = j.serverLevel();
		switch (d.etapa) {
			case ESPERAR -> {
				documento(j, "horario0");
				ir(j, Etapa.EMBARCAR);
			}
			case HORARIO -> {
				documento(j, "horario");
				ir(j, Etapa.PILHAS);
			}
			case PILHAS -> {
				som(j, "lixo", 0.8F, 1);
				depois(30, () -> som(j, "pega", 0.8F, 1));
				d.lanterna = true;
				d.pilha = 100;
				contar(j);
				falar(j, "lanterna");
				ir(j, Etapa.TELEFONE);
			}
			case TELEFONE -> {
				som(j, "fone_tira", 0.9F, 1);
				pronta = false;
				Rede.mandar(j, new Rede.Estado("telefone", 0, -1, List.of(), "fone"));
				falar(j, "tel1", "tel2", "tel3", "tel4", "tel5", "tel6");
				quandoCalar(() -> {
					som(j, "fone_poe", 0.8F, 1);
					Vulto o = entra(j, "observador", Vulto.PARADO, 0.5, G, 122.5, 0).olha(true);          // do outro lado do portao, na luz do poste
					o.vida = () -> {
						if (ve(j, o) && ++o.visto > 40 || o.idade > 400) {
							o.visto = 0;
							Rede.avisar(j, "pisca:8");
							Cidade.n(m, Cidade.p(-5, G + 4, 118), 0);
							o.discard();
							falar(j, "vulto1", "vulto2");
							quandoCalar(() -> ir(j, Etapa.ALICATE));
						}
					};
					falar(j, "tel7");
				});
			}
			case ALICATE -> {
				tirar(j, p);
				som(j, "alicate", 0.8F, 1);
				ir(j, Etapa.PORTAO);
			}
			case PORTAO -> {
				somEm(j, p.getCenter(), "corta", 1.3F, 1);
				depois(5, () -> somEm(j, p.getCenter(), "corrente", 1.3F, 0.9F));
				depois(16, () -> ir(j, Etapa.VILA));
			}
			case CASAS -> {
				String o = p.equals(Cidade.JORNAL) ? "jornal" : p.equals(Cidade.BILHETE) ? "bilhete" : "foto";
				documento(j, o);
				if (feito(j, d, CASAS, p))
					ir(j, Etapa.PAREDE);
				else {
					falar(j, "doc_" + o);
					if (Integer.bitCount(d.feitos) == 2)
						batem(j, p);
				}
			}
			case PIER -> {
				tirar(j, p);
				som(j, "chaves", 0.9F, 1);
				pronta = false;
				Rede.mandar(j, new Rede.Estado("pier", 0, -1, List.of(), ""));
				depois(30, () -> {                                                                // primeiro o estouro na agua; so depois ele aparece saindo dali
					Vec3 a = new Vec3(-109.6, G, 84.5);
					somEm(j, a, "sai_agua", 3, 1);
					som(j, "sai_agua", 0.7F, 1);
					Rede.avisar(j, "treme:12");
					for (int k = 0; k < 6; k++)
						depois(k * 2, () -> m.sendParticles(net.minecraft.core.particles.ParticleTypes.SPIT, a.x, G + 0.3, a.z, 34, 0.7, 0.7, 0.7, 0.16));
				});
				depois(48, () -> ir(j, Etapa.CORRER));
			}
			case POSTO -> {
				som(j, "chaves", 0.6F, 1);
				depois(14, () -> som(j, "destranca", 1, 1));
				depois(22, () -> {
					somEm(j, p.getCenter(), "porta_metal", 0.9F, 1);
					ir(j, Etapa.GALAO);
				});
				pronta = false;
			}
			case GALAO -> {
				tirar(j, p);
				som(j, "pega", 1, 0.8F);
				falar(j, "galao");
				ir(j, Etapa.BOMBA);
			}
			case BOMBA -> {
				somEm(j, p.getCenter(), "despeja", 1, 0.9F);
				falar(j, "bomba");
				ir(j, Etapa.GERADOR);
			}
			case GERADOR -> {
				somEm(j, p.getCenter(), "despeja", 1, 1);
				pronta = false;
				depois(50, () -> somEm(j, p.getCenter(), "liga", 1.2F, 1.1F));
				depois(82, () -> somEm(j, p.getCenter(), "gerador", 1.2F, 1));
				depois(92, () -> ir(j, Etapa.RADIO));
			}
			case RADIO -> Rede.avisar(j, "radio:");
			case HOSPITAL -> {
				somEm(j, p.getCenter(), "porta_metal", 1.2F, 0.9F);
				ir(j, Etapa.FICHAS);
			}
			case FICHAS -> {
				String o = p.equals(Cidade.FICHA1) ? "ficha1" : p.equals(Cidade.FICHA2) ? "ficha2" : "ficha3";
				documento(j, o);
				if (feito(j, d, FICHAS, p))
					ir(j, Etapa.ARQUIVO);
				else {
					falar(j, "doc_" + o);
					if (Integer.bitCount(d.feitos) == 2)
						costas(j);
				}
			}
			case ARQUIVO -> {
				som(j, "gaveta", 0.9F, 1);
				documento(j, "hoje");
				ir(j, Etapa.ESTACAO);
			}
			case ESTACAO -> {
				som(j, "destranca", 1, 0.9F);
				depois(8, () -> {
					somEm(j, p.getCenter(), "porta_metal", 0.9F, 1);
					ir(j, Etapa.MAPA);
				});
				pronta = false;
			}
			case MAPA -> {
				documento(j, "mapa");
				somEm(j, new Vec3(-40, G + 1, -78), "trem", 1.6F, 0.8F);
				ir(j, Etapa.FLORESTA);
			}
			case FUGIR -> {
				som(j, "porta_metal", 1, 0.8F);
				depois(14, () -> som(j, "batida", 1, 0.7F));
				Rede.avisar(j, "tela:corta");
				pronta = false;
				for (Vulto v : ELENCO)
					v.discard();
				depois(30, () -> {
					ir(j, Etapa.TUNEL, true);
					Rede.avisar(j, "tela:volta");
				});
			}
			case GARAGEM -> {
				if (p.equals(Cidade.REGISTRO))
					documento(j, "registro");
				else if (p.equals(Cidade.MOCHILA))
					documento(j, "carta");
				else {
					som(j, "gravador", 1, 1);
					depois(10, () -> som(j, "estatica", 0.25F, 0.8F));
					falar(j, "fita1", "fita2", "fita3", "fita4", "fita5");
				}
				if (feito(j, d, GARAGEM, p))
					quandoCalar(() -> ir(j, Etapa.PORTA));
				else if (!p.equals(Cidade.GRAVADOR))
					falar(j, p.equals(Cidade.REGISTRO) ? "doc_registro" : "doc_carta");
				if (Integer.bitCount(d.feitos) == 2 && onibus != null)
					voltaram(j);
			}
			case PORTA -> {
				somEm(j, p.getCenter(), "range", 1, 0.9F);
				ir(j, Etapa.CASA);
			}
			case CASA -> retrato(j, d);
			case SAIR -> {
				som(j, "batida", 0.8F, 1);
				Rede.avisar(j, "tela:corta");
				pronta = false;
				depois(35, () -> {
					ir(j, Etapa.ONIBUS, true);
					Rede.avisar(j, "tela:volta");
				});
			}
			default -> {
			}
		}
	}

	/** o retrato sem rosto; a luz cai, e quem esta na porta do quarto e quase voce */
	private static void retrato(ServerPlayer j, Dados d) {
		ServerLevel m = j.serverLevel();
		documento(j, "retrato");
		pronta = false;
		Rede.mandar(j, new Rede.Estado("casa", 0, -1, List.of(), ""));
		depois(20, () -> falar(j, "retrato1"));
		depois(110, () -> {
			for (BlockPos q : new BlockPos[] { Cidade.p(4, G + 3, -343), Cidade.p(0, G + 3, -335), Cidade.p(-4, G, -336) })
				Cidade.n(m, q, 0);
			abrir(m, Cidade.PORTA_CASA, false);
			som(j, "batida", 0.9F, 0.7F);
			Vulto s = entra(j, "sem_rosto", Vulto.PARADO, 3.5, G, -338.5, 180).olha(true);
			s.vida = () -> {
				s.virar(j.position());
				if (ve(j, s) && ++s.visto > 14 || s.idade > 240) {
					s.discard();
					Rede.avisar(j, "susto:sem_rosto");
					depois(60, () -> {
						Cidade.n(m, Cidade.p(4, G + 3, -343), 1);
						Cidade.n(m, Cidade.p(0, G + 3, -335), 1);
						ir(j, Etapa.ATENDER);
					});
				}
			};
		});
	}

	static void pedido(ServerPlayer j, Dados d, String o) {
		if (o.startsWith("lugar:")) {
			if (d.etapa == Etapa.VIAGEM && solto && onibus != null && j.getVehicle() == onibus)
				onibus.assento(onibus.assento() + (o.endsWith("-1") ? -1 : 1));
			return;
		}
		if (procura && !pronta && o.equals("mapa") && d.etapa == Etapa.VIAGEM)
			olhou = true;                                                                       // abriu o mapa antes de a conversa acabar: vale tambem
		if (!pronta && !o.equals("marca:parede") && !((d.etapa == Etapa.BRIGA || d.etapa == Etapa.FIM) && o.equals("pula")))
			return;
		switch (d.etapa) {
			case EMBARCAR -> {
				if (o.equals("toca"))
					ir(j, Etapa.VIAGEM);
			}
			case BRIGA -> {
				if (o.equals("pula"))
					naRua(j);
			}
			case FIM -> {
				if (o.equals("pula"))
					creditos(j, d);
			}
			case VIAGEM -> {
				if (o.equals("mapa") && conta == 0)
					semMapa(j);
			}
			case DESCER -> {
				if (o.equals("desce")) {
					levar(j, new Vec3(5.4, G, 148.2), 0);
					ir(j, Etapa.HORARIO);
				}
			}
			case PAREDE -> {
				if (o.equals("marca:parede") && Cidade.lugar(j.position()).equals("vila")) {
					mensagem(j, 4);
					ir(j, Etapa.PIER);
				}
			}
			case RADIO -> {
				if (o.equals("radio"))
					ir(j, Etapa.VIDRO);
			}
			case ATENDER -> {
				if (o.equals("abriu")) {
					pronta = false;
					vezNova(j);
					falar(j, "mae1", "mae2", "mae3", "mae4", "mae5", "mae6");
					quandoCalar(() -> ir(j, Etapa.SAIR));
				}
			}
			case ONIBUS -> {
				if (o.equals("toca"))
					Rede.avisar(j, "escolha:" + d.fotos);
				else if (o.equals("sentar"))
					novo(j, d);
				else if (o.equals("carta") && d.fotos == 127)
					verdade(j, d);
			}
			case FLORESTA -> {
				if (o.equals("flash"))                                                          // a luz da camera espanta por um tempo
					for (Vulto v : ELENCO)
						if (v.distanceTo(j) < 20 && ve(j, v)) {
							somEm(j, v.position(), "fantasma", 1.1F, 0.7F);
							Vec3 w = chao(j, 40, 180);
							v.setPos(w.x, G, w.z);
						}
			}
			default -> {
			}
		}
	}

	/** para o celular de tocar */
	private static void vezNova(ServerPlayer j) {
		Rede.mandar(j, new Rede.Estado("atender", 0, -1, List.of(), "fone"));
		Historia.parar();
	}

	// ---- os finais

	private static void acabou(ServerPlayer j, Dados d, String qual, int bit) {
		d.finais |= bit;
		contar(j);
		Rede.avisar(j, "fim:" + qual);
		creditos = true;
		ir(j, Etapa.FIM);
		creditos = false;
	}

	/** o final ja foi contado: so faltam os creditos */
	private static boolean creditos;

	/** em casa: um corre para o outro, o abraco, a conversa, e os dois entram */
	private static void abraco(ServerPlayer j, Dados d) {
		ServerLevel m = j.serverLevel();
		Rede.avisar(j, "tela:corta");
		depois(14, () -> {
			levar(j, Cidade.CASA_FORA, 90);
			bater(m, true);
			Vulto mae = entra(j, "mae", Vulto.PARADO, 608.6, G, 46.5, 90), eu = entra(j, "eu", Vulto.CORRE, 602.2, G, 46.5, -90);
			plano(j, "600.6 66.5 49.6 -116 11", "602.2 66.2 49.2 -122 10", 90);                        // a rua, a casa, e ela na porta
			depois(4, () -> Rede.avisar(j, "tela:volta"));
			falar(j, "abraco1", "abraco2");
			eu.vida = () -> chega(eu, new Vec3(606.18, G, 46.39), 0.13, Vulto.CORRE, Vulto.ABRACA, -90);
			depois(16, () -> mae.vida = () -> chega(mae, new Vec3(606.6, G, 46.61), 0.09, Vulto.CORRE, Vulto.ABRACA, 90));
			depois(84, () -> plano(j, "606.1 65.75 48.9 178 5", "606.35 65.7 48.3 180 4", 200));          // de lado: o abraco
			quandoCalar(() -> {
				falar(j, "abraco3", "abraco4");
				quandoCalar(() -> {
					plano(j, "604.75 65.95 47.35 -117 8", "604.95 65.9 47.3 -116 7", 170);                 // o rosto dela
					falar(j, "abraco5");
					quandoCalar(() -> {
						plano(j, "608.0 65.95 45.65 63 8", "607.8 65.9 45.7 64 7", 170);                      // o de quem voltou
						falar(j, "abraco6");
						quandoCalar(() -> {
							plano(j, "606.4 65.75 48.5 180 5", "606.4 65.7 48.0 180 4", 260);
							falar(j, "abraco7");
							if (comLia)
								falar(j, "abraco_lia1", "abraco_lia2", "abraco_lia3");
							falar(j, "abraco8");
							quandoCalar(() -> {
								plano(j, "602.6 65.9 47.6 -101 5", "600.4 66.3 47.9 -101 6", 170);               // os dois entram em casa
								falar(j, "abraco9");
								mae.vida = () -> chega(mae, new Vec3(613.2, G, 46.5), 0.07, Vulto.ANDA, Vulto.PARADO, 90);
								depois(18, () -> eu.vida = () -> chega(eu, new Vec3(612, G, 46.5), 0.07, Vulto.ANDA, Vulto.PARADO, -90));
								depois(100, () -> Rede.avisar(j, "tela:some"));
								depois(140, () -> creditos(j, d));
							});
						});
					});
				});
			});
		});
	}

	/** anda em linha reta ate p; la, para na pose e vira para yaw */
	private static void chega(Vulto v, Vec3 p, double passo, int indo, int la, float yaw) {
		Vec3 d = p.subtract(v.position());
		if (d.horizontalDistance() <= passo) {
			v.setPos(p);
			v.setYRot(yaw);
			v.pose(la);
			return;
		}
		v.virar(p);
		v.pose(indo);
		d = d.normalize().scale(passo);
		v.setPos(v.getX() + d.x, G, v.getZ() + d.z);
	}

	private static void creditos(ServerPlayer j, Dados d) {
		calar(j);
		Rede.avisar(j, "tela:corta");
		Rede.avisar(j, "plano:fim");
		acabou(j, d, comLia ? "verdade" : "volta", comLia ? 4 : 2);
	}

	private static void embarca(ServerPlayer j, int luz) {
		pronta = false;
		Rede.mandar(j, new Rede.Estado("fim", 0, -1, List.of(), ""));
		Rede.avisar(j, "tela:corta");
		Onibus o = onibus;
		depois(20, () -> {
			o.porta(false);
			som(j, "porta_onibus", 0.8F, 1);
			o.luz(luz);
			levar(j, new Vec3(602, G, -60), 180);
			o.pular(602, -60);
		});
		depois(46, () -> {
			j.startRiding(o, true);
			o.velJa(0.38F);
			o.vel(0.38F);
		});
		depois(70, () -> Rede.avisar(j, "tela:volta"));
	}

	private static void novo(ServerPlayer j, Dados d) {
		embarca(j, Onibus.ACESA);
		depois(90, () -> falar(j, "novo1", "novo2", "novo3", "novo4"));
		depois(100, () -> quandoCalar(() -> {
			apagao(j, 30, () -> som(j, "sussurro", 0.8F, 0.7F));
			depois(52, () -> acabou(j, d, "novo", 1));
		}));
	}

	private static void verdade(ServerPlayer j, Dados d) {
		pronta = false;
		Rede.mandar(j, new Rede.Estado("fim", 0, -1, List.of(), ""));
		falar(j, "verdade1", "verdade2", "verdade3", "verdade4", "verdade5");
		quandoCalar(() -> {
			embarca(j, Onibus.QUENTE);
			depois(44, () -> {                                                                // so depois de o pedaco da estrada carregar
				for (var e : List.copyOf(onibus.getPassengers()))
					if (e instanceof Vulto)
						e.discard();
				entra(j, "motorista_vivo", Vulto.DIRIGE, 602, G, -60, 180).lugar(onibus, 0);
				entra(j, "lia", Vulto.SENTADO, 602, G, -60, 180).lugar(onibus, 6).olha(true);
			});
			depois(110, () -> falar(j, "verdade6", "verdade7", "verdade8", "verdade9"));
			depois(120, () -> quandoCalar(() -> {
				Rede.avisar(j, "tela:some");
				depois(45, () -> {
					d.finais |= 4;
					levar(j, new Vec3(600.5, G, 20), 0);
					onibus.discard();
					comLia = true;
					ir(j, Etapa.ANDAR);
					Rede.avisar(j, "tela:volta");
				});
			}));
		});
	}

	// ---- a cada tique

	private static boolean chegou(ServerPlayer j, double x, double z, double raio) {
		return pronta && Math.hypot(j.getX() - x, j.getZ() - z) < raio;
	}

	static void tique(ServerPlayer j, Dados d) {
		ServerLevel m = j.serverLevel();
		switch (d.etapa) {
			case RUA -> {
				if (chegou(j, 606.5, 9, 4))
					ir(j, Etapa.ESPERAR);
			}
			case VIAGEM -> {
				if (onibus != null && onibus.vel() > 0 && !j.isPassenger())
					j.startRiding(onibus, true);
				if (onibus != null && pronta && conta == 0 && onibus.getZ() < -470) {                    // demorou para abrir o celular: a estrada se repete
					conta = -1;
					carrega(m, -240);
					depois(80, () -> apagao(j, 22, () -> {
						onibus.pular(602, -240);
						conta = 0;
					}));
				}
				if (agora % 4 == 0)
					m.getChunkSource().move(j);                                                // depois do salto, mostra o onibus de novo na hora
			}
			case EMBARCAR -> {
				if (onibus != null && !pronta && onibus.vel() > 0) {
					double falta = onibus.getZ() - Cidade.ONIBUS_PONTO.z, v = onibus.vel();
					if (falta < v * v / 0.015 + 0.6)                                                // freia para parar certinho no ponto
						onibus.vel(0);
					if (conta == 0 && falta < 24) {
						conta = 1;
						somEm(j, onibus.position(), "freio", 1.2F, 1);
					}
				} else if (onibus != null && !pronta && onibus.vel() == 0 && !onibus.porta()) {
					onibus.setPos(Cidade.ONIBUS_PONTO);
					onibus.porta(true);
					somEm(j, onibus.position(), "porta_onibus", 1, 1);
					falar(j, "ponto4");
					mostrar(j);
				}
			}
			case TELEFONE -> {
				if (pronta && agora % 62 == 0)
					somEm(j, Cidade.ORELHAO.getCenter(), "orelhao", 1.6F, 1);
			}
			case VILA -> {
				if (chegou(j, -10, 84.5, 6))
					ir(j, Etapa.CASAS);
			}
			case CORRER -> {
				if (j.getX() > -52)
					ir(j, Etapa.POSTO);
			}
			case VIDRO -> {
				if (pronta && j.getZ() < 66 && Math.abs(j.getX()) < 8)
					ir(j, Etapa.CIDADE);
			}
			case CIDADE -> {
				if (agora % 9 == 0)
					for (int z : Cidade.POSTES)
						for (int l = -1; l <= 1; l += 2) {
							BlockPos q = Cidade.p(l * 5, G + 4, z);
							if (z > j.getZ() + 5 && m.getBlockState(q).getValue(Aparelho.N) == 1) {
								Cidade.n(m, q, 0);
								somEm(j, q.getCenter(), "apaga", 1.6F, 1);
								return;
							}
						}
				if (chegou(j, 0, 5, 12))
					ir(j, Etapa.HOSPITAL);
			}
			case FLORESTA -> {
				if (pronta && j.getZ() < -150)
					ir(j, Etapa.FUGIR);
			}
			case TUNEL -> {                                                                      // as luzes morrem atras de quem passa, e algo pesado vem no escuro
				for (int z = -266; z > -299; z -= 6)
					if (j.getZ() < z - 7 && m.getBlockState(Cidade.p(0, G + 4, z)).is(Coisas.LUMINARIA) && m.getBlockState(Cidade.p(0, G + 4, z)).getValue(Aparelho.N) != 0) {
						Vec3 q = Cidade.p(0, G + 4, z).getCenter();
						Cidade.n(m, Cidade.p(0, G + 4, z), 0);
						somEm(j, q, "apaga", 1.6F, 1);
						depois(16, () -> somEm(j, q, "pisada", 1.6F, 0.8F));
						depois(34, () -> somEm(j, q, "pisada", 1.6F, 0.85F));
						break;
					}
				if (pronta && j.getZ() < -300)
					ir(j, Etapa.GARAGEM);
			}
			case ONIBUS -> {
				if (pronta && j.getZ() > 163) {
					pronta = false;
					Rede.avisar(j, "tela:corta");
					depois(25, () -> {
						ir(j, Etapa.ANDAR, true);
						Rede.avisar(j, "tela:volta");
					});
				}
			}
			case ANDAR -> andar(j, d);
			default -> {
			}
		}
	}

	/** a estrada de volta: quem olha para tras, volta */
	private static void andar(ServerPlayer j, Dados d) {
		if (j.distanceToSqr(608.2, G, 46.5) < 20) {
			ir(j, Etapa.FIM);
			return;
		}
		if (!pronta || j.getZ() > -25)
			return;
		int n = (int) ((j.getZ() + 170) / 30);
		boolean anda = Math.hypot(j.getX() - antes.x, j.getZ() - antes.z) > 0.04;
		antes = j.position();
		if (n % 2 == 1) {                                                                       // alguem pisa junto com quem joga; quando se para, ele da um passo a mais
			if (anda && ++pisou % 9 == 0)
				somEm(j, perto(j, 4.2 - Math.min(2, pisou * 0.012), 180), "passo", 0.8F, 0.72F);
			else if (!anda && pisou > 20) {
				pisou = 0;
				depois(8, () -> somEm(j, perto(j, 2, 180), "passo", 1, 0.72F));
				depois(30, () -> somEm(j, perto(j, 1.6, 180), "bafo", 0.8F, 0.9F));
			}
		} else {
			pisou = 0;
			if (agora % 310 == 0)
				somEm(j, perto(j, 3, agora % 620 == 0 ? 150 : 210), "sussurro", 0.9F, 0.8F);
		}
		if (n > conta / 100 && n < 5) {
			conta = n * 100 + conta % 100;
			falar(j, "atras" + n);
		}
		if (Math.abs(Mth.wrapDegrees(j.getYRot())) > 105) {
			if (++molha > 9) {
				molha = 0;
				Rede.avisar(j, "susto:observador");
				double z = Math.max(-170, j.getZ() - 45);
				depois(16, () -> {
					Rede.avisar(j, "pisca:16");
					levar(j, new Vec3(600.5, G, z), 0);
					comentar(j, "olhou");
				});
			}
		} else
			molha = 0;
	}

	private static Vec3 antes = Vec3.ZERO;
	private static int pisou;

	/** batem na porta da casa; quando se olha para fora, tem alguem na frente dela */
	private static void batem(ServerPlayer j, BlockPos doc) {
		int cx = doc.equals(Cidade.JORNAL) ? -20 : doc.equals(Cidade.BILHETE) ? -38 : -56, z = doc.equals(Cidade.BILHETE) ? 88 : 80, fora = z == 88 ? -1 : 1;
		depois(110, () -> {
			if (j.distanceToSqr(cx, G, z) > 200)
				return;
			ServerLevel m = j.serverLevel();
			BlockPos porta = Cidade.p(cx, G, z);
			for (BlockPos q : new BlockPos[] { porta, porta.above() })
				if (m.getBlockState(q).getBlock() instanceof net.minecraft.world.level.block.DoorBlock)
					m.setBlock(q, m.getBlockState(q).setValue(net.minecraft.world.level.block.DoorBlock.OPEN, false), 10);
			somEm(j, porta.getCenter(), "bate_porta", 1.8F, 0.8F);
			Rede.avisar(j, "treme:3");
			Vulto v = entra(j, "passageiro_a", Vulto.ENCARA, cx + 0.5, G, z + 0.5 + fora * 1.6, fora > 0 ? 180 : 0).olha(true);
			v.vida = () -> {
				if (v.distanceTo(j) < 3.4 && ve(j, v) && ++v.visto > 5) {
					v.discard();
					Rede.avisar(j, "susto:passageiro_a");
				} else if (v.idade > 700)
					v.discard();
			};
		});
	}

	/** no hospital: unhas na parede; quem se vira da de cara com um deles */
	private static void costas(ServerPlayer j) {
		depois(120, () -> {
			somEm(j, perto(j, 3, 180), "arranha", 1.1F, 0.9F);
			depois(40, () -> {
				Vec3 v = Caminho.lugar(j, 2.3, 180);
				if (v == null || v.distanceTo(j.position()) > 4)
					return;
				BlockPos b = BlockPos.containing(v.x, j.getY() + 0.1, v.z);
				ServerLevel m = j.serverLevel();
				if (!m.getBlockState(b).isAir() || !m.getBlockState(b.above()).isAir())
					return;
				Vulto o = entra(j, "passageiro_b", Vulto.ENCARA, v.x, Math.floor(j.getY() + 0.1), v.z, 0).olha(true);
				o.vida = () -> {
					o.virar(j.position());
					if (ve(j, o) && ++o.visto > 12 || o.idade > 260) {
						if (o.visto > 12) {
							Rede.avisar(j, "pisca:9");
							som(j, "ossos2", 1, 0.9F);
							Rede.avisar(j, "treme:7");
						}
						o.discard();
					}
				};
			});
		});
	}

	/** no cinema: a plateia estava vendo o filme. Agora esta vendo voce */
	static void plateia(ServerPlayer j) {
		int[][] l = { { -76, -5 }, { -76, 4 }, { -74, -3 }, { -74, 6 }, { -72, -7 }, { -72, 3 }, { -72, 7 }, { -70, -4 } };
		List<Vulto> todos = new ArrayList<>();
		for (int i = 0; i < l.length; i++)
			todos.add(entra(j, "passageiro_" + "abcd".charAt(i % 4), Vulto.SENTADO, l[i][0] + 0.45, G + 0.05, l[i][1] + 0.5, 90));
		Vulto um = todos.get(0);
		um.vida = () -> {
			if (um.visto == 0 && j.getX() < -68.5) {
				um.visto = 1;
				um.idade = 0;
				som(j, "ossos", 0.9F, 0.8F);
				for (Vulto v : todos)
					v.pose(Vulto.SENTADO).olha(true);
			} else if (um.visto == 1 && um.idade > 90) {
				um.visto = 2;
				Rede.avisar(j, "pisca:14");
				som(j, "sussurro", 0.8F, 0.7F);
				todos.forEach(Vulto::discard);
			}
		};
	}

	/** na garagem: o onibus morto nao esta mais vazio */
	private static void voltaram(ServerPlayer j) {
		depois(140, () -> {
			for (int i = 0; i < 5; i++)
				entra(j, "passageiro_" + "abcda".charAt(i), Vulto.SENTADO, 8.5, G, -315, 180).lugar(onibus, 3 + i).olha(true);
			somEm(j, onibus.position(), "ossos2", 1.4F, 0.7F);
			onibus.luz(Onibus.PISCA);
			depois(70, () -> {
				onibus.luz(Onibus.APAGADA);
				gente(onibus, 0);
				somEm(j, onibus.position(), "apaga", 1, 1);
			});
		});
	}

	private static int molha;
	/** o motorista leu a carta e trouxe quem joga ate em casa */
	private static boolean comLia;
}
