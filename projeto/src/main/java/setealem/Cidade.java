package setealem;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.DoublePlantBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;

/**
 * O mapa inteiro, construido por codigo num mundo plano (anda-se em y 64). Norte = z menor.
 * A rua de casa e a estrada do onibus ficam em x 600. Sete Alem fica em x 0, do sul para o norte:
 * parada (z 150), portao (132), posto (105), vila e lago a oeste (84), cidade (50 a -50), estacao (-65), floresta (-84 a -190); o tunel, a garagem e a casa ficam mais ao norte (-260 a -346).
 */
public class Cidade {
	static final int VERSAO = 4;
	public static final int G = 64;
	private static final int QUIETO = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

	// ---- os lugares da historia
	static final Vec3 CASA_FORA = v(606.5, 46.5), PONTO = v(606.5, 9.5), ONIBUS_PONTO = v(602, 12), PARADA = v(6.5, 149.5), ONIBUS_PARADA = v(2, 152);
	static final BlockPos HORARIO0 = p(608, G + 1, 7), HORARIO = p(8, G + 1, 145), LIXEIRA = p(6, G, 141), ALICATE = p(-12, G + 1, 138), CORRENTE = p(0, G + 1, 132);
	public static final BlockPos ORELHAO = p(-6, G, 146);
	static final BlockPos JORNAL = p(-23, G + 1, 72), BILHETE = p(-41, G + 1, 96), FOTO = p(-59, G + 1, 72), CHAVE = p(-105, G, 84);
	static final BlockPos PORTA_POSTO = p(22, G, 104), GALAO = p(31, G, 109), BOMBA = p(13, G, 105), GERADOR = p(28, G, 114), RADIO = p(31, G + 1, 100);
	static final BlockPos PORTA_HOSPITAL = p(72, G, 0), FICHA1 = p(79, G + 1, -9), FICHA2 = p(101, G + 1, 9), FICHA3 = p(84, G + 6, -9), ARQUIVO = p(106, G + 5, 9);
	static final BlockPos PORTA_ESTACAO = p(0, G, -58), MAPA = p(-9, G + 1, -67), ALCAPAO = p(20, G, -186);
	static final BlockPos REGISTRO = p(-14, G + 1, -304), GRAVADOR = p(-15, G + 1, -322), MOCHILA = p(4, G, -321), PORTA_CASA = p(0, G, -331), RETRATO = p(4, G + 1, -344);
	/** documentos que ninguem manda procurar */
	static final BlockPos DOC_IGREJA = p(-71, G + 1, 68), DOC_CINEMA = p(-64, G + 1, -8);
	/** pilhas espalhadas */
	public static final BlockPos[] PILHAS = { p(-35, G + 1, 92), p(25, G + 1, 100), p(-66, G + 1, 8), p(95, G + 1, -9), p(9, G + 1, -67), p(-16, G + 1, -312) };
	/** por onde se atravessa a floresta */
	static final Vec3[] TRILHA = { v(0.5, -84), v(-18, -102), v(10, -122), v(-22, -144), v(14, -164), v(20.5, -184) };

	/** o que esta escrito nas paredes: letreiro de sempre, ou marca que so a camera ve */
	public record Escrito(String chave, double x, double y, double z, float yaw, float tamanho, int cor, boolean oculto) {
	}

	public static final Escrito[] ESCRITOS = {
			e("hospital", 71.94, G + 11.2, 0.5, 90, 1.5F, 0xC23A34), e("pronto", 71.94, G + 4.55, 0.5, 90, 0.55F, 0xB9C4BE), e("cinema", -60.94, G + 7.4, 0.5, -90, 1.4F, 0xD8B25A), e("filme", -59.94, G + 4.6, 0.5, -90, 0.6F, 0xE8E0C8),
			e("estacao", 0.5, G + 7.1, -55.94, 0, 1.3F, 0xC9C2AC), e("posto", 13, G + 5.35, 114.06, 0, 0.9F, 0xD9C27A), e("posto", 7.94, G + 5.35, 107.5, 90, 0.9F, 0xD9C27A), e("loja", 21.94, G + 3.7, 104.5, 90, 0.5F, 0xC8C2B0),
			e("garagem", 0.5, G + 7.2, -328.94, 0, 1.2F, 0xB9A24A), e("bar", -6.94, G + 3.5, 35.5, -90, 0.6F, 0xC9B27A), e("farmacia", 7.94, G + 3.5, 24.5, 90, 0.6F, 0x9FC8B0), e("mercado", 20.5, G + 3.5, -6.94, 0, 0.6F, 0xC8B090), e("hotel", -24.5, G + 3.5, 7.94, 180, 0.6F, 0xB89AC0), e("escola", 40.5, G + 3.5, 7.94, 180, 0.6F, 0xC8C8A0), e("igreja", -70.5, G + 6.2, 80.06, 0, 0.55F, 0xB8B09A),
			m("parede", -57.9, G + 2.35, 72.06, 0, 0.5F), m("rua", 8.94, G + 2.6, 147, 90, 0.4F), m("igreja", -70.5, G + 3.4, 67.06, 0, 0.5F), m("hospital", 111.94, G + 2.6, 0.5, 90, 0.6F), m("espelho", 95.5, G + 7.8, 12.94, 180, 0.4F), m("garagem", -18.94, G + 3.2, -314, -90, 0.7F), m("cinema", -81.94, G + 4, 0.5, -90, 0.8F),
			m("seta_e", 3, G + 2.2, -113, 0, 0.9F), m("seta_o", -14, G + 2.2, -137, 0, 0.9F), m("seta_d", 6, G + 2.2, -157, 0, 0.9F) };

	/** carros inteiros, estacionados: meio do carro, para onde olha (0 = sul, 90 = oeste, 180 = norte, -90 = leste), modelo e cor */
	public record Carro(double x, double z, float yaw, int modelo, int cor) {
	}

	public static final Carro[] CARROS = { new Carro(3.1, 42.5, 180, 0, 0), new Carro(-2.1, 29.5, 0, 1, 2), new Carro(3.1, 25.5, 180, 2, 3), new Carro(-2.1, -24.5, 0, 0, 1), new Carro(3.1, -40.5, 180, 1, 4), new Carro(24.5, 3.1, -90, 2, 5), new Carro(40.5, -2.1, 90, 0, 3), new Carro(56.5, 3.1, -90, 1, 0),
			new Carro(-30.5, -2.1, 90, 0, 2), new Carro(-43.5, 3.1, -90, 2, 0), new Carro(17.5, 116.5, 90, 1, 1), new Carro(588.5, 37.5, -90, 0, 1), new Carro(588.5, 16.5, -90, 1, 2), new Carro(613.5, 56.5, 90, 2, 3), new Carro(613.5, 38, 90, 1, 4) };

	/** placas de bloco: onde estao e para que lado olham. Nada pode ficar na frente delas (o teste confere) */
	public record Placa(BlockPos onde, Direction lado) {
	}

	public static final Placa[] PLACAS = { new Placa(HORARIO0, Direction.WEST), new Placa(HORARIO, Direction.WEST), new Placa(p(605, G + 1, 12), Direction.WEST), new Placa(p(5, G + 1, 151), Direction.WEST), new Placa(p(-6, G + 1, 133), Direction.SOUTH), new Placa(p(6, G + 1, 133), Direction.SOUTH),
			new Placa(p(23, G + 1, 110), Direction.NORTH), new Placa(p(-67, G + 1, 4), Direction.EAST), new Placa(p(-67, G + 1, -3), Direction.EAST) };

	/** os sete passageiros de 1987: parados onde ninguem os ve, a nao ser pela camera. modelo, lugar, para onde olham */
	public record Alguem(String modelo, double x, double y, double z, float yaw) {
	}

	public static final Alguem[] SETE = { new Alguem("passageiro_a", -8.5, G, 152.5, -90), new Alguem("passageiro_b", -70.5, G, 74.5, 0), new Alguem("passageiro_c", -100.5, G, 87.2, -60), new Alguem("passageiro_d", 30.5, G, 118.5, 150), new Alguem("passageiro_b", -80.5, G + 1, -4.5, -90), new Alguem("passageiro_a", 104.5, G + 5, -8.5, 40), new Alguem("lia", 11.5, G, -74.5, 60) };

	/** onde da para andar; fora daqui, a mata devolve */
	public record Area(int x0, int z0, int x1, int z1, String nome) {
		public boolean tem(double x, double z) {
			return x >= x0 && x <= x1 && z >= z0 && z <= z1;
		}
	}

	public static final Area[] AREAS = { new Area(-15, 48, 15, 170, "estrada"), new Area(4, 90, 40, 124, "posto"), new Area(-90, 60, 0, 104, "vila"), new Area(-126, 58, -86, 112, "lago"), new Area(-88, -56, 118, 54, "cidade"), new Area(-32, -84, 32, -54, "estacao"), new Area(-52, -194, 52, -80, "floresta"), new Area(-24, -350, 24, -255, "garagem"), new Area(584, -580, 624, 74, "rua") };

	public static String lugar(Vec3 q) {
		for (int i = AREAS.length - 1; i >= 0; i--)                                              // de tras para frente: posto e vila valem mais que a estrada
			if (AREAS[i].tem(q.x, q.z) && !(i == 0 && AREAS[1].tem(q.x, q.z) && q.x > 8))
				return AREAS[i].nome;
		return AREAS[0].tem(q.x, q.z) ? "estrada" : "";
	}

	private static Escrito e(String c, double x, double y, double z, float yaw, float t, int cor) {
		return new Escrito("letreiro." + c, x, y, z, yaw, t, cor, false);
	}

	private static Escrito m(String c, double x, double y, double z, float yaw, float t) {
		return new Escrito("marca." + c, x, y, z, yaw, t, 0xE23A2E, true);
	}

	static BlockPos p(int x, int y, int z) {
		return new BlockPos(x, y, z);
	}

	static Vec3 v(double x, double z) {
		return new Vec3(x, G, z);
	}

	/** orelhao, bomba e portas tem dois blocos: vale o de baixo */
	public static BlockPos principal(BlockPos b) {
		for (BlockPos d : new BlockPos[] { ORELHAO, BOMBA, PORTA_POSTO, PORTA_HOSPITAL, PORTA_ESTACAO, PORTA_CASA })
			if (b.equals(d.above()))
				return d;
		if (b.getZ() == 132 && Math.abs(b.getX()) <= 3)
			return CORRENTE;
		if (b.equals(p(1, G, -58)) || b.equals(p(1, G + 1, -58)))
			return PORTA_ESTACAO;
		if (b.equals(p(72, G, 1)) || b.equals(p(72, G + 1, 1)))
			return PORTA_HOSPITAL;
		return b;
	}

