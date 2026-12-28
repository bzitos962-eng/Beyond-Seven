package setealem;

import java.util.ArrayDeque;
import java.util.Arrays;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.phys.Vec3;

/** Por onde da para chegar ate quem joga. Quem persegue anda por aqui: contorna parede, cerca e tronco, e nunca passa por dentro. */
class Caminho {
	private static final int R = 46, L = R * 2 + 1;
	private static final int[] DIST = new int[L * L];
	private static int cx, cz, y, quando = -999;
	private static Level mundo;

	private static boolean passa(Level m, BlockPos p) {
		var s = m.getBlockState(p);
		return s.getBlock() instanceof LeavesBlock || s.getCollisionShape(m, p).isEmpty();
	}

	/** cabe alguem em pe neste bloco, com chao embaixo */
	static boolean cabe(Level m, int x, int y, int z) {
		BlockPos p = new BlockPos(x, y, z);
		return passa(m, p) && passa(m, p.above()) && !passa(m, p.below()) && m.getFluidState(p).isEmpty();
	}

	private static int d(int x, int z) {
		int a = x - cx + R, b = z - cz + R;
		return a < 0 || b < 0 || a >= L || b >= L ? -1 : DIST[a * L + b];
	}

	private static void medir(ServerPlayer j) {
		int agora = j.server.getTickCount();
		if (mundo == j.level() && agora - quando < (j.onGround() ? 8 : 40) && agora >= quando && Math.abs(j.getX() - cx) < 20 && Math.abs(j.getZ() - cz) < 20)
			return;
		mundo = j.level();
		quando = agora;
		cx = j.getBlockX();
		cz = j.getBlockZ();
		y = Mth.floor(j.getY() + 0.1);
		Arrays.fill(DIST, -1);
		ArrayDeque<int[]> fila = new ArrayDeque<>();
		for (int raio = 0; raio < 3 && fila.isEmpty(); raio++)
			for (int a = -raio; a <= raio; a++)
				for (int b = -raio; b <= raio; b++)
					if (fila.isEmpty() && cabe(mundo, cx + a, y, cz + b)) {
						DIST[(a + R) * L + b + R] = 0;
						fila.add(new int[] { cx + a, cz + b });
					}
		while (!fila.isEmpty()) {
			int[] q = fila.poll();
			int n = d(q[0], q[1]);
			for (int[] v : new int[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }) {
				int a = q[0] + v[0] - cx + R, b = q[1] + v[1] - cz + R;
				if (a < 0 || b < 0 || a >= L || b >= L || DIST[a * L + b] != -1)
					continue;
				DIST[a * L + b] = cabe(mundo, q[0] + v[0], y, q[1] + v[1]) ? n + 1 : -2;
				if (DIST[a * L + b] > 0)
					fila.add(new int[] { q[0] + v[0], q[1] + v[1] });
			}
		}
	}

	/** em linha reta, com folga para os ombros, da para ir de um ponto ao outro? */
	private static boolean reto(double x0, double z0, double x1, double z1) {
		double dx = x1 - x0, dz = z1 - z0, l = Math.hypot(dx, dz);
		int n = Math.max(1, (int) Math.ceil(l / 0.3));
		for (int i = 1; i <= n; i++)
			for (int k = -1; k <= 1; k++) {
				double x = x0 + dx * i / n - (l < 1E-4 ? 0 : dz / l * 0.34 * k), z = z0 + dz * i / n + (l < 1E-4 ? 0 : dx / l * 0.34 * k);
				if (d(Mth.floor(x), Mth.floor(z)) < 0)
					return false;
			}
		return true;
	}

