package setealem.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import setealem.cliente.Camara;
import setealem.cliente.Susto;

@Mixin(GameRenderer.class)
class LenteMixin {
	@Inject(method = "renderItemInHand", at = @At("HEAD"), cancellable = true)
	private void setealem$semMao(Camera a, float b, Matrix4f m, CallbackInfo c) {
		if (Camara.semMao())
			c.cancel();
	}

	@Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
	private void setealem$lente(Camera a, float parte, boolean x, CallbackInfoReturnable<Double> c) {
		if (x)
			c.setReturnValue(Susto.lente(Camara.lente(c.getReturnValueD(), parte), parte));
	}
}
