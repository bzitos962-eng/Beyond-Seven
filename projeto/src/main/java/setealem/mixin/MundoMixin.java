package setealem.mixin;

import com.mojang.serialization.Lifecycle;

import net.minecraft.world.level.storage.PrimaryLevelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import setealem.SeteAlem;

/** o mundo da historia nao mostra o alerta de "configuracoes experimentais" cada vez que se abre */
@Mixin(PrimaryLevelData.class)
abstract class MundoMixin {
	@Shadow
	public abstract String getLevelName();

	@Inject(method = "worldGenSettingsLifecycle", at = @At("HEAD"), cancellable = true)
	private void setealem$estavel(CallbackInfoReturnable<Lifecycle> c) {
		if (getLevelName().equals(SeteAlem.MUNDO))
			c.setReturnValue(Lifecycle.stable());
	}
}
