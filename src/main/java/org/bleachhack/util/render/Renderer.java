/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.util.render;

import net.minecraft.client.Camera;
import net.minecraft.util.Mth;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import net.minecraft.core.*;
import net.minecraft.world.phys.*;
import org.bleachhack.util.Boxes;
import org.bleachhack.util.render.color.LineColor;
import org.bleachhack.util.render.color.QuadColor;

public class Renderer {

	// -------------------- Fill + Outline Boxes --------------------

	public static void drawBoxBoth(BlockPos blockPos, QuadColor color, float lineWidth, Direction... excludeDirs) {
		drawBoxBoth(new AABB(blockPos), color, lineWidth, excludeDirs);
	}

	public static void drawBoxBoth(AABB box, QuadColor color, float lineWidth, Direction... excludeDirs) {
		QuadColor outlineColor = color.clone();
		outlineColor.overwriteAlpha(255);

		drawBoxBoth(box, color, outlineColor, lineWidth, excludeDirs);
	}

	public static void drawBoxBoth(BlockPos blockPos, QuadColor fillColor, QuadColor outlineColor, float lineWidth, Direction... excludeDirs) {
		drawBoxBoth(new AABB(blockPos), fillColor, outlineColor, lineWidth, excludeDirs);
	}

	public static void drawBoxBoth(AABB box, QuadColor fillColor, QuadColor outlineColor, float lineWidth, Direction... excludeDirs) {
		drawBoxFill(box, fillColor, excludeDirs);
		drawBoxOutline(box, outlineColor, lineWidth, excludeDirs);
	}

	// -------------------- Fill Boxes --------------------

	public static void drawBoxFill(BlockPos blockPos, QuadColor color, Direction... excludeDirs) {
		drawBoxFill(new AABB(blockPos), color, excludeDirs);
	}

