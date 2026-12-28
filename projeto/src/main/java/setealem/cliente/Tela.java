package setealem.cliente;

import java.util.ArrayDeque;
import java.util.List;

import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import org.lwjgl.glfw.GLFW;
import setealem.Cidade;
import setealem.Historia;
import setealem.Onibus;
import setealem.Rede;
import setealem.SeteAlem;

/** Tudo o que aparece por cima do mundo: objetivo, falas, o que da para fazer, tela escura, titulo do capitulo e avisos do celular. */
public class Tela {
	static final KeyMapping LANTERNA = new KeyMapping("key.setealem.lanterna", GLFW.GLFW_KEY_G, "itemGroup.setealem"), CAMERA = new KeyMapping("key.setealem.camera", GLFW.GLFW_KEY_R, "itemGroup.setealem");
	private static Rede.Estado estado;
	private static int desde, tempo;
	private static final ArrayDeque<String> FALAS = new ArrayDeque<>();
	private static String fala;
	private static int falou;
	private static boolean apareceu;
	/** a tela escura: escurece ate SOME, fica, e clareia a partir de VOLTA (tiques desde o comeco) */
	private static int escuro = -1, some, volta, clareia;
	private static int titulo = -1, tituloT, avisoT = 1000, achouT = 1000, achou, controles = 1000;
	private static String aviso = "";
	// o que o servidor conta
	static int pilha = 100, fotos, mensagens, finais;
	static boolean temLanterna;
	static List<String> docs = List.of();
	/** mensagem que ainda nao foi vista */
	static int novas;

	static void zerar() {
		estado = null;
		escuro = -1;
		FALAS.clear();
		fala = null;
		titulo = -1;
		novas = 0;
		Sons.zerar();
		Ceu.zerar();
	}

	static void estado(Rede.Estado e) {
		if (estado == null || estado.total() < 0 || !estado.etapa().equals(e.etapa()))
			apareceu = false;
		estado = e;
	}

	static void aviso(String o) {
		Minecraft mc = Minecraft.getInstance();
		String oque = o.substring(o.indexOf(':') + 1);
		switch (o.substring(0, Math.max(0, o.indexOf(':')))) {
			case "fala" -> FALAS.add(oque);
			case "cala" -> {
				FALAS.clear();
				fala = null;
			}
			case "zera" -> {
				escuro = -1;
				Sons.perigo = 0;
			}
			case "tela" -> {
				switch (oque) {
					case "corta" -> escurecer(1, 100000, 1);
					case "some" -> escurecer(34, 100000, 1);
					default -> escurecer(0, 8, 40);
				}
			}
			case "pisca" -> {
				if (escuro < 0)
					escurecer(0, Integer.parseInt(oque), 7);
			}
			case "som" -> Sons.tocar(oque);
			case "titulo" -> {
				titulo = Integer.parseInt(oque);
				tituloT = 0;
			}
			case "vira" -> {
				sentado = 999;                                                                     // eles estao olhando: a dica de trocar de lugar nao volta
				mc.player.setYRot(Float.parseFloat(oque.split(";")[0]));
				mc.player.setXRot(Float.parseFloat(oque.split(";")[1]));
				mc.player.yRotO = mc.player.getYRot();
				mc.player.xRotO = mc.player.getXRot();
			}
			case "plano" -> Filme.plano(oque);
			case "treme" -> Susto.tremer(Float.parseFloat(oque));
			case "susto" -> Susto.dar(oque);
			case "perigo" -> Sons.perigo = Integer.parseInt(oque);
			case "dados" -> {
				String[] p = oque.split(";", -1);
				pilha = Integer.parseInt(p[0]);
				fotos = Integer.parseInt(p[1]);
				mensagens = Integer.parseInt(p[2]);
				boolean l = p[3].equals("1");
				if (l && !temLanterna)
					controles = 0;
				temLanterna = l;
				finais = Integer.parseInt(p[4]);
				docs = p[5].isEmpty() ? List.of() : List.of(p[5].split(","));
			}
			case "msg" -> {
				aviso = "msg.setealem." + oque;
				avisoT = 0;
				novas++;
				Sons.tocar("vibra", 0.7F, 1);
			}
			case "achou" -> {
				achou = Integer.parseInt(oque);
				achouT = 0;
			}
			case "ler" -> mc.setScreen(new Leitura(oque, null));
			case "radio" -> mc.setScreen(new RadioPx());
			case "escolha" -> mc.setScreen(new Escolha(Integer.parseInt(oque)));
			case "fim" -> mc.setScreen(new Final(oque));
			default -> {
			}
		}
	}

