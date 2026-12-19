package org.bleachhack.util.shader;

import java.util.List;

import org.joml.Quaternionf;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

import net.minecraft.client.gui.Font;
import net.minecraft.client.model.Model;
import net.minecraft.client.renderer.OrderedSubmitNodeCollector;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.block.MovingBlockRenderState;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.gizmos.DrawableGizmoPrimitives;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.state.level.QuadParticleRenderState;
import net.minecraft.client.renderer.texture.UvMapping;
import net.minecraft.client.resources.model.geometry.ItemQuads;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ColorVertexConsumerProvider {

	public SubmitNodeCollector wrap(SubmitNodeCollector delegate, int red, int green, int blue, int alpha) {
		return new ColorCollector(delegate, red, green, blue, alpha, true);
	}

	public SubmitNodeCollector nop(SubmitNodeCollector delegate) {
		return new ColorCollector(delegate, 0, 0, 0, 0, false);
	}

	private static class ColorCollector implements SubmitNodeCollector {

		private final SubmitNodeCollector delegate;
		private final int red;
		private final int green;
		private final int blue;
		private final int alpha;
		private final boolean enabled;

		ColorCollector(SubmitNodeCollector delegate, int red, int green, int blue, int alpha, boolean enabled) {
			this.delegate = delegate;
			this.red = red;
			this.green = green;
			this.blue = blue;
			this.alpha = alpha;
			this.enabled = enabled;
		}

		@Override
		public OrderedSubmitNodeCollector order(int order) {
			return new ColorOrderedCollector(delegate.order(order), red, green, blue, alpha, enabled);
		}

		@Override
		public void submitCustomGeometry(PoseStack pose, RenderType layer, SubmitNodeCollector.CustomGeometryRenderer renderer) {
			if (!enabled) {
				return;
			}

			delegate.submitCustomGeometry(pose, layer, renderer);
			delegate.submitCustomGeometry(pose, layer, (p, vc) -> renderer.render(p, new ColorVertexConsumer(vc, red, green, blue, alpha)));
		}

		@Override
		public void submitShadow(PoseStack pose, float radius, List<EntityRenderState.ShadowPiece> pieces) {
			delegate.submitShadow(pose, radius, pieces);
		}

		@Override
		public void submitNameTag(PoseStack pose, Vec3 pos, int offset, Component text, boolean shadow, int light, CameraRenderState camera) {
			delegate.submitNameTag(pose, pos, offset, text, shadow, light, camera);
		}

		@Override
		public void submitText(PoseStack pose, float x, float y, FormattedCharSequence text, boolean shadow, Font.DisplayMode displayMode, int light, int color, int backgroundColor, int outlineColor) {
			delegate.submitText(pose, x, y, text, shadow, displayMode, light, color, backgroundColor, outlineColor);
		}

		@Override
		public void submitTextBackground(PoseStack pose, float x0, float y0, float x1, float y1, int color, Font.DisplayMode displayMode, int light) {
			delegate.submitTextBackground(pose, x0, y0, x1, y1, color, displayMode, light);
		}

		@Override
		public void submitFlame(PoseStack pose, EntityRenderState state, Quaternionf rotation) {
			delegate.submitFlame(pose, state, rotation);
		}

		@Override
		public void submitLeash(PoseStack pose, EntityRenderState.LeashState state) {
			delegate.submitLeash(pose, state);
		}

		@Override
		public <S> void submitModel(Model<? super S> model, S state, PoseStack pose, RenderType layer, int light, int overlay, int color, UvMapping uvMapping, int order) {
			delegate.submitModel(model, state, pose, layer, light, overlay, color, uvMapping, order);
		}

		@Override
		public <S> void submitCrumblingOverlay(Model<? super S> model, S state, PoseStack pose, RenderType layer, int light, int overlay, int color, ModelFeatureRenderer.CrumblingOverlay crumbling) {
			delegate.submitCrumblingOverlay(model, state, pose, layer, light, overlay, color, crumbling);
		}

		@Override
		public void submitMovingBlock(PoseStack pose, MovingBlockRenderState state, int order) {
			delegate.submitMovingBlock(pose, state, order);
		}

		@Override
		public void submitBlockModel(PoseStack pose, RenderType layer, List<BlockStateModelPart> parts, int[] tints, int light, int overlay, int color) {
			delegate.submitBlockModel(pose, layer, parts, tints, light, overlay, color);
		}

		@Override
		public void submitBreakingBlockModel(PoseStack pose, List<BlockStateModelPart> parts, int progress, boolean bl) {
			delegate.submitBreakingBlockModel(pose, parts, progress, bl);
		}

		@Override
		public void submitShapeOutline(PoseStack pose, VoxelShape shape, RenderType layer, int color, float width, boolean bl) {
			delegate.submitShapeOutline(pose, shape, layer, color, width, bl);
		}

		@Override
		public void submitItem(PoseStack pose, ItemDisplayContext context, int light, int overlay, int seed, int[] tints, ItemQuads quads, ItemStackRenderState.FoilType foilType) {
			delegate.submitItem(pose, context, light, overlay, seed, tints, quads, foilType);
		}

		@Override
		public void submitQuadParticleGroup(QuadParticleRenderState state) {
			delegate.submitQuadParticleGroup(state);
		}

		@Override
		public void submitGizmoPrimitives(DrawableGizmoPrimitives.Group group, CameraRenderState camera, boolean bl) {
			delegate.submitGizmoPrimitives(group, camera, bl);
		}
	}

	private static class ColorOrderedCollector extends ColorCollector implements OrderedSubmitNodeCollector {

		ColorOrderedCollector(OrderedSubmitNodeCollector delegate, int red, int green, int blue, int alpha, boolean enabled) {
			super(delegate, red, green, blue, alpha, enabled);
		}
	}

	private static class ColorVertexConsumer implements VertexConsumer {

		private final VertexConsumer delegate;
		private final int red;
		private final int green;
		private final int blue;
		private final int alpha;

		ColorVertexConsumer(VertexConsumer delegate, int red, int green, int blue, int alpha) {
			this.delegate = delegate;
			this.red = red;
			this.green = green;
			this.blue = blue;
			this.alpha = alpha;
		}

		@Override
		public VertexConsumer addVertex(float x, float y, float z) {
			delegate.addVertex(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer setColor(int r, int g, int b, int a) {
			delegate.setColor(red, green, blue, alpha);
			return this;
		}

		@Override
		public VertexConsumer setColor(int packed) {
			delegate.setColor(red, green, blue, alpha);
			return this;
		}

		@Override
		public VertexConsumer setUv(float u, float v) {
			delegate.setUv(u, v);
			return this;
		}

		@Override
		public VertexConsumer setUv1(int u, int v) {
			delegate.setUv1(u, v);
			return this;
		}

		@Override
		public VertexConsumer setUv2(int u, int v) {
			delegate.setUv2(u, v);
			return this;
		}

		@Override
		public VertexConsumer setUv3(float u, float v) {
			delegate.setUv3(u, v);
			return this;
		}

		@Override
		public VertexConsumer setNormal(float x, float y, float z) {
			delegate.setNormal(x, y, z);
			return this;
		}

		@Override
		public VertexConsumer setLineWidth(float width) {
			delegate.setLineWidth(width);
			return this;
		}
	}
}