	/** documento que ninguem manda procurar */
	public static boolean extra(BlockPos q) {
		return q.equals(DOC_IGREJA) || q.equals(DOC_CINEMA);
	}

	// ---- construcao

	private final ServerLevel m;
	private final Random r = new Random(747);
	private final List<BlockPos> ligar = new ArrayList<>();

	private Cidade(ServerLevel m) {
		this.m = m;
	}

	/** volta ao campo vazio, para construir de novo num mundo que ja existia */
	static void limpar(ServerLevel m) {
		var q = new BlockPos.MutableBlockPos();
		for (int[] a : new int[][] { { -160, -354, 134, 220 }, { 556, -646, 646, 136 } })
			for (int x = a[0]; x <= a[2]; x++)
				for (int z = a[1]; z <= a[3]; z++)
					for (int y = G - 8; y < G + 28; y++) {
						BlockState s = (y >= G ? Blocks.AIR : y == G - 1 ? Blocks.GRASS_BLOCK : y > G - 4 ? Blocks.DIRT : Blocks.STONE).defaultBlockState();
						if (m.getBlockState(q.set(x, y, z)) != s)
							m.setBlock(q, s, QUIETO);
					}
	}

	/** tira mato e galho da frente de tudo o que se le */
	private void desimpedir() {
		for (Placa a : PLACAS)
			for (int k = 1; k < 9; k++)
				for (int l = -1 - k / 3; l <= 1 + k / 3; l++)
					for (int y = -1; y < 3; y++)
						poda(a.onde.relative(a.lado, k).relative(a.lado.getClockWise(), l).above(y));
		for (Escrito e : ESCRITOS)
			for (int k = 0; k < 11; k++)
				for (int l = -5; l <= 5; l++)
					for (int y = -3; y < 3; y++) {
						double s = -Math.sin(Math.toRadians(e.yaw)), c = Math.cos(Math.toRadians(e.yaw));
						poda(BlockPos.containing(e.x + s * k + c * l, e.y + y, e.z + c * k + s * l));
					}
	}

	private void poda(BlockPos q) {
		var b = m.getBlockState(q).getBlock();
		if (b instanceof net.minecraft.world.level.block.BushBlock || b instanceof LeavesBlock)
			m.setBlock(q, Blocks.AIR.defaultBlockState(), QUIETO);
	}

	static void construir(ServerLevel m) {
		Cidade c = new Cidade(m);
		c.ruaDeCasa();
		c.estradaDoOnibus();
		c.parada();
		c.posto();
		c.vila();
		c.lago();
		c.cidade();
		c.hospital();
		c.cinema();
		c.estacao();
		c.floresta();
		c.tunel();
		c.garagem();
		c.casa();
		c.enfeitar();
		c.desimpedir();
		for (BlockPos q : c.ligar)
			m.setBlock(q, Block.updateFromNeighbourShapes(m.getBlockState(q), m, q), QUIETO);
		for (int x = -90; x <= 118; x++)                                                         // mato so nasce em terra, nao no piso das casas
			for (int z = -84; z <= 170; z++)
				if (m.getBlockState(p(x, G, z)).getBlock() instanceof net.minecraft.world.level.block.BushBlock && !m.getBlockState(p(x, G - 1, z)).is(net.minecraft.tags.BlockTags.DIRT) && !m.getBlockState(p(x, G - 1, z)).is(Coisas.TERRA_BATIDA))
					for (int y = G + 1; y >= G; y--)
						if (m.getBlockState(p(x, y, z)).getBlock() instanceof net.minecraft.world.level.block.BushBlock)
							m.setBlock(p(x, y, z), Blocks.AIR.defaultBlockState(), QUIETO);
		for (BlockPos q : new BlockPos[] { HORARIO0, HORARIO, LIXEIRA, ORELHAO, ALICATE, CORRENTE, JORNAL, BILHETE, FOTO, CHAVE, PORTA_POSTO, GALAO, BOMBA, GERADOR, PORTA_HOSPITAL, PORTA_ESTACAO, ALCAPAO, DOC_IGREJA })
			for (BlockPos k : BlockPos.betweenClosed(q.offset(-2, -1, -2), q.offset(2, 1, 2)))        // nada de mato na frente do que se usa
				if (m.getBlockState(k).getBlock() instanceof net.minecraft.world.level.block.BushBlock)
					m.setBlock(k, Blocks.AIR.defaultBlockState(), QUIETO);
	}

	private void por(int x, int y, int z, BlockState s) {
		BlockPos q = new BlockPos(x, y, z);
		m.setBlock(q, s, QUIETO);
		if (s.hasProperty(BlockStateProperties.NORTH) && s.hasProperty(BlockStateProperties.WATERLOGGED))
			ligar.add(q);
	}

	private void por(int x, int y, int z, Block b) {
		por(x, y, z, b.defaultBlockState());
	}

	private void ap(int x, int y, int z, Block b, Direction lado, int n) {
		por(x, y, z, estado(b, lado, n));
	}

	private void ap(BlockPos q, Block b, Direction lado, int n) {
		ap(q.getX(), q.getY(), q.getZ(), b, lado, n);
	}

	static BlockState estado(Block b, Direction lado, int n) {
		return b.defaultBlockState().setValue(Aparelho.LADO, lado).setValue(Aparelho.N, n);
	}

	private void caixa(int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
		for (int x = x0; x <= x1; x++)
			for (int y = y0; y <= y1; y++)
				for (int z = z0; z <= z1; z++)
					por(x, y, z, b);
	}

	/** quatro paredes, sem piso nem teto */
	private void paredes(int x0, int y0, int z0, int x1, int y1, int z1, Block b) {
		caixa(x0, y0, z0, x1, y1, z0, b);
		caixa(x0, y0, z1, x1, y1, z1, b);
		caixa(x0, y0, z0, x0, y1, z1, b);
		caixa(x1, y0, z0, x1, y1, z1, b);
	}

	private void porta(int x, int y, int z, Direction d, Block b, boolean direita) {
		BlockState s = b.defaultBlockState().setValue(DoorBlock.FACING, d).setValue(DoorBlock.HINGE, direita ? net.minecraft.world.level.block.state.properties.DoorHingeSide.RIGHT : net.minecraft.world.level.block.state.properties.DoorHingeSide.LEFT);
		por(x, y, z, s);
		por(x, y + 1, z, s.setValue(DoorBlock.HALF, DoubleBlockHalf.UPPER));
	}

	private Block asfalto() {
		int n = r.nextInt(14);
		return n < 2 ? Coisas.ASFALTO_RACHADO : n < 3 ? Coisas.ASFALTO_MOLHADO : Coisas.ASFALTO;
	}

	/** rua no sentido norte-sul: asfalto, faixa no meio e, se for cidade, calcada */
	private void rua(int meio, int z0, int z1, boolean calcada) {
		for (int z = z0; z <= z1; z++) {
			for (int x = meio - 4; x <= meio + 4; x++)
				por(x, G - 1, z, x == meio && Math.floorMod(z, 7) < 4 ? Coisas.ASFALTO_FAIXA : asfalto());
			for (int l = -1; l <= 1; l += 2)
				if (calcada)
					for (int x = 5; x <= 7; x++)
						por(meio + l * x, G - 1, z, Coisas.CALCADA);
				else if (r.nextInt(3) > 0)
					por(meio + l * 5, G - 1, z, r.nextBoolean() ? Blocks.COARSE_DIRT : Coisas.TERRA_BATIDA);
		}
	}

	/** poste: o cano e a lampada do lado da rua */
	private void poste(int x, int z, Direction rua, int n) {
		for (int y = 0; y < 5; y++)
			ap(x, G + y, z, Coisas.CANO, Direction.SOUTH, y == 0 ? 1 : y == 4 ? 2 : 0);
		ap(x + rua.getStepX(), G + 4, z + rua.getStepZ(), Coisas.POSTE_LUZ, rua, n);
	}

	/** pinheiro alto e magro, como os da foto */
	private void pinheiro(int x, int z) {
		if (!m.getBlockState(p(x, G - 1, z)).is(Blocks.GRASS_BLOCK) && !m.getBlockState(p(x, G - 1, z)).is(Blocks.PODZOL) || !m.getBlockState(p(x, G, z)).isAir())
			return;
		int h = 12 + r.nextInt(10), nua = 3 + r.nextInt(4);
		BlockState f = Blocks.SPRUCE_LEAVES.defaultBlockState().setValue(LeavesBlock.PERSISTENT, true);
		for (int y = 0; y < h; y++)
			por(x, G + y, z, Blocks.SPRUCE_LOG);
		for (int y = nua; y <= h + 1; y++) {
			double perto = (h + 1.5 - y) / (h - nua + 1.5), raio = (y - nua) % 3 == 2 ? perto * 1.6 : perto * 2.9;
			int k = (int) Math.ceil(raio);
			for (int a = -k; a <= k; a++)
				for (int b = -k; b <= k; b++)
					if (a * a + b * b <= raio * raio + 0.3 && (a != 0 || b != 0 || y >= h) && r.nextInt(9) > 0 && m.getBlockState(p(x + a, G + y, z + b)).isAir())
						m.setBlock(p(x + a, G + y, z + b), f, QUIETO);
		}
	}

	private void mato(int x0, int z0, int x1, int z1, int umEm) {
		for (int x = x0; x <= x1; x++)
			for (int z = z0; z <= z1; z++) {
				if (!m.getBlockState(p(x, G - 1, z)).is(Blocks.GRASS_BLOCK) || !m.getBlockState(p(x, G, z)).isAir())
					continue;
				int n = r.nextInt(umEm * 6);
				if (n < 2)
					por(x, G - 1, z, n == 0 ? Blocks.PODZOL : Blocks.COARSE_DIRT);
				else if (n < 8)
					por(x, G, z, n < 5 ? Blocks.SHORT_GRASS : Blocks.FERN);
				else if (n == 8) {
					por(x, G, z, Blocks.LARGE_FERN);
					por(x, G + 1, z, Blocks.LARGE_FERN.defaultBlockState().setValue(DoublePlantBlock.HALF, DoubleBlockHalf.UPPER));
				} else if (n == 9)
					por(x, G - 1, z, Coisas.TERRA_BATIDA);
			}
	}

	/** arvores espalhadas num retangulo, uma a cada tantos blocos */
	private void mata(int x0, int z0, int x1, int z1, int passo) {
		for (int x = x0; x <= x1; x += passo)
			for (int z = z0; z <= z1; z += passo)
				pinheiro(x + r.nextInt(passo), z + r.nextInt(passo));
		mato(x0, z0, x1, z1, 5);
	}

