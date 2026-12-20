/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.util.world;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.equipment.Equippable;

/**
 * 26.3: ArmorItem, ElytraItem, SwordItem, HoeItem and TieredItem are gone.
 * What an item is now comes from its components and tags.
 */
public class ItemTypes {

	private static final ResourceKey<?>[] PROTECTIONS = {
			Enchantments.PROTECTION, Enchantments.FIRE_PROTECTION, Enchantments.BLAST_PROTECTION,
			Enchantments.PROJECTILE_PROTECTION, Enchantments.FEATHER_FALLING };

	public static boolean isElytra(ItemStack stack) {
		return stack.has(DataComponents.GLIDER);
	}

	public static boolean isUsableElytra(ItemStack stack) {
		return LivingEntity.canGlideUsing(stack, EquipmentSlot.CHEST);
	}

	public static EquipmentSlot getSlot(ItemStack stack) {
		Equippable equippable = stack.get(DataComponents.EQUIPPABLE);
		return equippable == null ? null : equippable.slot();
	}

	/** Armor value the item gives when worn. */
	public static int getArmor(ItemStack stack) {
		EquipmentSlot slot = getSlot(stack);
		if (slot == null)
			return 0;

		double[] armor = { 0 };
		stack.forEachModifier(slot, (attribute, modifier) -> {
			if (attribute.is(Attributes.ARMOR))
				armor[0] += modifier.amount();
		});

		return (int) armor[0];
	}

	public static boolean isArmor(ItemStack stack) {
		EquipmentSlot slot = getSlot(stack);
		return slot != null && slot.isArmor() && getArmor(stack) > 0;
	}

	public static boolean isTool(ItemStack stack) {
		return stack.has(DataComponents.TOOL) || stack.has(DataComponents.WEAPON);
	}

	public static boolean isSword(ItemStack stack) {
		return stack.is(ItemTags.SWORDS);
	}

	public static boolean isHoe(ItemStack stack) {
		return stack.is(ItemTags.HOES);
	}

	/** Total levels of the protection type enchantments. */
	@SuppressWarnings("unchecked")
	public static int getProtectionLevels(ItemStack stack) {
		int levels = 0;
		for (ResourceKey<?> key: PROTECTIONS)
			levels += EnchantUtils.level((ResourceKey<Enchantment>) key, stack);

		return levels;
	}
}
