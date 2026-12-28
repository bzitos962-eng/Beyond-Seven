package setealem;

import net.fabricmc.api.ModInitializer;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;

/** Sete Alem - A Ultima Viagem: quem saiu de casa brigado pega o onibus errado. */
public class SeteAlem implements ModInitializer {
	public static final String ID = "setealem", MUNDO = "Sete Além";
	private static final ResourceKey<DimensionType> LUGAR = ResourceKey.create(Registries.DIMENSION_TYPE, id("lugar"));

	@Override
	public void onInitialize() {
		Coisas.registrar();
		Rede.registrar();
		Historia.registrar();
	}

	public static ResourceLocation id(String nome) {
		return ResourceLocation.fromNamespaceAndPath(ID, nome);
	}

	/** o mod so age no mundo da historia */
	public static boolean aqui(Level m) {
		return m != null && m.dimensionTypeRegistration().is(LUGAR);
	}
}
