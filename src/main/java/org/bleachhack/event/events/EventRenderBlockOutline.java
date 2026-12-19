/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.event.events;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.client.renderer.VertexConsumer;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.core.BlockPos;
import org.bleachhack.event.Event;

public class EventRenderBlockOutline extends Event {

	private PoseStack matrices;
	private VertexConsumer vertexConsumer;
	private BlockPos pos;
	private BlockState state;

	public EventRenderBlockOutline(PoseStack matrices, VertexConsumer vertexConsumer, BlockPos pos, BlockState state) {
		this.matrices = matrices;
		this.vertexConsumer = vertexConsumer;
		this.pos = pos;
		this.state = state;
	}

	public PoseStack getMatrices() {
		return matrices;
	}

	public void setMatrices(PoseStack matrices) {
		this.matrices = matrices;
	}

	public VertexConsumer getVertexConsumer() {
		return vertexConsumer;
	}

	public void setVertexConsumer(VertexConsumer vertexConsumer) {
		this.vertexConsumer = vertexConsumer;
	}

	public BlockPos getPos() {
		return pos;
	}

	public void setPos(BlockPos pos) {
		this.pos = pos;
	}

	public BlockState getState() {
		return state;
	}

	public void setState(BlockState state) {
		this.state = state;
	}


}
