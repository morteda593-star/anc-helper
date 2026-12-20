package com.anchormacro;

import com.anchormacro.config.AnchorMacroConfig;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AnchorMacroMod implements ClientModInitializer {
	public static final String MOD_ID = "anchormacro";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static AnchorMacroConfig config;
	private static MacroManager macroManager;

	@Override
	public void onInitializeClient() {
		config = AnchorMacroConfig.load();
		macroManager = new MacroManager(config);

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (macroManager != null) {
				macroManager.tick(client);
			}
		});

		LOGGER.info("[AnchorMacro] Loaded. Trigger key code: {}", config.triggerKey);
	}

	public static AnchorMacroConfig getConfig() {
		return config;
	}

	public static MacroManager getMacroManager() {
		return macroManager;
	}
}
