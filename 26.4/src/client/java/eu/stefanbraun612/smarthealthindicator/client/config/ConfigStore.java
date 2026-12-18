package eu.stefanbraun612.smarthealthindicator.client.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

/**
 * Plain Gson load/save for config/smarthealthindicator.json, so the mod never needs Cloth
 * Config just to read its settings. Cloth Config (when installed) only supplies the screen.
 */
public final class ConfigStore {
	private static final Logger LOGGER = LoggerFactory.getLogger("smarthealthindicator");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static SmartHealthIndicatorConfig config = new SmartHealthIndicatorConfig();

	private ConfigStore() {
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("smarthealthindicator.json");
	}

	public static SmartHealthIndicatorConfig get() {
		return config;
	}

	public static void load() {
		Path file = path();
		if (!Files.exists(file)) {
			config = new SmartHealthIndicatorConfig();
			save();
			return;
		}
		try {
			SmartHealthIndicatorConfig loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), SmartHealthIndicatorConfig.class);
			config = loaded != null ? loaded : new SmartHealthIndicatorConfig();
			sanitize(config);
			// Rewrite so fields added in newer versions show up in the file for hand-editing.
			save();
		} catch (Exception e) {
			LOGGER.warn("Could not read {} - using defaults. The broken file is kept as .broken until the next save overwrites the original.", file.getFileName(), e);
			try {
				Files.copy(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
			config = new SmartHealthIndicatorConfig();
		}
	}

	public static void save() {
		try {
			Files.writeString(path(), GSON.toJson(config), StandardCharsets.UTF_8);
		} catch (IOException e) {
			LOGGER.warn("Could not write {}", path().getFileName(), e);
		}
	}

	// Hand-edited JSON can hold unknown enum names (Gson turns those into null), nulls, or
	// out-of-range numbers - the Cloth screen used to be the only thing enforcing the ranges.
	private static void sanitize(SmartHealthIndicatorConfig c) {
		SmartHealthIndicatorConfig d = new SmartHealthIndicatorConfig();
		if (c.peekKeyBehavior == null) c.peekKeyBehavior = d.peekKeyBehavior;
		if (c.activePreset == null) c.activePreset = d.activePreset;
		if (c.preset1Mode == null) c.preset1Mode = d.preset1Mode;
		if (c.preset2Mode == null) c.preset2Mode = d.preset2Mode;
		if (c.preset3Mode == null) c.preset3Mode = d.preset3Mode;
		if (c.entityTypeListMode == null) c.entityTypeListMode = d.entityTypeListMode;
		if (c.playerNameListMode == null) c.playerNameListMode = d.playerNameListMode;
		if (c.entityTypeBlacklist == null) c.entityTypeBlacklist = new ArrayList<>();
		if (c.playerNameBlacklist == null) c.playerNameBlacklist = new ArrayList<>();
		c.entityTypeBlacklist.removeIf(s -> s == null);
		c.playerNameBlacklist.removeIf(s -> s == null);
		c.healthDecimalPlaces = Math.max(0, Math.min(2, c.healthDecimalPlaces));
		c.cacheDurationMs = Math.max(0, Math.min(1000, c.cacheDurationMs));
		c.preset1HorizontalRadius = Math.max(0.0f, c.preset1HorizontalRadius);
		c.preset1VerticalRadius = Math.max(0.0f, c.preset1VerticalRadius);
		c.preset2HorizontalRadius = Math.max(0.0f, c.preset2HorizontalRadius);
		c.preset2VerticalRadius = Math.max(0.0f, c.preset2VerticalRadius);
		c.preset3HorizontalRadius = Math.max(0.0f, c.preset3HorizontalRadius);
		c.preset3VerticalRadius = Math.max(0.0f, c.preset3VerticalRadius);
	}
}
