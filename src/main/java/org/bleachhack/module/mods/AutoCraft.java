package org.bleachhack.module.mods;

import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.Items;
import org.bleachhack.event.events.EventTick;
import org.bleachhack.eventbus.BleachSubscribe;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleCategory;
import org.bleachhack.setting.module.SettingItemList;
import org.bleachhack.setting.module.SettingSlider;
import org.bleachhack.setting.module.SettingToggle;
import org.bleachhack.util.BleachLogger;

import net.minecraft.world.item.Item;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.ContainerInput;

public class AutoCraft extends Module {

	private int crafted;

	public AutoCraft() {
		super("AutoCraft", KEY_UNBOUND, ModuleCategory.MISC, "Automatically craft things.",
				new SettingItemList("Edit Items", "Items you want to craft.").withDesc("Edit crafting items."),
				new SettingToggle("CraftAll", false).withDesc("Crafts maximum possible amount amount per craft (shift-clicking)."),
				new SettingToggle("Drop", false).withDesc("Automatically drops crafted items (useful for when not enough inventory space)."),
				new SettingToggle("MaxItems", false).withDesc("Turns AutoCraft off after crafting a certain amount of items.").withChildren(
						new SettingSlider("Items", 1, 512, 64, 0).withDesc("How many items to craft."),
						new SettingToggle("Notify", true).withDesc("Notifies you after it finished crafting the items.")));
	}

	@Override
	public void onEnable(boolean inWorld) {
		super.onEnable(inWorld);

		crafted = 0;
		if (getSetting(0).asList(Item.class).getValue().isEmpty()) {
			BleachLogger.error("AutoCraft items are empty.");
			setEnabled(false);
		}
	}

	@BleachSubscribe
	public void onTick(EventTick event) {
		SettingToggle maxItems = getSetting(3).asToggle();
		if (maxItems.getState() && crafted >= maxItems.getChild(0).asSlider().getValueInt()) {
			if (maxItems.getChild(1).asToggle().getState())
				BleachLogger.info("Disabled AutoCraft after crafting " + crafted + " items.");

			setEnabled(false);
			return;
		}

		if (!(mc.player.containerMenu instanceof CraftingMenu))
			return;

		// quick hack
		CraftingMenu handler = (CraftingMenu) mc.player.containerMenu;
		mc.player.getRecipeBook().setOpen(handler.getRecipeBookType(), true);

		CraftingMenu currentScreenHandler = (CraftingMenu) mc.player.containerMenu;
		var recipeResultCollectionList = mc.player.getRecipeBook().getCollections();

		boolean craftAll = getSetting(1).asToggle().getState();
		boolean drop = getSetting(2).asToggle().getState();

		for (var recipeResultCollection : recipeResultCollectionList) {
			for (var recipe : recipeResultCollection.getRecipes()) {
				// 26.3: a recipe's result is read from its display with a level context; crafting uses its id.
				var results = recipe.resultItems(SlotDisplayContext.fromLevel(mc.level));
				var output = results.isEmpty() ? Items.AIR : results.get(0).getItem();
				if (getSetting(0).asList(Item.class).contains(output)) {
					mc.gameMode.handlePlaceRecipe(currentScreenHandler.containerId, recipe.id(), craftAll);
					mc.gameMode.handleContainerInput(currentScreenHandler.containerId, 0, 0,
							drop ? ContainerInput.THROW : ContainerInput.QUICK_MOVE, mc.player);

					crafted++;
					return;
				}
			}
		}
	}

}
