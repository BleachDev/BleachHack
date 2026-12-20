/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.util.world;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;

/** 26.3: enchantments are registry entries, so lookups go through the client's registries. */
public class EnchantUtils {

	public static Holder<Enchantment> holder(ResourceKey<Enchantment> key) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null)
			return null;

		return mc.level.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(key);
	}

	public static int level(ResourceKey<Enchantment> key, ItemStack stack) {
		Holder<Enchantment> holder = holder(key);
		return holder == null || stack.isEmpty() ? 0 : EnchantmentHelper.getItemEnchantmentLevel(holder, stack);
	}

	/** Sum of every enchantment level on the item. */
	public static int totalLevels(ItemStack stack) {
		return stack.getEnchantments().entrySet().stream().mapToInt(e -> e.getIntValue()).sum();
	}
}
