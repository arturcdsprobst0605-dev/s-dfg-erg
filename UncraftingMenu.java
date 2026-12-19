package dev.uncraftinglite;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.Level;

/**
 * Slots: 0 = item a desfazer, 1 = livro (opcional), 2..10 = prévia dos ingredientes (3x3),
 * 11..46 = inventário do jogador. Clicar em qualquer slot da prévia executa o "uncraft".
 */
public class UncraftingMenu extends AbstractContainerMenu {
    private static final int INPUT = 0;
    private static final int BOOK = 1;
    private static final int OUT_START = 2;
    private static final int OUT_END = OUT_START + 9;
    private static final int INV_START = OUT_END;
    private static final int INV_END = INV_START + Inventory.INVENTORY_SIZE;

    private final ContainerLevelAccess access;
    private final ContainerData data;
    private final Level level;

    private final SimpleContainer input = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            UncraftingMenu.this.slotsChanged(this);
        }
    };
    private final SimpleContainer book = new SimpleContainer(1) {
        @Override
        public void setChanged() {
            super.setChanged();
            UncraftingMenu.this.slotsChanged(this);
        }
    };
    private final SimpleContainer preview = new SimpleContainer(9);

    private UncraftRecipes.Entry currentEntry = null;

    // Construtor do cliente
    public UncraftingMenu(int containerId, Inventory inventory) {
        this(containerId, inventory, ContainerLevelAccess.NULL, new SimpleContainerData(1));
    }

    // Construtor do servidor
    public UncraftingMenu(int containerId, Inventory inventory, ContainerLevelAccess access, ContainerData data) {
        super(ModMenus.UNCRAFTING, containerId);
        this.access = access;
        this.data = data;
        this.level = inventory.player.level();

        this.addSlot(new Slot(input, 0, 36, 35));
        this.addSlot(new BookSlot(book, 0, 8, 35));
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 3; col++) {
                this.addSlot(new PreviewSlot(preview, col + row * 3, 94 + col * 18, 17 + row * 18));
            }
        }
        this.addStandardInventorySlots(inventory, 8, 84);
        this.addDataSlots(data);
    }

    public boolean bookSlotEnabled() {
        return data.get(0) == 1;
    }

    // ---------- slots ----------

    private final class BookSlot extends Slot {
        BookSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return stack.is(Items.BOOK);
        }

        @Override
        public boolean isActive() {
            return bookSlotEnabled();
        }
    }

    private static final class PreviewSlot extends Slot {
        PreviewSlot(Container container, int index, int x, int y) {
            super(container, index, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return false;
        }

        @Override
        public boolean mayPickup(Player player) {
            return false;
        }
    }

    // ---------- lógica (só no servidor) ----------

    @Override
    public void slotsChanged(Container container) {
        super.slotsChanged(container);
        if (container == input) {
            updatePreview();
        }
    }

    private void updatePreview() {
        if (!(level instanceof ServerLevel serverLevel)) return;
        currentEntry = null;
        preview.clearContent();

        ItemStack stack = input.getItem(0);
        if (stack.isEmpty()) return;
        if (stack.isDamaged() && !UncraftConfig.get().uncraftDamagedItem) return;
        if (UncraftRecipes.isBlacklisted(stack.getItem())) return;

        UncraftRecipes.Entry entry = UncraftRecipes.find(serverLevel.getServer(), stack.getItem());
        if (entry == null || stack.getCount() < entry.resultCount()) return;

        currentEntry = entry;
        for (int i = 0; i < entry.ingredients().size() && i < 9; i++) {
            preview.setItem(i, new ItemStack(entry.ingredients().get(i)));
        }
    }

    @Override
    public void clicked(int slotId, int button, ClickType clickType, Player player) {
        if (slotId >= OUT_START && slotId < OUT_END) {
            if (!player.level().isClientSide()) {
                uncraft(player);
            }
            return;
        }
        super.clicked(slotId, button, clickType, player);
    }

    private void uncraft(Player player) {
        UncraftRecipes.Entry entry = currentEntry;
        ItemStack stack = input.getItem(0);
        if (entry == null || stack.isEmpty() || stack.getItem() != entry.result() || stack.getCount() < entry.resultCount()) {
            return;
        }

        int cost = UncraftConfig.get().consumeXpLevels;
        boolean free = player.getAbilities().instabuild || cost <= 0;
        if (!free) {
            if (player.experienceLevel < cost) {
                player.displayClientMessage(Component.translatable("message." + UncraftingTableMod.MOD_ID + ".not_enough_xp", cost), true);
                return;
            }
            player.giveExperienceLevels(-cost);
        }

        ItemEnchantments enchantments = stack.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);

        stack.shrink(entry.resultCount());
        if (stack.isEmpty()) {
            input.setItem(0, ItemStack.EMPTY);
        } else {
            input.setChanged();
        }

        for (var item : entry.ingredients()) {
            player.getInventory().placeItemBackInInventory(new ItemStack(item));
        }

        if (UncraftConfig.get().restoreEnchantmentBook && !enchantments.isEmpty() && book.getItem(0).is(Items.BOOK)) {
            ItemStack enchanted = new ItemStack(Items.ENCHANTED_BOOK);
            enchanted.set(DataComponents.STORED_ENCHANTMENTS, enchantments);
            book.getItem(0).shrink(1);
            if (book.getItem(0).isEmpty()) {
                book.setItem(0, ItemStack.EMPTY);
            } else {
                book.setChanged();
            }
            player.getInventory().placeItemBackInInventory(enchanted);
        }
        broadcastChanges();
    }

    // ---------- boilerplate do menu ----------

    @Override
    public ItemStack quickMoveStack(Player player, int slotIndex) {
        if (slotIndex >= OUT_START && slotIndex < OUT_END) {
            return ItemStack.EMPTY;
        }
        Slot slot = this.slots.get(slotIndex);
        if (!slot.hasItem()) {
            return ItemStack.EMPTY;
        }
        ItemStack stack = slot.getItem();
        ItemStack original = stack.copy();

        if (slotIndex == INPUT || slotIndex == BOOK) {
            if (!this.moveItemStackTo(stack, INV_START, INV_END, true)) {
                return ItemStack.EMPTY;
            }
        } else {
            boolean moved = false;
            if (stack.is(Items.BOOK) && bookSlotEnabled()) {
                moved = this.moveItemStackTo(stack, BOOK, BOOK + 1, false);
            }
            if (!moved && !this.moveItemStackTo(stack, INPUT, INPUT + 1, false)) {
                return ItemStack.EMPTY;
            }
        }

        if (stack.isEmpty()) {
            slot.setByPlayer(ItemStack.EMPTY);
        } else {
            slot.setChanged();
        }
        return original;
    }

    @Override
    public boolean stillValid(Player player) {
        return stillValid(this.access, player, ModBlocks.UNCRAFTING_TABLE);
    }

    @Override
    public void removed(Player player) {
        super.removed(player);
        this.access.execute((lvl, pos) -> {
            this.clearContainer(player, input);
            this.clearContainer(player, book);
        });
    }
}
