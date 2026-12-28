package setealem;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.TransparentBlock;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;

/** Tudo o que o mod poe no jogo: blocos, a lanterna, o onibus, as criaturas e os sons. As linhas de blocos saem de ferramentas (formas iguais as dos modelos). */
public class Coisas {
	public static final Block ASFALTO = por("asfalto", new Block(cubo(SoundType.STONE)));
	public static final Block ASFALTO_RACHADO = por("asfalto_rachado", new Block(cubo(SoundType.STONE)));
	public static final Block ASFALTO_FAIXA = por("asfalto_faixa", new Block(cubo(SoundType.STONE)));
	public static final Block ASFALTO_MOLHADO = por("asfalto_molhado", new Block(cubo(SoundType.STONE)));
	public static final Block CALCADA = por("calcada", new Block(cubo(SoundType.STONE)));
	public static final Block REBOCO = por("reboco", new Block(cubo(SoundType.STONE)));
	public static final Block REBOCO_VERDE = por("reboco_verde", new Block(cubo(SoundType.STONE)));
	public static final Block REBOCO_AZUL = por("reboco_azul", new Block(cubo(SoundType.STONE)));
	public static final Block REBOCO_ROSA = por("reboco_rosa", new Block(cubo(SoundType.STONE)));
	public static final Block CONCRETO = por("concreto", new Block(cubo(SoundType.STONE)));
	public static final Block AZULEJO = por("azulejo", new Block(cubo(SoundType.STONE)));
	public static final Block PISO_HOSPITAL = por("piso_hospital", new Block(cubo(SoundType.STONE)));
	public static final Block TABUA = por("tabua", new Block(cubo(SoundType.WOOD)));
	public static final Block FORRO = por("forro", new Block(cubo(SoundType.STONE)));
	public static final Block FERRUGEM = por("ferrugem", new Block(cubo(SoundType.METAL)));
	public static final Block TELHA = por("telha", new Block(cubo(SoundType.STONE)));
	public static final Block PAPEL_PAREDE = por("papel_parede", new Block(cubo(SoundType.WOOD)));
	public static final Block TERRA_BATIDA = por("terra_batida", new Block(cubo(SoundType.GRAVEL)));
	public static final Block TIJOLO = por("tijolo", new Block(cubo(SoundType.STONE)));
	public static final Block VIDRO_SUJO = por("vidro_sujo", new TransparentBlock(cubo(SoundType.GLASS).noOcclusion()));
	public static final Block JANELA_ACESA = por("janela_acesa", new Block(cubo(SoundType.STONE).lightLevel(s -> 7)));
	public static final Block JANELA_ESCURA = por("janela_escura", new Block(cubo(SoundType.STONE)));
	public static final Block ORELHAO = objeto("orelhao", 0, false, 1, 0, 2, 15, 16, 15);
	public static final Block POSTE_PONTO = objeto("poste_ponto", 0, true, 7, 0, 7, 9, 16, 9);
	public static final Block HORARIO = objeto("horario", 0, false, 1, 1, 0, 15, 15, 1);
	public static final Block PLACA_VILA = objeto("placa_vila", 0, false, 0, 1, 7, 16, 15, 9);
	public static final Block PLACA_CENTRO = objeto("placa_centro", 0, false, 0, 1, 7, 16, 15, 9);
	public static final Block PLACA_SAIDA = objeto("placa_saida", 0, false, 0, 1, 7, 16, 15, 9);
	public static final Block CANO = objeto("cano", 0, true, 7, 0, 7, 9, 16, 9);
	public static final Block LAMPADA = objeto("lampada", 13, false, 3, 13, 3, 13, 16, 13);
	public static final Block LUMINARIA = objeto("luminaria", 13, false, 0, 13, 5, 16, 16, 11);
	public static final Block POSTE_LUZ = objeto("poste_luz", 15, false, 5, 6, 0, 11, 11, 16);
	public static final Block ABAJUR = objeto("abajur", 11, false, 4, 0, 4, 12, 12, 12);
	public static final Block BOMBA = objeto("bomba", 0, true, 1, 0, 3, 15, 16, 13);
	public static final Block RADIO_PX = objeto("radio_px", 5, false, 1, 0, 4, 15, 9, 14);
	public static final Block GERADOR = objeto("gerador", 0, true, 0, 0, 3, 16, 14, 13);
	public static final Block CAIXA_LUZ = objeto("caixa_luz", 0, false, 3, 2, 0, 13, 15, 4);
	public static final Block CADEIRA_RODAS = objeto("cadeira_rodas", 0, true, 2, 0, 2, 14, 12, 13);
	public static final Block ARQUIVO = objeto("arquivo", 0, true, 1, 0, 1, 15, 16, 15);
	public static final Block POLTRONA = objeto("poltrona", 0, true, 0, 0, 1, 16, 8, 14);
	public static final Block TV = objeto("tv", 8, false, 1, 0, 3, 15, 14, 13);
	public static final Block PAPEL = objeto("papel", 0, false, 2, 0, 2, 14, 2, 14);
	public static final Block FOTO_A = objeto("foto_a", 0, false, 1, 0, 0, 15, 16, 1);
	public static final Block PILHA = objeto("pilha", 0, false, 1, 0, 1, 15, 7, 15);
	public static final Block CHAVE = objeto("chave", 0, false, 3, 0, 2, 12, 2, 14);
	public static final Block ALICATE = objeto("alicate", 0, false, 2, 0, 1, 14, 2, 15);
	public static final Block GALAO = objeto("galao", 0, false, 4, 0, 5, 12, 13, 11);
	public static final Block LIXEIRA = objeto("lixeira", 0, true, 3, 0, 3, 13, 14, 13);
	public static final Block GRAVADOR = objeto("gravador", 0, false, 3, 0, 5, 13, 5, 12);
	public static final Block MOCHILA = objeto("mochila", 0, false, 3, 0, 5, 13, 13, 13);
	public static final Block CORRENTE = objeto("corrente", 0, true, 0, 0, 6, 16, 16, 11);
	public static final Block ALCAPAO = objeto("alcapao", 0, true, 0, 0, 0, 16, 3, 16);
	public static final Block FITA = objeto("fita", 0, false, 6, 1, 14, 10, 9, 16);
	public static final Block PROJETOR = objeto("projetor", 9, true, 3, 0, 3, 13, 16, 13);
	public static final Block ENTULHO = objeto("entulho", 0, false, 1, 0, 2, 15, 5, 14);
	public static final Block SANGUE = objeto("sangue", 0, false, 0, 0, 0, 16, 0.4, 16);
	public static final Block MARCA_PAREDE = objeto("marca_parede", 0, false, 0, 0, 0, 16, 16, 0.4);
	public static final Block FOLHAS_SECAS = objeto("folhas_secas", 0, false, 0, 0, 0, 16, 0.3, 16);
	public static final Block TAPUME = objeto("tapume", 0, false, 0, 0, 0, 16, 16, 2);
	public static final Block CORPO = objeto("corpo", 0, false, 2, 0, 0, 14, 5, 16);
	public static final Block TUMULO = objeto("tumulo", 0, true, 2, 0, 1, 14, 14, 4);
	public static final Block CARTAZ = objeto("cartaz", 0, false, 1, 0, 0, 15, 16, 1);
	public static final Block MESA = objeto("mesa", 0, true, 0, 0, 0, 16, 14, 16);
	public static final Block CADEIRA = objeto("cadeira", 0, true, 2, 0, 2, 14, 9, 14);
	public static final Block SOFA = objeto("sofa", 0, true, 0, 0, 0, 16, 8, 15);
	public static final Block ARMARIO = objeto("armario", 0, true, 0, 0, 0, 16, 16, 15);
	public static final Block PIA = objeto("pia", 0, true, 0, 0, 0, 16, 16, 16);
	public static final Block FOGAO = objeto("fogao", 0, true, 0, 0, 0, 16, 15, 15);
	public static final Block PRIVADA = objeto("privada", 0, true, 4, 0, 0, 12, 9, 13);
	public static final Block PIA_BANHEIRO = objeto("pia_banheiro", 0, true, 2, 0, 0, 14, 14, 13);
	public static final Block ESPELHO = objeto("espelho", 0, false, 2, 3, 0, 14, 16, 1);
	public static final Block LEITO = objeto("leito", 0, true, 0, 0, 0, 16, 10, 16);
	public static final Block MONITOR = objeto("monitor", 0, true, 1, 0, 1, 15, 16, 15);
	public static final Block SORO = objeto("soro", 0, false, 5, 0, 5, 11, 16, 11);
	public static final Block TRILHO = objeto("trilho", 0, true, 0, 0, 0, 16, 3, 16);
	public static final Block BANCO_A = objeto("banco_a", 0, true, 0, 0, 0, 16, 9, 15);
	public static final Block BANCO_B = objeto("banco_b", 0, true, 0, 0, 0, 16, 9, 15);
	public static final Block RADIO = objeto("radio", 0, false, 2, 0, 4, 14, 9, 12);
	public static final Block PLANTA = objeto("planta", 0, false, 4, 0, 4, 12, 15, 12);
	public static final Block LOUCA = objeto("louca", 0, false, 2, 0, 2, 14, 7, 14);
	public static final Block LIVRO = objeto("livro", 0, false, 2, 0, 2, 14, 5, 14);
	public static final Block RELOGIO = objeto("relogio", 0, false, 0, 0, 0, 16, 16, 3);
	public static final Block MALA = objeto("mala", 0, true, 1, 0, 4, 15, 12, 12);
	public static final Block CAMA_CABECA = objeto("cama_cabeca", 0, true, 0, 0, 0, 16, 9, 16);
	public static final Block CAMA_PE = objeto("cama_pe", 0, true, 0, 0, 0, 16, 9, 16);
	public static final Block BERCO = objeto("berco", 0, true, 0, 0, 1, 16, 15, 15);
	public static final Item LANTERNA = Registry.register(BuiltInRegistries.ITEM, SeteAlem.id("lanterna"), new Item(new Item.Properties().stacksTo(1)));

