/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.command.commands;

import java.math.BigDecimal;
import java.math.RoundingMode;

import org.bleachhack.command.Command;
import org.bleachhack.command.CommandCategory;
import org.bleachhack.util.BleachLogger;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.equine.AbstractHorse;

public class CmdEntityStats extends Command {

	public CmdEntityStats() {
		super("estats", "Get the stats of your vehicle entity.", "estats", CommandCategory.MISC,
				"entitystats", "horsestats");
	}

	@Override
	public void onCommand(String alias, String[] args) throws Exception {
		if (mc.player.getVehicle() != null) {
			if (mc.player.getVehicle() instanceof AbstractHorse) {
				AbstractHorse h = (AbstractHorse) mc.player.getVehicle();

				BleachLogger.info("Entity Stats:");
				BleachLogger.info("§cMax Health: §r" + (int) h.getMaxHealth() + " HP");
				BleachLogger.info("§cSpeed: §r" + getSpeed(h) + " m/s");
				BleachLogger.info("§cJump: §r" + getJumpHeight(h) + " m");
			} else if (mc.player.getVehicle() instanceof LivingEntity) {
				LivingEntity l = (LivingEntity) mc.player.getVehicle();

				BleachLogger.info("Entity Stats:");
				BleachLogger.info("§cMax Health: §r" + (int) l.getMaxHealth() + " HP");
				BleachLogger.info("§cSpeed: §r" + getSpeedLiving(l) + " m/s");
			} else {
				BleachLogger.error("Current vehicle doesn't have stats.");
			}
		} else {
			BleachLogger.error("Not riding a living entity.");
		}
	}

	public static double round(double value, int places) {
		if (places < 0)
			throw new IllegalArgumentException();

		BigDecimal bd = BigDecimal.valueOf(value);
		bd = bd.setScale(places, RoundingMode.HALF_UP);
		return bd.doubleValue();
	}

	public static double getSpeed(AbstractHorse horse) {
		return round(20 * horse.getAttributeValue(Attributes.MOVEMENT_SPEED), 2);
	}

	public static double getSpeedLiving(LivingEntity entity) {
		return round(43.17 * entity.getSpeed(), 2);
	}

	public static double getJumpHeight(AbstractHorse horse) {
		return round(-0.1817584952 * Math.pow(horse.getAttributeValue(Attributes.JUMP_STRENGTH), 3) + 3.689713992 * Math.pow(horse.getAttributeValue(Attributes.JUMP_STRENGTH), 2) + 2.128599134 * horse.getAttributeValue(Attributes.JUMP_STRENGTH) - 0.343930367, 3);
	}
}
