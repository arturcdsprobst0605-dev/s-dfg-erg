package dev.uncraftinglite;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class UncraftingTableMod implements ModInitializer {
    public static final String MOD_ID = "uncrafting_table_lite";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        UncraftConfig.load();
        ModBlocks.initialize();
        ModMenus.initialize();

        // Receitas mudam quando os data packs recarregam: refaz o índice na próxima vez que for usado.
        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> UncraftRecipes.invalidate());
        ServerLifecycleEvents.SERVER_STARTED.register(server -> UncraftRecipes.invalidate());
    }
}
