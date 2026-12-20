/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.module.mods;

import org.bleachhack.event.events.EventPacket;
import org.bleachhack.eventbus.BleachSubscribe;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleCategory;
import org.bleachhack.setting.module.SettingMode;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket.Action;
import net.minecraft.network.protocol.game.ServerboundAttackPacket;
import net.minecraft.network.protocol.game.ServerboundMovePlayerPacket;

/**
 * @author sl, Bleach
 */
public class Criticals extends Module {

	public Criticals() {
		super("Criticals", KEY_UNBOUND, ModuleCategory.COMBAT, "Attempts to force Critical hits on entities you hit.",
				new SettingMode("Mode", "MiniJump", "FullJump").withDesc("Criticals mode, MiniJump does the smallest posible jump, FullJump simulates a full jump."));
	}

	@BleachSubscribe
	public void sendPacket(EventPacket.Send event) {
		// 26.3: attacks are their own packet (ServerboundAttackPacket) with the target's id.
		if (event.getPacket() instanceof ServerboundAttackPacket packet
				&& mc.level.getEntity(packet.entityId()) instanceof LivingEntity) {
			sendCritPackets();
		}
	}

	private void sendCritPackets() {
		if (mc.player.onClimbable() || mc.player.isInWater()
				|| mc.player.hasEffect(MobEffects.BLINDNESS) || mc.player.isPassenger()) {
			return;
		}

		boolean sprinting = mc.player.isSprinting();
		if (sprinting) {
			mc.player.setSprinting(false);
			mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.STOP_SPRINTING));
		}

		if (mc.player.onGround()) {
			double x = mc.player.getX();
			double y = mc.player.getY();
			double z = mc.player.getZ();
			if (getSetting(0).asMode().getMode() == 0) {
				mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.0633, z, false, mc.player.horizontalCollision));
				mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y, z, false, mc.player.horizontalCollision));
			} else {
				mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.42, z, false, mc.player.horizontalCollision));
				mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.65, z, false, mc.player.horizontalCollision));
				mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.72, z, false, mc.player.horizontalCollision));
				mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.53, z, false, mc.player.horizontalCollision));
				mc.player.connection.send(new ServerboundMovePlayerPacket.Pos(x, y + 0.32, z, false, mc.player.horizontalCollision));
			}
		}

		if (sprinting) {
			mc.player.setSprinting(true);
			mc.player.connection.send(new ServerboundPlayerCommandPacket(mc.player, ServerboundPlayerCommandPacket.Action.START_SPRINTING));
		}
	}
}
