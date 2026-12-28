package setealem.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import setealem.Onibus;
import setealem.Vulto;

/** Como o onibus e quem mora em Sete Alem aparecem. */
class Desenhos {
	static final int CLARO = LightTexture.FULL_BRIGHT;

	/** a luz de dentro do onibus agora, de 0 a 1 */
	static float dentro(Onibus o, float t) {
		return switch (o.luz()) {
			case Onibus.APAGADA -> 0;
			case Onibus.PISCA -> Mth.sin(t * 1.9F) + Mth.sin(t * 3.3F) > 0.2F ? 0.9F : 0.05F;
			case Onibus.ACESA -> Math.floorMod((int) t, 173) < 3 ? 0.35F : 0.94F + 0.06F * Mth.sin(t * 2.7F);
			default -> 1;
		};
	}

	private static int tinta(float r, float g, float b) {
		return 0xFF000000 | (int) (Mth.clamp(r, 0, 1) * 255) << 16 | (int) (Mth.clamp(g, 0, 1) * 255) << 8 | (int) (Mth.clamp(b, 0, 1) * 255);
	}

	static class DoOnibus extends EntityRenderer<Onibus> {
		DoOnibus(EntityRendererProvider.Context c) {
			super(c);
			shadowRadius = 0;
		}

		@Override
		public ResourceLocation getTextureLocation(Onibus o) {
			return Modelo.de("onibus").pele;
		}

		@Override
		public void render(Onibus o, float yaw, float parte, PoseStack p, MultiBufferSource b, int luz) {
			Modelo m = Modelo.de(o.morto() ? "onibus_morto" : o.nome() ? "onibus_nome" : "onibus");
			float t = o.tickCount + parte, d = dentro(o, t);
			luz = LevelRenderer.getLightColor(o.level(), BlockPos.containing(o.getX() + 2, o.getY() + 2, o.getZ()));
			luz = Math.max(LightTexture.block(luz), LightTexture.block(LevelRenderer.getLightColor(o.level(), BlockPos.containing(o.getX() - 2, o.getY() + 2, o.getZ() + 4)))) << 4 | LightTexture.sky(luz) << 20;
			boolean quente = o.luz() == Onibus.QUENTE;
			int fora = luz, ld = LightTexture.pack(Math.max(LightTexture.block(luz) / 2, (int) (15 * d)), LightTexture.sky(luz) / 3);
			int cd = quente ? tinta(1, 0.9F, 0.72F) : tinta(0.86F + 0.02F * d, 0.98F, 0.88F);
			p.pushPose();
			p.mulPose(Axis.YP.rotationDegrees(180 - o.getYRot()));
			float vai = Math.min(1, o.vel() * 4);
			p.translate(0, (Mth.sin(t * 1.7F) * 0.006F + Mth.sin(t * 0.53F) * 0.01F) * vai + (o.luz() != 0 && vai == 0 ? Mth.sin(t * 2.6F) * 0.003F : 0), 0);
			m.descansa();
			float r = Mth.lerp(parte, o.rodaAntes, o.roda) * Mth.RAD_TO_DEG;
			for (String q : new String[] { "roda_fd", "roda_fe", "roda_td", "roda_te" })
				m.gira(q, -r % 360, 0, 0);
			float dirige = guia(t) * vai * 0.7071F;                                              // em volta do eixo inclinado da coluna
			m.gira("volante", 0, dirige, dirige);
			float a = Mth.lerp(parte, o.abreAntes, o.abre);
			a = a * a * (3 - 2 * a);
			m.mexe("porta_a", 0, 0, 0, 0.1F * Math.min(1, a * 4), 0, -0.78F * a);
			m.mexe("porta_b", 0, 0, 0, 0.1F * Math.min(1, a * 4), 0, 0.78F * a);
			int branco = -1;
			m.desenhar(p.last(), b, g -> switch (g) {
				case 1 -> new int[] { ld, cd };
				case 2 -> new int[] { o.farol() ? CLARO : fora, branco };
				case 3 -> new int[] { d > 0.3F ? CLARO : ld, quente ? cd : branco };
				case 4 -> new int[] { d > 0.02F || o.farol() ? CLARO : fora, branco };
				case 6 -> new int[] { o.farol() ? CLARO : fora, o.farol() && o.vel() < 0.02F ? branco : tinta(0.7F, 0.7F, 0.7F) };
				case 7 -> new int[] { d > 0.02F || o.farol() ? CLARO : fora, branco };
				default -> new int[] { fora, branco };
			}, 1);
			VertexConsumer v = b.getBuffer(RenderType.lightning());
			Matrix4f k = p.last().pose();
			if (o.farol())
				for (int l = -1; l <= 1; l += 2) {
					feixe(v, k, new Vector3f(l * 1.02F, 1.0F, -5.02F), new Vector3f(l * 1.7F, 0.25F, -21), 0.17F, 3.1F, 1, 0.93F, 0.72F, 0.13F);
					brilho(v, k, new Vector3f(l * 1.02F, 1.0F, -5.12F), 0.95F, 1, 0.93F, 0.75F, 0.5F, false);
					brilho(v, k, new Vector3f(l * 1.02F, 1.0F, -5.14F), 0.34F, 1, 0.98F, 0.9F, 0.8F, false);
					brilho(v, k, new Vector3f(l * 1.3F, 1.15F, 5.1F), 0.5F, 1, 0.08F, 0.04F, 0.55F, false);
				}
			if (d > 0.3F) {                                                                   // a luz que sai pelas janelas e pela porta
				float f = 0.05F * d, cr = quente ? 1 : 0.75F, cb = quente ? 0.6F : 0.85F;
				for (int l = -1; l <= 1; l += 2)
					for (float z = -2.9F; z < 4.2F; z += 1.42F)
						janela(v, k, l * 1.66F, z, l, f, cr, 1, cb);
				brilho(v, k, new Vector3f(0, 3.0F, -5.12F), 1.5F, 1, 0.75F, 0.35F, 0.16F * d, false);
			}
			p.popPose();
		}

