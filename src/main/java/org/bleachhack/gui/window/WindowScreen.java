/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.gui.window;

import it.unimi.dsi.fastutil.ints.Int2IntMap.Entry;
import it.unimi.dsi.fastutil.ints.*;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.bleachhack.gui.window.widget.WindowWidget;

import java.util.ArrayList;
import java.util.Collections;
import java.util.ConcurrentModificationException;
import java.util.List;

public abstract class WindowScreen extends Screen {

	private List<Window> windows = new ArrayList<>();

	// <Layer, Window Index>
	private Int2IntSortedMap windowOrder = new Int2IntRBTreeMap(); 

	private List<WindowWidget> globalWidgets = new ArrayList<>();
	private boolean autoClose;

	public WindowScreen(Component title) {
		this(title, true);
	}

	public WindowScreen(Component title, boolean autoClose) {
		super(title);
		this.autoClose = autoClose;
	}

	public Window addWindow(Window window) {
		windows.add(window);
		windowOrder.put(windows.size() - 1, windows.size() - 1);
		return window;
	}

	public void removeWindow(int index) {
		if (index >= 0 && index < windows.size()) {
			int layer = getWindowLayer(index);

			windows.remove(index);
			windowOrder.remove(layer);
			for (Entry e: new Int2IntRBTreeMap(windowOrder).int2IntEntrySet()) {
				if (e.getIntKey() > layer) {
					windowOrder.remove(e.getIntKey());
					windowOrder.put(e.getIntKey() - 1, e.getIntValue());
				}
			}
		}
	}

	public Window getWindow(int i) {
		return windows.get(i);
	}

	public void clearWindows() {
		windows.clear();
		windowOrder.clear();
	}

	public List<Window> getWindows() {
		return windows;
	}

	protected IntCollection getWindowsBackToFront() {
		return windowOrder.values();
	}

	protected IntCollection getWindowsFrontToBack() {
		IntList w = new IntArrayList(getWindowsBackToFront());
		Collections.reverse(w);
		return w;
	}

	protected int getWindowLayer(int index) {
		return windowOrder.int2IntEntrySet().stream().filter(i -> i.getIntValue() == index).findFirst().get().getIntKey();
	}

	protected int getSelectedWindow() {
		for (int i = 0; i < windows.size(); i++) {
			if (!getWindow(i).closed && getWindow(i).selected) {
				return i;
			}
		}

		return -1;
	}

	public <T extends WindowWidget> T addGlobalWidget(T widget) {
		globalWidgets.add(widget);
		return widget;
	}

	public List<WindowWidget> getGlobalWidgets() {
		return globalWidgets;
	}
	
	@Override
	public void init() {
		super.init();
		
		globalWidgets.clear();
		clearWindows();
	}

	public void render(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, float delta) {
		Window.frame = drawContext;
		super.extractRenderState(drawContext, mouseX, mouseY, delta);
		
		for (WindowWidget w : globalWidgets) {
			w.render(drawContext, 0, 0, mouseX, mouseY);
		}

		int sel = getSelectedWindow();

		if (sel == -1) {
			for (int i: getWindowsFrontToBack()) {
				if (!getWindow(i).closed) {
					selectWindow(i);
					break;
				}
			}
		}

		boolean close = true;

		for (int w: getWindowsBackToFront()) {
			if (!getWindow(w).closed) {
				close = false;
				onRenderWindow(drawContext, w, mouseX, mouseY);
			}
		}

		if (autoClose && close) this.onClose();
	}

	public void onRenderWindow(GuiGraphicsExtractor drawContext, int window, int mouseX, int mouseY) {
		if (!windows.get(window).closed) {
			windows.get(window).render(drawContext, mouseX, mouseY);
		}
	}

	public void selectWindow(int window) {
		for (int i = 0; i < windows.size(); i++) {
			Window w = windows.get(i);

			if (i == window) {
				w.closed = false;
				w.selected = true;
				int layer = getWindowLayer(window);

				windowOrder.remove(layer);
				for (Entry e: new Int2IntRBTreeMap(windowOrder).int2IntEntrySet()) {
					if (e.getIntKey() > layer) {
						windowOrder.remove(e.getIntKey());
						windowOrder.put(e.getIntKey() - 1, e.getIntValue());
					}
				}

				windowOrder.put(windowOrder.size(), window);
			} else {
				w.selected = false;
			}
		}
	}

	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		/* Handle what window will be selected when clicking */
		for (int wi: getWindowsFrontToBack()) {
			Window w = getWindow(wi);

			if (mouseX >= w.x1 && mouseX <= w.x2 && mouseY >= w.y1 && mouseY <= w.y2 && !w.closed) {
				if (w.shouldClose((int) mouseX, (int) mouseY)) {
					w.closed = true;
					break;
				}

				if (!w.selected)
					selectWindow(wi);

				w.mouseClicked(mouseX, mouseY, button);
				break;
			}
		}

