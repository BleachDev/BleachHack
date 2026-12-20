package org.bleachhack.module.mods;

import org.bleachhack.event.events.EventPacket;
import org.bleachhack.event.events.EventTick;
import org.bleachhack.eventbus.BleachSubscribe;
import org.bleachhack.module.Module;
import org.bleachhack.module.ModuleCategory;
import org.bleachhack.setting.module.SettingMode;

import net.minecraft.network.protocol.game.ServerboundPlayerInputPacket;
import net.minecraft.world.entity.player.Input;
import org.bleachhack.util.world.WorldUtils;

public class Sneak extends Module {

	private boolean packetSent;

	public Sneak() {
		super("Sneak", KEY_UNBOUND, ModuleCategory.MOVEMENT, "Makes you automatically sneak.",
				new SettingMode("Mode", "Legit", "Packet").withDesc("Mode for sneaking (Only other players will see u sneaking with packet mode)."));
	}

	@Override
	public void onDisable(boolean inWorld) {
		packetSent = false;
		mc.options.keyShift.setDown(false);

		if (inWorld)
			WorldUtils.sendShift(false);
	
		super.onDisable(inWorld);
	}

	@Override
	public void onEnable(boolean inWorld) {
		super.onEnable(inWorld);

		if (getSetting(0).asMode().getMode() == 1) {
			if (inWorld)
				WorldUtils.sendShift(true);

			packetSent = true;
		}
	}

	@BleachSubscribe
	public void onTick(EventTick event) {
		if (getSetting(0).asMode().getMode() == 0) {
			mc.options.keyShift.setDown(true);
		} else if (getSetting(0).asMode().getMode() == 1 && !packetSent) {
			WorldUtils.sendShift(true);
			packetSent = true;
		}
	}

	@BleachSubscribe
	public void onSendPacket(EventPacket.Send event) {
		// 26.3: sneaking rides on the input packet, so keep shift set on every one that goes out.
		if (packetSent && event.getPacket() instanceof ServerboundPlayerInputPacket p && !p.input().shift()) {
			Input i = p.input();
			event.setCancelled(true);
			mc.player.connection.send(new ServerboundPlayerInputPacket(
					new Input(i.forward(), i.backward(), i.left(), i.right(), i.jump(), true, i.sprint())));
		}
	}
}
