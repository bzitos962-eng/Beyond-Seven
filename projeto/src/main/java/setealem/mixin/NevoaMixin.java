package setealem.mixin;

import com.mojang.blaze3d.systems.RenderSystem;

import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import setealem.SeteAlem;
import setealem.cliente.Ceu;

@Mixin(FogRenderer.class)
class NevoaMixin {
	@Shadow
	private static float fogRed;
	@Shadow
	private static float fogGreen;
	@Shadow
	private static float fogBlue;

	@Inject(method = "setupColor", at = @At("RETURN"))
	private static void setealem$cor(Camera c, float parte, ClientLevel m, int longe, float escuro, CallbackInfo i) {
		if (!SeteAlem.aqui(m))
			return;
		float[] n = Ceu.nevoa(parte);
		fogRed = n[0];
		fogGreen = n[1];
		fogBlue = n[2];
		RenderSystem.clearColor(fogRed, fogGreen, fogBlue, 0);
	}

	@Inject(method = "setupFog", at = @At("RETURN"))
	private static void setealem$perto(Camera c, FogRenderer.FogMode q, float longe, boolean grossa, float parte, CallbackInfo i) {
		if (!SeteAlem.aqui(c.getEntity().level()))
			return;
		float[] n = Ceu.nevoa(parte);
		RenderSystem.setShaderFogStart(n[3]);
		RenderSystem.setShaderFogEnd(n[4]);
	}
}
