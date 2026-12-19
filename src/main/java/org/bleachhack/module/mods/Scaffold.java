/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.module.mods;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import org.bleachhack.event.events.EventTick;
import org.bleachhack.event.events.EventWorldRender;
import org.bleachhack.eventbus.BleachSubscribe;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleCategory;
import org.bleachhack.setting.module.SettingColor;
import org.bleachhack.setting.module.SettingItemList;
import org.bleachhack.setting.module.SettingMode;
import org.bleachhack.setting.module.SettingRotate;
import org.bleachhack.setting.module.SettingSlider;
import org.bleachhack.setting.module.SettingToggle;
import org.bleachhack.util.InventoryUtils;
import org.bleachhack.util.render.Renderer;
import org.bleachhack.util.render.color.QuadColor;
import org.bleachhack.util.world.WorldUtils;

import java.util.LinkedHashSet;
import java.util.Set;

public class Scaffold extends Module {

	private Set<BlockPos> renderBlocks = new LinkedHashSet<>();

	public Scaffold() {
		super("Scaffold", KEY_UNBOUND, ModuleCategory.WORLD, "Places blocks under you",
				new SettingMode("Area", "Normal", "3x3", "5x5", "7x7").withDesc("How big of an area to scaffold."),
				new SettingSlider("BPT", 1, 10, 2, 0).withDesc("Blocks Per Tick, how many blocks to place per tick."),
				new SettingSlider("Range", 0, 1, 0.3, 1).withDesc("How far to place ahead of you in Normal mode."),
				new SettingRotate(false).withDesc("Rotates when placing blocks."),
				new SettingToggle("LegitPlace", false).withDesc("Only places on sides you can see."),
				new SettingToggle("Filter", false).withDesc("Filters certain blocks.").withChildren(
						new SettingMode("Mode", "Blacklist", "Whitelist").withDesc("How to handle the list."),
						new SettingItemList("Edit Blocks", "Edit Filtered Blocks", i -> i instanceof BlockItem).withDesc("Edit the filtered blocks.")),
				new SettingToggle("Tower", true).withDesc("Makes scaffolding straight up much easier.").withChildren(
						new SettingToggle("Legit", false).withDesc("Slower mode that bypasses some anticheats.")),
				new SettingToggle("AirPlace", false).withDesc("Places blocks in the air without support blocks."),
				new SettingToggle("SafeWalk", true).withDesc("Prevents you from walking of edges when scaffold is on."),
				new SettingToggle("NoSwing", false).withDesc("Doesn't swing your hand clientside."),
				new SettingToggle("EmptyToggle", false).withDesc("Turns off when you run out of blocks."),
				new SettingToggle("Highlight", false).withDesc("Highlights the blocks you are placing.").withChildren(
						new SettingColor("Color", 255, 190, 50).withDesc("Color for the block highlight."),
						new SettingToggle("Placed", false).withDesc("Highlights blocks that are already placed.")));
	}

	private boolean shouldUseItem(Item item) {
		if (!(item instanceof BlockItem)) {
			return false;
		}

		if (getSetting(5).asToggle().getState()) {
			boolean contains = getSetting(5).asToggle().getChild(1).asList(Item.class).contains(item);

			return (getSetting(5).asToggle().getChild(0).asMode().getMode() == 0 && !contains)
					|| (getSetting(5).asToggle().getChild(0).asMode().getMode() == 1 && contains);
		}

		return true;
	}

	@BleachSubscribe
	public void onTick(EventTick event) {
		renderBlocks.clear();

		int slot = InventoryUtils.getSlot(false, i -> shouldUseItem(mc.player.getInventory().getItem(i).getItem()));

		if (slot == -1) {
			if (getSetting(10).asToggle().getState()) {
				setEnabled(false);
			}

			return;
		}

		double range = getSetting(2).asSlider().getValue();
		int mode = getSetting(0).asMode().getMode();

		Vec3 placeVec = mc.player.position().add(0, -0.85, 0);
		Set<BlockPos> blocks = mode == 0
				? Sets.newHashSet(
						BlockPos.containing(placeVec),
						BlockPos.containing(placeVec.add(range, 0, 0)),
						BlockPos.containing(placeVec.add(-range, 0, 0)),
						BlockPos.containing(placeVec.add(0, 0, range)),
						BlockPos.containing(placeVec.add(0, 0, -range)))
						: getSpiral(mode, BlockPos.containing(placeVec));

		if (getSetting(6).asToggle().getState()
				&& InputConstants.isKeyDown(mc.getWindow().handle(), InputConstants.getKey(mc.options.keyJump.saveString()).getValue())) {

			if (mc.level.getBlockState(mc.player.blockPosition().below()).canBeReplaced()
					&& !mc.level.getBlockState(mc.player.blockPosition().below(2)).canBeReplaced()
					&& mc.player.getDeltaMovement().y > 0) {
				mc.player.setDeltaMovement(mc.player.getDeltaMovement().x, -0.1, mc.player.getDeltaMovement().z);

				if (!getSetting(6).asToggle().getChild(0).asToggle().getState()) {
					mc.player.jumpFromGround();
				}
			}

			if (getSetting(6).asToggle().getChild(0).asToggle().getState() && mc.player.onGround()) {
				mc.player.jumpFromGround();
			}
		}

		// Don't bother doing anything if there aren't any blocks to place on
		if (blocks.stream().noneMatch(b -> WorldUtils.isBlockEmpty(b))) {
			return;
		}

		if (getSetting(11).asToggle().getState()) {
			for (BlockPos bp : blocks) {
				if (getSetting(11).asToggle().getChild(1).asToggle().getState() || WorldUtils.isBlockEmpty(bp)) {
					renderBlocks.add(bp);
				}
			}
		}

		int cap = 0;
		for (BlockPos bp : blocks) {
			boolean placed = WorldUtils.placeBlock(
					bp, slot,
					getSetting(3).asRotate(),
					getSetting(4).asToggle().getState(),
					getSetting(7).asToggle().getState(),
					!getSetting(9).asToggle().getState());

			if (placed) {
				cap++;

				if (cap >= getSetting(1).asSlider().getValueInt()) {
					return;
				}
			}
		}
	}

	@BleachSubscribe
	public void onWorldRender(EventWorldRender.Post event) {
		if (getSetting(11).asToggle().getState()) {
			int[] col = getSetting(11).asToggle().getChild(0).asColor().getRGBArray();
			for (BlockPos bp : renderBlocks) {
				Renderer.drawBoxBoth(bp, QuadColor.single(col[0], col[1], col[2], 128), 2.5f);

				col[0] = Math.max(0, col[0] - 3);
				col[2] = Math.min(255, col[2] + 3);
			}
		}
	}

	private Set<BlockPos> getSpiral(int size, BlockPos center) {
		Set<BlockPos> list = new LinkedHashSet<>();
		list.add(center);

		if (size == 0)
			return list;

		int step = 1;
		int neededSteps = size * 4;
		BlockPos currentPos = center;
		for (int i = 0; i <= neededSteps; i++) {
			// Do 1 less step on the last side to not overshoot the spiral
			if (i == neededSteps)
				step--;

			for (int j = 0; j < step; j++) {
				if (i % 4 == 0) {
					currentPos = currentPos.offset(-1, 0, 0);
				} else if (i % 4 == 1) {
					currentPos = currentPos.offset(0, 0, -1);
				} else if (i % 4 == 2) {
					currentPos = currentPos.offset(1, 0, 0);
				} else {
					currentPos = currentPos.offset(0, 0, 1);
				}

				list.add(currentPos);
			}

			if (i % 2 != 0)
				step++;
		}

		return list;
	}
}