	// ---- o que aconteceu aqui: carros largados, sangue, tabuas nas janelas, corpos cobertos, o cemiterio dos sete

	private boolean livre(BlockPos q) {
		if (!m.getBlockState(q).isAir())
			return false;
		for (BlockPos[] l : new BlockPos[][] { PILHAS, { HORARIO0, HORARIO, LIXEIRA, ORELHAO, ALICATE, CORRENTE, JORNAL, BILHETE, FOTO, CHAVE, PORTA_POSTO, GALAO, BOMBA, GERADOR, RADIO, PORTA_HOSPITAL, FICHA1, FICHA2, FICHA3, ARQUIVO, PORTA_ESTACAO, MAPA, ALCAPAO, REGISTRO, GRAVADOR, MOCHILA, PORTA_CASA, RETRATO, DOC_IGREJA, DOC_CINEMA } })
			for (BlockPos b : l)
				if (b.distManhattan(q) < 3)
					return false;
		for (Placa a : PLACAS)
			if (a.onde.distManhattan(q) < 3)
				return false;
		for (Escrito e : ESCRITOS)
			if (Math.abs(e.x - q.getX() - 0.5) < 3.2 && Math.abs(e.z - q.getZ() - 0.5) < 3.2 && Math.abs(e.y - q.getY()) < 2)
				return false;
		return true;
	}

	private void noChao(int x0, int z0, int x1, int z1, int y, int quantos, Block b, int... n) {
		for (int i = 0; i < quantos; i++) {
			BlockPos q = p(x0 + r.nextInt(x1 - x0 + 1), y, z0 + r.nextInt(z1 - z0 + 1));
			if (livre(q) && m.getBlockState(q.below()).isSolidRender(m, q.below()))
				ap(q, b, Direction.from2DDataValue(r.nextInt(4)), n[r.nextInt(n.length)]);
		}
	}

	private void naParede(int x0, int z0, int x1, int z1, int y, int quantos, int... n) {
		for (int i = 0; i < quantos; i++) {
			BlockPos q = p(x0 + r.nextInt(x1 - x0 + 1), y, z0 + r.nextInt(z1 - z0 + 1));
			Direction d = Direction.from2DDataValue(r.nextInt(4));
			if (livre(q) && m.getBlockState(q.relative(d)).isSolidRender(m, q.relative(d)))
				ap(q, Coisas.MARCA_PAREDE, d.getOpposite(), n[r.nextInt(n.length)]);
		}
	}

	/** o corpo do carro: barreiras (quem desenha e o Transito.java), baixas nas pontas e mais altas na cabine */
	private void carro(Carro c) {
		boolean ew = Math.abs(c.yaw) == 90;
		int x = (int) Math.floor(c.x), z = (int) Math.floor(c.z);
		for (int k = -2; k <= 2; k++)
			for (int l = -1; l <= 1; l++)
				for (int y = 0; y < (Math.abs(k) < 2 ? 2 : 1); y++) {
					BlockPos q = p(x + (ew ? k : l), G + y, z + (ew ? l : k));
					if (!m.getBlockState(q).isSolidRender(m, q))
						m.setBlock(q, Blocks.BARRIER.defaultBlockState(), QUIETO);
				}
	}

