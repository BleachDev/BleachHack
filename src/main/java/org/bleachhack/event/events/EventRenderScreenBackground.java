/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.event.events;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import com.mojang.blaze3d.vertex.PoseStack;
import org.bleachhack.event.Event;

public class EventRenderScreenBackground extends Event {
	
	public GuiGraphicsExtractor context;

	public EventRenderScreenBackground(GuiGraphicsExtractor context) {
		this.context = context;
	}

	public PoseStack getMatrices() {
		return context.pose();
	}
}
