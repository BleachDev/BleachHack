package org.bleachhack.util.render;

import net.minecraft.client.renderer.VertexConsumer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.util.Mth;
import org.apache.commons.lang3.ArrayUtils;
import org.bleachhack.util.render.color.LineColor;
import org.bleachhack.util.render.color.QuadColor;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public class Vertexer {
	
	public static final int CULL_BACK = 0;
	public static final int CULL_FRONT = 1;
	public static final int CULL_NONE = 2;

	public static void vertexBoxQuads(MatrixStack matrixStack, VertexConsumer vertexConsumer, Box box, QuadColor quadColor, Direction... excludeDirs) {
		float x1 = (float) box.minX;
		float y1 = (float) box.minY;
		float z1 = (float) box.minZ;
		float x2 = (float) box.maxX;
		float y2 = (float) box.maxY;
		float z2 = (float) box.maxZ;

		int cullMode = excludeDirs.length == 0 ? CULL_BACK : CULL_NONE;

		if (!ArrayUtils.contains(excludeDirs, Direction.DOWN)) {
			vertexQuad(matrixStack, vertexConsumer, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2, cullMode, quadColor);
		}

		if (!ArrayUtils.contains(excludeDirs, Direction.WEST)) {
			vertexQuad(matrixStack, vertexConsumer, x1, y1, z2, x1, y2, z2, x1, y2, z1, x1, y1, z1, cullMode, quadColor);
		}

		if (!ArrayUtils.contains(excludeDirs, Direction.EAST)) {
			vertexQuad(matrixStack, vertexConsumer, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2, cullMode, quadColor);
		}

		if (!ArrayUtils.contains(excludeDirs, Direction.NORTH)) {
			vertexQuad(matrixStack, vertexConsumer, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1, cullMode, quadColor);
		}

		if (!ArrayUtils.contains(excludeDirs, Direction.SOUTH)) {
			vertexQuad(matrixStack, vertexConsumer, x2, y1, z2, x2, y2, z2, x1, y2, z2, x1, y1, z2, cullMode, quadColor);
		}

		if (!ArrayUtils.contains(excludeDirs, Direction.UP)) {
			vertexQuad(matrixStack, vertexConsumer, x1, y2, z2, x2, y2, z2, x2, y2, z1, x1, y2, z1, cullMode, quadColor);
		}
	}

	public static void vertexQuad(MatrixStack matrixStack, VertexConsumer vertexConsumer, float x1, float y1, float z1, float x2, float y2, float z2, float x3, float y3, float z3, float x4, float y4, float z4, int cullMode, QuadColor quadColor) {
		int[] color = quadColor.getAllColors();

		if (cullMode != CULL_FRONT) {
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x1, y1, z1).color(color[0], color[1], color[2], color[3]).next();
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x2, y2, z2).color(color[4], color[5], color[6], color[7]).next();
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x3, y3, z3).color(color[8], color[9], color[10], color[11]).next();
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x4, y4, z4).color(color[12], color[13], color[14], color[15]).next();
		}

		if (cullMode != CULL_BACK) {
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x4, y4, z4).color(color[0], color[1], color[2], color[3]).next();
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x3, y3, z3).color(color[4], color[5], color[6], color[7]).next();
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x2, y2, z2).color(color[8], color[9], color[10], color[11]).next();
			vertexConsumer.vertex(matrixStack.peek().getPositionMatrix(), x1, y1, z1).color(color[12], color[13], color[14], color[15]).next();
		}
	}

	public static void vertexBoxLines(MatrixStack matrixStack, VertexConsumer vertexConsumer, Box box, QuadColor quadColor, Direction... excludeDirs) {
		float x1 = (float) box.minX;
		float y1 = (float) box.minY;
		float z1 = (float) box.minZ;
		float x2 = (float) box.maxX;
		float y2 = (float) box.maxY;
		float z2 = (float) box.maxZ;

		boolean exDown = ArrayUtils.contains(excludeDirs, Direction.DOWN);
		boolean exWest = ArrayUtils.contains(excludeDirs, Direction.WEST);
		boolean exEast = ArrayUtils.contains(excludeDirs, Direction.EAST);
		boolean exNorth = ArrayUtils.contains(excludeDirs, Direction.NORTH);
		boolean exSouth = ArrayUtils.contains(excludeDirs, Direction.SOUTH);
		boolean exUp = ArrayUtils.contains(excludeDirs, Direction.UP);

		int[] color = quadColor.getAllColors();

		if (!exDown) {
			vertexLine(matrixStack, vertexConsumer, x1, y1, z1, x2, y1, z1, LineColor.single(color[0], color[1], color[2], color[3]));
			vertexLine(matrixStack, vertexConsumer, x2, y1, z1, x2, y1, z2, LineColor.single(color[4], color[5], color[6], color[7]));
			vertexLine(matrixStack, vertexConsumer, x2, y1, z2, x1, y1, z2, LineColor.single(color[8], color[9], color[10], color[11]));
			vertexLine(matrixStack, vertexConsumer, x1, y1, z2, x1, y1, z1, LineColor.single(color[12], color[13], color[14], color[15]));
		}

		if (!exWest) {
			if (exDown) vertexLine(matrixStack, vertexConsumer, x1, y1, z1, x1, y1, z2, LineColor.single(color[0], color[1], color[2], color[3]));
			vertexLine(matrixStack, vertexConsumer, x1, y1, z2, x1, y2, z2, LineColor.single(color[4], color[5], color[6], color[7]));
			vertexLine(matrixStack, vertexConsumer, x1, y1, z1, x1, y2, z1, LineColor.single(color[8], color[9], color[10], color[11]));
			if (exUp) vertexLine(matrixStack, vertexConsumer, x1, y2, z1, x1, y2, z2, LineColor.single(color[12], color[13], color[14], color[15]));
		}

		if (!exEast) {
			if (exDown) vertexLine(matrixStack, vertexConsumer, x2, y1, z1, x2, y1, z2, LineColor.single(color[0], color[1], color[2], color[3]));
			vertexLine(matrixStack, vertexConsumer, x2, y1, z2, x2, y2, z2, LineColor.single(color[4], color[5], color[6], color[7]));
			vertexLine(matrixStack, vertexConsumer, x2, y1, z1, x2, y2, z1, LineColor.single(color[8], color[9], color[10], color[11]));
			if (exUp) vertexLine(matrixStack, vertexConsumer, x2, y2, z1, x2, y2, z2, LineColor.single(color[12], color[13], color[14], color[15]));
		}

		if (!exNorth) {
			if (exDown) vertexLine(matrixStack, vertexConsumer, x1, y1, z1, x2, y1, z1, LineColor.single(color[0], color[1], color[2], color[3]));
			if (exEast) vertexLine(matrixStack, vertexConsumer, x2, y1, z1, x2, y2, z1, LineColor.single(color[4], color[5], color[6], color[7]));
			if (exWest) vertexLine(matrixStack, vertexConsumer, x1, y1, z1, x1, y2, z1, LineColor.single(color[8], color[9], color[10], color[11]));
			if (exUp) vertexLine(matrixStack, vertexConsumer, x1, y2, z1, x2, y2, z1, LineColor.single(color[12], color[13], color[14], color[15]));
		}

		if (!exSouth) {
			if (exDown) vertexLine(matrixStack, vertexConsumer, x1, y1, z2, x2, y1, z2, LineColor.single(color[0], color[1], color[2], color[3]));
			if (exEast) vertexLine(matrixStack, vertexConsumer, x2, y1, z2, x2, y2, z2, LineColor.single(color[4], color[5], color[6], color[7]));
			if (exWest) vertexLine(matrixStack, vertexConsumer, x1, y1, z2, x1, y2, z2, LineColor.single(color[8], color[9], color[10], color[11]));
			if (exUp) vertexLine(matrixStack, vertexConsumer, x1, y2, z2, x2, y2, z2, LineColor.single(color[12], color[13], color[14], color[15]));
		}

		if (!exUp) {
			vertexLine(matrixStack, vertexConsumer, x1, y2, z1, x2, y2, z1, LineColor.single(color[0], color[1], color[2], color[3]));
			vertexLine(matrixStack, vertexConsumer, x2, y2, z1, x2, y2, z2, LineColor.single(color[4], color[5], color[6], color[7]));
			vertexLine(matrixStack, vertexConsumer, x2, y2, z2, x1, y2, z2, LineColor.single(color[8], color[9], color[10], color[11]));
			vertexLine(matrixStack, vertexConsumer, x1, y2, z2, x1, y2, z1, LineColor.single(color[12], color[13], color[14], color[15]));
		}
	}

	public static void vertexLine(MatrixStack matrixStack, VertexConsumer vertexConsumer, float x1, float y1, float z1, float x2, float y2, float z2, LineColor lineColor) {
		Matrix4f model = matrixStack.peek().getPositionMatrix();
		Matrix3f normal = matrixStack.peek().getNormalMatrix();

		Vector3f normalVec = getNormal(x1, y1, z1, x2, y2, z2);

		int[] color1 = lineColor.getColor(x1, y1, z1, 0);
		int[] color2 = lineColor.getColor(x2, y2, z2, 1);

		vertexConsumer.vertex(model, x1, y1, z1).color(color1[0], color1[1], color1[2], color1[3]).normal(normal, normalVec.x(), normalVec.y(), normalVec.z()).next();
		vertexConsumer.vertex(model, x2, y2, z2).color(color2[0], color2[1], color2[2], color2[3]).normal(normal, normalVec.x(), normalVec.y(), normalVec.z()).next();
	}

	public static Vector3f getNormal(float x1, float y1, float z1, float x2, float y2, float z2) {
		float xNormal = x2 - x1;
		float yNormal = y2 - y1;
		float zNormal = z2 - z1;
		float normalSqrt = Mth.sqrt(xNormal * xNormal + yNormal * yNormal + zNormal * zNormal);

		return new Vector3f(xNormal / normalSqrt, yNormal / normalSqrt, zNormal / normalSqrt);
	}

}
