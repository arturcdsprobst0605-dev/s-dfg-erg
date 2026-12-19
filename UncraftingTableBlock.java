package dev.uncraftinglite;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class UncraftingTableBlock extends Block {
    private static final Component TITLE = Component.translatable("container." + UncraftingTableMod.MOD_ID + ".uncrafting");

    public UncraftingTableBlock(Properties properties) {
        super(properties);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide()) {
            // Dados sincronizados com o cliente: [0] = slot de livro habilitado
            ContainerData data = new ContainerData() {
                @Override
                public int get(int index) {
                    return UncraftConfig.get().restoreEnchantmentBook ? 1 : 0;
                }

                @Override
                public void set(int index, int value) {
                }

                @Override
                public int getCount() {
                    return 1;
                }
            };
            player.openMenu(new SimpleMenuProvider(
                    (containerId, inventory, p) -> new UncraftingMenu(containerId, inventory, ContainerLevelAccess.create(level, pos), data),
                    TITLE));
        }
        return InteractionResult.SUCCESS;
    }
}
