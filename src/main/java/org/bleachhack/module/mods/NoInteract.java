package org.bleachhack.module.mods;

import org.bleachhack.event.events.EventInteract;
import org.bleachhack.eventbus.BleachSubscribe;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleCategory;
import org.bleachhack.setting.module.SettingBlockList;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

/**
 * @author CUPZYY
 */

public class NoInteract extends Module {

    public NoInteract() {
        super("NoInteract", KEY_UNBOUND, ModuleCategory.PLAYER, "Prevents you from interacting with certain blocks.",
                new SettingBlockList("Edit Blocks", "Edit NoInteract Blocks",
                        Blocks.BED.white(),
                        Blocks.BED.orange(),
                        Blocks.BED.magenta(),
                        Blocks.BED.lightBlue(),
                        Blocks.BED.yellow(),
                        Blocks.BED.lime(),
                        Blocks.BED.pink(),
                        Blocks.BED.gray(),
                        Blocks.BED.lightGray(),
                        Blocks.BED.cyan(),
                        Blocks.BED.purple(),
                        Blocks.BED.blue(),
                        Blocks.BED.brown(),
                        Blocks.BED.green(),
                        Blocks.BED.red(),
                        Blocks.BED.black(),
                        Blocks.RESPAWN_ANCHOR).withDesc("Edit the blocks to not interact with."));
    }

    @BleachSubscribe
    public void onSendPacket(EventInteract.InteractBlock event) {
        if (getSetting(0).asList(Block.class).contains(mc.level.getBlockState(event.getHitResult().getBlockPos()).getBlock())) {
        	event.setCancelled(true);
        }
    }
}