		private static void janela(VertexConsumer v, Matrix4f m, float x, float z, int l, float f, float r, float g, float b) {
			float x2 = x + l * 2.6F;
			ponto(v, m, x, 2.7F, z - 0.55F, r, g, b, f);
			ponto(v, m, x, 2.7F, z + 0.55F, r, g, b, f);
			ponto(v, m, x2, 0.1F, z + 0.95F, r, g, b, 0);
			ponto(v, m, x2, 0.1F, z - 0.95F, r, g, b, 0);
			ponto(v, m, x2, 0.1F, z - 0.95F, r, g, b, 0);
			ponto(v, m, x2, 0.1F, z + 0.95F, r, g, b, 0);
			ponto(v, m, x, 2.7F, z + 0.55F, r, g, b, f);
			ponto(v, m, x, 2.7F, z - 0.55F, r, g, b, f);
		}
	}

	static void ponto(VertexConsumer v, Matrix4f m, float x, float y, float z, float r, float g, float b, float a) {
		v.addVertex(m, x, y, z).setColor(r, g, b, a);
	}

	/** cone de luz no ar, que se apaga na ponta */
	static void feixe(VertexConsumer v, Matrix4f m, Vector3f de, Vector3f ate, float r0, float r1, float r, float g, float b, float a) {
		Vector3f d = new Vector3f(ate).sub(de).normalize(), u = Math.abs(d.y) > 0.9F ? new Vector3f(1, 0, 0) : new Vector3f(0, 1, 0), l = new Vector3f(d).cross(u).normalize();
		u = new Vector3f(l).cross(d).normalize();
		int n = 14, camadas = 3;
		for (int c = 1; c <= camadas; c++) {
			float k = c / (float) camadas, f = a / camadas;
			for (int i = 0; i < n; i++) {
				float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n;
				float[][] q = { anel(de, l, u, a0, r0 * k), anel(de, l, u, a1, r0 * k), anel(ate, l, u, a1, r1 * k), anel(ate, l, u, a0, r1 * k) };
				for (int s = 0; s < 8; s++) {
					int e = s < 4 ? s : 7 - s;
					ponto(v, m, q[e][0], q[e][1], q[e][2], r, g, b, e < 2 ? f : 0);
				}
			}
		}
	}

