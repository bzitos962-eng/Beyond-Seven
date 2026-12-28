package setealem.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** na tela inicial nao toca musica: so o motor do onibus */
@Mixin(MusicManager.class)
abstract class MusicaMixin {
	@Shadow
	private SoundInstance currentMusic;

	@Shadow
	public abstract void stopPlaying();

	@Inject(method = "tick", at = @At("HEAD"), cancellable = true)
	private void setealem$semMusica(CallbackInfo c) {
		if (Minecraft.getInstance().level != null)
			return;
		if (currentMusic != null)
			stopPlaying();
		c.cancel();
	}
}
