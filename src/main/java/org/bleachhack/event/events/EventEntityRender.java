/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.event.events;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.Entity;
import org.bleachhack.event.Event;

public class EventEntityRender extends Event {

	public static class Single extends EventEntityRender {

		protected Entity entity;
		protected PoseStack matrices;
		protected SubmitNodeCollector collector;

		public Entity getEntity() {
			return entity;
		}

		public PoseStack getMatrix() {
			return matrices;
		}

		public SubmitNodeCollector getCollector() {
			return collector;
		}

		public static class Pre extends Single {

			public Pre(Entity entity, PoseStack matrices, SubmitNodeCollector collector) {
				this.entity = entity;
				this.matrices = matrices;
				this.collector = collector;
			}

			public void setCollector(SubmitNodeCollector collector) {
				this.collector = collector;
			}

			public void setMatrix(PoseStack matrices) {
				this.matrices = matrices;
			}

			public void setEntity(Entity entity) {
				this.entity = entity;
			}
		}

		public static class Post extends Single {

			public Post(Entity entity, PoseStack matrices, SubmitNodeCollector collector) {
				this.entity = entity;
				this.matrices = matrices;
				this.collector = collector;
			}

			public void setCollector(SubmitNodeCollector collector) {
				this.collector = collector;
			}
		}

		public static class Label extends Single {

			public Label(Entity entity, PoseStack matrices, SubmitNodeCollector collector) {
				this.entity = entity;
				this.matrices = matrices;
				this.collector = collector;
			}

			public void setCollector(SubmitNodeCollector collector) {
				this.collector = collector;
			}

			public void setMatrix(PoseStack matrices) {
				this.matrices = matrices;
			}

			public void setMatrix(PoseStack matrices) {
				this.matrices = matrices;
			}
		}
	}

	public static class PreAll extends EventEntityRender {
	}

	public static class PostAll extends EventEntityRender {
	}
}
