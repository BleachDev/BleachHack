/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.module.mods;

import org.bleachhack.event.events.EventPacket;
import org.bleachhack.eventbus.BleachSubscribe;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleCategory;

import net.minecraft.network.protocol.game.ServerboundSignUpdatePacket;

public class ColorSigns extends Module {

	public ColorSigns() {
		super("ColorSigns", KEY_UNBOUND, ModuleCategory.EXPLOITS, "Allows you to use colors on signs on NON-PAPER servers (use \"&\" for color symbols).");
	}

	/* This works because the code to strip invalid characters from signs is flawed
	 * because it uses a replaceAll for all the formatting codes instead of matching
	 * all sections symbols, which means you can basically "stack" two formatting
	 * codes ontop of eachother like "&&66", it will when search and find the middle
	 * one and remove it to leave "&6" left which is still a valid formatting code.
	 * Paper has a patch for it to correct it so it doesn't work there */
	@BleachSubscribe
	public void onPacketSend(EventPacket.Send event) {
		if (event.getPacket() instanceof ServerboundSignUpdatePacket) {
			ServerboundSignUpdatePacket p = (ServerboundSignUpdatePacket) event.getPacket();

			// 26.3: the lines are an immutable list on a record, so swap in a rewritten copy.
			p.lines = p.lines().stream()
					.map(line -> line.replaceAll("(?i)§|&([0-9A-FK-OR])", "§§$1$1"))
					.toList();
		}
	}
}
