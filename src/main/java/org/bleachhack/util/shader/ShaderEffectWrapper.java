package org.bleachhack.util.shader;

import com.mojang.renderpearl.backend.opengl.GlStateManager;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import com.mojang.blaze3d.pipeline.RenderTarget;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.gl.ShaderProgram;
import net.minecraft.client.renderer.*;

public class ShaderEffectWrapper {

	private static Minecraft mc = Minecraft.getInstance();

	private PostChain shader;
	private int lastWidth = -1;
	private int lastHeight = -1;

	public ShaderEffectWrapper(PostChain effect) {
		this.shader = effect;
	}

	public void prepare() {
		if (lastWidth != mc.getWindow().getWidth() || lastHeight != mc.getWindow().getHeight())
			resizeShader();
	}

	public void render() {
		shader.render(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
		mc.getMainRenderTarget().beginWrite(false);
	}
	
	public RenderTarget getFramebuffer(String framebuffer) {
		return shader.getTempTarget(framebuffer);
	}

	public void clearFramebuffer(String framebuffer) {
		getFramebuffer(framebuffer).clear(Minecraft.ON_OSX);
		mc.getMainRenderTarget().beginWrite(false);
	}

	public void drawFramebufferToMain(String framebuffer) {
		RenderTarget buffer = getFramebuffer(framebuffer);
		GlProgram blitshader = mc.gameRenderer.blitShader;
		blitshader.addSampler("DiffuseSampler", buffer.getColorTexture());

		double w = mc.getWindow().getWidth();
		double h = mc.getWindow().getHeight();
		float ws = (float) buffer.viewWidth / (float) buffer.width;
		float hs = (float) buffer.viewHeight / (float) buffer.height;

		RenderSystem.enableBlend();
		RenderSystem.blendFuncSeparate(GlStateManager.SrcFactor.SRC_ALPHA, GlStateManager.DstFactor.ONE_MINUS_SRC_ALPHA, GlStateManager.SrcFactor.ZERO, GlStateManager.DstFactor.ONE);

		GlStateManager._colorMask(true, true, true, false);
		GlStateManager._disableDepthTest();
		GlStateManager._depthMask(false);
		GlStateManager._viewport(0, 0, (int) w, (int) h);

		blitshader.bind();
		Tesselator tessellator = RenderSystem.renderThreadTesselator();
		BufferBuilder bufferBuilder = tessellator.getBuffer();
		bufferBuilder.begin(VertexFormat.DrawMode.QUADS, DefaultVertexFormat.POSITION_TEXTURE_COLOR);
		bufferBuilder.vertex(0, h, 0).texture(0f, 0f).color(255, 255, 255, 255).next();
		bufferBuilder.vertex(w, h, 0).texture(ws, 0f).color(255, 255, 255, 255).next();
		bufferBuilder.vertex(w, 0, 0).texture(ws, hs).color(255, 255, 255, 255).next();
		bufferBuilder.vertex(0, 0, 0).texture(0f, hs).color(255, 255, 255, 255).next();
		BufferRenderer.draw(bufferBuilder.end());
		blitshader.unbind();

		GlStateManager._depthMask(true);
		GlStateManager._colorMask(true, true, true, true);

		RenderSystem.disableBlend();
	}

	private void resizeShader() {
		shader.grow(mc.getWindow().getWidth(), mc.getWindow().getHeight());
		lastWidth = mc.getWindow().getWidth();
		lastHeight = mc.getWindow().getHeight();
	}
	
	public PostChain getShader() {
		return shader;
	}

	public void setShader(PostChain shader) {
		this.shader = shader;
	}
}
