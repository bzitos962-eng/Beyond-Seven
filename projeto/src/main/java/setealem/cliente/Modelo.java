package setealem.cliente;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.zip.GZIPInputStream;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import setealem.SeteAlem;

/**
 * Modelo com ossos. Dois tipos: .modelo (ferramentas/base.py: caixas pintadas, cada face de um osso; o onibus) e
 * .pele (ferramentas/gerar_criaturas.py: escultura lisa, cada ponto preso a dois ossos, em dois tamanhos; as criaturas).
 */
class Modelo {
	private static final Map<String, Modelo> TODOS = new HashMap<>();
	/** pintura de um grupo: luz e cor; null = nao desenha */
	interface Pintura {
		int[] de(int grupo);
	}

	private final Map<String, Integer> nomes = new HashMap<>();
	private final int[] pai;
	final Vector3f[] pivo;
	private final Matrix4f[] agora;
	private byte[] osso, grupo;
	private float[] normal, pontos;
	private final boolean vidros;
	/** a escultura: [tamanho][12 numeros por ponto: lugar, normal, uv, peso, osso, outro osso, grupo] e os triangulos */
	private float[][] barro;
	private int[][] cantos;
	private float[] pronto;
	final ResourceLocation pele;

	static Modelo de(String nome) {
		return TODOS.computeIfAbsent(nome, Modelo::new);
	}

	private Modelo(String nome) {
		var arquivos = Minecraft.getInstance().getResourceManager();
		boolean liso = arquivos.getResource(SeteAlem.id("modelos/" + nome + ".pele")).isPresent();
		pele = liso ? Pele.de(nome) : SeteAlem.id("textures/entity/" + nome + ".png");
		try (var e = new DataInputStream(new BufferedInputStream(new GZIPInputStream(arquivos.open(SeteAlem.id("modelos/" + nome + (liso ? ".pele" : ".modelo")))), 1 << 16))) {
			int n = e.readInt();
			pai = new int[n];
			pivo = new Vector3f[n];
			agora = new Matrix4f[n];
			for (int i = 0; i < n; i++) {
				nomes.put(e.readUTF(), i);
				pai[i] = e.readInt();
				pivo[i] = new Vector3f(e.readFloat(), e.readFloat(), e.readFloat());
				agora[i] = new Matrix4f();
			}
			if (liso) {
				barro = new float[2][];
				cantos = new int[2][];
				for (int l = 0; l < 2; l++) {
					int nv = e.readInt(), ni = e.readInt();
					var b = java.nio.ByteBuffer.wrap(e.readNBytes(nv * 48));
					b.asFloatBuffer().get(barro[l] = new float[nv * 12]);
					b = java.nio.ByteBuffer.wrap(e.readNBytes(ni * 4));
					b.asIntBuffer().get(cantos[l] = new int[ni]);
				}
				pronto = new float[barro[0].length / 2];
				vidros = false;
				return;
			}
			int q = e.readInt();
			osso = new byte[q];
			grupo = new byte[q];
			normal = new float[q * 3];
			pontos = new float[q * 20];
			for (int i = 0; i < q; i++) {
				osso[i] = e.readByte();
				grupo[i] = e.readByte();
				for (int k = 0; k < 3; k++)
					normal[i * 3 + k] = e.readFloat();
				for (int k = 0; k < 20; k++)
					pontos[i * 20 + k] = e.readFloat();
			}
		} catch (IOException x) {
			throw new RuntimeException("modelo " + nome, x);
		}
		vidros = temVidro();
	}

	/** no susto a luz vem de frente */
	static boolean frente;
	/** quanto a pele pega da luz do ceu, mesmo de lado */
	static float cima;
	private final Map<Integer, float[]> giros = new HashMap<>();

	void descansa() {
		giros.clear();
	}

	/** gira o osso (graus): x levanta para a frente, y vira para a esquerda dele, z inclina; e desloca */
	void gira(String o, float x, float y, float z) {
		mexe(o, x, y, z, 0, 0, 0);
	}

	void mexe(String o, float x, float y, float z, float dx, float dy, float dz) {
		Integer i = nomes.get(o);
		if (i != null) {
			float[] g = giros.computeIfAbsent(i, k -> new float[6]);
			float[] s = { x, y, z, dx, dy, dz };
			for (int k = 0; k < 6; k++)
				g[k] += s[k];
		}
	}

	boolean tem(String o) {
		return nomes.containsKey(o);
	}

	Vector3f onde(String o) {
		return pivo[nomes.get(o)];
	}

