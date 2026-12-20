/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import com.mojang.authlib.GameProfile;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.phys.Vec3;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventClientMove;
import org.bleachhack.event.events.EventSendMovementPackets;
import org.bleachhack.module.ModuleManager;
import org.bleachhack.module.mods.BetterPortal;
import org.bleachhack.module.mods.EntityControl;
import org.bleachhack.module.mods.Freecam;
import org.bleachhack.module.mods.NoSlow;
import org.bleachhack.module.mods.SafeWalk;
import org.bleachhack.module.mods.Scaffold;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class MixinClientPlayerEntity extends AbstractClientPlayer {

	@Shadow private float jumpRidingScale;

	private MixinClientPlayerEntity(ClientLevel world, GameProfile profile) {
		super(world, profile);
	}

	@Shadow protected abstract void updateAutoJump(float dx, float dz);

	@Inject(method = "sendPosition", at = @At("HEAD"), cancellable = true)
	private void sendMovementPackets(CallbackInfo info) {
		EventSendMovementPackets event = new EventSendMovementPackets();
		BleachHack.eventBus.post(event);

		if (event.isCancelled()) {
			info.cancel();
		}
	}

	// 26.3: the item-use slowdown is applied in modifyInput.
	@Redirect(method = "modifyInput", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;isUsingItem()Z"), require = 0)
	private boolean tickMovement_isUsingItem(LocalPlayer player) {
		NoSlow noSlow = ModuleManager.getModule(NoSlow.class);
		if (noSlow != null && noSlow.isEnabled() && noSlow.getSetting(5).asToggle().getState())
			return false;

		return player.isUsingItem();
	}

	@Inject(method = "move", at = @At("HEAD"), cancellable = true)
	private void move(MoverType type, Vec3 movement, CallbackInfo info) {
		EventClientMove event = new EventClientMove(type, movement);
		BleachHack.eventBus.post(event);
		if (event.isCancelled()) {
			info.cancel();
		} else if (!type.equals(event.getType()) || !movement.equals(event.getVec())) {
			double prevX = this.getX();
			double prevZ = this.getZ();
			super.move(event.getType(), event.getVec());
			this.updateAutoJump((float) (this.getX() - prevX), (float) (this.getZ() - prevZ));
			info.cancel();
		}
	}

	@Inject(method = "moveTowardsClosestSpace", at = @At("HEAD"), cancellable = true)
	private void pushOutOfBlocks(double x, double z, CallbackInfo ci) {
		Freecam freecam = ModuleManager.getModule(Freecam.class);
		if (freecam != null && freecam.isEnabled()) {
			ci.cancel();
		}
	}

	private static boolean keepScreensInPortal() {
		BetterPortal portal = ModuleManager.getModule(BetterPortal.class);
		return portal != null && portal.isEnabled() && portal.getSetting(0).asToggle().getState();
	}

	@Redirect(method = "handlePortalTransitionEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/player/LocalPlayer;closeContainer()V", ordinal = 0), require = 0)
	private void updateNausea_closeHandledScreen(LocalPlayer player) {
		if (!keepScreensInPortal()) {
			player.closeContainer();
		}
	}

	@Redirect(method = "handlePortalTransitionEffect", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V", ordinal = 0), require = 0)
	private void updateNausea_setScreen(Gui gui, Screen screen) {
		if (!keepScreensInPortal()) {
			gui.setScreen(screen);
		}
	}

	@Override
	protected boolean isStayingOnGroundSurface() {
		SafeWalk safeWalk = ModuleManager.getModule(SafeWalk.class);
		Scaffold scaffold = ModuleManager.getModule(Scaffold.class);
		return super.isStayingOnGroundSurface()
				|| (safeWalk != null && safeWalk.isEnabled())
				|| (scaffold != null && scaffold.isEnabled() && scaffold.getSetting(8).asToggle().getState());
	}

	@Overwrite
	public float getJumpRidingScale() {
		EntityControl control = ModuleManager.getModule(EntityControl.class);
		return control != null && control.isEnabled() && control.getSetting(2).asToggle().getState() ? 1F : jumpRidingScale;
	}
}
