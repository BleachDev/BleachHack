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
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.mob.AmbientEntity;
import net.minecraft.world.entity.mob.Monster;
import net.minecraft.world.entity.mob.WaterCreatureEntity;
import net.minecraft.world.entity.passive.IronGolemEntity;
import net.minecraft.world.entity.passive.PassiveEntity;
import net.minecraft.world.entity.passive.SnowGolemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractFireballEntity;
import net.minecraft.world.entity.projectile.ShulkerBulletEntity;
import org.bleachhack.BleachHack;

public class EntityUtils {

	public static boolean isAnimal(Entity e) {
		return e instanceof PassiveEntity
				|| e instanceof AmbientEntity
				|| e instanceof WaterCreatureEntity
				|| e instanceof IronGolemEntity
				|| e instanceof SnowGolemEntity;
	}

	public static boolean isMob(Entity e) {
		return e instanceof Monster;
	}

	public static boolean isPlayer(Entity e) {
		return e instanceof Player;
	}

	public static boolean isOtherServerPlayer(Entity e) {
		return e instanceof Player
				&& e != Minecraft.getInstance().player
				&& !(e instanceof PlayerCopyEntity);
	}

	public static boolean isAttackable(Entity e, boolean ignoreFriends) {
		return (e instanceof LivingEntity || e instanceof ShulkerBulletEntity || e instanceof AbstractFireballEntity)
				&& e.isAlive()
				&& e != Minecraft.getInstance().player
				&& !e.isConnectedThroughVehicle(Minecraft.getInstance().player)
				&& !(e instanceof PlayerCopyEntity)
				&& (!ignoreFriends || !BleachHack.friendMang.has(e));
	}
}
