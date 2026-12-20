/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.module;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public enum ModuleCategory {
	PLAYER(Items.ARMOR_STAND),
	RENDER(Items.STAINED_GLASS.yellow()),
	COMBAT(Items.TOTEM_OF_UNDYING),
	MOVEMENT(Items.POTION),
	EXPLOITS(Items.REPEATING_COMMAND_BLOCK),
	MISC(Items.NAUTILUS_SHELL),
	WORLD(Items.GRASS_BLOCK);
	
	// 26.3: an ItemStack can't be made while the game is still starting up ("Components not bound yet"),
	// so the icon is built the first time it's asked for.
	private final Item icon;
	private ItemStack item;
	
	ModuleCategory(Item icon) {
		this.icon = icon;
	}
	
	public ItemStack getItem() {
		if (item == null) item = new ItemStack(icon);
		return item;
	}
}