	public static void drawBoxFill(AABB box, QuadColor color, Direction... excludeDirs) {
		if (!FrustumUtils.isBoxVisible(box)) {
			return;
		}

		setup();

		PoseStack matrices = matrixFrom(box.minX, box.minY, box.minZ);

		Tesselator tessellator = Tesselator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		// Fill
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		buffer.begin(VertexFormat.DrawMode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		Vertexer.vertexBoxQuads(matrices, buffer, Boxes.moveToZero(box), color, excludeDirs);
		tessellator.draw();

		cleanup();
	}

	// -------------------- Outline Boxes --------------------

	public static void drawBoxOutline(BlockPos blockPos, QuadColor color, float lineWidth, Direction... excludeDirs) {
		drawBoxOutline(new AABB(blockPos), color, lineWidth, excludeDirs);
	}

	public static void drawBoxOutline(AABB box, QuadColor color, float lineWidth, Direction... excludeDirs) {
		if (!FrustumUtils.isBoxVisible(box)) {
			return;
		}

		setup();

		PoseStack matrices = matrixFrom(box.minX, box.minY, box.minZ);

		Tesselator tessellator = Tesselator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		// Outline
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
		RenderSystem.setLineState(lineWidth);

		buffer.begin(VertexFormat.DrawMode.LINES, DefaultVertexFormat.LINES);
		Vertexer.vertexBoxLines(matrices, buffer, Boxes.moveToZero(box), color, excludeDirs);
		tessellator.draw();

		RenderSystem.enableCull();

		cleanup();
	}

	// -------------------- Quads --------------------

	public static void drawQuadFill(double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, int cullMode, QuadColor color) {
		if (!FrustumUtils.isPointVisible(x1, y1, z1) && !FrustumUtils.isPointVisible(x2, y2, z2)
				&& !FrustumUtils.isPointVisible(x3, y3, z3) && !FrustumUtils.isPointVisible(x4, y4, z4)) {
			return;
		}

		setup();

		PoseStack matrices = matrixFrom(x1, y1, z1);

		Tesselator tessellator = Tesselator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		// Fill
		RenderSystem.setShader(GameRenderer::getPositionColorProgram);

		buffer.begin(VertexFormat.DrawMode.QUADS, DefaultVertexFormat.POSITION_COLOR);
		Vertexer.vertexQuad(matrices, buffer,
				0f, 0f, 0f,
				(float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1),
				(float) (x3 - x1), (float) (y3 - y1), (float) (z3 - z1),
				(float) (x4 - x1), (float) (y4 - y1), (float) (z4 - z1),
				cullMode, color);
		tessellator.draw();

		cleanup();
	}

	public static void drawQuadOutline(double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, float lineWidth, QuadColor color) {
		if (!FrustumUtils.isPointVisible(x1, y1, z1) && !FrustumUtils.isPointVisible(x2, y2, z2)
				&& !FrustumUtils.isPointVisible(x3, y3, z3) && !FrustumUtils.isPointVisible(x4, y4, z4)) {
			return;
		}

		setup();

		PoseStack matrices = matrixFrom(x1, y1, z1);

		Tesselator tessellator = Tesselator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		int[] colors = color.getAllColors();

		// Outline
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
		RenderSystem.setLineState(lineWidth);

		buffer.begin(VertexFormat.DrawMode.LINES, DefaultVertexFormat.LINES);
		Vertexer.vertexLine(matrices, buffer, 0f, 0f, 0f, (float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1), LineColor.gradient(colors[0], colors[1]));
		Vertexer.vertexLine(matrices, buffer, (float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1), (float) (x3 - x1), (float) (y3 - y1), (float) (z3 - z1), LineColor.gradient(colors[1], colors[2]));
		Vertexer.vertexLine(matrices, buffer, (float) (x3 - x1), (float) (y3 - y1), (float) (z3 - z1), (float) (x4 - x1), (float) (y4 - y1), (float) (z4 - z1), LineColor.gradient(colors[2], colors[3]));
		Vertexer.vertexLine(matrices, buffer, (float) (x4 - x1), (float) (y4 - y1), (float) (z4 - z1), 0f, 0f, 0f, LineColor.gradient(colors[3], colors[0]));
		tessellator.draw();

		RenderSystem.enableCull();
		cleanup();
	}

	// -------------------- Lines --------------------

	public static void drawLine(double x1, double y1, double z1, double x2, double y2, double z2, LineColor color, float width) {
		if (!FrustumUtils.isPointVisible(x1, y1, z1) && !FrustumUtils.isPointVisible(x2, y2, z2)) {
			return;
		}

		setup();

		PoseStack matrices = matrixFrom(x1, y1, z1);

		Tesselator tessellator = Tesselator.getInstance();
		BufferBuilder buffer = tessellator.getBuffer();

		// Line
		RenderSystem.disableDepthTest();
		RenderSystem.disableCull();
		RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
		RenderSystem.setLineState(width);

		buffer.begin(VertexFormat.DrawMode.LINES, DefaultVertexFormat.LINES);
		Vertexer.vertexLine(matrices, buffer, 0f, 0f, 0f, (float) (x2 - x1), (float) (y2 - y1), (float) (z2 - z1), color);
		tessellator.draw();

		RenderSystem.enableCull();
		RenderSystem.enableDepthTest();
		cleanup();
	}

	// -------------------- Utils --------------------

	public static PoseStack matrixFrom(double x, double y, double z) {
		PoseStack matrices = new PoseStack();

		Camera camera = Minecraft.getInstance().gameRenderer.getMainCamera();
		matrices.multiply(Axis.POSITIVE_X.rotationDegrees(camera.xRot()));
		matrices.multiply(Axis.POSITIVE_Y.rotationDegrees(camera.yRot() + 180.0F));

		matrices.translate(x - camera.getPosition().x, y - camera.getPosition().y, z - camera.getPosition().z);

		return matrices;
	}

	public static Vec3 getInterpolationOffset(Entity e) {
		if (Minecraft.getInstance().isPaused()) {
			return Vec3.ZERO;
		}

		double tickDelta = Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(true);
		return new Vec3(
				e.getX() - Mth.lerp(tickDelta, e.xOld, e.getX()),
				e.getY() - Mth.lerp(tickDelta, e.yOld, e.getY()),
				e.getZ() - Mth.lerp(tickDelta, e.zOld, e.getZ()));
	}

	public static void setup() {
		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
	}

	public static void cleanup() {
		RenderSystem.disableBlend();
	}
}
