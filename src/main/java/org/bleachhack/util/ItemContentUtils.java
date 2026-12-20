/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.util;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemContainerContents;
import net.minecraft.world.item.component.WritableBookContent;
import net.minecraft.world.item.component.WrittenBookContent;

public class ItemContentUtils {

	// 26.3: a shulker/chest item's contents are the CONTAINER component, not BlockEntityTag NBT.
	public static List<ItemStack> getItemsInContainer(ItemStack item) {
		NonNullList<ItemStack> items = NonNullList.withSize(27, ItemStack.EMPTY);
		ItemContainerContents contents = item.get(DataComponents.CONTAINER);

		if (contents != null)
			contents.copyInto(items);

		return items;
	}

	// 26.3: book text is the WRITABLE/WRITTEN_BOOK_CONTENT component.
	public static List<List<String>> getTextInBook(ItemStack item) {
		List<String> pages = new ArrayList<>();

		WritableBookContent writable = item.get(DataComponents.WRITABLE_BOOK_CONTENT);
		WrittenBookContent written = item.get(DataComponents.WRITTEN_BOOK_CONTENT);

		if (writable != null) {
			writable.pages().forEach(p -> pages.add(p.raw()));
		} else if (written != null) {
			written.pages().forEach(p -> pages.add(p.raw().getString()));
		}

		List<List<String>> finalPages = new ArrayList<>();

		for (String s : pages) {
			String buffer = "";
			List<String> pageBuffer = new ArrayList<>();

			for (char c : s.toCharArray()) {
				if (Minecraft.getInstance().font.width(buffer) > 114 || buffer.endsWith("\n")) {
					pageBuffer.add(buffer.replace("\n", ""));
					buffer = "";
				}

				buffer += c;
			}

			pageBuffer.add(buffer);
			finalPages.add(pageBuffer);
		}

		return finalPages;
	}
}
