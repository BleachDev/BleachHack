/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import org.bleachhack.event.events.EventSwingHand;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.InteractionHand;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventDamage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity extends Entity {

	private MixinLivingEntity(EntityType<?> type, Level world) {
		super(type, world);
	}

	@Redirect(method = "knockback(DDDLnet/minecraft/world/damagesource/DamageSource;FZ)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setDeltaMovement(DDD)V"))
	private void takeKnockback_setVelocity(LivingEntity entity, double x, double y, double z) {
		EventDamage.Knockback event = new EventDamage.Knockback(x - getDeltaMovement().x(), y - getDeltaMovement().y(), z - getDeltaMovement().z());
		BleachHack.eventBus.post(event);
		
		if (!event.isCancelled()) {
			entity.setDeltaMovement(event.getVelX() + getDeltaMovement().x(), event.getVelY() + getDeltaMovement().y(), event.getVelZ() + getDeltaMovement().z());
		}
	}
	
	// 26.3: the local swing is LivingEntity.swing(hand, animation, send); the punch packet is sent separately.
	@Inject(method = "swing(Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/item/component/SwingAnimation;Z)Z", at = @At("HEAD"), cancellable = true)
	private void swing(InteractionHand hand, SwingAnimation animation, boolean send, CallbackInfoReturnable<Boolean> callback) {
		if ((Object) this != Minecraft.getInstance().player)
			return;

		EventSwingHand event = new EventSwingHand(hand);
		BleachHack.eventBus.post(event);

		if (event.isCancelled()) {
			callback.setReturnValue(false);
		}
	}
}
