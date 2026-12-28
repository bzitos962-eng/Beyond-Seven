package setealem.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import setealem.Onibus;

/** no onibus ninguem levanta: ele so para quando quer */
@Mixin(Player.class)
class SentadoMixin {
	@Inject(method = "wantsToStopRiding", at = @At("HEAD"), cancellable = true)
	private void setealem$fica(CallbackInfoReturnable<Boolean> c) {
		if (((Player) (Object) this).getVehicle() instanceof Onibus)
			c.setReturnValue(false);
	}
}
