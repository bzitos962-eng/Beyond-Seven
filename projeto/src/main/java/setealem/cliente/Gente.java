package setealem.cliente;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.PlayerModelPart;
import setealem.SeteAlem;
import setealem.Vulto;

/** A gente do nosso mundo e gente comum de Minecraft: a mae, e quem joga, com a skin que estiver usando agora. */
class Gente {
	private static final ResourceLocation MAE = SeteAlem.id("textures/entity/mae.png");
	private final PlayerModel<Player> largo, fino;

	Gente(EntityRendererProvider.Context c) {
		largo = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER), false);
		fino = new PlayerModel<>(c.bakeLayer(ModelLayers.PLAYER_SLIM), true);
		largo.young = fino.young = false;
	}

	static boolean de(String quem) {
		return quem.equals("mae") || quem.equals("eu");
	}

	static ResourceLocation pele(String quem) {
		var j = Minecraft.getInstance().player;
		return quem.equals("eu") && j != null ? j.getSkin().texture() : MAE;
	}

	void desenhar(Vulto o, float parte, PoseStack p, MultiBufferSource b, int luz, float some) {
		var j = Minecraft.getInstance().player;
		boolean eu = o.quem().equals("eu") && j != null;
		PlayerModel<Player> m = eu && j.getSkin().model() != PlayerSkin.Model.SLIM ? largo : fino;
		m.setAllVisible(true);
		if (eu) {                                                                              // as partes de cima da skin que a pessoa deixou ligadas nas opcoes
			m.hat.visible = j.isModelPartShown(PlayerModelPart.HAT);
			m.jacket.visible = j.isModelPartShown(PlayerModelPart.JACKET);
			m.leftSleeve.visible = j.isModelPartShown(PlayerModelPart.LEFT_SLEEVE);
			m.rightSleeve.visible = j.isModelPartShown(PlayerModelPart.RIGHT_SLEEVE);
			m.leftPants.visible = j.isModelPartShown(PlayerModelPart.LEFT_PANTS_LEG);
			m.rightPants.visible = j.isModelPartShown(PlayerModelPart.RIGHT_PANTS_LEG);
		}
		posar(m, o, parte);
		p.pushPose();
		p.mulPose(Axis.YP.rotationDegrees(180 - o.getViewYRot(parte)));
		p.scale(-0.9375F, -0.9375F, 0.9375F);
		p.translate(0, -1.501F, 0);
		var t = pele(o.quem());
		m.renderToBuffer(p, b.getBuffer(some > 0 ? RenderType.entityTranslucent(t) : RenderType.entityCutoutNoCull(t)), LightTexture.pack(Math.max(LightTexture.block(luz), Tela.etapa().equals("fim") ? 11 : 2), LightTexture.sky(luz)), OverlayTexture.NO_OVERLAY, (int) ((1 - some) * 255) << 24 | 0xFFFFFF);
		p.popPose();
	}

	/** os mesmos movimentos dos bonecos do Minecraft */
	private static void posar(PlayerModel<Player> m, Vulto o, float parte) {
		float t = o.tickCount + parte + o.getId() * 17, passo = Mth.lerp(parte, o.passoAntes, o.passo) * 4 * 0.6662F;
		float anda = jeito(o, Vulto.ANDA, parte) * 0.55F + jeito(o, Vulto.CORRE, parte), acena = jeito(o, Vulto.ACENA, parte), baixo = jeito(o, Vulto.CABISBAIXO, parte), abraca = jeito(o, Vulto.ABRACA, parte);
		m.head.setRotation(Mth.lerp(parte, o.cabecaXAntes, o.cabecaX) * 0.8F * Mth.DEG_TO_RAD + baixo * 0.55F, Mth.rotLerp(parte, o.cabecaYAntes, o.cabecaY) * Mth.DEG_TO_RAD, 0);
		m.body.setRotation(0, 0, 0);
		float s = Mth.cos(passo) * anda, solta = Mth.sin(t * 0.067F) * 0.05F, abre = Mth.cos(t * 0.09F) * 0.05F + 0.05F;
		m.rightLeg.setRotation(s * 1.4F, 0.005F, 0.005F);
		m.leftLeg.setRotation(-s * 1.4F, -0.005F, -0.005F);
		m.rightArm.setRotation(Mth.lerp(acena, -s + solta, -2.85F), 0, Mth.lerp(acena, abre, -0.42F + Mth.sin(t * 0.32F) * 0.26F));
		m.leftArm.setRotation(s - solta, 0, -abre);
		if (abraca > 0) {                                                                      // o abraco: um braco por cima, outro por baixo, a cabeca encostada de lado
			boolean mae = o.quem().equals("mae");
			float a = abraca * abraca * (3 - 2 * abraca), aperta = Mth.sin(t * 0.06F) * 0.04F, afaga = mae ? Mth.sin(t * 0.17F) * 0.09F : 0;
			m.rightArm.setRotation(Mth.lerp(a, m.rightArm.xRot, (mae ? -1.5F : -1.12F) + aperta + afaga), -0.5F * a, 0);
			m.leftArm.setRotation(Mth.lerp(a, m.leftArm.xRot, (mae ? -1.2F : -1.42F) + aperta), 0.5F * a, 0);
			m.head.setRotation(0.16F * a, -0.12F * a, 0.24F * a);
		}
		m.hat.copyFrom(m.head);
		m.jacket.copyFrom(m.body);
		m.rightSleeve.copyFrom(m.rightArm);
		m.leftSleeve.copyFrom(m.leftArm);
		m.rightPants.copyFrom(m.rightLeg);
		m.leftPants.copyFrom(m.leftLeg);
	}

	private static float jeito(Vulto o, int i, float parte) {
		return Mth.lerp(parte, o.jeitoAntes[i], o.jeito[i]);
	}
}
