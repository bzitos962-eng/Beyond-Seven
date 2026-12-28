package setealem.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import setealem.cliente.Inicio;

/** opcoes, carregando e as outras telas fora do mundo: a estrada no fundo */
@Mixin(Screen.class)
class FundoMixin {
	@Inject(method = "renderPanorama", at = @At("HEAD"), cancellable = true)
	private void setealem$rua(GuiGraphics g, float parte, CallbackInfo c) {
		Inicio.fundo(g);
		c.cancel();
	}
}
