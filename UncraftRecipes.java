package dev.uncraftinglite;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapelessRecipe;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * Índice "item resultado -> ingredientes" montado a partir das receitas de criação
 * (com forma e sem forma) carregadas no servidor.
 *
 * ATENÇÃO: este é o único arquivo que mexe na API de receitas do Minecraft, que mudou
 * bastante no 26.3. Se o compilador reclamar de algo aqui, o conserto fica isolado neste arquivo.
 */
public final class UncraftRecipes {
    public record Entry(Item result, int resultCount, List<Item> ingredients) {}

    private static Map<Item, Entry> index = null;

    private UncraftRecipes() {}

    /** Chamado quando os data packs recarregam. */
    public static synchronized void invalidate() {
        index = null;
    }

    public static synchronized Entry find(MinecraftServer server, Item item) {
        if (index == null) {
            index = build(server);
            UncraftingTableMod.LOGGER.info("Uncrafting Table Lite: {} receitas desfazíveis indexadas.", index.size());
        }
        return index.get(item);
    }

    private static Map<Item, Entry> build(MinecraftServer server) {
        Map<Item, Entry> map = new HashMap<>();
        for (RecipeHolder<?> holder : server.getRecipeManager().getRecipes()) {
            Recipe<?> recipe = holder.value();
            if (!(recipe instanceof ShapedRecipe) && !(recipe instanceof ShapelessRecipe)) continue;
            try {
                ItemStack result = ((CraftingRecipe) recipe).assemble(CraftingInput.EMPTY);
                if (result.isEmpty()) continue;

                List<Item> items = new ArrayList<>();
                for (Ingredient ingredient : recipe.placementInfo().ingredients()) {
                    Optional<Item> first = ingredient.items().map(Holder::value).findFirst();
                    if (first.isEmpty()) {
                        items.clear();
                        break;
                    }
                    items.add(first.get());
                }
                if (items.isEmpty() || items.size() > 9) continue;
                if (items.stream().allMatch(i -> i == result.getItem())) continue;

                map.putIfAbsent(result.getItem(), new Entry(result.getItem(), result.getCount(), List.copyOf(items)));
            } catch (RuntimeException e) {
                // receita especial/incompatível: ignora
            }
        }
        return map;
    }

    public static boolean isBlacklisted(Item item) {
        String id = BuiltInRegistries.ITEM.getKey(item).toString();
        return UncraftConfig.get().blacklist.contains(id);
    }
}
