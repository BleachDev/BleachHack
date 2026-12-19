/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.event.events;

import net.minecraft.client.renderer.VertexConsumerProvider;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.world.entity.Entity;
import org.bleachhack.event.Event;

public class EventEntityRender extends Event {

	public static class Single extends EventEntityRender {

		protected Entity entity;
		protected PoseStack matrices;
		protected VertexConsumerProvider vertex;

		public Entity getEntity() {
			return entity;
		}

		public PoseStack getMatrix() {
			return matrices;
		}

		public VertexConsumerProvider getVertex() {
			return vertex;
		}

		public static class Pre extends Single {

			public Pre(Entity entity, PoseStack matrices, VertexConsumerProvider vertex) {
				this.entity = entity;
				this.matrices = matrices;
				this.vertex = vertex;
			}

			public void setMatrix(PoseStack matrices) {
				this.matrices = matrices;
			}

			public void setVertex(VertexConsumerProvider vertex) {
				this.vertex = vertex;
			}

			public void setEntity(Entity entity) {
				this.entity = entity;
			}
		}

		public static class Post extends Single {

			public Post(Entity entity, PoseStack matrices, VertexConsumerProvider vertex) {
				this.entity = entity;
				this.matrices = matrices;
				this.vertex = vertex;
			}
		}

		public static class Label extends Single {

			public Label(Entity entity, PoseStack matrices, VertexConsumerProvider vertex) {
				this.entity = entity;
				this.matrices = matrices;
				this.vertex = vertex;
			}

			public void setMatrix(PoseStack matrices) {
				this.matrices = matrices;
			}

			public void setVertex(VertexConsumerProvider vertex) {
				this.vertex = vertex;
			}
		}
	}

	public static class PreAll extends EventEntityRender {
	}

	public static class PostAll extends EventEntityRender {
	}
}
