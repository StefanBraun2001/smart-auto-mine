package eu.stefanbraun612.smartautomine.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import eu.stefanbraun612.smartautomine.client.config.SmartAutoMineConfigScreen;
import net.fabricmc.loader.api.FabricLoader;

public class SmartAutoMineModMenu implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		// The screen class needs Cloth Config - don't even link it when that mod is missing.
		if (!FabricLoader.getInstance().isModLoaded("cloth-config2")) {
			return parent -> null;
		}
		return SmartAutoMineConfigScreen::build;
	}
}
