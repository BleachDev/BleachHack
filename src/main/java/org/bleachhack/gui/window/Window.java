/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.gui.window;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.bleachhack.gui.window.widget.WindowWidget;

import java.util.ArrayList;
import java.util.ConcurrentModificationException;
import java.util.List;

public class Window {

	public int x1;
	public int y1;
	public int x2;
	public int y2;

	public String title;
	public ItemStack icon;

	public boolean closed;
	public boolean selected = false;

	private List<WindowWidget> widgets = new ArrayList<>();

	protected boolean dragging;
	protected int dragOffX;
	protected int dragOffY;

	public Window(int x1, int y1, int x2, int y2, String title, ItemStack icon) {
		this(x1, y1, x2, y2, title, icon, false);
	}

	public Window(int x1, int y1, int x2, int y2, String title, ItemStack icon, boolean closed) {
		this.x1 = x1;
		this.y1 = y1;
		this.x2 = x2;
		this.y2 = y2;
		this.title = title;
		this.icon = icon;
		this.closed = closed;
	}

	public List<WindowWidget> getWidgets() {
		return widgets;
	}

	public <T extends WindowWidget> T addWidget(T widget) {
		widgets.add(widget);
		return widget;
	}

	public void render(GuiGraphicsExtractor drawContext, int mouseX, int mouseY) {
		Font textRend = Minecraft.getInstance().font;

		if (dragging) {
			x2 = (x2 - x1) + mouseX - dragOffX - Math.min(0, mouseX - dragOffX);
			y2 = (y2 - y1) + mouseY - dragOffY - Math.min(0, mouseY - dragOffY);
			x1 = Math.max(0, mouseX - dragOffX);
			y1 = Math.max(0, mouseY - dragOffY);
		}

		drawBackground(drawContext, mouseX, mouseY, textRend);

		for (WindowWidget w : widgets) {
			if (w.shouldRender(x1, y1, x2, y2)) {
				w.render(drawContext, x1, y1, mouseX, mouseY);
			}
		}

		boolean blockItem = icon != null && icon.getItem() instanceof BlockItem;

		/* window icon */
		if (icon != null) {
			drawContext.pose().pushMatrix();
			drawContext.pose().translate(x1 + (blockItem ? 3 : 2), y1 + 2);
			drawContext.pose().scale(0.6f, 0.6f);

			//DiffuseLighting.enableGuiDepthLighting();

			drawContext.item(icon, 0, 0);
			drawContext.pose().popMatrix();
		}

		/* window title */
		drawContext.text(textRend, title,
				x1 + (icon == null || icon.getItem() == Items.AIR ? 4 : (blockItem ? 15 : 14)), y1 + 3, 0xffffffff);
	}

	protected void drawBackground(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, Font textRend) {
		/* background */
		drawContext.fill(x1, y1 + 1, x1 + 1, y2 - 1, 0xff6060b0);
		horizontalGradient(x1 + 1, y1, x2 - 1, y1 + 1, 0xff6060b0, 0xff8070b0);
		drawContext.fill(x2 - 1, y1 + 1, x2, y2 - 1, 0xff8070b0);
		horizontalGradient(x1 + 1, y2 - 1, x2 - 1, y2, 0xff6060b0, 0xff8070b0);

		drawContext.fill(x1 + 1, y1 + 12, x2 - 1, y2 - 1, 0x90606090);

		/* title bar */
		horizontalGradient(x1 + 1, y1 + 1, x2 - 1, y1 + 12, (selected ? 0xff6060b0 : 0xff606060), (selected ? 0xff8070b0 : 0xffa0a0a0));

		/* buttons */
		drawContext.text(textRend, "x", x2 - 10, y1 + 3, 0xff000000, false);
		drawContext.text(textRend, "x", x2 -11, y1 + 2, -1, false);

		drawContext.text(textRend, "_", x2 - 22, y1 + 2, 0xff000000, false);
		drawContext.text(textRend, "_", x2 - 22, y1 + 1, -1, false);
	}

	public boolean shouldClose(int mouseX, int mouseY) {
		return selected && mouseX > x2 - 23 && mouseX < x2 && mouseY > y1 + 2 && mouseY < y1 + 12;
	}

