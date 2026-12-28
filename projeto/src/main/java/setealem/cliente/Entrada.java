package setealem.cliente;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import setealem.SeteAlem;

/** O mundo da historia: se existe, e como abrir ou criar. */
public class Entrada {
	static final String PASTA = "sete_alem";

	static boolean tem(Minecraft mc) {
		return mc.getLevelSource().levelExists(PASTA);
	}

	public static void abrir(Minecraft mc) {
		if (tem(mc)) {
			mc.createWorldOpenFlows().openWorld(PASTA, () -> mc.setScreen(new TitleScreen()));
			return;
		}
		mc.createWorldOpenFlows().createFreshLevel(PASTA, new LevelSettings(SeteAlem.MUNDO, GameType.ADVENTURE, false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT), WorldOptions.defaultWithRandomSeed(),
				r -> r.registryOrThrow(Registries.WORLD_PRESET).get(SeteAlem.id("lugar")).createWorldDimensions(), mc.screen);
	}
}
