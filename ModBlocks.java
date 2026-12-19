package dev.uncraftinglite;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;

public final class ModBlocks {
    private static final Identifier ID = Identifier.fromNamespaceAndPath(UncraftingTableMod.MOD_ID, "uncrafting_table");
    private static final ResourceKey<Block> BLOCK_KEY = ResourceKey.create(Registries.BLOCK, ID);
    private static final ResourceKey<Item> ITEM_KEY = ResourceKey.create(Registries.ITEM, ID);

    public static final Block UNCRAFTING_TABLE = Registry.register(
            BuiltInRegistries.BLOCK, BLOCK_KEY,
            new UncraftingTableBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.CRAFTING_TABLE).setId(BLOCK_KEY)));

    public static final Item UNCRAFTING_TABLE_ITEM = Registry.register(
            BuiltInRegistries.ITEM, ITEM_KEY,
            new BlockItem(UNCRAFTING_TABLE, new Item.Properties().useBlockDescriptionPrefix().setId(ITEM_KEY)));

    private ModBlocks() {}

    /** Só serve para forçar o carregamento da classe (e portanto o registro). */
    public static void initialize() {
        CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.FUNCTIONAL_BLOCKS)
                .register(tab -> tab.accept(UNCRAFTING_TABLE_ITEM));
    }
}
