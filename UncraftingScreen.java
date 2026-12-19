package dev.uncraftinglite.client;

import dev.uncraftinglite.UncraftingMenu;
import dev.uncraftinglite.UncraftingTableMod;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;

public class UncraftingScreen extends AbstractContainerScreen<UncraftingMenu> {
    private static final Identifier WITH_BOOK = Identifier.fromNamespaceAndPath(UncraftingTableMod.MOD_ID, "textures/gui/uncrafting_table.png");
    private static final Identifier NO_BOOK = Identifier.fromNamespaceAndPath(UncraftingTableMod.MOD_ID, "textures/gui/uncrafting_table_nobook.png");

    public UncraftingScreen(UncraftingMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = 176;
        this.imageHeight = 166;
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractBackground(graphics, mouseX, mouseY, delta);
        Identifier texture = this.menu.bookSlotEnabled() ? WITH_BOOK : NO_BOOK;
        graphics.blit(RenderPipelines.GUI_TEXTURED, texture, this.leftPos, this.topPos, 0.0F, 0.0F, this.imageWidth, this.imageHeight, 256, 256);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        super.extractRenderState(graphics, mouseX, mouseY, delta);
        this.extractTooltip(graphics, mouseX, mouseY);
    }
}
