/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.event.events;

import org.bleachhack.event.Event;

/*
 * 26.3: world geometry is drawn through the Gizmos API (see Renderer), which is
 * global for the frame, so the event no longer carries a buffer or matrix stack.
 */
public class EventWorldRender extends Event {

	protected float partialTicks;

	public static class Pre extends EventWorldRender {

		public Pre(float partialTicks) {
			this.partialTicks = partialTicks;
		}
	}

	public static class Post extends EventWorldRender {

		public Post(float partialTicks) {
			this.partialTicks = partialTicks;
		}
	}

	public float getPartialTicks() {
		return partialTicks;
	}
}
