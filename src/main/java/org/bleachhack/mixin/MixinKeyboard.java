/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.mixin;

import com.mojang.blaze3d.platform.InputConstants;
import org.bleachhack.BleachHack;
import org.bleachhack.event.events.EventKeyPress;
import org.bleachhack.module.ModuleManager;
import org.bleachhack.setting.option.Option;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.client.input.KeyEvent;

@Mixin(KeyboardHandler.class)
public class MixinKeyboard {

	// 26.3: KeyboardHandler.onKey(window, key, scancode, action, mods) became keyPress(window, action, KeyEvent).
	// Actions: 1 = press, 0 = release, -1 = repeat (GLFW used 2 for repeat).
	@Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
	private void onKeyPress(long handle, int action, KeyEvent keyEvent, CallbackInfo callbackInfo) {
		if (action == -1) action = 1;
		int key = keyEvent.key();
		int scanCode = keyEvent.keycode();
		int modifiers = keyEvent.modifiers();
		EventKeyPress.Status status = action == 1 ? EventKeyPress.Status.PRESSED : EventKeyPress.Status.RELEASED;

		EventKeyPress.Global global = new EventKeyPress.Global(key, scanCode, status, action, modifiers);
		BleachHack.eventBus.post(global);
		if (global.isCancelled()) {
			callbackInfo.cancel();
			return;
		}

		// The old code only did this part with no screen open (in the world).
		if (Minecraft.getInstance().gui.screen() == null) {
			// PARKED(26.3): quick chat prefix (Option.CHAT_QUICK_PREFIX). ChatScreen's constructor changed.
			if (action == 1) ModuleManager.handleKey(key);

			EventKeyPress.InWorld inWorld = new EventKeyPress.InWorld(key, scanCode, status);
			BleachHack.eventBus.post(inWorld);
			if (inWorld.isCancelled()) callbackInfo.cancel();
		}
	}

	/* PARKED(26.3): the 1.20.4 version, for reference


	@Inject(method = "onKey", at = @At("HEAD"), cancellable = true)
	private void onKeyEvent(long windowPointer, int key, int scanCode, int action, int modifiers, CallbackInfo callbackInfo) {
		if (action == 2) action = 1;

		switch (action) {
			case 0 -> {
				EventKeyPress.Global event = new EventKeyPress.Global(key, scanCode, EventKeyPress.Status.RELEASED, action, modifiers);
				BleachHack.eventBus.post(event);
				if (event.isCancelled()) callbackInfo.cancel();
			}
			case 1 -> {
				EventKeyPress.Global event = new EventKeyPress.Global(key, scanCode, EventKeyPress.Status.PRESSED, action, modifiers);
				BleachHack.eventBus.post(event);
				if (event.isCancelled()) callbackInfo.cancel();
			}
		}
	}

	@Inject(method = "onKey", at = @At(value = "INVOKE", target = "net/minecraft/client/util/InputConstants.isKeyPressed(JI)Z", ordinal = 2), cancellable = true)
	private void onKeyEvent_1(long windowPointer, int key, int scanCode, int action, int modifiers, CallbackInfo callbackInfo) {
		if (action == 2) action = 1;

		if (Option.CHAT_QUICK_PREFIX.getValue() && Command.getPrefix().length() == 1 && key == Command.getPrefix().charAt(0)) {
			// PARKED(26.3): quick chat prefix. ChatScreen's constructor changed.
			// Minecraft.getInstance().gui.setScreen(new ChatScreen(Command.getPrefix()));
		}

		ModuleManager.handleKey(key);

		switch (action) {
			case 0 -> {
				EventKeyPress.InWorld event = new EventKeyPress.InWorld(key, scanCode, EventKeyPress.Status.RELEASED);
				BleachHack.eventBus.post(event);
				if (event.isCancelled()) callbackInfo.cancel();
			}
			case 1 -> {
				EventKeyPress.InWorld event = new EventKeyPress.InWorld(key, scanCode, EventKeyPress.Status.PRESSED);
				ModuleManager.handleKey(key);
				BleachHack.eventBus.post(event);
				if (event.isCancelled()) callbackInfo.cancel();
			}
		}
	}

	*/
}