	private static void escurecer(int some, int volta, int clareia) {
		escuro = 0;
		Tela.some = some;
		Tela.volta = volta;
		Tela.clareia = clareia;
	}

	private static float preto(float parte) {
		if (escuro < 0)
			return 0;
		float t = escuro + parte;
		return t < some ? t / some : t < volta ? 1 : Mth.clamp(1 - (t - volta) / clareia, 0, 1);
	}

	public static boolean limpa() {
		Minecraft mc = Minecraft.getInstance();
		return estado != null && SeteAlem.aqui(mc.level) && !mc.player.isCreative();
	}

	public static boolean escura() {
		return preto(0) > 0.5F || Susto.dando() || Filme.ligado();
	}

	static boolean preta() {
		return preto(0) > 0.9F && volta > 1000;
	}

	public static String etapa() {
		return estado == null ? "" : estado.etapa();
	}

	/** a etapa ja pode ser jogada (a conversa acabou) */
	static boolean pronta() {
		return estado != null && estado.total() >= 0;
	}

	public static List<Rede.Alvo> alvos() {
		return estado == null ? List.of() : estado.alvos();
	}

	static boolean alvo(BlockPos p) {
		var m = Minecraft.getInstance().level;
		return alvos().stream().anyMatch(a -> a.onde().equals(p)) || m != null && m.getBlockState(p).is(setealem.Coisas.PILHA) || Cidade.extra(p);
	}

	static void pedir(String o) {
		ClientPlayNetworking.send(new Rede.Pedido(o));
	}

	static void tique(Minecraft mc) {
		if (mc.level == null || mc.player == null || !SeteAlem.aqui(mc.level) || mc.isPaused())
			return;
		tempo++;
		mc.getToasts().clear();
		if (limpa()) {
			mc.player.getInventory().selected = 0;
			if (mc.screen instanceof InventoryScreen)
				mc.setScreen(new Celular());
		}
		while (LANTERNA.consumeClick())
			if (Luzes.tem(mc)) {
				Luzes.acesa = !Luzes.acesa;
				Sons.tocar("clique", 0.6F, Luzes.acesa ? 1.3F : 1);
				pedir("luz:" + (Luzes.acesa ? 1 : 0));
			}
		while (CAMERA.consumeClick())
			if (!Susto.dando() && escuro < 0)
				Camara.trocar();
		if (etapa().equals("descer") && pronta() && mc.screen == null && mc.options.keyUse.isDown() && tempo % 5 == 0)
			pedir("desce");
		lugares(mc);
		if (escuro >= 0 && ++escuro > volta + clareia)
			escuro = -1;
		avisoT++;
		achouT++;
		controles++;
		if (titulo >= 0 && preto(0) < 0.5F && ++tituloT > 150)
			titulo = -1;
		if (fala != null && ++falou > Historia.dura(fala))
			fala = null;
		if (fala == null && !FALAS.isEmpty() && !Susto.dando()) {
			fala = FALAS.poll();
			falou = 0;
		}
		if (!apareceu && pronta() && fala == null && FALAS.isEmpty()) {
			apareceu = true;
			desde = tempo;
		}
		if (tempo % 9 == 0 && !escura())
			for (Rede.Alvo a : alvos())
				if (a.onde().closerToCenterThan(mc.player.position(), 28))
					brilho(mc.level, a.onde());
		if (tempo % 14 == 0 && !escura())
			for (BlockPos p : Cidade.PILHAS)
				if (p.closerToCenterThan(mc.player.position(), 9) && mc.level.getBlockState(p).is(setealem.Coisas.PILHA))
					brilho(mc.level, p);
		if (tempo % 3 == 0 && !escura() && mc.level.canSeeSky(mc.player.blockPosition()) && mc.player.getX() < 300) {       // cinza que cai devagar
			var r = mc.level.random;
			mc.level.addParticle(ParticleTypes.WHITE_ASH, mc.player.getX() + r.nextGaussian() * 9, mc.player.getY() + r.nextDouble() * 7, mc.player.getZ() + r.nextGaussian() * 9, 0, 0, 0);
		}
	}

