/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.gui.clickgui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.ArrayUtils;
import org.bleachhack.gui.clickgui.window.ClickGuiWindow;
import org.bleachhack.gui.clickgui.window.ClickGuiWindow.Tooltip;
import org.bleachhack.gui.window.Window;
import org.bleachhack.gui.window.WindowScreen;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public abstract class ClickGuiScreen extends WindowScreen {

	protected int keyDown = -1;
	protected boolean lmDown = false;
	protected boolean rmDown = false;
	protected boolean lmHeld = false;
	protected int mwScroll = 0;
	
	private int warningOpacity;
	private String warningText = "UI not available on the main menu!";

	public ClickGuiScreen(Component title) {
		super(title);
	}
	
	@Override
	public void init() {
		// super.init(); Don't call super because it clears the windows

		warningOpacity = 0;
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	public void render(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, float delta) {
		// 26.3: Minecraft draws the screen background itself (extractBackground).

		for (Window w : getWindows()) {
			if (w instanceof ClickGuiWindow) {
				((ClickGuiWindow) w).updateKeys(mouseX, mouseY, keyDown, lmDown, rmDown, lmHeld, mwScroll);
			}
		}

		super.render(drawContext, mouseX, mouseY, delta);

		// 26.3: no z-offset in 2D; a new stratum draws the tooltips on top of the windows.
		drawContext.nextStratum();

		for (Window w : getWindows()) {
			if (w instanceof ClickGuiWindow) {
				Tooltip tooltip = ((ClickGuiWindow) w).getTooltip();

				if (tooltip != null) {
					int tooltipY = tooltip.y;

					String[] split = tooltip.text.split("\n", -1 /* Adding -1 makes it keep empty splits */);
					ArrayUtils.reverse(split);
					for (String s: split) {
						/* Match lines to end of words after it reaches 22 characters long */
						Matcher mat = Pattern.compile(".{1,22}\\b\\W*").matcher(s);

						List<String> lines = new ArrayList<>();

						while (mat.find())
							lines.add(mat.group().trim());

						if (lines.isEmpty())
							lines.add(s);

						int start = tooltipY - lines.size() * 10;
						for (int l = 0; l < lines.size(); l++) {
							drawContext.fill(tooltip.x, start + (l * 10) - 1,
									tooltip.x + font.width(lines.get(l)) + 3,
									start + (l * 10) + 9, 0xff000000);

							drawContext.text(font, lines.get(l), tooltip.x + 2, start + (l * 10), -1);
						}

						tooltipY -= lines.size() * 10;
					}
				}
			}
		}
		
		Window.fill(drawContext, width / 2 - 50, -1, width / 2 - 2, 12,
				mouseX >= width / 2 - 50 && mouseX <= width / 2 - 2 && mouseY >= 0 && mouseY <= 12 ? 0x60b070f0 : 0x60606090);
		Window.fill(drawContext, width / 2 + 2, -1, width / 2 + 50, 12,
				mouseX >= width / 2 + 2 && mouseX <= width / 2 + 50 && mouseY >= 0 && mouseY <= 12 ? 0x60b070f0 : 0x60606090);

		drawContext.text(font, "Modules", width / 2 - 26, 2, WindowScreen.argb(0xf0f0f0));
		drawContext.text(font, "UI", width / 2 + 26, 2, WindowScreen.argb(0xf0f0f0));
		
		if (warningOpacity > 3) {
			drawContext.text(font, warningText, width / 2 - font.width(warningText) / 2, 17, WindowScreen.argb(warningOpacity > 255 ? 0xd14a3b : (warningOpacity << 24) | 0xd14a3b));
			warningOpacity -= 3;
		}

		lmDown = false;
		rmDown = false;
		keyDown = -1;
		mwScroll = 0;
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		if (button == 0) {
			if (mouseX >= width / 2 - 50 && mouseX <= width / 2 - 2 && mouseY >= 0 && mouseY <= 12) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
				tryOpen(ModuleClickGuiScreen.INSTANCE);
			} else if (mouseX >= width / 2 + 2 && mouseX <= width / 2 + 50 && mouseY >= 0 && mouseY <= 12) {
				minecraft.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK, 1f));
				// PARKED(26.3): the UI tab (HUD editor) isn't ported yet; opening it crashes.
				warningText = "UI tab isn't ported to 26.3 yet!";
				warningOpacity = 500;
			} else {
				lmDown = true;
				lmHeld = true;
			}
		} else if (button == 1) {
			rmDown = true;
		}

		return super.mouseClicked(mouseX, mouseY, button);
	}

	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		if (button == 0)
			lmHeld = false;
		return super.mouseReleased(mouseX, mouseY, button);
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		keyDown = keyCode;
		return super.keyPressed(keyCode, scanCode, modifiers);
	}

	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		mwScroll = (int) amount;
		return super.mouseScrolled(mouseX, mouseY, amount);
	}
	
	private void tryOpen(Screen screen) {
		if (minecraft.level != null) {
			minecraft.gui.setScreen(screen);
		} else {
			warningOpacity = 500;
		}
	}
}
