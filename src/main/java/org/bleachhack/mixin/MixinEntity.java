/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.Inject;
import org.bleachhack.event.events.EventDamage;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventPlayerPushed;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin(Entity.class)
public class MixinEntity {

	@ModifyArgs(method = "push(Lnet/minecraft/world/entity/Entity;)V", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Entity;push(DDD)V", ordinal = 0))
	private void pushAwayFrom_addVelocity(Args args) {
		if ((Object) this == Minecraft.getInstance().player) {
			EventPlayerPushed event = new EventPlayerPushed(args.get(0), args.get(1), args.get(2));
			BleachHack.eventBus.post(event);

			args.set(0, event.getPushX());
			args.set(1, event.getPushY());
			args.set(2, event.getPushZ());
		}
	}

	// 26.3: the client side of damage is Entity.hurtClient(DamageSource); there's no amount there.
	@Inject(method = "hurtClient", at = @At("HEAD"), cancellable = true)
	private void damage(DamageSource source, CallbackInfoReturnable<Boolean> callbackInfo) {
		EventDamage.Normal event = new EventDamage.Normal(source, 0f);
		BleachHack.eventBus.post(event);
		
		if (event.isCancelled()) {
			callbackInfo.setReturnValue(false);
			callbackInfo.cancel();
		}
	}
}
