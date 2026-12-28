package setealem.cliente;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

import javax.imageio.ImageIO;

import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.TextureUtil;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL30;
import setealem.SeteAlem;

/** A pele das esculturas: uma foto grande (.jpg, para o mod nao ficar pesado), lisa de perto e de longe. */
class Pele extends AbstractTexture {
	private static final Map<ResourceLocation, RenderType[]> TINTAS = new HashMap<>();
	private final ResourceLocation onde;

	private Pele(ResourceLocation onde) {
		this.onde = onde;
	}

	static ResourceLocation de(String nome) {
		ResourceLocation l = SeteAlem.id("pele/" + nome);
		Minecraft.getInstance().getTextureManager().register(l, new Pele(SeteAlem.id("modelos/" + nome + ".jpg")));
		return l;
	}

	@Override
	public void load(ResourceManager r) throws IOException {
		BufferedImage f;
		try (var e = r.open(onde)) {
			f = ImageIO.read(e);
		}
		int w = f.getWidth(), h = f.getHeight();
		int[] c = f.getRGB(0, 0, w, h, null, 0, w);
		try (NativeImage n = new NativeImage(w, h, false)) {
			for (int i = 0; i < c.length; i++)
				n.setPixelRGBA(i % w, i / w, 0xFF000000 | (c[i] & 0xFF) << 16 | c[i] & 0xFF00 | c[i] >> 16 & 0xFF);
			TextureUtil.prepareImage(getId(), 4, w, h);
			n.upload(0, 0, 0, 0, 0, w, h, true, true, true, false);
			bind();
			GL30.glGenerateMipmap(GL11.GL_TEXTURE_2D);
			GlStateManager._texParameter(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
		}
	}

	static RenderType tinta(ResourceLocation t, boolean some) {
		return TINTAS.computeIfAbsent(t, k -> new RenderType[] { Tinta.criar(k, false), Tinta.criar(k, true) })[some ? 1 : 0];
	}

	private static class Tinta extends RenderType {
		private Tinta() {
			super("", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.TRIANGLES, 256, false, false, () -> {
			}, () -> {
			});
		}

		static RenderType criar(ResourceLocation t, boolean some) {
			return create(some ? "setealem_some" : "setealem_pele", DefaultVertexFormat.NEW_ENTITY, VertexFormat.Mode.TRIANGLES, 1 << 20, false, some, CompositeState.builder().setShaderState(some ? RENDERTYPE_ENTITY_TRANSLUCENT_SHADER : RENDERTYPE_ENTITY_CUTOUT_NO_CULL_SHADER)
					.setTextureState(new TextureStateShard(t, true, true)).setTransparencyState(some ? TRANSLUCENT_TRANSPARENCY : NO_TRANSPARENCY).setCullState(NO_CULL).setLightmapState(LIGHTMAP).setOverlayState(OVERLAY).createCompositeState(true));
		}
	}
}
