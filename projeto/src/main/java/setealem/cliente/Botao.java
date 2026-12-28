package setealem.cliente;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;

/** botao do menu da historia: entra deslizando e anda um pouquinho quando o mouse passa */
class Botao extends Button {
	private final long nasceu = Util.getMillis();
	private final int ordem;
	private float solto;

	Botao(String o, int ordem, int x, int y, int w, OnPress faz) {
		this(Component.translatable("tela.setealem.menu." + o), ordem, x, y, w, faz);
	}

	Botao(Component o, int ordem, int x, int y, int w, OnPress faz) {
		super(x, y, w, 20, Tela.letra(o.getString(), "leito"), faz, DEFAULT_NARRATION);
		this.ordem = ordem;
	}

	@Override
	protected void renderWidget(GuiGraphics g, int mx, int my, float parte) {
		float q = Mth.clamp((Util.getMillis() - nasceu - ordem * 70) / 350F, 0, 1), s = 1 - (1 - q) * (1 - q) * (1 - q);
		solto += ((isHoveredOrFocused() ? 4 : 0) - solto) * Math.min(1, parte * 0.5F);
		setAlpha(Math.max(0.05F, s));
		g.pose().pushPose();
		g.pose().translate((s - 1) * 40 + solto, 0, 0);
		boolean em = active && isHoveredOrFocused();
		int a = (int) (255 * s), x = getX(), y = getY(), w = getWidth(), h = getHeight();
		g.fill(x, y, x + w, y + h, (int) (a * (em ? 0.85F : 0.6F)) << 24 | (em ? 0x1F3533 : 0x0B1213));
		g.fill(x, y, x + 2, y + h, a << 24 | (em ? 0xD8483A : 0x3C5250));
		if (a > 8)
			g.drawString(net.minecraft.client.Minecraft.getInstance().font, getMessage(), x + 11, y + 6, a << 24 | (!active ? 0x5C6D68 : em ? 0xFFFFFF : 0xCFDDD5));
		g.pose().popPose();
	}
}