	public static final EntityType<Onibus> ONIBUS = criatura("onibus", EntityType.Builder.<Onibus>of(Onibus::new, MobCategory.MISC).sized(3.2F, 3.4F).clientTrackingRange(12).updateInterval(1).noSave());
	public static final EntityType<Vulto> VULTO = criatura("vulto", EntityType.Builder.<Vulto>of(Vulto::new, MobCategory.MISC).sized(0.7F, 1.9F).clientTrackingRange(12).updateInterval(1).noSave());

	private static Properties cubo(SoundType s) {
		return Properties.of().strength(-1, 3600000).sound(s);
	}

	private static Block objeto(String nome, int luz, boolean solido, double... forma) {
		return por(nome, new Aparelho(Properties.of().noOcclusion().strength(-1, 3600000).sound(SoundType.WOOD).isViewBlocking((s, m, p) -> false).isSuffocating((s, m, p) -> false).lightLevel(s -> luz == 0 || s.getValue(Aparelho.N) == 0 ? 0 : s.getValue(Aparelho.N) == 1 ? luz : luz / 2), solido, forma));
	}

	private static Block por(String nome, Block b) {
		return Registry.register(BuiltInRegistries.BLOCK, SeteAlem.id(nome), b);
	}

	public static SoundEvent som(String nome) {
		return SoundEvent.createVariableRangeEvent(SeteAlem.id(nome));
	}

	private static <T extends Entity> EntityType<T> criatura(String nome, EntityType.Builder<T> b) {
		return Registry.register(BuiltInRegistries.ENTITY_TYPE, SeteAlem.id(nome), b.build(nome));
	}

	static void registrar() {
	}
}
