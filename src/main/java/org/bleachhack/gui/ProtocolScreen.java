/*
 * This file is part of the BleachHack distribution (https://github.com/BleachDev/BleachHack/).
 * Copyright (c) 2021 Bleach and contributors.
 *
 * This source code is subject to the terms of the GNU General Public
 * License, version 3. If a copy of the GPL was not distributed with this
 * file, You can obtain one at: https://www.gnu.org/licenses/gpl-3.0.txt
 */
package org.bleachhack.gui;

import net.minecraft.MinecraftVersion;
import net.minecraft.SharedConstants;
import net.minecraft.client.ClientBrandRetriever;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.server.packs.resources.ResourceType;
import net.minecraft.network.chat.Component;
import org.apache.commons.lang3.math.NumberUtils;


public class ProtocolScreen extends Screen {
	
	public static String BRAND = null;

	private EditBox versionField;
	private EditBox protocolField; // int
	private EditBox packVerField; // int
	private EditBox brandField;
	private Button addButton;
	private Screen parent;

	public ProtocolScreen(Screen parent) {
		super(Component.literal("Protocol Screen"));
		this.parent = parent;
	}

	public void init() {
		super.init();

		addButton = addRenderableWidget(Button.builder(Component.literal("Done"), button -> {
			int i = Integer.parseInt(protocolField.getText());
			int i1 = Integer.parseInt(packVerField.getText());

			MinecraftVersion version = (MinecraftVersion) SharedConstants.getCurrentVersion();
			version.name = versionField.getText();
			// version.releaseTarget = versionField.getText();
			version.protocolVersion =  i;
			version.dataPackVersion = i1;
			BRAND = brandField.getText();

			close();
		}).pos(width / 2 - 100, height / 2 + 50).size(196, 20).build());

		addRenderableWidget(Button.builder(Component.literal("Cancel"),
				button -> close()).pos(width / 2 - 100, height / 2 + 73).size(196, 20).build());

		versionField = addRenderableWidget(new EditBox(font, width / 2 - 98, height / 2 - 60, 196, 18, Component.empty()));
		versionField.setText(SharedConstants.getCurrentVersion().getName());

		protocolField = addRenderableWidget(new EditBox(font, width / 2 - 98, height / 2 - 35, 196, 18, Component.empty()));
		protocolField.setText(Integer.toString(SharedConstants.getProtocolVersion()));
		protocolField.setResponder(text -> updateAddButton());

		packVerField = addRenderableWidget(new EditBox(font, width / 2 - 98, height / 2 - 10, 196, 18, Component.empty()));
		packVerField.setText(Integer.toString(SharedConstants.getCurrentVersion().getResourceVersion(ResourceType.CLIENT_RESOURCES)));
		packVerField.setResponder(text -> updateAddButton());
		
		brandField = addRenderableWidget(new EditBox(font, width / 2 - 98, height / 2 + 15, 128, 18, Component.empty()));
		brandField.setText(ClientBrandRetriever.getClientModName());
		
		addRenderableWidget(Button.builder(Component.literal("V"),
				button -> brandField.setText("vanilla")).pos(width / 2 + 33, height / 2 + 14).size(20, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Fa"),
				button -> brandField.setText("fabric")).pos(width / 2 + 56, height / 2 + 14).size(20, 20).build());
		addRenderableWidget(Button.builder(Component.literal("Fo"),
				button -> brandField.setText("forge")).pos(width / 2 + 79, height / 2 + 14).size(20, 20).build());
	}

	public void render(GuiGraphicsExtractor drawContext, int mouseX, int mouseY, float delta) {
		renderBackground(drawContext, mouseX, mouseY, delta);
		drawContext.drawString(font, "NOTE: This will not make the game compatible with other versions", width / 5, 5, 0xaaaaaa);
		drawContext.drawString(font, "It will only change what the client says it is to servers.", width / 5, 15, 0xaaaaaa);
		drawContext.drawTextWithShadow(font, "Version:", width / 2 - 103 - font.getWidth("Version:"), height / 2 - 55, 0xaaaaaa);
		drawContext.drawTextWithShadow(font, "Protocol:", width / 2 - 103 - font.getWidth("Protocol:"), height / 2 - 30, 0xaaaaaa);
		drawContext.drawTextWithShadow(font, "Pack Ver:", width / 2 - 103 - font.getWidth("Pack Ver:"), height / 2 - 5, 0xaaaaaa);
		drawContext.drawTextWithShadow(font, "Brand:", width / 2 - 103 - font.getWidth("Brand:"), height / 2 + 20, 0xaaaaaa);

		super.render(drawContext, mouseX, mouseY, delta);
	}

	public void close() {
		client.setScreen(parent);
	}

	public void tick() {
		super.tick();
		//versionField.tick();
		//protocolField.tick();
		//packVerField.tick();
		//brandField.tick();

		super.tick();
	}

	private void updateAddButton() {
		addButton.active = NumberUtils.isDigits(protocolField.getText()) && NumberUtils.isDigits(packVerField.getText());
	}
}
