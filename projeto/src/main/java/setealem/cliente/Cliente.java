package setealem.cliente;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ColorProviderRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.block.Blocks;
import setealem.Aparelho;
import setealem.Coisas;
import setealem.Historia;
import setealem.Rede;
import setealem.SeteAlem;

public class Cliente implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		EntityRendererRegistry.register(Coisas.ONIBUS, Desenhos.DoOnibus::new);
		EntityRendererRegistry.register(Coisas.VULTO, Desenhos.DoVulto::new);
		BuiltInRegistries.BLOCK.forEach(b -> {
			if (b instanceof Aparelho)
				BlockRenderLayerMap.INSTANCE.putBlock(b, RenderType.cutout());
		});
		BlockRenderLayerMap.INSTANCE.putBlock(Coisas.VIDRO_SUJO, RenderType.translucent());
		ColorProviderRegistry.BLOCK.register((s, m, p, i) -> SeteAlem.aqui(Minecraft.getInstance().level) ? 0x2C4438 : FoliageColor.getEvergreenColor(), Blocks.SPRUCE_LEAVES);
		KeyBindingHelper.registerKeyBinding(Tela.LANTERNA);
		KeyBindingHelper.registerKeyBinding(Tela.CAMERA);
		ClientPlayNetworking.registerGlobalReceiver(Rede.Estado.TIPO, (e, c) -> Tela.estado(e));
		ClientPlayNetworking.registerGlobalReceiver(Rede.Aviso.TIPO, (a, c) -> Tela.aviso(a.o()));
		ClientPlayConnectionEvents.JOIN.register((h, s, mc) -> mc.execute(Camara::carregar));
		ClientPlayConnectionEvents.DISCONNECT.register((h, mc) -> mc.execute(Tela::zerar));
		ClientTickEvents.START_CLIENT_TICK.register(Camara::antes);
		ClientTickEvents.END_CLIENT_TICK.register(mc -> {
			Luzes.tique(mc);
			Sons.menu(mc);
			Tela.tique(mc);
			if (mc.player == null || !SeteAlem.aqui(mc.level) || mc.isPaused())
				return;
			Ceu.tique(mc);
			Susto.tique();
			Camara.tique(mc);
			Mundo.tique(mc);
			Transito.tique(mc);
			Filme.tique(mc);
			Sons.tique(mc);
		});
		WorldRenderEvents.AFTER_TRANSLUCENT.register(Mundo::desenhar);
		WorldRenderEvents.LAST.register(c -> Camara.fimDoMundo());
		HudRenderCallback.EVENT.register(Tela::desenhar);
		Historia.alvoNaTela = Tela::alvo;
	}
}