	private static float[] anel(Vector3f c, Vector3f l, Vector3f u, float a, float r) {
		float x = Mth.cos(a) * r, y = Mth.sin(a) * r;
		return new float[] { c.x + l.x * x + u.x * y, c.y + l.y * x + u.y * y, c.z + l.z * x + u.z * y };
	}

	/** halo redondo virado para quem olha (camera) ou de frente para o eixo z do modelo */
	static void brilho(VertexConsumer v, Matrix4f m, Vector3f c, float raio, float r, float g, float b, float a, boolean camera) {
		Vector3f l = new Vector3f(1, 0, 0), u = new Vector3f(0, 1, 0);
		if (camera) {
			var q = net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().rotation();
			l.rotate(q);
			u.rotate(q);
		}
		int n = 16;
		for (int i = 0; i < n; i++) {
			float a0 = Mth.TWO_PI * i / n, a1 = Mth.TWO_PI * (i + 1) / n;
			for (int anel = 0; anel < 2; anel++) {                                             // miolo forte, borda que some
				float r0 = anel == 0 ? 0 : raio * 0.35F, r1 = anel == 0 ? raio * 0.35F : raio, f0 = anel == 0 ? a : a * 0.3F, f1 = anel == 0 ? a * 0.3F : 0;
				float[][] q = { anel(c, l, u, a0, r0), anel(c, l, u, a1, r0), anel(c, l, u, a1, r1), anel(c, l, u, a0, r1) };
				for (int s = 0; s < 8; s++) {
					int e = s < 4 ? s : 7 - s;
					ponto(v, m, q[e][0], q[e][1], q[e][2], r, g, b, e < 2 ? f0 : f1);
				}
			}
		}
	}

	/** quanto o volante esta virado, em graus */
	static float guia(float t) {
		return Mth.sin(t * 0.05F) * 7 + Mth.sin(t * 0.13F) * 3;
	}

	static class DoVulto extends EntityRenderer<Vulto> {
		private final Gente gente;

		DoVulto(EntityRendererProvider.Context c) {
			super(c);
			gente = new Gente(c);
			shadowRadius = 0.35F;
		}

		@Override
		public ResourceLocation getTextureLocation(Vulto o) {
			return Gente.de(o.quem()) ? Gente.pele(o.quem()) : Modelo.de(o.quem()).pele;
		}