	void desenhar(PoseStack.Pose p, MultiBufferSource b, Pintura t, float forca) {
		for (int i = 0; i < agora.length; i++) {
			agora[i].set(pai[i] < 0 ? p.pose() : agora[pai[i]]);
			float[] g = giros.get(i);
			if (g != null)
				agora[i].translate(g[3], g[4], g[5]).translate(pivo[i]).rotateY((float) Math.toRadians(g[1])).rotateX((float) Math.toRadians(g[0])).rotateZ((float) Math.toRadians(g[2])).translate(-pivo[i].x, -pivo[i].y, -pivo[i].z);
		}
		if (barro != null) {
			desenharBarro(b, t, forca);
			return;
		}
		int[][] pint = new int[8][];
		for (int i = 0; i < 8; i++)
			pint[i] = t.de(i);
		for (int passada = 0; passada < 2; passada++) {                                         // o vidro por ultimo
			boolean vidro = passada == 1;
			VertexConsumer v = b.getBuffer(vidro || forca < 1 ? RenderType.entityTranslucent(pele) : RenderType.entityCutoutNoCull(pele));
			Vector3f q = new Vector3f();
			for (int i = 0; i < osso.length; i++) {
				if (grupo[i] == 5 != vidro || pint[grupo[i]] == null)
					continue;
				int luz = pint[grupo[i]][0], cor = pint[grupo[i]][1];
				if (forca < 1)
					cor = cor & 0xFFFFFF | (int) ((cor >>> 24) * forca) << 24;
				Matrix4f m = agora[osso[i]];
				q.set(normal[i * 3], normal[i * 3 + 1], normal[i * 3 + 2]);
				m.transformDirection(q).normalize();
				if (frente)
					q.add(0, -1, -0.6F).normalize();
				if (grupo[i] == 1)                                                              // dentro do onibus a luz vem do teto todo, nao de um lado so
					q.add(0, 1.3F, 0).normalize();
				float nx = q.x, ny = q.y, nz = q.z;
				for (int k = i * 20; k < i * 20 + 20; k += 5) {
					q.set(pontos[k], pontos[k + 1], pontos[k + 2]);
					m.transformPosition(q);
					v.addVertex(q.x, q.y, q.z, cor, pontos[k + 3], pontos[k + 4], OverlayTexture.NO_OVERLAY, luz, nx, ny, nz);
				}
			}
			if (!vidros)
				break;
		}
	}

	/** de longe basta a escultura menor */
	private void desenharBarro(MultiBufferSource b, Pintura t, float forca) {
		Matrix4f r = agora[0];
		int l = r.m30() * r.m30() + r.m31() * r.m31() + r.m32() * r.m32() > 36 && !frente ? 1 : 0;
		float[] v = barro[l], q = pronto;
		int n = v.length / 12;
		for (int i = 0, a = 0, o = 0; i < n; i++, a += 12, o += 6) {
			float x = v[a], y = v[a + 1], z = v[a + 2], nx = v[a + 3], ny = v[a + 4], nz = v[a + 5], w = v[a + 8], u = 1 - w;
			Matrix4f m = agora[(int) v[a + 9]], k = agora[(int) v[a + 10]];
			float X = m.m00() * x + m.m10() * y + m.m20() * z + m.m30(), Y = m.m01() * x + m.m11() * y + m.m21() * z + m.m31(), Z = m.m02() * x + m.m12() * y + m.m22() * z + m.m32();
			float A = m.m00() * nx + m.m10() * ny + m.m20() * nz, B = m.m01() * nx + m.m11() * ny + m.m21() * nz, C = m.m02() * nx + m.m12() * ny + m.m22() * nz;
			if (w > 0.001F && m != k) {
				X = X * u + w * (k.m00() * x + k.m10() * y + k.m20() * z + k.m30());
				Y = Y * u + w * (k.m01() * x + k.m11() * y + k.m21() * z + k.m31());
				Z = Z * u + w * (k.m02() * x + k.m12() * y + k.m22() * z + k.m32());
				A = A * u + w * (k.m00() * nx + k.m10() * ny + k.m20() * nz);
				B = B * u + w * (k.m01() * nx + k.m11() * ny + k.m21() * nz);
				C = C * u + w * (k.m02() * nx + k.m12() * ny + k.m22() * nz);
			}
			B += cima;
			if (frente) {
				B -= 0.8F;
				C -= 0.5F;
			}
			float c = 1 / Math.max(1e-4F, (float) Math.sqrt(A * A + B * B + C * C));
			q[o] = X;
			q[o + 1] = Y;
			q[o + 2] = Z;
			q[o + 3] = A * c;
			q[o + 4] = B * c;
			q[o + 5] = C * c;
		}
		int[] p0 = t.de(0), p1 = t.de(1);
		int c0 = p0[1], c1 = p1[1];
		if (forca < 1) {
			c0 = c0 & 0xFFFFFF | (int) ((c0 >>> 24) * forca) << 24;
			c1 = c1 & 0xFFFFFF | (int) ((c1 >>> 24) * forca) << 24;
		}
		VertexConsumer s = b.getBuffer(Pele.tinta(pele, forca < 1));
		for (int i : cantos[l]) {
			int o = i * 6, a = i * 12;
			boolean olho = v[a + 11] > 0;
			s.addVertex(q[o], q[o + 1], q[o + 2], olho ? c1 : c0, v[a + 6], v[a + 7], OverlayTexture.NO_OVERLAY, olho ? p1[0] : p0[0], q[o + 3], q[o + 4], q[o + 5]);
		}
	}

	private boolean temVidro() {
		for (byte g : grupo)
			if (g == 5)
				return true;
		return false;
	}
}
