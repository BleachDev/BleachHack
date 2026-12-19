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
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.AABB;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.Explosion;

public class DamageUtils {

	private static final Minecraft mc = Minecraft.getInstance();

	public static float getItemAttackDamage(ItemStack stack) {
		float damage = 1f
				+ (float) stack.getDefaultAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)
				.stream()
				.mapToDouble(e -> e.getValue())
				.findFirst().orElse(0);

		return damage + EnchantmentHelper.getAttackDamage(stack, EntityGroup.DEFAULT);
	}

	public static float getAttackDamage(Player attacker, Entity target) {
		float cooldown = attacker.getAttackStrengthScale(0.5F);

		float damage = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE)
				+ (float) attacker.getMainHandItem().getDefaultAttributeModifiers(EquipmentSlot.MAINHAND).get(Attributes.ATTACK_DAMAGE)
				.stream()
				.mapToDouble(e -> e.getValue())
				.findFirst().orElse(0);

		damage *= 0.2f + cooldown * cooldown * 0.8f;
		float enchDamage = EnchantmentHelper.getAttackDamage(
				attacker.getMainHandItem(), target instanceof LivingEntity ? ((LivingEntity) target).getMobType() : EntityGroup.DEFAULT) * cooldown;

		if (damage <= 0f && enchDamage <= 0f) {
			return 0f;
		}

		// Crits
		if (cooldown > 0.9
				&& attacker.fallDistance > 0.0F
				&& !attacker.onGround()
				&& !attacker.onClimbable()
				&& !attacker.isInWater()
				&& !attacker.hasStatusEffect(MobEffects.BLINDNESS)
				&& !attacker.isPassenger()
				&& !attacker.isSprinting()
				&& target instanceof LivingEntity) {
			damage *= 1.5f;
		}

		damage += enchDamage;

		if (target instanceof LivingEntity) {
			LivingEntity livingTarget = (LivingEntity) target;
			// Armor
			damage = DamageUtil.getDamageLeft(damage, livingTarget.getArmorValue(),
					(float) livingTarget.getAttributeValue(Attributes.ARMOR_TOUGHNESS));

			// Enchantments
			if (livingTarget.hasStatusEffect(MobEffects.RESISTANCE)) {
				int resistance = 25 - (livingTarget.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
				float resistance_1 = damage * resistance;
				damage = Math.max(resistance_1 / 25f, 0f);
			}
		}

		if (damage <= 0f) {
			damage = 0f;
		} else {
			int protAmount = EnchantmentHelper.getProtectionAmount(target.getArmorSlots(), mc.level.damageSources().playerAttack(attacker));
			if (protAmount > 0) {
				damage = DamageUtil.getInflictedDamage(damage, protAmount);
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
					double exposure = Explosion.getSeenPercent(explosionPos, target);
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
					toDamage = DamageUtil.getDamageLeft(toDamage, target.getArmorValue(),
							(float) target.getAttribute(Attributes.ARMOR_TOUGHNESS).getValue());

					// Enchantments
					if (target.hasStatusEffect(MobEffects.RESISTANCE)) {
						int resistance = 25 - (target.getEffect(MobEffects.RESISTANCE).getAmplifier() + 1) * 5;
						float resistance_1 = toDamage * resistance;
						toDamage = Math.max(resistance_1 / 25f, 0f);
					}

					if (toDamage <= 0f) {
						toDamage = 0f;
					} else {
						int protAmount = EnchantmentHelper.getProtectionAmount(target.getArmorSlots(), mc.level.damageSources().explosion(null, null));
						if (protAmount > 0) {
							toDamage = DamageUtil.getInflictedDamage(toDamage, protAmount);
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