		try {
			for (WindowWidget w : globalWidgets) {
				w.mouseClicked(0, 0, (int) mouseX, (int) mouseY, button);
			}
		} catch (ConcurrentModificationException ignored) {}

		return lastClick != null && super.mouseClicked(lastClick, lastDoubleClick);
	}

	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		for (Window w : windows)
			w.mouseReleased(mouseX, mouseY, button);

		return lastRelease != null && super.mouseReleased(lastRelease);
	}

	@Override
	public void tick() {
		for (Window w : windows)
			w.tick();

		super.tick();
	}

	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		for (Window w : windows)
			w.keyPressed(keyCode, scanCode, modifiers);

		return lastKey != null && super.keyPressed(lastKey);
	}

	public boolean charTyped(char chr, int modifiers) {
		for (Window w : windows)
			w.charTyped(chr, modifiers);

		return lastChar != null && super.charTyped(lastChar);
	}

	public void renderBackgroundTexture(GuiGraphicsExtractor drawContext) {
		int colorOffset = (int) ((System.currentTimeMillis() / 75) % 100);
		if (colorOffset > 50)
			colorOffset = 50 - (colorOffset - 50);

		// smooth
		colorOffset = (int) (-(Math.cos(Math.PI * (colorOffset / 50d)) - 1) / 2 * 50);

		// 26.3: Tesselator/BufferBuilder are gone from GUI code; a vertical gradient is the closest built-in.
		drawContext.fillGradient(0, 0, width, height + 16, 0xff000000 | (30 + colorOffset / 3) << 16 | 20 << 8 | 80, 0xff000000 | (105 + colorOffset) << 16 | 54 << 8 | 189);
	}

	// ---- 26.3 adapter -------------------------------------------------------------------------
	// Minecraft 26.3 calls these. They hand over to BleachHack's own methods above, which keep their
	// 1.20 shapes (render, mouseClicked(x, y, button), keyPressed(key, scanCode, mods), ...).
	// The last event is kept so those methods can still pass it on to Minecraft's own handling.

	private MouseButtonEvent lastClick;
	private boolean lastDoubleClick;
	private MouseButtonEvent lastRelease;
	private KeyEvent lastKey;
	private CharacterEvent lastChar;

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
		render(graphics, mouseX, mouseY, delta);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		lastClick = event;
		lastDoubleClick = doubleClick;
		return mouseClicked(event.x(), event.y(), toOldButton(event.button()));
	}

	@Override
	public boolean mouseReleased(MouseButtonEvent event) {
		lastRelease = event;
		return mouseReleased(event.x(), event.y(), toOldButton(event.button()));
	}

	@Override
	public boolean keyPressed(KeyEvent event) {
		lastKey = event;
		return keyPressed(event.key(), event.keycode(), event.modifiers());
	}

	@Override
	public boolean charTyped(CharacterEvent event) {
		lastChar = event;
		return charTyped((char) event.codepoint(), 0);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		return mouseScrolled(mouseX, mouseY, scrollY);
	}

	/** BleachHack's scroll handler (1.20 shape). */
	public boolean mouseScrolled(double mouseX, double mouseY, double amount) {
		return false;
	}

	@Override
	public boolean isPauseScreen() {
		return shouldPause();
	}

	/** BleachHack's name for isPauseScreen. */
	public boolean shouldPause() {
		return true;
	}

	/**
	 * 26.3 numbers mouse buttons the SDL way: left = 1, middle = 2, right = 3.
	 * BleachHack uses the old GLFW numbers: left = 0, right = 1, middle = 2.
	 */
	public static int toOldButton(int sdlButton) {
		return switch (sdlButton) {
			case 1 -> 0;
			case 3 -> 1;
			case 2 -> 2;
			default -> sdlButton - 1;
		};
	}

	/** The reverse of toOldButton, for handing a click to a Minecraft widget. */
	public static int toNewButton(int oldButton) {
		return switch (oldButton) {
			case 0 -> 1;
			case 1 -> 3;
			case 2 -> 2;
			default -> oldButton + 1;
		};
	}

	/** Colours in 26.3 are ARGB: a colour with no alpha (like 0xf0f0f0) is fully transparent. This makes it opaque. */
	public static int argb(int color) {
		return (color & 0xff000000) == 0 ? color | 0xff000000 : color;
	}
}
