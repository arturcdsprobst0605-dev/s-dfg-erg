package dev.uncraftinglite.client;

import dev.uncraftinglite.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.gui.screens.MenuScreens;

public class UncraftingTableClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        MenuScreens.register(ModMenus.UNCRAFTING, UncraftingScreen::new);
    }
}
