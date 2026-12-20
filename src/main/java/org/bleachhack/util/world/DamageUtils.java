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
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.CombatRules;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.ServerExplosion;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class DamageUtils {

	private static final Minecraft mc = Minecraft.getInstance();

	// 26.3: enchantment effects are data driven and only run on the server, so the client
	// estimates them from the vanilla enchantment levels.
	private static int level(ResourceKey<Enchantment> key, ItemStack stack) {
		return EnchantUtils.level(key, stack);
	}

	private static float modifierDamage(ItemStack stack) {
		float[] damage = { 0f };
		stack.forEachModifier(EquipmentSlot.MAINHAND, (attribute, modifier) -> {
			if (attribute.is(Attributes.ATTACK_DAMAGE))
				damage[0] += (float) modifier.amount();
		});

		return damage[0];
	}

	private static float enchantDamage(ItemStack stack, Entity target) {
		float bonus = 0f;
		int sharpness = level(Enchantments.SHARPNESS, stack);
		if (sharpness > 0)
			bonus += 0.5f * sharpness + 0.5f;

		if (target != null && target.getType().builtInRegistryHolder().is(EntityTypeTags.SENSITIVE_TO_SMITE))
			bonus += 2.5f * level(Enchantments.SMITE, stack);

		if (target != null && target.getType().builtInRegistryHolder().is(EntityTypeTags.SENSITIVE_TO_BANE_OF_ARTHROPODS))
			bonus += 2.5f * level(Enchantments.BANE_OF_ARTHROPODS, stack);

		return bonus;
	}

	private static int protection(Entity target, boolean explosion) {
		if (!(target instanceof LivingEntity living))
			return 0;

		int prot = 0;
		for (EquipmentSlot slot : EquipmentSlot.values()) {
			if (!slot.isArmor())
				continue;

			ItemStack stack = living.getItemBySlot(slot);
			prot += level(Enchantments.PROTECTION, stack);
			if (explosion)
				prot += 2 * level(Enchantments.BLAST_PROTECTION, stack);
		}

		return prot;
	}

	public static float getItemAttackDamage(ItemStack stack) {
		return 1f + modifierDamage(stack) + enchantDamage(stack, null);
	}

	public static float getAttackDamage(Player attacker, Entity target) {
		float cooldown = attacker.getAttackStrengthScale(0.5F);

		// 26.3: the held item's modifiers are already part of the attribute value.
		float damage = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE);

		damage *= 0.2f + cooldown * cooldown * 0.8f;
		float enchDamage = enchantDamage(attacker.getMainHandItem(), target) * cooldown;

		if (damage <= 0f && enchDamage <= 0f) {
			return 0f;
		}

		// Crits
		if (cooldown > 0.9
				&& attacker.fallDistance > 0.0F
				&& !attacker.onGround()
				&& !attacker.onClimbable()
				&& !attacker.isInWater()
				&& !attacker.hasEffect(MobEffects.BLINDNESS)
				&& !attacker.isPassenger()
				&& !attacker.isSprinting()
				&& target instanceof LivingEntity) {
			damage *= 1.5f;
		}

		damage += enchDamage;

		if (target instanceof LivingEntity) {
			LivingEntity livingTarget = (LivingEntity) target;
			// Armor
			DamageSource source = mc.level.damageSources().playerAttack(attacker);
			damage = CombatRules.getDamageAfterAbsorb(livingTarget, damage, source, livingTarget.getArmorValue(),
					(float) livingTarget.getAttributeValue(Attributes.ARMOR_TOUGHNESS));

			// Enchantments
			if (livingTarget.hasEffect(MobEffects.RESISTANCE)) {
				int resistance = 25 - (livingTarget.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
				float resistance_1 = damage * resistance;
				damage = Math.max(resistance_1 / 25f, 0f);
			}
		}

		if (damage <= 0f) {
			damage = 0f;
		} else {
			int protAmount = protection(target, false);
			if (protAmount > 0) {
				damage = CombatRules.getDamageAfterMagicAbsorb(damage, protAmount);
			}
		}

		return damage;
	}

	public static float getExplosionDamage(Vec3 explosionPos, float power, LivingEntity target) {
		if (mc.level.getDifficulty() == Difficulty.PEACEFUL)
			return 0f;

		double maxDist = power * 2;
		if (!mc.level.getEntities(null, new AABB(
				Mth.floor(explosionPos.x - maxDist - 1.0),
				Mth.floor(explosionPos.y - maxDist - 1.0),
				Mth.floor(explosionPos.z - maxDist - 1.0),
				Mth.floor(explosionPos.x + maxDist + 1.0),
				Mth.floor(explosionPos.y + maxDist + 1.0),
				Mth.floor(explosionPos.z + maxDist + 1.0))).contains(target)) {
			return 0f;
		}

		if (!target.isInvulnerable()) {
			double distExposure = Math.sqrt(target.distanceToSqr(explosionPos)) / maxDist;
			if (distExposure <= 1.0) {
				double xDiff = target.getX() - explosionPos.x;
				double yDiff = target.getEyeY() - explosionPos.y;
				double zDiff = target.getZ() - explosionPos.z;
				double diff = Math.sqrt(xDiff * xDiff + yDiff * yDiff + zDiff * zDiff);
				if (diff != 0.0) {
					double exposure = ServerExplosion.getSeenPercent(explosionPos, target);
					double finalExposure = (1.0 - distExposure) * exposure;

					float toDamage = (float) Math.floor((finalExposure * finalExposure + finalExposure) / 2.0 * 7.0 * maxDist + 1.0);

					if (target instanceof Player) {
						if (mc.level.getDifficulty() == Difficulty.EASY) {
							toDamage = Math.min(toDamage / 2f + 1f, toDamage);
						} else if (mc.level.getDifficulty() == Difficulty.HARD) {
							toDamage = toDamage * 3f / 2f;
						}
					}

					// Armor
					toDamage = CombatRules.getDamageAfterAbsorb(target, toDamage, mc.level.damageSources().explosion(null, null), target.getArmorValue(),
							(float) target.getAttribute(Attributes.ARMOR_TOUGHNESS).getValue());

					// Enchantments
					if (target.hasEffect(MobEffects.RESISTANCE)) {
						int resistance = 25 - (target.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
						float resistance_1 = toDamage * resistance;
						toDamage = Math.max(resistance_1 / 25f, 0f);
					}

					if (toDamage <= 0f) {
						toDamage = 0f;
					} else {
						int protAmount = protection(target, true);
						if (protAmount > 0) {
							toDamage = CombatRules.getDamageAfterMagicAbsorb(toDamage, protAmount);
						}
					}

					return toDamage;
				}
			}
		}

		return 0f;
	}

	public static boolean willKill(LivingEntity target, float damage) {
		if (target.getMainHandItem().getItem() == Items.TOTEM_OF_UNDYING || target.getOffhandItem().getItem() == Items.TOTEM_OF_UNDYING) {
			return false;
		}

		return damage >= target.getHealth() + target.getAbsorptionAmount();
	}

	public static boolean willPop(LivingEntity target, float damage) {
		if (target.getMainHandItem().getItem() != Items.TOTEM_OF_UNDYING && target.getOffhandItem().getItem() != Items.TOTEM_OF_UNDYING) {
			return false;
		}

		return damage >= target.getHealth() + target.getAbsorptionAmount();
	}

	public static boolean willPopOrKill(LivingEntity target, float damage) {
		return damage >= target.getHealth() + target.getAbsorptionAmount();
	}
	
	public static boolean willGoBelowHealth(LivingEntity target, float damage, float minHealth) {
		return target.getHealth() + target.getAbsorptionAmount() - damage < minHealth;
	}
}