	private static boolean esq, dir;
	/** ha quanto tempo se esta no banco do fundo, e quantas vezes ja se trocou de lugar */
	private static int sentado, trocas;

	/** no banco do fundo, as teclas de andar para os lados trocam de lugar */
	private static void lugares(Minecraft mc) {
		if (!etapa().equals("viagem"))
			sentado = trocas = 0;
		if (!etapa().equals("viagem") || !(mc.player.getVehicle() instanceof Onibus))
			return;
		if (escuro < 0)
			sentado++;
		boolean a = mc.options.keyLeft.isDown() && mc.screen == null, d = mc.options.keyRight.isDown() && mc.screen == null;
		if (a && !esq || d && !dir) {
			pedir("lugar:" + (a && !esq ? -1 : 1));
			trocas++;
		}
		esq = a;
		dir = d;
	}

	/** o brilho sai de cima e dos lados do que da para mexer */
	private static void brilho(ClientLevel m, BlockPos p) {
		if (etapa().equals("vidro"))                                                           // nada de brilho roubando a cena
			return;
		var r = m.random;
		var forma = m.getBlockState(p).getShape(m, p);
		var c = forma.isEmpty() ? new AABB(0.2, 0.2, 0.2, 0.8, 0.8, 0.8) : forma.bounds();
		m.addParticle(p.closerToCenterThan(Minecraft.getInstance().player.position(), 2.6) ? ParticleTypes.ELECTRIC_SPARK : ParticleTypes.END_ROD, true, p.getX() + Mth.lerp(0.1 + r.nextDouble() * 0.8, c.minX, c.maxX), p.getY() + c.maxY + 0.08 + r.nextDouble() * 0.12, p.getZ() + Mth.lerp(0.1 + r.nextDouble() * 0.8, c.minZ, c.maxZ), 0, 0.012, 0);
	}

