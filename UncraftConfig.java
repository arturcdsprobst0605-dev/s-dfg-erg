package dev.uncraftinglite;

import com.google.gson.FieldNamingPolicy;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** config/uncrafting_table_lite.json (lida uma vez ao iniciar o jogo/servidor). */
public final class UncraftConfig {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .setFieldNamingPolicy(FieldNamingPolicy.LOWER_CASE_WITH_UNDERSCORES)
            .create();
    private static UncraftConfig instance = new UncraftConfig();

    /** Níveis de experiência gastos a cada uso (0 = grátis). Não cobra no criativo. */
    public int consumeXpLevels = 0;
    /** Permite desfazer itens danificados. */
    public boolean uncraftDamagedItem = false;
    /** Se houver livro no slot de livro, devolve os encantamentos do item num livro encantado. */
    public boolean restoreEnchantmentBook = true;
    /** IDs de itens que não podem ser desfeitos, ex.: "minecraft:tnt". */
    public List<String> blacklist = new ArrayList<>();

    public static UncraftConfig get() {
        return instance;
    }

    public static void load() {
        Path path = FabricLoader.getInstance().getConfigDir().resolve("uncrafting_table_lite.json");
        try {
            if (Files.exists(path)) {
                try (Reader r = Files.newBufferedReader(path)) {
                    UncraftConfig loaded = GSON.fromJson(r, UncraftConfig.class);
                    if (loaded != null) {
                        if (loaded.blacklist == null) loaded.blacklist = new ArrayList<>();
                        if (loaded.consumeXpLevels < 0) loaded.consumeXpLevels = 0;
                        instance = loaded;
                    }
                }
            } else {
                try (Writer w = Files.newBufferedWriter(path)) {
                    GSON.toJson(instance, w);
                }
            }
        } catch (IOException | RuntimeException e) {
            UncraftingTableMod.LOGGER.error("Falha ao ler {}: {} (usando padrões)", path, e.toString());
        }
    }
}
