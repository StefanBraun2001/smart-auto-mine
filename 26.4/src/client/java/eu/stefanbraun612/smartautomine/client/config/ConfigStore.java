package eu.stefanbraun612.smartautomine.client.config;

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
 * Plain Gson load/save for config/smartautomine.json, so the mod never needs Cloth
 * Config just to read its settings. Cloth Config (when installed) only supplies the screen.
 */
public final class ConfigStore {
	private static final Logger LOGGER = LoggerFactory.getLogger("smartautomine");
	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static SmartAutoMineConfig config = new SmartAutoMineConfig();

	private ConfigStore() {
	}

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("smartautomine.json");
	}

	public static SmartAutoMineConfig get() {
		return config;
	}

	public static void load() {
		Path file = path();
		if (!Files.exists(file)) {
			config = new SmartAutoMineConfig();
			save();
			return;
		}
		try {
			SmartAutoMineConfig loaded = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), SmartAutoMineConfig.class);
			config = loaded != null ? loaded : new SmartAutoMineConfig();
			sanitize(config);
			// Rewrite so fields added in newer versions show up in the file for hand-editing.
			save();
		} catch (Exception e) {
			LOGGER.warn("Could not read {} - using defaults. The broken file is kept as .broken until the next save overwrites the original.", file.getFileName(), e);
			try {
				Files.copy(file, file.resolveSibling(file.getFileName() + ".broken"), StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException ignored) {
			}
			config = new SmartAutoMineConfig();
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
	// strings where the logic expects text - the Cloth screen used to be the only guard.
	private static void sanitize(SmartAutoMineConfig c) {
		SmartAutoMineConfig d = new SmartAutoMineConfig();
		if (c.durabilityWarningMode == null) c.durabilityWarningMode = d.durabilityWarningMode;
		if (c.toolRotationMode == null) c.toolRotationMode = d.toolRotationMode;
		if (c.regularMineMode == null) c.regularMineMode = d.regularMineMode;
		if (c.placeMineMenuMode == null) c.placeMineMenuMode = d.placeMineMenuMode;
		if (c.feedbackMode == null) c.feedbackMode = d.feedbackMode;
		if (c.foodSafetyPreset == null) c.foodSafetyPreset = d.foodSafetyPreset;
		if (c.autoEatAmountMode == null) c.autoEatAmountMode = d.autoEatAmountMode;
		if (c.durabilityWarningKeywords == null) c.durabilityWarningKeywords = new ArrayList<>();
		c.durabilityWarningKeywords.removeIf(s -> s == null);
		if (c.maxDuration == null) c.maxDuration = d.maxDuration;
		if (c.throttleMineDuration == null) c.throttleMineDuration = d.throttleMineDuration;
		if (c.throttlePauseDuration == null) c.throttlePauseDuration = d.throttlePauseDuration;
		if (c.toolKeyword == null) c.toolKeyword = d.toolKeyword;
		if (c.durabilityWarningSound == null) c.durabilityWarningSound = d.durabilityWarningSound;
		if (c.durabilityCriticalWarningSound == null) c.durabilityCriticalWarningSound = d.durabilityCriticalWarningSound;
		if (c.autoStopSound == null) c.autoStopSound = d.autoStopSound;
	}
}
