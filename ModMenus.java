package dev.uncraftinglite;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public final class ModMenus {
    public static final MenuType<UncraftingMenu> UNCRAFTING = register("uncrafting", UncraftingMenu::new);

    private ModMenus() {}

    private static <T extends AbstractContainerMenu> MenuType<T> register(String name, MenuType.MenuSupplier<T> constructor) {
        return Registry.register(BuiltInRegistries.MENU,
                Identifier.fromNamespaceAndPath(UncraftingTableMod.MOD_ID, name),
                new MenuType<>(constructor, FeatureFlagSet.of()));
    }

    public static void initialize() {
    }
}