	private void enfeitar() {
		for (Carro c : CARROS)
			carro(c);
		// cidade
		noChao(-58, -7, 70, 7, G, 260, Coisas.FOLHAS_SECAS, 0);
		noChao(-7, -50, 7, 52, G, 170, Coisas.FOLHAS_SECAS, 0);
		noChao(-58, -7, 70, 7, G, 26, Coisas.SANGUE, 0, 2, 3, 3);
		noChao(-7, -50, 7, 52, G, 18, Coisas.SANGUE, 0, 1, 2, 3);
		naParede(-60, -7, 70, 7, G + 1, 40, 0, 2);
		naParede(-7, -50, 7, 52, G + 1, 30, 0, 2);
		// hospital: um rastro da porta ate a escada, e outro la em cima
		for (int x = 76; x <= 107; x++)
			if (livre(p(x, G, x % 9 < 6 ? 0 : 1)))
				ap(x, G, x % 9 < 6 ? 0 : 1, Coisas.SANGUE, Direction.EAST, x % 5 == 0 ? 0 : 1);
		for (int x = 86; x <= 104; x++)
			if (livre(p(x, G + 5, -1)))
				ap(x, G + 5, -1, Coisas.SANGUE, Direction.EAST, 2);
		for (int y : new int[] { G, G + 5 }) {
			noChao(73, -12, 111, 12, y, 46, Coisas.SANGUE, 0, 1, 2, 3, 3);
			naParede(73, -12, 111, 12, y + 1, 260, 0, 1, 2, 3, 3);
			noChao(76, -2, 104, 2, y, 9, Coisas.CORPO, 0, 1);
			noChao(74, 5, 110, 11, y, 10, Coisas.CORPO, 0, 1);
		}
		for (int x : new int[] { 77, 80, 83 })                                                    // a fila de quem nao foi buscado
			if (livre(p(x, G, -10)))
				ap(x, G, -10, Coisas.CORPO, Direction.SOUTH, x == 80 ? 0 : 1);
		// cinema, estacao, posto
		noChao(-83, -10, -62, 10, G, 26, Coisas.SANGUE, 1, 2, 3);
		naParede(-83, -10, -62, 10, G + 1, 80, 0, 1, 2, 3);
		noChao(-13, -71, 13, -59, G, 40, Coisas.FOLHAS_SECAS, 0);
		noChao(-13, -71, 13, -59, G, 9, Coisas.SANGUE, 2, 3);
		naParede(-13, -71, 13, -59, G + 1, 110, 0, 2, 3, 3);
		for (int x = 3; x <= 12; x += 2)                                                         // sete malas esperando o trem
			if (livre(p(x, G, -74)))
				ap(x, G, -74, Coisas.MALA, Direction.NORTH, 0);
		noChao(23, 98, 32, 110, G, 12, Coisas.SANGUE, 0, 1, 3);
		naParede(23, 98, 32, 110, G + 1, 60, 0, 1, 3);
		noChao(5, 96, 20, 118, G, 30, Coisas.FOLHAS_SECAS, 0);
		// vila
		noChao(-88, 82, -6, 86, G, 60, Coisas.FOLHAS_SECAS, 0);
		noChao(-60, 80, -10, 88, G, 9, Coisas.SANGUE, 2, 3);
		noChao(-75, 67, -66, 78, G, 14, Coisas.SANGUE, 2, 3);
		naParede(-75, 67, -66, 78, G + 1, 50, 0, 2, 3);
		// o cemiterio: sete covas fechadas, e uma aberta
		caixa(-88, G, 67, -78, G + 26, 80, Blocks.AIR);
		caixa(-88, G - 1, 67, -78, G - 1, 80, Blocks.PODZOL);
		for (int i = 0; i < 8; i++) {
			int x = -87 + (i % 4) * 3, z = i < 4 ? 69 : 75;
			caixa(x, G - 1, z + 1, x, G - 1, z + 2, Coisas.TERRA_BATIDA);
			if (i == 7) {
				caixa(x, G - 3, z + 1, x, G - 1, z + 2, Blocks.AIR);
				ap(x + 1, G, z + 2, Coisas.ENTULHO, Direction.EAST, 0);
				por(x - 1, G, z + 1, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 1));
				por(x, G - 1, z + 2, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
				por(x, G - 2, z + 2, Blocks.SPRUCE_PLANKS);
				por(x, G - 2, z + 1, Blocks.SPRUCE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.SOUTH));
			}
			ap(x, G, z, Coisas.TUMULO, Direction.SOUTH, i == 7 ? 1 : 0);
		}
		noChao(-88, 67, -78, 80, G, 30, Coisas.FOLHAS_SECAS, 0);
		// tunel e garagem
		noChao(-3, -297, 3, -262, G, 34, Coisas.SANGUE, 0, 1, 2, 3);
		naParede(-3, -297, 3, -262, G + 1, 150, 0, 0, 1, 2, 3);
		noChao(-18, -328, 18, -301, G, 30, Coisas.SANGUE, 0, 1, 2, 3);
		naParede(-19, -329, 19, -300, G + 1, 160, 0, 1, 2, 3);
		noChao(-17, -327, -9, -318, G, 3, Coisas.CORPO, 1);
		for (int k = 0; k < 16; k++) {                                                            // correntes que descem do teto
			int x = r.nextInt(34) - 17, z = -327 + r.nextInt(25), h = 2 + r.nextInt(4);
			for (int y = 0; y < h; y++)
				if (m.getBlockState(p(x, G + 9 - y, z)).isAir())
					por(x, G + 9 - y, z, Blocks.CHAIN);
		}
		// a casa errada: marcas de altura que viram marcas de unha
		naParede(-8, -339, 8, -332, G + 1, 14, 2, 3);
		naParede(-8, -346, 8, -341, G + 1, 24, 2, 2, 0);
	}

	private void ruaDeCasa() {
		rua(600, -30, 130, true);
		for (int z = -20; z <= 60; z += 20) {
			poste(606, z, Direction.WEST, 1);
			poste(594, z + 10, Direction.EAST, 1);
		}
		casaDeRua(610, 41, 619, 52, true, Coisas.REBOCO_AZUL, Blocks.DARK_OAK_DOOR, 2);
		nossaCasa();
		casaDeRua(609, 24, 617, 35, true, Coisas.REBOCO_ROSA, Blocks.SPRUCE_DOOR, 1);
		casaDeRua(609, -9, 617, 2, true, Coisas.REBOCO, Blocks.SPRUCE_DOOR, 0);
		casaDeRua(609, 60, 617, 71, true, Coisas.TIJOLO, Blocks.SPRUCE_DOOR, 0);
		casaDeRua(583, 44, 591, 55, false, Coisas.REBOCO_VERDE, Blocks.SPRUCE_DOOR, 1);
		casaDeRua(583, 20, 591, 31, false, Coisas.REBOCO, Blocks.SPRUCE_DOOR, 0);
		casaDeRua(583, 2, 591, 13, false, Coisas.TIJOLO, Blocks.SPRUCE_DOOR, 1);
		casaDeRua(583, 62, 591, 73, false, Coisas.REBOCO_AZUL, Blocks.SPRUCE_DOOR, 0);
		for (int[] g : new int[][] { { 585, 36, 592, 38 }, { 585, 15, 592, 17 }, { 608, 55, 616, 57 }, { 608, 37, 616, 39 } })     // onde ficam os carros
			caixa(g[0], G - 1, g[1], g[2], G - 1, g[3], Coisas.CALCADA);
		// o ponto
		abrigo(605, 5);
		ap(HORARIO0, Coisas.HORARIO, Direction.WEST, 0);
		ap(605, G, 12, Coisas.POSTE_PONTO, Direction.WEST, 0);
		ap(605, G + 1, 12, Coisas.POSTE_PONTO, Direction.WEST, 1);
		ap(606, G + 2, 7, Coisas.LUMINARIA, Direction.WEST, 1);
		mata(560, -30, 581, 130, 6);
		mata(622, -30, 640, 130, 6);
		mato(582, -30, 621, 80, 3);
		caixa(596, G, 74, 604, G + 1, 74, Blocks.AIR);
	}

	/** casa de rua inteira: telhado de duas aguas, chamine, venezianas e caminho. leste = fica do lado leste da rua, com a frente para oeste */
	private void casaDeRua(int x0, int z0, int x1, int z1, boolean leste, Block cor, Block folha, int luz) {
		int fx = leste ? x0 : x1, f = leste ? -1 : 1, porta = z0 + 5;
		caixa(x0, G - 1, z0, x1, G - 1, z1, Coisas.TABUA);
		paredes(x0, G, z0, x1, G + 4, z1, cor);
		paredes(x0, G, z0, x1, G, z1, Coisas.TIJOLO);
		caixa(x0 + 1, G + 4, z0 + 1, x1 - 1, G + 4, z1 - 1, Coisas.FORRO);
		int meia = (x1 - x0 + 2) / 2;
		for (int k = 0; k <= meia; k++) {                                                        // cumeeira no sentido da rua
			caixa(x0 - 1 + k, G + 5 + k, z0 - 1, x0 - 1 + k, G + 5 + k, z1 + 1, Coisas.TELHA);
			caixa(x1 + 1 - k, G + 5 + k, z0 - 1, x1 + 1 - k, G + 5 + k, z1 + 1, Coisas.TELHA);
			if (x0 + k <= x1 - k)
				for (int z : new int[] { z0, z1 })
					caixa(x0 + k, G + 5 + k, z, x1 - k, G + 5 + k, z, cor);
		}
		for (int z : new int[] { z0, z1 })                                                         // janelinha do sotao
			por((x0 + x1) / 2, G + 6, z, luz > 0 ? Coisas.JANELA_ACESA : Coisas.JANELA_ESCURA);
		caixa(leste ? x1 - 2 : x0 + 2, G + 6, z1 - 3, leste ? x1 - 2 : x0 + 2, G + 5 + meia + 1, z1 - 3, Coisas.TIJOLO);
		for (int j = 0; j < 2; j++) {
			int z = z0 + (j == 0 ? 2 : 8);
			caixa(fx, G + 1, z, fx, G + 2, z + 1, luz == 2 || luz == 1 && j == 1 ? Coisas.JANELA_ACESA : Coisas.JANELA_ESCURA);
			for (int l : new int[] { z - 1, z + 2 })
				for (int y = 1; y < 3; y++)
					por(fx + f, G + y, l, Blocks.SPRUCE_TRAPDOOR.defaultBlockState().setValue(net.minecraft.world.level.block.TrapDoorBlock.FACING, leste ? Direction.WEST : Direction.EAST).setValue(net.minecraft.world.level.block.TrapDoorBlock.OPEN, true));
		}
		porta(fx, G, porta, leste ? Direction.EAST : Direction.WEST, folha, false);
		caixa(fx + f * 2, G - 1, porta - 1, fx + f, G - 1, porta + 1, Coisas.CALCADA);
		ap(fx + f, G + 3, porta, Coisas.LUMINARIA, leste ? Direction.WEST : Direction.EAST, luz > 0 ? 1 : 0);
	}

	static final BlockPos PORTA_NOSSA = p(610, G, 46), LUZ_NOSSA = p(615, G + 3, 47);

	/** por dentro da nossa casa: so aparece no filminho do comeco. E a mesma sala da casa errada, la no fim */
	private void nossaCasa() {
		paredes(611, G, 42, 618, G + 3, 51, Coisas.PAPEL_PAREDE);
		caixa(611, G, 46, 611, G + 1, 46, Blocks.AIR);
		ap(616, G, 43, Coisas.TV, Direction.SOUTH, 1);
		ap(615, G, 46, Coisas.SOFA, Direction.NORTH, 0);
		ap(616, G, 46, Coisas.SOFA, Direction.NORTH, 0);
		ap(612, G, 43, Coisas.PLANTA, Direction.SOUTH, 0);
		ap(617, G, 43, Coisas.ABAJUR, Direction.SOUTH, 1);
		ap(612, G, 50, Coisas.ABAJUR, Direction.NORTH, 1);
		ap(614, G, 50, Coisas.MESA, Direction.NORTH, 0);
		ap(614, G + 1, 50, Coisas.LOUCA, Direction.NORTH, 0);
		ap(613, G, 50, Coisas.CADEIRA, Direction.EAST, 0);
		ap(615, G, 50, Coisas.CADEIRA, Direction.WEST, 0);
		ap(617, G, 50, Coisas.PIA, Direction.WEST, 0);
		ap(617, G, 49, Coisas.FOGAO, Direction.WEST, 0);
		ap(617, G + 2, 47, Coisas.RELOGIO, Direction.WEST, 0);
		for (int z : new int[] { 44, 45 })
			ap(617, G + 1, z, Coisas.FOTO_A, Direction.WEST, z & 1);
		ap(613, G + 1, 43, Coisas.FOTO_A, Direction.SOUTH, 2);
		ap(LUZ_NOSSA, Coisas.LAMPADA, Direction.SOUTH, 1);
		for (int[] q : new int[][] { { 612, 48 }, { 616, 45 }, { 614, 45 }, { 616, 48 } })
			por(q[0], G + 2, q[1], Blocks.LIGHT.defaultBlockState().setValue(net.minecraft.world.level.block.LightBlock.LEVEL, 15));
	}

	/** telhadinho com banco: x e a beira da calcada, z o comeco; a rua fica a oeste */
	private void abrigo(int x, int z) {
		caixa(x, G - 1, z, x + 4, G - 1, z + 6, Coisas.CALCADA);
		caixa(x + 4, G, z, x + 4, G + 2, z + 6, Coisas.CONCRETO);
		caixa(x + 1, G, z, x + 3, G + 2, z, Coisas.CONCRETO);
		caixa(x, G + 3, z, x + 4, G + 3, z + 6, Coisas.TELHA);
		por(x + 3, G, z + 2, Blocks.AIR);
		banco(x + 3, z + 3, 3, Direction.WEST);
	}

	/** um banco inteiro de n blocos, a partir do canto de menor x (ou z): pe e braco so nas duas pontas */
	private void banco(int x, int z, int n, Direction frente) {
		boolean emX = frente.getAxis() == Direction.Axis.Z, vira = frente == Direction.NORTH || frente == Direction.EAST;
		for (int k = 0; k < n; k++) {
			boolean comeco = k == 0, fim = k == n - 1;
			int qual = comeco && fim ? 0 : comeco ? vira ? 3 : 1 : fim ? vira ? 1 : 3 : 2;
			ap(x + (emX ? k : 0), G, z + (emX ? 0 : k), Coisas.BANCO_B, frente, qual);
		}
	}

	private void estradaDoOnibus() {
		rua(600, -640, -31, false);
		for (int z = -640; z < -31; z += 5)
			for (int l = -1; l <= 1; l += 2) {
				pinheiro(600 + l * (8 + r.nextInt(3)), z + r.nextInt(4));
				pinheiro(600 + l * (12 + r.nextInt(4)), z + r.nextInt(4));
				pinheiro(600 + l * (18 + r.nextInt(6)), z + r.nextInt(4));
			}
		mato(585, -600, 615, -31, 4);
	}

	private void parada() {
		rua(0, 48, 215, false);
		abrigo(5, 143);
		ap(HORARIO, Coisas.HORARIO, Direction.WEST, 0);
		ap(5, G, 151, Coisas.POSTE_PONTO, Direction.WEST, 0);
		ap(5, G + 1, 151, Coisas.POSTE_PONTO, Direction.WEST, 1);
		ap(LIXEIRA, Coisas.LIXEIRA, Direction.WEST, 0);
		caixa(5, G - 1, 139, 7, G - 1, 142, Coisas.CALCADA);
		poste(6, 153, Direction.WEST, 1);
		caixa(-8, G - 1, 144, -6, G - 1, 148, Coisas.CALCADA);
		ap(ORELHAO, Coisas.ORELHAO, Direction.EAST, 0);
		ap(ORELHAO.above(), Coisas.ORELHAO, Direction.EAST, 1);
		// o barracao da estrada
		caixa(-14, G - 1, 135, -9, G - 1, 141, Coisas.TABUA);
		paredes(-14, G, 135, -9, G + 2, 141, Coisas.TABUA);
		caixa(-15, G + 3, 134, -8, G + 3, 142, Coisas.FERRUGEM);
		caixa(-9, G, 137, -9, G + 1, 138, Blocks.AIR);
		ap(-12, G, 138, Coisas.MESA, Direction.EAST, 0);
		ap(ALICATE, Coisas.ALICATE, Direction.EAST, 0);
		ap(-13, G, 136, Coisas.ARMARIO, Direction.SOUTH, 1);
		ap(-13, G, 140, Coisas.ENTULHO, Direction.EAST, 0);
		ap(-11, G + 2, 140, Coisas.LAMPADA, Direction.SOUTH, 1);
		// o portao
		for (int l = -1; l <= 1; l += 2) {
			for (int x = 4; x <= 15; x++)
				for (int y = 0; y < 4; y++)
					por(l * x, G + y, 132, x % 4 == 0 ? Coisas.CONCRETO : Blocks.IRON_BARS);
			ap(l * 6, G + 1, 133, l < 0 ? Coisas.PLACA_VILA : Coisas.PLACA_CENTRO, Direction.SOUTH, 0);
			ap(l * 6, G, 133, Coisas.CANO, Direction.SOUTH, 0);
		}
		portao(m, false);
		for (int z = 48; z < 215; z += 5)
			for (int l = -1; l <= 1; l += 2)
				for (int k = 0; k < 5; k++)
					if (!(l > 0 && z > 88 && z < 126 && k < 5) && !(l < 0 && z > 64 && z < 104))
						pinheiro(l * (9 + k * 6 + r.nextInt(4)), z + r.nextInt(5));
		mato(-34, 48, 38, 200, 4);
		poste(-6, 118, Direction.EAST, 1);
		poste(-6, 92, Direction.EAST, 2);
		poste(-6, 64, Direction.EAST, 1);
		barreira(m, false);
		for (int l = -1; l <= 1; l += 2)
			for (int x = 4; x <= 15; x++)
				for (int y = 0; y < 4; y++)
					por(l * x, G + y, 55, x % 4 == 0 ? Coisas.CONCRETO : Blocks.IRON_BARS);
	}

	/** o portao da estrada: fechado com corrente, ou aberto */
	static void portao(ServerLevel m, boolean aberto) {
		for (int x = -3; x <= 3; x++)
			for (int y = 0; y < 3; y++)
				m.setBlock(p(x, G + y, 132), aberto ? Blocks.AIR.defaultBlockState() : x == 0 && y == 1 ? estado(Coisas.CORRENTE, Direction.SOUTH, 0) : Blocks.IRON_BARS.defaultBlockState().setValue(BlockStateProperties.EAST, x < 3).setValue(BlockStateProperties.WEST, x > -3), 3);
	}

	/** o que tranca a entrada da cidade */
	static void barreira(ServerLevel m, boolean aberta) {
		for (int x = -3; x <= 3; x++)
			for (int y = 0; y < 3; y++)
				m.setBlock(p(x, G + y, 55), aberta ? Blocks.AIR.defaultBlockState() : y < 2 ? Coisas.CONCRETO.defaultBlockState() : Blocks.IRON_BARS.defaultBlockState().setValue(BlockStateProperties.EAST, true).setValue(BlockStateProperties.WEST, true), 3);
	}

	private void posto() {
		caixa(5, G - 1, 96, 34, G - 1, 118, Coisas.CONCRETO);
		for (int x = 5; x <= 20; x++)
			for (int z = 97; z <= 117; z++)
				por(x, G - 1, z, asfalto());
		caixa(8, G + 5, 101, 18, G + 5, 113, Coisas.REBOCO);
		for (int[] c : new int[][] { { 9, 102 }, { 17, 102 }, { 9, 112 }, { 17, 112 } })
			caixa(c[0], G, c[1], c[0], G + 4, c[1], Coisas.CONCRETO);
		for (int z : new int[] { 105, 109 }) {
			ap(13, G, z, Coisas.BOMBA, Direction.WEST, 0);
			ap(13, G + 1, z, Coisas.BOMBA, Direction.WEST, 1);
		}
		ap(13, G + 4, 107, Coisas.LUMINARIA, Direction.SOUTH, 0);
		ap(13, G + 4, 103, Coisas.LUMINARIA, Direction.SOUTH, 0);
		// a loja
		caixa(22, G - 1, 97, 33, G - 1, 111, Coisas.AZULEJO);
		paredes(22, G, 97, 33, G + 3, 111, Coisas.REBOCO_VERDE);
		caixa(21, G + 4, 96, 34, G + 4, 112, Coisas.CONCRETO);
		caixa(22, G + 1, 98, 22, G + 2, 102, Coisas.VIDRO_SUJO);
		caixa(22, G + 1, 106, 22, G + 2, 109, Coisas.VIDRO_SUJO);
		porta(22, G, 104, Direction.EAST, Blocks.IRON_DOOR, false);
		caixa(27, G, 107, 33, G + 3, 107, Coisas.REBOCO);
		caixa(29, G, 107, 29, G + 1, 107, Blocks.AIR);
		caixa(27, G, 107, 27, G + 3, 111, Coisas.REBOCO);
		for (int z = 99; z <= 101; z++)
			ap(30, G, z, Coisas.MESA, Direction.WEST, 0);
		ap(31, G, 100, Coisas.MESA, Direction.WEST, 0);
		ap(RADIO, Coisas.RADIO_PX, Direction.WEST, 0);
		for (int x = 24; x <= 27; x++) {
			ap(x, G, 98, Coisas.ARMARIO, Direction.SOUTH, x % 3);
			ap(x, G, 102, Coisas.ARMARIO, Direction.SOUTH, (x + 1) % 3);
		}
		ap(25, G, 100, Coisas.MESA, Direction.SOUTH, 0);
		ap(24, G, 109, Coisas.ENTULHO, Direction.SOUTH, 0);
		ap(23, G + 1, 110, Coisas.CARTAZ, Direction.NORTH, 0);
		ap(GALAO, Coisas.GALAO, Direction.WEST, 0);
		ap(32, G, 110, Coisas.ARMARIO, Direction.WEST, 2);
		for (int[] l : new int[][] { { 25, 100 }, { 25, 104 }, { 30, 103 }, { 30, 109 } })
			ap(l[0], G + 3, l[1], Coisas.LUMINARIA, Direction.SOUTH, 0);
		ap(GERADOR, Coisas.GERADOR, Direction.SOUTH, 0);
		caixa(26, G + 3, 112, 30, G + 3, 116, Coisas.FERRUGEM);
		ap(26, G, 116, Coisas.CANO, Direction.SOUTH, 0);
		ap(26, G + 1, 116, Coisas.CANO, Direction.SOUTH, 0);
		ap(26, G + 2, 116, Coisas.CANO, Direction.SOUTH, 0);
		ap(24, G, 113, Coisas.LIXEIRA, Direction.SOUTH, 0);
		mata(36, 88, 60, 126, 5);
		mata(8, 119, 36, 129, 5);
		mata(8, 84, 40, 94, 5);
		mato(5, 88, 40, 126, 3);
	}

	/** luzes e placa do posto, de uma vez */
	static void luzDoPosto(ServerLevel m, boolean acesa) {
		for (BlockPos q : new BlockPos[] { p(13, G + 4, 107), p(13, G + 4, 103), p(25, G + 3, 100), p(25, G + 3, 104), p(30, G + 3, 103), p(30, G + 3, 109), RADIO, GERADOR })
			n(m, q, acesa ? 1 : 0);
	}

	static void n(ServerLevel m, BlockPos q, int n) {
		BlockState s = m.getBlockState(q);
		if (s.hasProperty(Aparelho.N) && s.getValue(Aparelho.N) != n)
			m.setBlock(q, s.setValue(Aparelho.N, n), 3);
	}

	/** casa de vila: 9 por 8 por dentro, porta para a rua; frente = 1 se a rua fica ao sul, -1 ao norte */
	private void casinha(int cx, int rua, int frente, Block parede, boolean abre) {
		int z0 = frente > 0 ? rua - 9 : rua, z1 = z0 + 9, fz = frente > 0 ? z1 : z0;
		Direction sul = frente > 0 ? Direction.SOUTH : Direction.NORTH, norte = sul.getOpposite();
		int s = frente;                                                                        // "para a rua"
		caixa(cx - 5, G - 1, z0, cx + 5, G - 1, z1, Coisas.TABUA);
		paredes(cx - 5, G, z0, cx + 5, G + 3, z1, parede);
		caixa(cx - 5, G + 4, z0, cx + 5, G + 4, z1, Coisas.FORRO);
		for (int k = 0; k < 4; k++)
			caixa(cx - 6, G + 4 + k, z0 - 1 + k, cx + 6, G + 4 + k, z0 - 1 + k, Coisas.TELHA);
		for (int k = 0; k < 4; k++)
			caixa(cx - 6, G + 4 + k, z1 + 1 - k, cx + 6, G + 4 + k, z1 + 1 - k, Coisas.TELHA);
		caixa(cx - 6, G + 7, z0 + 3, cx + 6, G + 7, z1 - 3, Coisas.TELHA);
		for (int x : new int[] { cx - 5, cx + 5 })
			for (int k = 0; k < 4; k++)                                                            // a empena fecha ate a telha
				caixa(x, G + 4 + k, z0 + k, x, G + 4 + k, z1 - k, k == 3 ? Coisas.TELHA : parede);
		for (int x : new int[] { cx - 3, cx + 3 })
			caixa(x, G + 1, fz, x, G + 2, fz, abre ? Coisas.VIDRO_SUJO : Coisas.JANELA_ESCURA);
		porta(cx, G, fz, norte, abre ? Blocks.SPRUCE_DOOR : Blocks.DARK_OAK_DOOR, false);
		ap(cx, G + 3, fz + s, Coisas.LUMINARIA, sul, abre ? 1 : 0);
		if (!abre) {
			caixa(cx, G, fz - s, cx, G + 1, fz - s, Coisas.TABUA);
			return;
		}
		int f = z0 + (frente > 0 ? 1 : 8), a = frente > 0 ? 1 : -1;                              // f = a fileira do fundo; f + a vem para a rua
		caixa(cx + 1, G, f, cx + 1, G + 3, f + (frente > 0 ? 0 : 0), Coisas.PAPEL_PAREDE);
		for (int k = 0; k < 5; k++)
			if (k != 3)
				caixa(cx + 1, G, f + a * k, cx + 1, G + 3, f + a * k, Coisas.PAPEL_PAREDE);
			else
				caixa(cx + 1, G + 2, f + a * k, cx + 1, G + 3, f + a * k, Coisas.PAPEL_PAREDE);
		caixa(cx + 1, G, f + a * 5, cx + 4, G + 3, f + a * 5, Coisas.PAPEL_PAREDE);
		// sala e cozinha
		ap(cx - 3, G, f, Coisas.MESA, sul, 0);
		ap(cx - 2, G, f, Coisas.CADEIRA, Direction.WEST, 0);
		ap(cx - 4, G, f, Coisas.PIA, sul, 0);
		ap(cx - 4, G, f + a, Coisas.FOGAO, Direction.EAST, 0);
		ap(cx - 4, G, f + a * 5, Coisas.SOFA, Direction.EAST, 0);
		ap(cx - 4, G, f + a * 6, Coisas.SOFA, Direction.EAST, 1);
		ap(cx - 1, G, f + a * 6, Coisas.TV, Direction.WEST, 0);
		ap(cx - 4, G + 2, f + a * 3, Coisas.RELOGIO, Direction.EAST, 0);
		ap(cx, G + 1, f, Coisas.FOTO_A, sul, r.nextInt(4));
		// quarto
		ap(cx + 3, G, f, Coisas.CAMA_CABECA, sul, 1);
		ap(cx + 3, G, f + a, Coisas.CAMA_PE, sul, 1);
		ap(cx + 4, G, f, Coisas.ABAJUR, sul, 0);
		ap(cx + 4, G, f + a * 4, Coisas.ARMARIO, Direction.WEST, 1);
		ap(cx + 2, G, f + a * 4, r.nextBoolean() ? Coisas.BERCO : Coisas.MALA, norte, 0);
		ap(cx - 1, G + 3, f + a * 3, Coisas.LAMPADA, sul, 1);
		ap(cx + 3, G + 3, f + a * 2, Coisas.LAMPADA, sul, 0);
	}

	private void vila() {
		for (int x = -90; x <= -5; x++)
			for (int z = 81; z <= 87; z++)
				if (z > 81 && z < 87 || r.nextInt(3) > 0)
					por(x, G - 1, z, r.nextInt(5) == 0 ? Blocks.GRAVEL : Coisas.TERRA_BATIDA);
		casinha(-20, 80, 1, Coisas.REBOCO, true);
		casinha(-38, 80, 1, Coisas.REBOCO_AZUL, false);
		casinha(-56, 80, 1, Coisas.REBOCO_VERDE, true);
		casinha(-20, 88, -1, Coisas.REBOCO_ROSA, false);
		casinha(-38, 88, -1, Coisas.TIJOLO, true);
		casinha(-56, 88, -1, Coisas.REBOCO, false);
		ap(JORNAL, Coisas.PAPEL, Direction.SOUTH, 0);
		ap(BILHETE, Coisas.PAPEL, Direction.NORTH, 1);
		ap(FOTO, Coisas.PAPEL, Direction.SOUTH, 1);
		ap(-34, G, 96, Coisas.ABAJUR, Direction.NORTH, 1);
		ap(-35, G, 92, Coisas.MESA, Direction.NORTH, 0);
		// a igreja
		caixa(-76, G - 1, 66, -65, G - 1, 80, Coisas.TABUA);
		paredes(-76, G, 66, -65, G + 6, 79, Coisas.REBOCO);
		for (int k = 0; k < 7; k++) {
			caixa(-77 + k, G + 7 + k, 65, -77 + k, G + 7 + k, 80, Coisas.TELHA);
			caixa(-64 - k, G + 7 + k, 65, -64 - k, G + 7 + k, 80, Coisas.TELHA);
			if (k > 0)
				for (int z : new int[] { 66, 79 })
					caixa(-77 + k, G + 6 + k, z, -64 - k, G + 6 + k, z, Coisas.REBOCO);
		}
		caixa(-71, G, 79, -70, G + 2, 79, Blocks.AIR);
		for (int z = 71; z <= 76; z += 2)
			for (int x : new int[] { -74, -68 })
				banco(x, z, 2, Direction.NORTH);
		ap(-71, G, 68, Coisas.MESA, Direction.SOUTH, 0);
		ap(-70, G, 68, Coisas.MESA, Direction.SOUTH, 0);
		ap(DOC_IGREJA, Coisas.PAPEL, Direction.SOUTH, 0);
		for (int x : new int[] { -74, -67 }) {
			por(x, G, 68, Blocks.CANDLE.defaultBlockState().setValue(BlockStateProperties.LIT, true).setValue(BlockStateProperties.CANDLES, 3));
			caixa(x < -70 ? -76 : -65, G + 2, 72, x < -70 ? -76 : -65, G + 4, 73, Coisas.VIDRO_SUJO);
		}
		poste(-29, 81, Direction.SOUTH, 1);
		poste(-47, 87, Direction.NORTH, 2);
		poste(-64, 81, Direction.SOUTH, 1);
		mata(-88, 52, -16, 66, 5);
		mata(-88, 100, -16, 116, 5);
		mata(-88, 66, -80, 78, 4);
		mata(-88, 90, -64, 99, 5);
		mato(-90, 60, -5, 104, 3);
	}

	private void lago() {
		for (int x = -138; x <= -94; x++)
			for (int z = 50; z <= 120; z++) {
				double d = Math.pow((x + 118) / 22.0, 2) + Math.pow((z - 85) / 31.0, 2) + Math.sin(x * 0.4) * 0.04 + Math.cos(z * 0.33) * 0.05;
				if (d < 1) {
					int fundo = d < 0.5 ? 5 : d < 0.8 ? 3 : 1;
					por(x, G - 1, z, Blocks.AIR);
					caixa(x, G - 1 - fundo, z, x, G - 2, z, Blocks.WATER);
					por(x, G - 2 - fundo, z, Blocks.GRAVEL);
				} else if (d < 1.25)
					por(x, G - 1, z, r.nextBoolean() ? Blocks.COARSE_DIRT : Blocks.GRAVEL);
			}
		caixa(-107, G - 1, 83, -89, G - 1, 85, Coisas.TABUA);
		for (int x = -106; x < -92; x += 4)
			for (int z : new int[] { 82, 86 })
				caixa(x, G - 5, z, x, G, z, Blocks.SPRUCE_LOG);
		ap(CHAVE, Coisas.CHAVE, Direction.EAST, 0);
		poste(-107, 86, Direction.EAST, 2);
		mata(-150, 40, -90, 54, 5);
		mata(-150, 114, -90, 128, 5);
		mata(-156, 54, -140, 114, 5);
		mato(-100, 55, -86, 112, 2);
	}

	/** predio de fachada: ninguem entra. lado = para onde da a frente */
	private void predio(int x0, int z0, int x1, int z1, int h, Direction frente, Block b) {
		paredes(x0, G, z0, x1, G + h, z1, b);
		caixa(x0, G + h, z0, x1, G + h, z1, Coisas.CONCRETO);
		boolean ew = frente.getAxis() == Direction.Axis.X;
		int fixo = frente == Direction.EAST ? x1 : frente == Direction.WEST ? x0 : frente == Direction.SOUTH ? z1 : z0;
		int a0 = ew ? z0 : x0, a1 = ew ? z1 : x1, meio = (a0 + a1) / 2;
		for (int a = a0 + 1; a < a1; a++) {
			for (int y = 5; y < h - 1; y += 4)
				if ((a - a0) % 3 != 0)
					for (int k = 0; k < 2; k++)
						por(ew ? fixo : a, G + y + k, ew ? a : fixo, (a * 7 + y * 13 + x0 * 3) / 3 % 17 == 0 ? Coisas.JANELA_ACESA : Coisas.JANELA_ESCURA);
			for (int k = 0; k < 3; k++)
				por(ew ? fixo : a, G + k, ew ? a : fixo, a == meio || k == 0 || (a - a0) % 5 == 0 ? b : Coisas.JANELA_ESCURA);
		}
		int px = ew ? fixo : meio, pz = ew ? meio : fixo;
		porta(px, G, pz, frente.getOpposite(), Blocks.DARK_OAK_DOOR, false);
		por(px, G + 2, pz, b);
		por(px - frente.getStepX(), G, pz - frente.getStepZ(), Coisas.CONCRETO);
		por(px - frente.getStepX(), G + 1, pz - frente.getStepZ(), Coisas.CONCRETO);
		for (int a = a0; a <= a1; a++)                                                           // uma linha saliente acima do terreo
			por(ew ? fixo + frente.getStepX() : a, G + 4, ew ? a : fixo + frente.getStepZ(), Blocks.STONE_BRICK_SLAB);
	}

	private void cidade() {
		caixa(-62, G - 1, -52, 72, G - 1, 54, Coisas.CONCRETO);
		rua(0, -52, 54, true);
		for (int x = -60; x <= 71; x++) {
			for (int z = -4; z <= 4; z++)
				por(x, G - 1, z, z == 0 && Math.floorMod(x, 7) < 4 && Math.abs(x) > 12 ? Coisas.ASFALTO : asfalto());
			for (int z : new int[] { -7, -6, -5, 5, 6, 7 })
				if (Math.abs(x) > 4)
					por(x, G - 1, z, Coisas.CALCADA);
		}
		Block[] cor = { Coisas.REBOCO, Coisas.TIJOLO, Coisas.REBOCO_ROSA, Coisas.CONCRETO, Coisas.REBOCO_VERDE, Coisas.REBOCO_AZUL };
		int i = 0;
		// a avenida
		for (int l = -1; l <= 1; l += 2)
			for (int z : new int[] { 40, 30, 19, -28, -39, -50 }) {
				int h = 9 + 4 * r.nextInt(4);
				predio(l > 0 ? 8 : -18, z, l > 0 ? 18 : -8, z + 9, h, l > 0 ? Direction.WEST : Direction.EAST, cor[i++ % 6]);
			}
		// a rua do hospital e do cinema
		for (int l = -1; l <= 1; l += 2)
			for (int x : new int[] { 16, 28, 36, 47, 59, -28, -39, -50, -60 }) {
				int h = 9 + 4 * r.nextInt(4), larg = x == 28 ? 7 : x == -60 ? 9 : 10;
				predio(x, l > 0 ? 8 : -18, x + larg, l > 0 ? 18 : -8, h, l > 0 ? Direction.NORTH : Direction.SOUTH, cor[(i += 5) % 6]);
			}
		// a praca do relogio
		for (int x = -15; x <= 15; x++)
			for (int z = -15; z <= 15; z++)
				if (Math.hypot(x, z) < 15.5)
					por(x, G - 1, z, Math.hypot(x, z) < 5 ? Coisas.CONCRETO : Math.floorMod(x + z, 5) == 0 ? asfalto() : Coisas.CALCADA);
		caixa(-1, G, -1, 1, G + 9, 1, Coisas.TIJOLO);
		caixa(-2, G, -2, 2, G, 2, Coisas.CONCRETO);
		for (Direction d : Direction.Plane.HORIZONTAL)
			ap(d.getStepX() * 2, G + 8, d.getStepZ() * 2, Coisas.RELOGIO, d, 0);
		caixa(-2, G + 10, -2, 2, G + 10, 2, Coisas.TELHA);
		caixa(-1, G + 11, -1, 1, G + 11, 1, Coisas.TELHA);
		for (int a = 0; a < 4; a++) {
			int sx = a % 2 == 0 ? 1 : -1, sz = a < 2 ? 1 : -1;
			for (int y = 0; y < 6; y++)                                                         // arvore seca
				por(9 * sx, G + y, 9 * sz, Blocks.SPRUCE_LOG);
			for (int[] g : new int[][] { { 1, 4, 0 }, { -1, 5, 0 }, { 0, 5, 1 }, { 0, 6, 0 }, { 2, 5, 0 }, { 0, 6, 2 } })
				por(9 * sx + g[0], G + g[1], 9 * sz + g[2], Blocks.SPRUCE_WOOD);
			banco(sx > 0 ? 6 : -7, 10 * sz, 2, sz > 0 ? Direction.NORTH : Direction.SOUTH);
		}
		for (int z : POSTES)
			for (int l = -1; l <= 1; l += 2)
				poste(l * 6, z, l < 0 ? Direction.EAST : Direction.WEST, 1);
		for (int x : POSTES_X)
			for (int l = -1; l <= 1; l += 2)
				poste(x, l * 6, l < 0 ? Direction.SOUTH : Direction.NORTH, 1);
		for (int k = 0; k < 26; k++) {
			int x = r.nextInt(120) - 55, z = r.nextBoolean() ? 6 : -6;
			if (Math.abs(x) > 16 && m.getBlockState(p(x, G, z)).isAir())
				ap(x, G, z, r.nextInt(3) == 0 ? Coisas.LIXEIRA : r.nextInt(3) == 0 ? Coisas.MALA : Coisas.ENTULHO, Direction.from2DDataValue(r.nextInt(4)), 0);
		}
		mata(-62, 20, -20, 52, 5);
		mata(20, 21, 70, 52, 5);
		mata(-62, -50, -20, -20, 5);
		mata(20, -50, 70, -20, 5);
	}

	static final int[] POSTES = { 47, 40, 29, -22, -34, -46 }, POSTES_X = { 27, 34, 48, 62, -20, -34, -48 };

	private void hospital() {
		caixa(70, G - 1, -24, 113, G - 1, 24, Coisas.CONCRETO);
		for (int a = 0; a < 2; a++) {
			int y = G + a * 5;
			caixa(72, y - 1, -13, 112, y - 1, 13, Coisas.PISO_HOSPITAL);
			paredes(72, y, -13, 112, y + 3, 13, Coisas.REBOCO);
			caixa(72, y + 4, -13, 112, y + 4, 13, Coisas.FORRO);
			for (int l = -1; l <= 1; l += 2) {
				caixa(73, y, l * 3, 111, y + 3, l * 3, Coisas.AZULEJO);
				for (int k = 0; k < 5; k++) {
					int x = 73 + k * 8;
					if (k > 0)
						caixa(x - 1, y, Math.min(l * 4, l * 12), x - 1, y + 3, Math.max(l * 4, l * 12), Coisas.AZULEJO);
					caixa(x + 3, y, l * 3, x + 3, y + 1, l * 3, Blocks.AIR);
					for (int w : new int[] { x + 2, x + 5 })
						caixa(w, y + 1, l * 13, w, y + 2, l * 13, a == 1 && k == 3 && l > 0 ? Coisas.JANELA_ACESA : Coisas.JANELA_ESCURA);
					if (a == 0 && k == 4 && l < 0)
						continue;                                                              // a escada
					ap(x + 3, y + 3, l * 8, Coisas.LUMINARIA, Direction.SOUTH, (k + a) % 3 == 0 ? 1 : 0);
					Direction d = l < 0 ? Direction.SOUTH : Direction.NORTH;
					switch ((k + a * 2 + (l > 0 ? 1 : 0)) % 4) {
						case 0 -> {
							for (int w : new int[] { x, x + 5 }) {
								ap(w, y, l * 12, Coisas.LEITO, d, 0);
								ap(w, y, l * 11, Coisas.LEITO, d, 1);
								ap(w + 1, y, l * 12, Coisas.SORO, d, 0);
							}
							ap(x + 3, y, l * 12, Coisas.MONITOR, d, 0);
						}
						case 1 -> {
							ap(x + 6, y, l * 9, Coisas.MESA, Direction.WEST, 0);
							ap(x + 5, y, l * 9, Coisas.CADEIRA, Direction.EAST, 0);
							ap(x, y, l * 12, Coisas.ARMARIO, d, 2);
							ap(x + 1, y, l * 12, Coisas.ARMARIO, d, 1);
							ap(x, y, l * 6, Coisas.CADEIRA_RODAS, Direction.EAST, 0);
						}
						case 2 -> {
							for (int w = 0; w < 5; w++)
								ap(x + w, y, l * 12, Coisas.ARQUIVO, d, w % 2);
							ap(x + 5, y, l * 7, Coisas.ENTULHO, d, 0);
						}
						default -> {
							ap(x, y, l * 11, Coisas.PRIVADA, Direction.EAST, 0);
							ap(x + 4, y, l * 12, Coisas.PIA_BANHEIRO, d, 0);
							ap(x + 4, y + 1, l * 12, Coisas.ESPELHO, d, 0);
							ap(x + 6, y, l * 6, Coisas.MALA, Direction.WEST, 0);
						}
					}
				}
			}
			for (int x = 76; x < 111; x += 8)
				ap(x, y + 3, 0, Coisas.LUMINARIA, Direction.SOUTH, x % 16 == 12 ? 1 : 0);
			ap(82, y, 2, Coisas.CADEIRA_RODAS, Direction.WEST, 0);
			ap(93, y, -2, Coisas.LEITO, Direction.EAST, 0);
		}
		caixa(72, G + 9, -13, 112, G + 9, 13, Coisas.CONCRETO);
		paredes(72, G + 10, -13, 112, G + 10, 13, Coisas.REBOCO);
		caixa(72, G + 10, -5, 72, G + 12, 5, Coisas.REBOCO);
		// a escada: sala do fundo, ao norte
		caixa(105, G, -12, 111, G + 3, -4, Blocks.AIR);
		caixa(106, G + 4, -11, 110, G + 4, -10, Blocks.AIR);
		for (int k = 0; k < 5; k++)
			for (int z = -11; z <= -10; z++) {
				por(106 + k, G + k, z, Blocks.POLISHED_ANDESITE_STAIRS.defaultBlockState().setValue(StairBlock.FACING, Direction.EAST));
				for (int y = 0; y < k; y++)
					por(106 + k, G + y, z, Coisas.CONCRETO);
			}
		caixa(108, G, 3, 108, G + 1, 3, Coisas.AZULEJO);
		for (int x = 105; x <= 110; x++) {
			por(x, G + 5, -9, Blocks.IRON_BARS);
			por(x, G + 5, -12, Blocks.IRON_BARS);
		}
		caixa(105, G + 5, -11, 111, G + 8, -10, Blocks.AIR);
		for (int z = -11; z <= -10; z++)
			por(105, G + 5, z, Blocks.IRON_BARS);
		ap(108, G + 3, -6, Coisas.LUMINARIA, Direction.SOUTH, 1);
		// recepcao
		porta(72, G, 0, Direction.EAST, Blocks.IRON_DOOR, false);
		porta(72, G, 1, Direction.EAST, Blocks.IRON_DOOR, true);
		caixa(71, G + 3, -3, 71, G + 3, 4, Blocks.STONE_BRICK_SLAB);
		mesaCom(FICHA1, Coisas.PAPEL, Direction.SOUTH);
		mesaCom(FICHA2, Coisas.PAPEL, Direction.NORTH);
		mesaCom(FICHA3, Coisas.PAPEL, Direction.SOUTH);
		ap(ARQUIVO, Coisas.ARQUIVO, Direction.NORTH, 0);
		ap(ARQUIVO.west(), Coisas.ARQUIVO, Direction.NORTH, 0);
		ap(95, G, -9, Coisas.MESA, Direction.SOUTH, 0);
		mata(74, -34, 112, -15, 5);
		mata(74, 15, 112, 36, 5);
		mata(115, -30, 130, 30, 5);
	}

	private void mesaCom(BlockPos q, Block b, Direction d) {
		ap(q.below(), Coisas.MESA, d, 0);
		ap(q, b, d, 0);
		if (m.getBlockState(q.above()).getBlock() instanceof Aparelho)
			por(q.getX(), q.getY() + 1, q.getZ(), Blocks.AIR);
	}

	private void cinema() {
		caixa(-85, G - 1, -12, -61, G - 1, 12, Coisas.TABUA);
		paredes(-84, G, -11, -62, G + 8, 11, Coisas.TIJOLO);
		caixa(-84, G + 9, -11, -62, G + 9, 11, Coisas.CONCRETO);
		caixa(-68, G, -10, -68, G + 8, 10, Coisas.PAPEL_PAREDE);
		caixa(-62, G, 0, -62, G + 2, 1, Blocks.AIR);
		caixa(-68, G, 0, -68, G + 2, 1, Blocks.AIR);
		caixa(-61, G + 4, -4, -61, G + 5, 5, Coisas.REBOCO);
		caixa(-83, G, -10, -80, G, 10, Coisas.TABUA);
		caixa(-83, G + 1, -10, -83, G + 1, 10, Coisas.CONCRETO);
		for (int y = 2; y < 8; y++)
			for (int z = -7; z <= 8; z++)
				por(-83, G + y, z, Blocks.WHITE_CONCRETE);
		for (int x = -77; x <= -70; x += 2)
			for (int z = -8; z <= 9; z++)
				if (z < 0 || z > 1)
					ap(x, G, z, Coisas.POLTRONA, Direction.WEST, 0);
		ap(-69, G, 3, Coisas.PROJETOR, Direction.WEST, 1);
		ap(-64, G, -8, Coisas.MESA, Direction.EAST, 0);
		ap(DOC_CINEMA, Coisas.PAPEL, Direction.EAST, 0);
		ap(-66, G, 8, Coisas.MESA, Direction.EAST, 0);
		ap(-67, G + 1, 4, Coisas.CARTAZ, Direction.EAST, 0);
		ap(-67, G + 1, -3, Coisas.CARTAZ, Direction.EAST, 1);
		ap(-65, G + 3, 0, Coisas.LAMPADA, Direction.SOUTH, 0);
		por(-65, G + 4, 0, Blocks.CHAIN);
		mata(-88, -30, -62, -13, 5);
		mata(-88, 13, -62, 30, 5);
		mata(-100, -30, -88, 30, 5);
	}

	private void estacao() {
		rua(0, -57, -52, true);
		caixa(-15, G - 1, -76, 15, G - 1, -57, Coisas.CALCADA);
		caixa(-14, G - 1, -72, 14, G - 1, -58, Coisas.AZULEJO);
		paredes(-14, G, -72, 14, G + 5, -58, Coisas.REBOCO);
		caixa(-15, G + 6, -73, 15, G + 6, -57, Coisas.TELHA);
		caixa(-12, G + 7, -70, 12, G + 7, -60, Coisas.TELHA);
		caixa(-5, G + 6, -57, 6, G + 8, -57, Coisas.REBOCO);
		caixa(-14, G + 5, -76, 14, G + 5, -73, Coisas.FERRUGEM);
		porta(0, G, -58, Direction.NORTH, Blocks.IRON_DOOR, false);
		porta(1, G, -58, Direction.NORTH, Blocks.IRON_DOOR, true);
		caixa(0, G, -72, 1, G + 2, -72, Blocks.AIR);
		for (int x : new int[] { -11, -8, -5, 5, 8, 11 }) {
			caixa(x, G + 1, -58, x + 1, G + 3, -58, Coisas.JANELA_ESCURA);
			caixa(x, G + 1, -72, x + 1, G + 3, -72, Coisas.VIDRO_SUJO);
			banco(x, -64, 2, Direction.SOUTH);
			caixa(x, G, -76, x, G + 4, -76, Blocks.AIR);
		}
		for (int x = -11; x <= -7; x++)
			ap(x, G, -67, Coisas.MESA, Direction.SOUTH, 0);
		ap(9, G, -67, Coisas.MESA, Direction.SOUTH, 0);
		ap(MAPA, Coisas.PAPEL, Direction.SOUTH, 1);
		ap(-13, G + 2, -65, Coisas.RELOGIO, Direction.EAST, 0);
		ap(13, G, -70, Coisas.MALA, Direction.WEST, 0);
		ap(12, G, -70, Coisas.MALA, Direction.SOUTH, 0);
		ap(0, G + 5, -65, Coisas.LUMINARIA, Direction.SOUTH, 1);
		ap(-9, G + 5, -65, Coisas.LUMINARIA, Direction.SOUTH, 0);
		ap(9, G + 5, -65, Coisas.LUMINARIA, Direction.SOUTH, 0);
		for (int x = -60; x <= 60; x++) {
			for (int z = -79; z <= -77; z++)
				por(x, G - 1, z, Blocks.GRAVEL);
			ap(x, G, -78, Coisas.TRILHO, Direction.EAST, 0);
		}
		mata(-60, -76, -17, -56, 5);
		mata(17, -76, 60, -56, 5);
	}

	/** distancia ate a trilha */
	private static double trilha(double x, double z) {
		double d = 99;
		for (int i = 0; i + 1 < TRILHA.length; i++) {
			Vec3 a = TRILHA[i], b = TRILHA[i + 1];
			double t = Math.max(0, Math.min(1, ((x - a.x) * (b.x - a.x) + (z - a.z) * (b.z - a.z)) / a.distanceToSqr(b)));
			d = Math.min(d, Math.hypot(x - a.x - t * (b.x - a.x), z - a.z - t * (b.z - a.z)));
		}
		return d;
	}

	private void floresta() {
		for (int i = 0; i + 1 < TRILHA.length; i++)                                             // fitas vermelhas: no comeco muitas, depois quase nenhuma
			for (double t = 0.12; t < 1; t += i < 1 ? 0.22 : i == 1 ? 0.4 : 0.9) {
				Vec3 a = TRILHA[i], b = TRILHA[i + 1], c = a.lerp(b, t), l = b.subtract(a).normalize();
				int x = (int) Math.floor(c.x - l.z * 2.6), z = (int) Math.floor(c.z + l.x * 2.6);
				caixa(x, G, z, x, G + 8 + r.nextInt(6), z, Blocks.SPRUCE_LOG);
				ap(x, G + 1, z + 1, Coisas.FITA, Direction.SOUTH, 0);
			}
		for (int x = -64; x < 64; x += 4)
			for (int z = -206; z < -81; z += 4) {
				int a = x + r.nextInt(4), b = z + r.nextInt(4);
				if (trilha(a, b) > 3 && Math.hypot(a - 20, b + 186) > 4.5)
					pinheiro(a, b);
			}
		for (int x = -54; x < 54; x++)
			for (int z = -196; z < -80; z++)
				if (m.getBlockState(p(x, G - 1, z)).is(Blocks.GRASS_BLOCK) && trilha(x, z) < 1.2 + r.nextFloat())
					por(x, G - 1, z, r.nextInt(3) == 0 ? Blocks.COARSE_DIRT : Blocks.PODZOL);
		mato(-54, -196, 54, -81, 3);
		caixa(18, G - 1, -188, 22, G - 1, -184, Coisas.CONCRETO);
		caixa(18, G, -188, 22, G, -184, Blocks.AIR);
		ap(ALCAPAO, Coisas.ALCAPAO, Direction.SOUTH, 0);
		poste(23, -187, Direction.WEST, 1);
	}

	private void tunel() {
		caixa(-5, G - 1, -300, 5, G - 1, -258, Coisas.CONCRETO);
		paredes(-5, G, -299, 5, G + 5, -258, Coisas.CONCRETO);
		caixa(-4, G, -299, -4, G + 4, -259, Coisas.TIJOLO);
		caixa(4, G, -299, 4, G + 4, -259, Coisas.TIJOLO);
		caixa(-5, G + 5, -299, 5, G + 6, -258, Coisas.CONCRETO);
		for (int z = -296; z < -259; z += 6) {
			ap(0, G + 4, z, Coisas.LUMINARIA, Direction.SOUTH, Math.floorMod(z, 12) == 0 ? 1 : 0);
			for (int x : new int[] { -4, 4 })
				caixa(x, G, z + 2, x, G + 2, z + 3, Blocks.AIR);
			caixa(-3, G - 1, z, 3, G - 1, z, Coisas.ASFALTO_MOLHADO);
		}
		for (int y = 0; y < 5; y++)
			por(0, G + y, -259, Blocks.LADDER.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.NORTH));
		ap(-3, G, -276, Coisas.CADEIRA_RODAS, Direction.EAST, 0);
		ap(3, G, -288, Coisas.MALA, Direction.WEST, 0);
	}

	private void garagem() {
		caixa(-21, G - 1, -331, 21, G - 1, -299, Coisas.CONCRETO);
		for (int k = 0; k < 90; k++)
			por(r.nextInt(39) - 19, G - 1, -329 + r.nextInt(29), Coisas.ASFALTO_MOLHADO);
		paredes(-20, G, -330, 20, G + 9, -299, Coisas.TIJOLO);
		caixa(-20, G + 10, -330, 20, G + 10, -299, Coisas.FERRUGEM);
		caixa(-3, G, -299, 3, G + 3, -299, Blocks.AIR);
		for (int z : new int[] { -322, -314, -306 }) {
			for (int x : new int[] { -10, 0, 14 })
				ap(x, G + 9, z, Coisas.LUMINARIA, Direction.SOUTH, x == 0 && z == -314 || x == -10 && z == -306 || x == 14 && z == -322 ? 1 : 0);
			caixa(-8, G, z, -8, G + 9, z, Coisas.CONCRETO);
		}
		mesaCom(REGISTRO, Coisas.PAPEL, Direction.EAST);
		mesaCom(GRAVADOR, Coisas.GRAVADOR, Direction.EAST);
		ap(-16, G, -312, Coisas.MESA, Direction.EAST, 0);
		ap(MOCHILA, Coisas.MOCHILA, Direction.WEST, 0);
		for (int z = -328; z < -300; z += 3)
			ap(-19, G, z, z % 2 == 0 ? Coisas.ARMARIO : Coisas.ARQUIVO, Direction.EAST, 1);
		for (int x = -17; x < -9; x += 4)
			banco(x, -329, 4, Direction.SOUTH);
		for (int k = 0; k < 14; k++) {
			int x = r.nextInt(34) - 17, z = -327 + r.nextInt(24);
			if (m.getBlockState(p(x, G, z)).isAir() && (x < 3 || x > 13) && Math.abs(x) > 3)
				ap(x, G, z, r.nextInt(3) == 0 ? Coisas.MALA : Coisas.ENTULHO, Direction.from2DDataValue(r.nextInt(4)), 0);
		}
	}

	/** a casa de quem joga, igual e errada: as fotos nao tem rosto, o relogio parou */
	private void casa() {
		caixa(-9, G - 1, -347, 9, G - 1, -331, Coisas.TABUA);
		paredes(-9, G, -347, 9, G + 3, -331, Coisas.PAPEL_PAREDE);
		caixa(-9, G + 4, -347, 9, G + 4, -331, Coisas.FORRO);
		caixa(-9, G + 5, -347, 9, G + 5, -331, Coisas.CONCRETO);
		por(0, G, -330, Blocks.AIR);
		por(0, G + 1, -330, Blocks.AIR);
		porta(0, G, -331, Direction.NORTH, Blocks.DARK_OAK_DOOR, false);
		// a parede do fundo: dois quartos
		caixa(-8, G, -340, 8, G + 3, -340, Coisas.PAPEL_PAREDE);
		caixa(0, G, -346, 0, G + 3, -340, Coisas.PAPEL_PAREDE);
		caixa(-3, G, -340, -3, G + 1, -340, Blocks.AIR);
		caixa(3, G, -340, 3, G + 1, -340, Blocks.AIR);
		// sala
		ap(-8, G, -336, Coisas.SOFA, Direction.EAST, 0);
		ap(-8, G, -335, Coisas.SOFA, Direction.EAST, 0);
		ap(-4, G, -336, Coisas.TV, Direction.WEST, 1);
		ap(-8, G, -333, Coisas.ABAJUR, Direction.EAST, 1);
		ap(-8, G + 2, -338, Coisas.RELOGIO, Direction.EAST, 0);
		for (int x : new int[] { -6, -4, -1, 1 })
			ap(x, G + 1, -339, Coisas.FOTO_A, Direction.SOUTH, x & 1);
		ap(6, G, -336, Coisas.MESA, Direction.SOUTH, 0);
		ap(6, G + 1, -336, Coisas.LOUCA, Direction.SOUTH, 0);
		ap(5, G, -336, Coisas.CADEIRA, Direction.EAST, 0);
		ap(7, G, -336, Coisas.CADEIRA, Direction.WEST, 0);
		ap(8, G, -339, Coisas.PIA, Direction.SOUTH, 0);
		ap(7, G, -339, Coisas.FOGAO, Direction.SOUTH, 0);
		ap(8, G, -333, Coisas.PLANTA, Direction.WEST, 1);
		ap(0, G + 3, -335, Coisas.LAMPADA, Direction.SOUTH, 1);
		ap(4, G + 3, -343, Coisas.LAMPADA, Direction.SOUTH, 1);
		// o meu quarto (leste) e o dela (oeste)
		ap(7, G, -346, Coisas.CAMA_CABECA, Direction.SOUTH, 0);
		ap(7, G, -345, Coisas.CAMA_PE, Direction.SOUTH, 0);
		mesaCom(RETRATO, Coisas.PAPEL, Direction.SOUTH);
		ap(3, G, -344, Coisas.CADEIRA, Direction.EAST, 0);
		ap(1, G, -346, Coisas.ARMARIO, Direction.SOUTH, 0);
		ap(-5, G, -346, Coisas.CAMA_CABECA, Direction.SOUTH, 1);
		ap(-5, G, -345, Coisas.CAMA_PE, Direction.SOUTH, 1);
		ap(-8, G, -342, Coisas.ARMARIO, Direction.EAST, 1);
		ap(-1, G, -346, Coisas.ESPELHO, Direction.SOUTH, 0);
	}
}
