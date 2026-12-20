/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import net.minecraft.client.player.FirstPersonHandsAndItems;
import net.minecraft.world.item.ItemStack;

// 26.3: the held items and their equip heights moved to LocalPlayer.firstPersonHandsAndItems().
@Mixin(FirstPersonHandsAndItems.class)
public interface AccessorHeldItemRenderer {

	@Accessor
	void setMainHandItem(ItemStack value);

	@Accessor
	void setOffHandItem(ItemStack value);

	@Accessor
	float getMainHandHeight();

	@Accessor
	void setMainHandHeight(float value);

	@Accessor
	float getOffHandHeight();

	@Accessor
	void setOffHandHeight(float value);
}
