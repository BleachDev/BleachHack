/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.event.events;

import net.minecraft.world.level.block.entity.BlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import org.bleachhack.event.Event;

public class EventBlockEntityRender extends Event {

	public static class Single extends EventBlockEntityRender {

		protected BlockEntity blockEntity;
		protected PoseStack matrices;
		protected SubmitNodeCollector collector;

		public BlockEntity getBlockEntity() {
			return blockEntity;
		}

		public PoseStack getMatrices() {
			return matrices;
		}

		public SubmitNodeCollector getCollector() {
			return collector;
		}

		public static class Pre extends Single {

			public Pre(BlockEntity blockEntity, PoseStack matrices, SubmitNodeCollector collector) {
				this.blockEntity = blockEntity;
				this.matrices = matrices;
				this.collector = collector;
			}

			public void setBlockEntity(BlockEntity blockEntity) {
				this.blockEntity = blockEntity;
			}

			public void setMatrices(PoseStack matrices){
				this.matrices = matrices;
			}

			public void setCollector(SubmitNodeCollector collector) {
				this.collector = collector;
			}
		}

		public static class Post extends Single {
			public Post(BlockEntity blockEntity, PoseStack matrices, SubmitNodeCollector collector) {
				this.blockEntity = blockEntity;
				this.matrices = matrices;
				this.collector = collector;
			}

			public void setCollector(SubmitNodeCollector collector) {
				this.collector = collector;
			}
		}
	}

	public static class PreAll extends EventEntityRender {
	}

	public static class PostAll extends EventEntityRender {
	}
}