		@Override
		public void render(Vulto o, float yaw, float parte, PoseStack p, MultiBufferSource b, int luz) {
			float t = o.tickCount + parte + o.getId() * 17, some = Mth.lerp(parte, o.someAntes, o.some);
			if (some >= 1)
				return;
			if (Gente.de(o.quem())) {
				gente.desenhar(o, parte, p, b, luz, some);
				return;
			}
			Modelo m = Modelo.de(o.quem());
			p.pushPose();
			boolean bordo = o.getVehicle() instanceof Onibus;
			if (o.getVehicle() instanceof Onibus q) {
				float d = dentro(q, q.tickCount + parte);
				luz = LightTexture.pack(Math.max(LightTexture.block(luz) / 2, (int) (14 * d)), LightTexture.sky(luz) / 3);
			}
			p.mulPose(Axis.YP.rotationDegrees(180 - (bordo ? o.getVehicle().getYRot() : o.getViewYRot(parte))));
			float[] j = new float[10];
			for (int i = 0; i < 10; i++)
				j[i] = Mth.lerp(parte, o.jeitoAntes[i], o.jeito[i]);
			if (bordo || j[Vulto.SENTADO] > 0) {                                                   // o quadril encosta no assento: nem dentro dele, nem no ar
				float quadril = m.onde("perna_d").y;
				p.translate(0, ((bordo ? 0.90F : 0.45F) + 0.085F * quadril / 0.91F - quadril) * (bordo ? 1 : j[Vulto.SENTADO]), 0);
				double fila = Onibus.LUGARES[Math.min(o.lugar(), Onibus.LUGARES.length - 1)][1];
				debruca = fila > 3 ? 30 : 21 + 9 * (float) ((2.14 - fila) / 1.15);                       // os do fundo se debrucam mais: nenhum rosto tapa o outro
				lado = bordo && Onibus.LUGARES[Math.min(o.lugar(), Onibus.LUGARES.length - 1)][0] > 0 ? 1 : -1;
				balanco = o.getVehicle() instanceof Onibus q ? Math.min(1, q.vel() * 4) : 0;
			}
			posar(m, o.quem(), j, Mth.lerp(parte, o.passoAntes, o.passo), t, Mth.rotLerp(parte, o.cabecaYAntes, o.cabecaY), Mth.lerp(parte, o.cabecaXAntes, o.cabecaX), bordo);
			boolean vidro = Tela.etapa().equals("vidro");                                       // colados no vidro do posto: a luz de dentro bate no rosto
			int l = vidro ? CLARO : luz;
			Modelo.cima = vidro ? 1.4F : 0.5F;
			m.desenhar(p.last(), b, g -> new int[] { g == 1 ? CLARO : l, -1 }, 1 - some);
			Modelo.cima = 0;
			p.popPose();
		}
	}

	/** de que lado do corredor esta quem vai sentado, e quanto o onibus balanca */
	private static float lado = -1, balanco;

	/** as duas maos no mesmo gesto: braco, antebraco e mao da direita; a esquerda e o espelho */
	private static void bracos(Modelo m, float f, float... a) {
		String[] o = { "braco", "ante", "mao" };
		for (int i = 0; i < 3; i++) {
			m.gira(o[i] + "_d", a[i * 3] * f, a[i * 3 + 1] * f, a[i * 3 + 2] * f);
			m.gira(o[i] + "_e", a[i * 3] * f, -a[i * 3 + 1] * f, -a[i * 3 + 2] * f);
		}
	}

