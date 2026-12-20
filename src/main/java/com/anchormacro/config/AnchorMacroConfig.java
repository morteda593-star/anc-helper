package com.anchormacro.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

public class AnchorMacroConfig {
	private static final Logger LOGGER = LoggerFactory.getLogger("anchormacro");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path CONFIG_PATH = FabricLoader.getInstance().getConfigDir().resolve("anchormacro.json");

	public boolean enabled = true;
	/** GLFW key code for the trigger key. Default: G */
	public int triggerKey = GLFW.GLFW_KEY_G;
	/** Delay in ticks between macro steps. */
	public int stepDelayTicks = 1;

	public static AnchorMacroConfig load() {
		if (Files.exists(CONFIG_PATH)) {
			try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
				AnchorMacroConfig loaded = GSON.fromJson(reader, AnchorMacroConfig.class);
				if (loaded != null) {
					loaded.clamp();
					return loaded;
				}
			} catch (Exception e) {
				LOGGER.error("[AnchorMacro] Failed to load config, using defaults", e);
			}
		}
		AnchorMacroConfig config = new AnchorMacroConfig();
		config.save();
		return config;
	}

	public void save() {
		clamp();
		try {
			Files.createDirectories(CONFIG_PATH.getParent());
			try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
				GSON.toJson(this, writer);
			}
		} catch (IOException e) {
			LOGGER.error("[AnchorMacro] Failed to save config", e);
		}
	}

	private void clamp() {
		if (stepDelayTicks < 0) stepDelayTicks = 0;
		if (stepDelayTicks > 20) stepDelayTicks = 20;
	}
}
