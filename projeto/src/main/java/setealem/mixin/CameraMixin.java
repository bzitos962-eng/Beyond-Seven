package setealem.mixin;

import net.minecraft.client.Camera;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import setealem.cliente.Susto;

/** tremor: sustos, passos do Observador e o balanco do onibus */
@Mixin(Camera.class)
class CameraMixin {
	@Inject(method = "setup", at = @At("RETURN"))
	private void setealem$treme(BlockGetter m, Entity e, boolean fora, boolean espelho, float parte, CallbackInfo c) {
		Susto.camera((Camera) (Object) this, e, parte);
	}
}