	/**
	 * andar e correr de verdade: o pe que esta no chao fica parado no chao enquanto o corpo passa por cima dele, o outro sobe, dobra o joelho e vai buscar o proximo passo.
	 * As pernas saem da conta de onde o pe tem de estar (duas barras: coxa e canela).
	 */
	private static void passada(Modelo m, float passo, float c, float corre, boolean alto, float t) {
		float coxa = m.onde("perna_d").y - m.onde("canela_d").y, canela = m.onde("canela_d").y, alt = coxa + canela;
		float ciclo = alt * Mth.lerp(corre, 1.3F, 1.86F), chao = Mth.lerp(corre, 0.58F, 0.42F), meio = ciclo * chao / 2, sobe = alt * Mth.lerp(corre, 0.09F, 0.34F);
		float f = Mth.frac(passo / ciclo), quique = Mth.cos((f - chao / 2) * 4 * Mth.PI) * alt * Mth.lerp(corre, 0.012F, 0.05F);
		float desce = alt * Mth.lerp(corre, 0.05F, 0.12F) + quique;                                  // o corpo afunda quando o pe apoia e sobe no salto
		m.mexe("quadril", 0, 0, 0, 0, -desce * c, 0);
		for (int l = 0; l < 2; l++) {
			float q = Mth.frac(f + l * 0.5F), frente, cima = 0;
			if (q < chao)
				frente = meio - 2 * meio * q / chao;
			else {
				float v = (q - chao) / (1 - chao);
				frente = -meio * Mth.cos(v * Mth.PI) + Mth.sin(v * Mth.PI) * meio * 0.25F * corre;
				cima = Mth.sin(Mth.PI * (float) Math.pow(v, 0.8)) * sobe;
			}
			float h = alt - desce - cima, d = Mth.clamp((float) Math.hypot(frente, h), 0.3F * alt, 0.999F * alt);
			float a = (float) Math.atan2(frente, h), k = (float) Math.acos(Mth.clamp((coxa * coxa + d * d - canela * canela) / (2 * coxa * d), -1, 1));
			float joelho = Mth.PI - (float) Math.acos(Mth.clamp((coxa * coxa + canela * canela - d * d) / (2 * coxa * canela), -1, 1));
			String o = l == 0 ? "_d" : "_e";
			m.gira("perna" + o, (a + k) * Mth.RAD_TO_DEG * c, 0, 0);
			m.gira("canela" + o, -joelho * Mth.RAD_TO_DEG * c, 0, 0);
		}
		float s = Mth.cos((f - 0.02F) * 2 * Mth.PI);                                                // 1 = a perna direita na frente: o braco esquerdo vai junto
		float lado = l(corre, 7, 15), vai = l(corre, 22, 52);
		m.gira("tronco", (-3 - 27 * corre + Mth.cos(f * 4 * Mth.PI) * 4 * corre) * c, -s * lado * c, Mth.sin(f * 2 * Mth.PI) * l(corre, 1.5F, 5) * c);
		m.gira("cabeca", (2 + 25 * corre) * c, s * lado * 0.9F * c, -Mth.sin(f * 2 * Mth.PI) * 4 * corre * c);
		for (int i = 0; i < 2; i++) {                                                             // bracos compridos: buscam a frente abertos, puxam para tras dobrados
			String o = i == 0 ? "_d" : "_e";
			float b = i == 0 ? -s : s, fora = i == 0 ? 1 : -1;
			m.gira("braco" + o, (b * vai + (alto ? 44 : 14) * corre) * c, 0, fora * (4 + (alto ? 5 : 6) * corre) * c);
			m.gira("ante" + o, (l(corre, 12, alto ? 34 : 72) - b * l(corre, 6, alto ? 26 : 12)) * c, 0, 0);
			m.gira("mao" + o, (alto ? 18 - b * 34 : 0) * corre * c, 0, 0);
		}
	}

	private static float l(float q, float a, float b) {
		return a + (b - a) * q;
	}

	private static float debruca = 30;

