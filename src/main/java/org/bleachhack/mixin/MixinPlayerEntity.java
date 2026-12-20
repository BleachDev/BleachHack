/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.effect.MobEffectUtil;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventReach;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleManager;
import org.bleachhack.module.mods.SpeedMine;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class MixinPlayerEntity extends LivingEntity {

	@Shadow private Inventory inventory;

	private MixinPlayerEntity(EntityType<? extends LivingEntity> entityType, Level world) {
		super(entityType, world);
	}

	// Same steps as 26.3's Player.getDestroySpeed, with SpeedMine's skips and multiplier.
	@Inject(method = "getDestroySpeed", at = @At("HEAD"), cancellable = true)
	private void getBlockBreakingSpeed(BlockState block, CallbackInfoReturnable<Float> ci) {
		Module speedMine = ModuleManager.getModule(SpeedMine.class);
		if (speedMine == null || !speedMine.isEnabled() || (Object) this != Minecraft.getInstance().player)
			return;

		float speed = inventory.getSelectedItem().getDestroySpeed(block);
		if (speed > 1.0F) {
			speed += (float) this.getAttributeValue(Attributes.MINING_EFFICIENCY);
		}

		if (MobEffectUtil.hasDigSpeed(this)) {
			speed *= 1.0F + (MobEffectUtil.getDigSpeedAmplification(this) + 1) * 0.2F;
		}

		if (!speedMine.getSetting(4).asToggle().getState() && this.hasEffect(MobEffects.MINING_FATIGUE)) {
			speed *= (float) Math.pow(0.3, this.getEffect(MobEffects.MINING_FATIGUE).getAmplifier() + 1);
		}

		speed *= (float) this.getAttributeValue(Attributes.BLOCK_BREAK_SPEED);

		if (!speedMine.getSetting(5).asToggle().getState()) {
			if (this.isEyeInFluid(FluidTags.WATER)) {
				speed *= (float) this.getAttribute(Attributes.SUBMERGED_MINING_SPEED).getValue();
			}

			if (!this.onGround()) {
				speed /= 5.0F;
			}
		}

		if (speedMine.getSetting(0).asMode().getMode() == 1)
			speed *= speedMine.getSetting(3).asSlider().getValueFloat();

		ci.setReturnValue(speed);
	}

	// 26.3: reach is these two attribute getters (it was MultiPlayerGameMode.getReachDistance).
	@Inject(method = { "blockInteractionRange", "entityInteractionRange" }, at = @At("RETURN"), cancellable = true)
	private void interactionRange(CallbackInfoReturnable<Double> callback) {
		if ((Object) this != Minecraft.getInstance().player)
			return;

		EventReach event = new EventReach(callback.getReturnValue().floatValue());
		BleachHack.eventBus.post(event);

		callback.setReturnValue((double) event.getReach());
	}
}