	static void desenhar(GuiGraphics g, DeltaTracker d) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || !SeteAlem.aqui(mc.level))
			return;
		int w = g.guiWidth(), h = g.guiHeight();
		if (estado == null) {
			g.fill(0, 0, w, h, 0xFF040606);
			return;
		}
		float parte = d.getGameTimeDeltaPartialTick(false);
		Font f = mc.font;
		borda(g, w, h);
		Camara.desenhar(g, f, w, h, parte, tempo);
		if (!escura() && !mc.options.hideGui) {
			if (!(mc.screen instanceof Leitura)) {
				objetivo(g, f, parte);
				dica(g, f, w, h);
				notificacao(g, f, w, parte);
				lanterna(g, w, h);
			}
			teclas(g, f, w, h, parte);
		}
		Susto.desenhar(g, w, h, parte);
		if (Filme.ligado())
			Filme.desenhar(g, w, h);
		float p = preto(parte);
		if (p > 0.004F)
			g.fill(0, 0, w, h, 900, (int) (255 * p) << 24 | 0x040606);
		if (titulo >= 0 && p < 0.6F && !Susto.dando()) {
			float t = tituloT + parte, q = Math.min(t / 25, (150 - t) / 25);
			String nome = I18n.get("capitulo.setealem." + titulo);
			g.pose().pushPose();
			g.pose().translate(0, 0, 950);
			texto(g, f, letra(I18n.get("capitulo.setealem." + titulo + ".numero"), "leito").getVisualOrderText(), w / 2F, h * 0.26F - 20, 0xA9C2B8, q);
			texto(g, f, letra(nome, "titulo").getVisualOrderText(), w / 2F, h * 0.26F + 13, 0xE9EFE6, q);
			g.pose().popPose();
		}
		if (fala != null && !Susto.dando() && !(mc.screen instanceof Leitura) && !mc.options.hideGui)
			falar(g, f, w, h, parte);
	}

	/** as bordas da tela ficam escuras, e mais ainda com alguem por perto */
	private static void borda(GuiGraphics g, int w, int h) {
		double perto = Sons.perto();
		float f = 0.32F + (perto < 12 ? (float) (1 - perto / 12) * 0.4F : 0) + (Sons.perigo > 0 ? 0.12F + 0.08F * Mth.sin(tempo * 0.42F) : 0);
		int cor = Sons.perigo > 0 ? 0x120203 : 0x010303, n = 9;
		for (int i = 0; i < n; i++) {
			int a = (int) (255 * f / n), x = w * (n - i) / (n * 7), y = h * (n - i) / (n * 5);
			g.fill(0, 0, w, y, a << 24 | cor);
			g.fill(0, h - y, w, h, a << 24 | cor);
			g.fill(0, y, x, h - y, a << 24 | cor);
			g.fill(w - x, y, w, h - y, a << 24 | cor);
		}
		for (int i = 0; i < 26; i++) {                                                          // um grao bem leve, de filme velho
			int x = (int) Math.floorMod(i * 7919L + tempo * 15485863L, w), y = (int) Math.floorMod(i * 6151L + tempo * 32452843L, h);
			g.fill(x, y, x + 1, y + 1, 0x18E0F0E8);
		}
	}

	private static void lanterna(GuiGraphics g, int w, int h) {
		if (!temLanterna || Camara.ligada() || Minecraft.getInstance().player.isPassenger())
			return;
		int x = w - 40, y = h - 18, cheio = Mth.ceil(pilha / 25F), a = Luzes.acesa ? 0xD0 : 0x60;
		g.fill(x - 1, y - 1, x + 25, y + 9, 0x70040606);
		g.fill(x + 25, y + 2, x + 27, y + 6, a << 24 | 0xB8CCC4);
		for (int i = 0; i < 4; i++)
			g.fill(x + 1 + i * 6, y + 1, x + 6 + i * 6, y + 7, i < cheio ? a << 24 | (pilha < 16 ? 0xD8483A : 0xCFE3D8) : 0x30B8CCC4);
	}

	private static void notificacao(GuiGraphics g, Font f, int w, float parte) {
		if (avisoT < 170) {
			float q = Math.min(1, Math.min((avisoT + parte) / 9, (170 - avisoT - parte) / 9));
			String t = I18n.get(aviso), quem = t.substring(0, Math.max(0, t.indexOf('|')));
			t = t.substring(t.indexOf('|') + 1);
			var l = f.split(letra(t, "leito"), 168);
			int alto = 21 + l.size() * 12, x = (int) (w - 196 * q);
			g.fill(x, 12, x + 186, 12 + alto, 0xE0121A1A);
			g.fill(x, 12, x + 2, 12 + alto, 0xFFD8483A);
			g.drawString(f, letra(quem, "leito"), x + 9, 17, 0xFF8FB0A4, false);
			var e = letra("E", "leito");
			g.fill(x + 168, 15, x + 180, 27, 0xFF2A3836);
			g.drawString(f, e, x + 174 - f.width(e) / 2, 17, 0xFFDCE8E0, false);
			for (int i = 0; i < l.size(); i++)
				g.drawString(f, l.get(i), x + 9, 30 + i * 12, 0xFFE9EFE6, false);
		}
		if (achouT < 90) {
			float q = Math.min(1, Math.min((achouT + parte) / 8, (90 - achouT - parte) / 12));
			texto(g, f, letra(I18n.get("tela.setealem.achou", achou), "maquina").getVisualOrderText(), w / 2F, 40, 0xE9D9A8, q);
		}
	}

	/** quando a lanterna chega: as tres teclas, uma vez so */
	private static void teclas(GuiGraphics g, Font f, int w, int h, float parte) {
		if (sentado > 30 && sentado < 380 && trocas < 2) {
			float q = Mth.clamp(Math.min((sentado - 30 + parte) / 12, (380 - sentado - parte) / 12), 0, 1);
			int a = (int) (255 * q), x = 14, y = h / 2 - 8;
			if (a > 8)
				for (KeyMapping k : new KeyMapping[] { Minecraft.getInstance().options.keyLeft, Minecraft.getInstance().options.keyRight }) {
					var b = letra(k.getTranslatedKeyMessage().getString().toUpperCase(), "leito");
					int lb = Math.max(14, f.width(b) + 8);
					g.fill(x, y, x + lb, y + 14, a << 24 | 0xDCE8E0);
					g.drawString(f, b, x + lb / 2 - f.width(b) / 2, y + 3, a << 24 | 0x101818, false);
					x += lb + 4;
				}
			if (a > 8)
				g.drawString(f, letra(I18n.get("tela.setealem.tecla.lugar"), "leito"), x + 2, y + 3, a << 24 | 0xE9EFE6);
		}
		if (controles > 420 || !temLanterna)
			return;
		float q = Mth.clamp(Math.min((controles - 60 + parte) / 12, (420 - controles - parte) / 12), 0, 1);
		if (q <= 0.03F)
			return;
		String[] n = { "lanterna", "camera", "celular" };
		String[] k = { LANTERNA.getTranslatedKeyMessage().getString(), CAMERA.getTranslatedKeyMessage().getString(), Minecraft.getInstance().options.keyInventory.getTranslatedKeyMessage().getString() };
		int a = (int) (255 * q);
		for (int i = 0; i < 3; i++) {
			var t = letra(I18n.get("tela.setealem.tecla." + n[i]), "leito");
			var b = letra(k[i].toUpperCase(), "leito");
			int y = h / 2 - 24 + i * 18, lb = Math.max(14, f.width(b) + 8);
			g.fill(14, y, 14 + lb, y + 14, a << 24 | 0xDCE8E0);
			g.drawString(f, b, 14 + lb / 2 - f.width(b) / 2, y + 3, a << 24 | 0x101818, false);
			g.drawString(f, t, 20 + lb, y + 3, a << 24 | 0xE9EFE6);
		}
	}

	private static void objetivo(GuiGraphics g, Font f, float parte) {
		String chave = "objetivo.setealem." + etapa();
		if (!apareceu || !pronta() || !I18n.exists(chave))
			return;
		float q = Mth.clamp((tempo - desde + parte - 4) / 14, 0, 1), s = 1 - (1 - q) * (1 - q);
		var t = letra(I18n.get(chave) + (estado.total() > 0 ? "  " + estado.feito() + "/" + estado.total() : ""), "leito");
		int a = (int) (255 * q), x = 14 - (int) ((1 - s) * 14);
		if (a < 8)
			return;
		g.fillGradient(0, 9, x + f.width(t) + 24, 28, (int) (a * 0.5F) << 24 | 0x040808, (int) (a * 0.3F) << 24 | 0x040808);
		g.fill(0, 9, 2, 28, a << 24 | 0xD8483A);
		g.drawString(f, t, x, 14, a << 24 | 0xE9EFE6);
	}

	/** embaixo da mira: o que o botao direito faz agora */
	private static void dica(GuiGraphics g, Font f, int w, int h) {
		Minecraft mc = Minecraft.getInstance();
		HitResult r = mc.hitResult;
		String faz = null;
		if (r instanceof BlockHitResult b && r.getType() == HitResult.Type.BLOCK) {
			BlockPos p = Cidade.principal(b.getBlockPos());
			for (Rede.Alvo a : alvos())
				if (a.onde().equals(p))
					faz = a.faz();
			var s = mc.level.getBlockState(p);
			if (faz == null && s.is(setealem.Coisas.PILHA))
				faz = "pegar";
			else if (faz == null && Cidade.extra(p))
				faz = "ler";
		} else if (r instanceof EntityHitResult e && e.getEntity() instanceof Onibus && estado.quem().equals("onibus"))
			faz = etapa().equals("onibus") ? "falar" : "embarcar";
		if (etapa().equals("descer") && pronta())
			faz = "descer";
		if (faz == null || mc.screen != null)
			return;
		var t = letra(I18n.get("faz.setealem." + faz), "leito");
		var b = letra(I18n.get("tela.setealem.botao_direito"), "leito");
		int lb = f.width(b), l = lb + f.width(t) + 16, x = w / 2 - l / 2, y = h / 2 + 16;
		g.fill(x - 4, y - 5, x + l + 4, y + 13, 0x90040808);
		g.fill(x - 1, y - 3, x + lb + 5, y + 11, 0xD0DCE8E0);
		g.drawString(f, b, x + 2, y, 0xFF101818, false);
		g.drawString(f, t, x + lb + 11, y, 0xFFE9EFE6);
	}

	private static void falar(GuiGraphics g, Font f, int w, int h, float parte) {
		String t = I18n.get("fala.setealem." + fala), quem = null, letra = "leito";
		int i = t.indexOf('|');
		if (i > 0) {
			quem = t.substring(0, i);
			t = t.substring(i + 1);
		}
		float q = Math.min((falou + parte) / 7, (Historia.dura(fala) - falou - parte) / 9);
		int larg = Math.min(330, w - 40), linha = 15;
		while (f.split(letra(t, letra), larg).size() > 1 && larg > 100 && f.split(letra(t, letra), larg - 6).size() == f.split(letra(t, letra), larg).size())
			larg -= 6;
		var linhas = f.split(letra(t, letra), larg);
		g.pose().pushPose();
		g.pose().translate(0, 0, 960);
		float y = h - 40 - linhas.size() * linha;
		int a = (int) (150 * Mth.clamp(q, 0, 1)), alto = (int) y - (quem == null ? 18 : 34);
		g.fillGradient(0, alto, w, (int) y + 4, 0x00020404, a << 24 | 0x020404);
		g.fill(0, (int) y + 4, w, h, a << 24 | 0x020404);
		if (quem != null)
			texto(g, f, letra(quem, letra).getVisualOrderText(), w / 2F, y - linha, 0x8FB8AA, q);
		for (var l : linhas) {
			texto(g, f, l, w / 2F, y, 0xEFF4EC, q);
			y += linha;
		}
		g.pose().popPose();
	}

	/** o texto numa das letras de assets/setealem/font, na versao feita para a escala da interface */
	static Component letra(String t, String qual) {
		int e = Mth.clamp((int) Math.round(Minecraft.getInstance().getWindow().getGuiScale()), 1, 6);
		return Component.literal(t).withStyle(s -> s.withFont(SeteAlem.id(qual + "_" + e)));
	}

	static void texto(GuiGraphics g, Font f, FormattedCharSequence t, float x, float y, int cor, float forca) {
		int a = (int) (255 * Mth.clamp(forca, 0, 1));
		if (a < 8)
			return;
		double e = Minecraft.getInstance().getWindow().getGuiScale();
		g.pose().pushPose();
		g.pose().translate(Math.round((x - f.width(t) / 2F) * e) / e, Math.round(y * e) / e, 0);
		g.drawString(f, t, 0, 0, a << 24 | cor);
		g.pose().popPose();
	}
}
