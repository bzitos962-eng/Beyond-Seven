package setealem.cliente;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LightBlock;
import net.minecraft.world.phys.Vec3;
import setealem.Coisas;
import setealem.Onibus;

/** A lanterna e os farois: luzes invisiveis postas so na tela de quem joga. O mundo de verdade nao muda. */
class Luzes {
	private static final double[][] FACHO = { { 2, 10 }, { 5, 13 }, { 9, 14 }, { 13, 15 }, { 18, 15 } };
	private static final Map<BlockPos, Integer> POSTAS = new HashMap<>();
	private static ClientLevel mundo;
	static boolean acesa = true;

	private static boolean livre(BlockPos p) {
		var e = mundo.getBlockState(p);
		return e.isAir() || e.is(Blocks.LIGHT) && POSTAS.containsKey(p) || e.is(Blocks.WATER) && e.getFluidState().isSource();
	}

	static boolean tem(Minecraft mc) {
		return mc.player != null && mc.player.getMainHandItem().is(Coisas.LANTERNA);
	}

	/** acesa de verdade: ligada, na mao, sem falhar */
	static boolean ilumina(Minecraft mc) {
		if (!acesa || !tem(mc))
			return false;
		int t = mc.player.tickCount;
		if (Tela.pilha <= 0)                                                                    // sem pilha, so uns restos de luz: ninguem fica preso no escuro
			return Math.floorMod(t, 60) < 34 && Math.floorMod(t / 3, 5) != 0;
		return !(Tela.pilha < 15 && Math.floorMod(t, 90) < 6) && !(Sons.perto() < 9 && Math.floorMod(t / 3, 7) == 0);
	}

	private static void acender(BlockPos p, int luz) {
		mundo.setBlock(p, Blocks.LIGHT.defaultBlockState().setValue(LightBlock.LEVEL, luz).setValue(LightBlock.WATERLOGGED, !mundo.getFluidState(p).isEmpty()), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
	}

	static void tique(Minecraft mc) {
		if (mc.level != mundo) {
			POSTAS.clear();
			mundo = mc.level;
		}
		if (mundo == null || mc.player == null || mc.player.tickCount % 2 != 0)
			return;
		Map<BlockPos, Integer> quer = new HashMap<>();
		if (ilumina(mc) && !Tela.escura()) {
			Vec3 de = mc.player.getEyePosition(), d = mc.player.getViewVector(1);
			double bate = mundo.clip(new ClipContext(de, de.add(d.scale(22)), ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, mc.player)).getLocation().distanceTo(de);
			int menos = Tela.pilha <= 0 ? 7 : Tela.pilha < 25 ? 2 : 0;
			for (double[] f : FACHO) {
				boolean fim = f[0] >= bate - 0.6;
				double o = fim ? Math.max(0.3, bate - 0.6) : f[0];
				BlockPos p = BlockPos.containing(de.add(d.scale(o)));
				while (fim && o > 0.6 && !livre(p))
					p = BlockPos.containing(de.add(d.scale(o -= 0.3)));
				if (livre(p))
					quer.merge(p, (fim ? 14 : (int) f[1]) - menos, Math::max);
				if (fim)
					break;
			}
		}
		for (var e : mundo.entitiesForRendering())
			if (e instanceof Onibus o && o.distanceTo(mc.player) < 60) {
				float d = Desenhos.dentro(o, o.tickCount);
				double z = Math.round(o.getZ() / 3) * 3;                                          // andando, de tres em tres blocos
				int s = o.getYRot() == 0 ? 1 : -1;
				if (o.farol())
					for (int[] f : new int[][] { { 7, 12 }, { 11, 14 }, { 16, 14 }, { 22, 13 } })
						por(quer, new BlockPos(Mth.floor(o.getX()), chao(), (int) z + s * f[0]), f[1]);
				if (d > 0.3F && o.vel() < 0.05F)
					for (int k : new int[] { -3, 1, 4 })
						for (int l = -1; l <= 1; l += 2)
							por(quer, new BlockPos(Mth.floor(o.getX() + l * 2.3), chao() + 1, Mth.floor(o.getZ() + k)), k == -3 && o.porta() && l > 0 ? 13 : 10);
			}
		POSTAS.entrySet().removeIf(a -> {
			if (quer.containsKey(a.getKey()))
				return false;
			var b = mundo.getBlockState(a.getKey());
			if (b.is(Blocks.LIGHT))
				mundo.setBlock(a.getKey(), (b.getValue(LightBlock.WATERLOGGED) ? Blocks.WATER : Blocks.AIR).defaultBlockState(), Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
			return true;
		});
		quer.forEach((p, luz) -> {
			if (!livre(p))                                                                          // surgiu uma coisa ali (papel, chave, placa): a luz nunca passa por cima dela
				POSTAS.remove(p);
			else if (!luz.equals(POSTAS.put(p, luz)) || !mundo.getBlockState(p).is(Blocks.LIGHT))
				acender(p, luz);
		});
	}

	private static int chao() {
		return setealem.Cidade.G;
	}

	private static void por(Map<BlockPos, Integer> quer, BlockPos p, int luz) {
		if (livre(p))
			quer.merge(p, luz, Math::max);
	}
}