	public void mouseClicked(double mouseX, double mouseY, int button) {
		if (mouseX >= x1 && mouseX <= x2 - 2 && mouseY >= y1 && mouseY <= y1 + 11) {
			dragging = true;
			dragOffX = (int) mouseX - x1;
			dragOffY = (int) mouseY - y1;
		}

		if (selected) {
			try {
				for (WindowWidget w : widgets) {
					if (w.shouldRender(x1, y1, x2, y2)) {
						w.mouseClicked(x1, y1, (int) mouseX, (int) mouseY, button);
					}
				}
			} catch (ConcurrentModificationException ignored) {}
		}
	}

	public void mouseReleased(double mouseX, double mouseY, int button) {
		dragging = false;

		if (selected) {
			for (WindowWidget w : widgets) {
				if (w.shouldRender(x1, y1, x2, y2)) {
					w.mouseReleased(x1, y1, (int) mouseX, (int) mouseY, button);
				}
			}
		}
	}

	public void tick() {
		for (WindowWidget w : widgets) {
			w.tick();
		}
	}

	public void charTyped(char chr, int modifiers) {
		if (selected) {
			for (WindowWidget w : widgets) {
				w.charTyped(chr, modifiers);
			}
		}
	}

	public void keyPressed(int keyCode, int scanCode, int modifiers) {
		if (selected) {
			for (WindowWidget w : widgets) {
				w.keyPressed(keyCode, scanCode, modifiers);
			}
		}
	}

	public static void fill(GuiGraphicsExtractor drawContext, int x1, int y1, int x2, int y2) {
		fill(drawContext, x1, y1, x2, y2, 0xff6060b0, 0xff8070b0, 0x00000000);
	}

	public static void fill(GuiGraphicsExtractor drawContext, int x1, int y1, int x2, int y2, int fill) {
		fill(drawContext, x1, y1, x2, y2, 0xff6060b0, 0xff8070b0, fill);
	}

	public static void fill(GuiGraphicsExtractor drawContext, int x1, int y1, int x2, int y2, int colTop, int colBot, int colFill) {
		drawContext.fill(x1, y1 + 1, x1 + 1, y2 - 1, colTop);
		drawContext.fill(x1 + 1, y1, x2 - 1, y1 + 1, colTop);
		drawContext.fill(x2 - 1, y1 + 1, x2, y2 - 1, colBot);
		drawContext.fill(x1 + 1, y2 - 1, x2 - 1, y2, colBot);
		drawContext.fill(x1 + 1, y1 + 1, x2 - 1, y2 - 1, colFill);
	}

	/** The graphics of the frame being drawn. WindowScreen sets it, so the static helpers below can draw. */
	public static GuiGraphicsExtractor frame;

	// 26.3: the old code drew these quads with Tesselator, which GUI code can't use anymore.
	// A left-to-right gradient is drawn as 1-pixel columns, each in the blended colour.
	public static void horizontalGradient(int x1, int y1, int x2, int y2, int color1, int color2) {
		if (frame != null) horizontalGradient(frame, x1, y1, x2, y2, color1, color2);
	}

	public static void horizontalGradient(GuiGraphicsExtractor context, int x1, int y1, int x2, int y2, int color1, int color2) {
		int w = x2 - x1;
		if (w <= 0) return;
		for (int i = 0; i < w; i++) {
			context.fill(x1 + i, y1, x1 + i + 1, y2, lerpColor(color1, color2, w == 1 ? 0f : i / (float) (w - 1)));
		}
	}

	private static int lerpColor(int c1, int c2, float t) {
		int a = (int) ((c1 >>> 24) + ((c2 >>> 24) - (c1 >>> 24)) * t);
		int r = (int) ((c1 >> 16 & 255) + ((c2 >> 16 & 255) - (c1 >> 16 & 255)) * t);
		int g = (int) ((c1 >> 8 & 255) + ((c2 >> 8 & 255) - (c1 >> 8 & 255)) * t);
		int b = (int) ((c1 & 255) + ((c2 & 255) - (c1 & 255)) * t);
		return a << 24 | r << 16 | g << 8 | b;
	}

	public static void verticalGradient(GuiGraphicsExtractor context, int x1, int y1, int x2, int y2, int color1, int color2) {
		context.fillGradient(x1, y1, x2, y2, color1, color2);
	}
}
