package eu.stefanbraun612.smarthealthindicator.client;

import com.mojang.blaze3d.platform.InputConstants;
import eu.stefanbraun612.smarthealthindicator.client.config.SmartHealthIndicatorConfig;
import eu.stefanbraun612.smarthealthindicator.client.config.ConfigStore;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class SmartHealthIndicatorClient implements ClientModInitializer {
	public static final String MOD_ID = "smarthealthindicator";

	private static KeyMapping peekKey;
	private static KeyMapping preset1Key;
	private static KeyMapping preset2Key;
	private static KeyMapping preset3Key;
	private static final HealthOverlayHud overlay = new HealthOverlayHud();

	@Override
	public void onInitializeClient() {
		ConfigStore.load();

		KeyMapping.Category category = KeyMapping.Category.register(
				Identifier.fromNamespaceAndPath(MOD_ID, "main"));

		peekKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.smarthealthindicator.peek",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_H,
				category
		));

		preset1Key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.smarthealthindicator.toggle_preset1",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_G,
				category
		));

		preset2Key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.smarthealthindicator.toggle_preset2",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_B,
				category
		));

		preset3Key = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.smarthealthindicator.toggle_preset3",
				InputConstants.Type.KEYBOARD,
				InputConstants.KEY_UP,
				category
		));

		HudElementRegistry.addLast(
				Identifier.fromNamespaceAndPath(MOD_ID, "health_overlay"),
				overlay);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			while (preset1Key.consumeClick()) {
				handlePresetToggle(SmartHealthIndicatorConfig.ActivePreset.PRESET_1, client);
			}
			while (preset2Key.consumeClick()) {
				handlePresetToggle(SmartHealthIndicatorConfig.ActivePreset.PRESET_2, client);
			}
			while (preset3Key.consumeClick()) {
				handlePresetToggle(SmartHealthIndicatorConfig.ActivePreset.PRESET_3, client);
			}
		});

		// Cached health text must never survive a disconnect/rejoin or a switch to a
		// different server - otherwise it's exactly the "stale/misleading on multiplayer"
		// failure this mod was built to avoid.
		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> overlay.clearCache());
		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> overlay.clearCache());
	}

	// Pressing the key for the preset that's already active turns the whole overlay off;
	// pressing the other preset's key switches straight over, since only one preset can be
	// active at once - same convention as Smart Auto Mine's two mode keys.
	private static void handlePresetToggle(SmartHealthIndicatorConfig.ActivePreset requested, Minecraft client) {
		SmartHealthIndicatorConfig config = config();
		config.activePreset = config.activePreset == requested ? SmartHealthIndicatorConfig.ActivePreset.NONE : requested;
		ConfigStore.save();
		if (client.player == null) {
			return;
		}
		String label = switch (config.activePreset) {
			case NONE -> "Smart Health Indicator: OFF";
			case PRESET_1 -> "Smart Health Indicator: Preset 1";
			case PRESET_2 -> "Smart Health Indicator: Preset 2";
			case PRESET_3 -> "Smart Health Indicator: Preset 3";
		};
		client.gui.hud.setOverlayMessage(Component.literal(label), false);
	}

	/** True while the hold-to-peek key is held, forcing the effective display mode to ALL. */
	public static boolean isPeeking() {
		return peekKey != null && peekKey.isDown();
	}

	/** The HUD element, for HudMixin to draw while the HUD is hidden. */
	public static HealthOverlayHud overlay() {
		return overlay;
	}

	public static SmartHealthIndicatorConfig config() {
		return ConfigStore.get();
	}
}
