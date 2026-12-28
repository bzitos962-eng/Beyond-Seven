package setealem.mixin;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import setealem.SeteAlem;

/** no mundo da historia a agua fica parada: nunca escorre, nem quando a borda do chafariz some */
@Mixin(FlowingFluid.class)
class AguaMixin {
	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void setealem$parada(Level m, BlockPos p, FluidState f, CallbackInfo c) {
		if (SeteAlem.aqui(m))
			c.cancel();
	}
}
