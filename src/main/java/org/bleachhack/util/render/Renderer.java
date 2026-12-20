/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.util.render;

import org.joml.Matrix4fStack;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.bleachhack.util.render.color.LineColor;
import org.bleachhack.util.render.color.QuadColor;

/*
 * 26.3: the immediate-mode Tesselator/BufferBuilder path is gone. World-space
 * shapes now go through the Gizmos API, which the vanilla debug renderers use.
 * BleachHack's world-render events fire inside the frame's gizmo collector
 * scope, so a Gizmos call made here is drawn on the current frame.
 *
 * A gizmo cuboid/line takes a single ARGB colour, so the per-face and per-vertex
 * gradients the old renderer supported collapse to the colour's first vertex.
 * Face exclusion (excludeDirs) is no longer honoured; the whole box is drawn.
 */
public class Renderer {

	private static int argb(int[] c) {
		return (c[3] & 0xff) << 24 | (c[0] & 0xff) << 16 | (c[1] & 0xff) << 8 | (c[2] & 0xff);
	}

	private static int quadArgb(QuadColor color) {
		return argb(color.getColor(0));
	}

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
		if (!FrustumUtils.isBoxVisible(box))
			return;

		Gizmos.cuboid(box, GizmoStyle.strokeAndFill(quadArgb(outlineColor), lineWidth, quadArgb(fillColor)));
	}

	// -------------------- Fill Boxes --------------------

	public static void drawBoxFill(BlockPos blockPos, QuadColor color, Direction... excludeDirs) {
		drawBoxFill(new AABB(blockPos), color, excludeDirs);
	}

	public static void drawBoxFill(AABB box, QuadColor color, Direction... excludeDirs) {
		if (!FrustumUtils.isBoxVisible(box))
			return;

		Gizmos.cuboid(box, GizmoStyle.fill(quadArgb(color)));
	}

	// -------------------- Outline Boxes --------------------

	public static void drawBoxOutline(BlockPos blockPos, QuadColor color, float lineWidth, Direction... excludeDirs) {
		drawBoxOutline(new AABB(blockPos), color, lineWidth, excludeDirs);
	}

	public static void drawBoxOutline(AABB box, QuadColor color, float lineWidth, Direction... excludeDirs) {
		if (!FrustumUtils.isBoxVisible(box))
			return;

		Gizmos.cuboid(box, GizmoStyle.stroke(quadArgb(color), lineWidth));
	}

	// -------------------- Quads --------------------

	public static void drawQuadFill(double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, int cullMode, QuadColor color) {
		if (!FrustumUtils.isPointVisible(x1, y1, z1) && !FrustumUtils.isPointVisible(x2, y2, z2)
				&& !FrustumUtils.isPointVisible(x3, y3, z3) && !FrustumUtils.isPointVisible(x4, y4, z4)) {
			return;
		}

		Gizmos.rect(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), new Vec3(x3, y3, z3), new Vec3(x4, y4, z4),
				GizmoStyle.fill(quadArgb(color)));
	}

	public static void drawQuadOutline(double x1, double y1, double z1, double x2, double y2, double z2, double x3, double y3, double z3, double x4, double y4, double z4, float lineWidth, QuadColor color) {
		if (!FrustumUtils.isPointVisible(x1, y1, z1) && !FrustumUtils.isPointVisible(x2, y2, z2)
				&& !FrustumUtils.isPointVisible(x3, y3, z3) && !FrustumUtils.isPointVisible(x4, y4, z4)) {
			return;
		}

		Gizmos.rect(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), new Vec3(x3, y3, z3), new Vec3(x4, y4, z4),
				GizmoStyle.stroke(quadArgb(color), lineWidth));
	}

	// -------------------- Lines --------------------

	public static void drawLine(double x1, double y1, double z1, double x2, double y2, double z2, LineColor color, float width) {
		if (!FrustumUtils.isPointVisible(x1, y1, z1) && !FrustumUtils.isPointVisible(x2, y2, z2)) {
			return;
		}

		int c = argb(color.getColor((float) x1, (float) y1, (float) z1, 0));
		Gizmos.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), c, width);
	}

	// -------------------- Utils --------------------

	/*
	 * 26.3: kept for the few callers that still build a camera-relative matrix to
	 * draw their own geometry. The gizmo helpers above take world coordinates, so
	 * new code should prefer them.
	 */
	public static Matrix4fStack matrixFrom(double x, double y, double z) {
		Matrix4fStack matrices = new Matrix4fStack(16);

		Camera camera = Minecraft.getInstance().gameRenderer.mainCamera();
		matrices.rotateX((float) Math.toRadians(camera.xRot()));
		matrices.rotateY((float) Math.toRadians(camera.yRot() + 180.0F));
		matrices.translate(
				(float) (x - camera.position().x),
				(float) (y - camera.position().y),
				(float) (z - camera.position().z));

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

	// Kept as no-ops: the Gizmos pipeline manages its own GL state.
	public static void setup() {
	}

	public static void cleanup() {
	}
}