	/** um passo na direcao de quem joga. Falso se nao ha por onde ir */
	static boolean andar(Vulto v, ServerPlayer j, double quanto) {
		medir(j);
		double antes = v.getX(), antesZ = v.getZ();
		boolean foi = false;
		for (double falta = quanto; falta > 1E-3; falta -= 0.5) {
			int x = v.getBlockX(), z = v.getBlockZ();
			if (d(x, z) < 0) {                                                                      // ficou num canto sem saida: volta ao bloco livre mais perto
				int[] m = null;
				for (int a = -3; a <= 3; a++)
					for (int b = -3; b <= 3; b++)
						if (d(x + a, z + b) >= 0 && (m == null || a * a + b * b < m[0] * m[0] + m[1] * m[1]))
							m = new int[] { a, b };
				if (m == null)
					return foi;
				x += m[0];
				z += m[1];
				v.setPos(x + 0.5, v.getY(), z + 0.5);
				foi = true;
			}
			double px = x + 0.5, pz = z + 0.5;
			if (reto(v.getX(), v.getZ(), j.getX(), j.getZ())) {
				px = j.getX();
				pz = j.getZ();
			} else
				for (int k = 0, a = x, b = z; k < 9; k++) {                                          // segue o caminho e corta as curvas ate onde da para ir reto
					int melhor = d(a, b), na = a, nb = b;
					for (int[] w : new int[][] { { 1, 0 }, { -1, 0 }, { 0, 1 }, { 0, -1 } }) {
						int q = d(a + w[0], b + w[1]);
						if (q >= 0 && q < melhor) {
							melhor = q;
							na = a + w[0];
							nb = b + w[1];
						}
					}
					if (na == a && nb == b)
						break;
					a = na;
					b = nb;
					if (k > 0 && !reto(v.getX(), v.getZ(), a + 0.5, b + 0.5))
						break;
					px = a + 0.5;
					pz = b + 0.5;
				}
			double dx = px - v.getX(), dz = pz - v.getZ(), l = Math.hypot(dx, dz), p = Math.min(Math.min(0.5, falta), l);
			if (l < 1E-3)
				break;
			v.setPos(v.getX() + dx / l * p, v.getY(), v.getZ() + dz / l * p);
			foi = true;
		}
		if (Math.hypot(v.getX() - antes, v.getZ() - antesZ) > 0.01) {
			float quer = (float) Math.toDegrees(Math.atan2(v.getZ() - antesZ, v.getX() - antes)) - 90;
			v.setYRot(v.getYRot() + Mth.clamp(Mth.wrapDegrees(quer - v.getYRot()), -22, 22));
		}
		return foi;
	}

	/** um lugar de onde se chega a pe ate quem joga, o mais perto possivel de tantos blocos e tantos graus (0 = na frente, 180 = nas costas). Nulo se nao ha */
	static Vec3 lugar(ServerPlayer j, double longe, double graus) {
		medir(j);
		double a = Math.toRadians(j.getYRot() + graus), qx = j.getX() - Math.sin(a) * longe, qz = j.getZ() + Math.cos(a) * longe, menor = 1E9;
		Vec3 v = null;
		for (int x = cx - R; x <= cx + R; x++)
			for (int z = cz - R; z <= cz + R; z++) {
				int n = d(x, z);
				if (n < 0 || n > longe * 2.2 + 4)
					continue;
				double aqui = Math.hypot(x + 0.5 - j.getX(), z + 0.5 - j.getZ());
				if (aqui < longe * 0.6)
					continue;
				double nota = Math.hypot(x + 0.5 - qx, z + 0.5 - qz) + Math.abs(aqui - longe) * 0.5;
				if (nota < menor) {
					menor = nota;
					v = new Vec3(x + 0.5, y, z + 0.5);
				}
			}
		return v;
	}

	/** ha espaco em volta, ate a altura pedida, para um corpo grande aparecer inteiro? */
	static boolean folga(Level m, Vec3 v, int alto) {
		for (int x = -1; x <= 1; x++)
			for (int z = -1; z <= 1; z++)
				for (int k = 0; k < alto; k++)
					if (!passa(m, BlockPos.containing(v.x + x, v.y + k, v.z + z)))
						return false;
		return true;
	}
}
