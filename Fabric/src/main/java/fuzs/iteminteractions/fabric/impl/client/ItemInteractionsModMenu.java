package fuzs.iteminteractions.fabric.impl.client;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import net.fabricmc.loader.api.FabricLoader;

/** Mod Menu entrypoint: the LeivurUI config screen when LeivurUI is installed, otherwise no screen. */
public final class ItemInteractionsModMenu implements ModMenuApi {

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> FabricLoader.getInstance().isModLoaded("leivurui") ? ItemInteractionsConfigScreen.create(parent) : null;
    }
}