	/** junta as poses (cada uma com a sua forca) nos ossos */
	static void posar(Modelo m, String quem, float[] j, float passo, float t, float cy, float cx, boolean bordo) {
		m.descansa();
		boolean alto = quem.equals("observador");
		float sentado = Math.max(j[Vulto.SENTADO], j[Vulto.DIRIGE]), encara = j[Vulto.ENCARA], aberto = j[Vulto.ABERTO] + j[Vulto.CORRE] * (alto ? 1 : 0);
		if (bordo)
			sentado = 1;
		float respira = Mth.sin(t * 0.07F);
		m.gira("tronco", respira * 0.8F, 0, Mth.sin(t * 0.031F) * 0.8F);
		float solto = 1 - sentado;
		m.gira("braco_d", (respira * 1.5F - 2) * solto, 0, -3 * solto);
		m.gira("braco_e", (-respira * 1.5F - 2) * solto, 0, 3 * solto);
		m.gira("ante_d", 13 * solto, 0, 0);
		m.gira("ante_e", 11 * solto, 0, 0);
		m.gira("mao_d", 5 * solto, 0, 0);
		m.gira("mao_e", 5 * solto, 0, 0);
		if (sentado > 0) {                                                                     // sentado de verdade: costas largadas, maos descansando nas pernas
			int um = quem.charAt(quem.length() - 1);
			float g = Mth.sin(t * 0.21F + um) * balanco + Mth.sin(t * 0.083F + um * 2) * balanco * 1.6F, junta = um % 2 == 0 ? 1 : 0;
			boolean dirige = j[Vulto.DIRIGE] > 0.5F;
			for (String l : new String[] { "_d", "_e" }) {
				float abre = (l.equals("_d") ? -1 : 1) * (dirige ? 6 : junta > 0 ? 1 : 5);
				m.gira("perna" + l, 88 * sentado, 0, abre * sentado);
				m.gira("canela" + l, (-84 + (quem.endsWith("_d") || quem.endsWith("_g") ? Mth.sin(t * 0.11F + (l.equals("_d") ? 0 : 2.2F)) * 9 : 0)) * sentado, 0, 0);
			}
			m.gira("tronco", (dirige ? -4 : -3 - um % 3 * 2) * sentado, 0, (g * 0.9F + (dirige ? 0 : (um % 3 - 1) * 2)) * sentado);
			m.gira("cabeca", (dirige ? 2 : -5 - um % 4 * 2 + Mth.sin(t * 0.17F + um) * balanco) * sentado, dirige ? 0 : Mth.sin(t * 0.011F + um * 3) * 14 * (1 - encara) * sentado, (g + (um % 5 - 2) * 2) * sentado);
			if (dirige) {
				float v = guia(t) * balanco;
				bracos(m, sentado, 40, 35, 37, 42, 38, 32, 23, 4, 14);
				m.gira("braco_d", v * 0.8F, 0, 0);
				m.gira("braco_e", -v * 0.8F, 0, 0);
			} else if (junta > 0)
				bracos(m, sentado, -15 + respira, 59, 2, 20, 72, 93, 3, -2, 0);
			else
				bracos(m, sentado, -6 + respira, 50, 1, 15, 58, 83, -5, -1, 3);
			if (bordo && encara > 0) {                                                            // debruca no corredor e torce o pescoco para tras
				m.gira("tronco", -debruca * encara, 75 * lado * encara, 0);
				m.gira("cabeca", 0.47F * debruca * encara, -75 * lado * encara, 0);
			}
		}
		float anda = Math.max(j[Vulto.ANDA], j[Vulto.CORRE]);
		if (sentado == 0 && passo != 0 && anda > 0)
			passada(m, passo, anda, j[Vulto.CORRE], alto, t);
		if (j[Vulto.RASTEJA] > 0) {
			float c = j[Vulto.RASTEJA], s = Mth.sin(t * 0.16F);
			m.mexe("quadril", -78 * c, 0, s * 5, 0, -0.72F * c, 0);
			m.gira("cabeca", 62 * c, 0, s * 7);
			m.gira("braco_d", (138 + s * 34) * c, 0, 18 * c);
			m.gira("braco_e", (138 - s * 34) * c, 0, -18 * c);
			m.gira("ante_d", (18 - s * 16) * c, 0, 0);
			m.gira("ante_e", (18 + s * 16) * c, 0, 0);
			m.gira("perna_d", (-6 + s * 10) * c, 0, -9 * c);
			m.gira("perna_e", (-6 - s * 10) * c, 0, 9 * c);
		}
		if (aberto > 0) {                                                                      // o rosto se abre no meio
			float k = Math.min(1, aberto) * (66 + Mth.sin(t * 0.9F) * 7);
			m.gira("face_d", 0, -k, 0);
			m.gira("face_e", 0, k, 0);
			m.gira("queixo", -34 * Math.min(1, aberto), 0, 0);
			m.gira("cabeca", 0, 0, Mth.sin(t * 1.7F) * 4);
		}
		if (encara > 0) {
			m.gira("cabeca", 8 * encara, 0, 9 * encara);
			m.gira("queixo", -12 * encara, 0, 0);
		}
		if (j[Vulto.CABISBAIXO] > 0) {
			m.gira("cabeca", -34 * j[Vulto.CABISBAIXO], 0, 0);
			m.gira("tronco", -7 * j[Vulto.CABISBAIXO], 0, 0);
		}
		if (j[Vulto.ACENA] > 0) {
			m.gira("braco_d", 0, 0, 150 * j[Vulto.ACENA]);
			m.gira("ante_d", 0, 0, (14 + Mth.sin(t * 0.32F) * 24) * j[Vulto.ACENA]);
		}
		m.gira("cabeca", -cx * 0.8F, -cy, 0);
		if (alto && Math.floorMod((int) t, 97) < 5)                                             // o tique: um estalo de cabeca
			m.gira("cabeca", 0, 0, 24);
	}
}
