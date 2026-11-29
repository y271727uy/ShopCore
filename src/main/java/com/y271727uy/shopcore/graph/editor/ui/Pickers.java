package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.editor.configurator.Configurator;
import com.lowdragmc.lowdraglib.gui.editor.configurator.SearchComponentConfigurator;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.function.BiConsumer;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * Search-box pickers for node parameters that would otherwise be typed by hand. Client only: call from
 * {@code buildConfigurator}, which LDLib only runs in the editor.
 */
public final class Pickers {
    private static final int MAX_RESULTS = 200;
    private static final String TEXTURE_FOLDER = "textures/";
    @Nullable
    private static volatile List<String> blockTextures;

    private Pickers() {
    }

    /** An item tag id ({@code forge:fruits}, without {@code #}), searched among the loaded item tags. */
    public static Configurator itemTag(String name, Supplier<String> getter, Consumer<String> setter) {
        return search(name, getter, setter, (word, found) -> {
            String query = word.toLowerCase(Locale.ROOT);
            int[] count = {0};
            BuiltInRegistries.ITEM.getTagNames().forEach(tag -> {
                String id = tag.location().toString();
                if (count[0] < MAX_RESULTS && id.contains(query)) {
                    count[0]++;
                    found.accept(id);
                }
            });
        });
    }

    /** A block texture id ({@code minecraft:block/barrel_side}), searched among the loaded block textures. */
    public static Configurator blockTexture(String name, Supplier<String> getter, Consumer<String> setter) {
        return search(name, getter, setter, (word, found) -> {
            String query = word.toLowerCase(Locale.ROOT);
            int count = 0;
            for (String id : blockTextures()) {
                if (count >= MAX_RESULTS) break;
                if (id.contains(query)) {
                    count++;
                    found.accept(id);
                }
            }
        });
    }

    private static Configurator search(String name, Supplier<String> getter, Consumer<String> setter,
            BiConsumer<String, Consumer<String>> search) {
        return new SearchComponentConfigurator<>(name, getter, setter, "", true, search, value -> value);
    }

    private static List<String> blockTextures() {
        List<String> textures = blockTextures;
        if (textures == null) {
            textures = Minecraft.getInstance().getResourceManager()
                    .listResources("textures/block", file -> file.getPath().endsWith(".png"))
                    .keySet().stream().map(Pickers::textureId).sorted().toList();
            blockTextures = textures;
        }
        return textures;
    }

    /** {@code minecraft:textures/block/stone.png} → {@code minecraft:block/stone}. */
    private static String textureId(ResourceLocation file) {
        String path = file.getPath();
        path = path.substring(TEXTURE_FOLDER.length(), path.length() - ".png".length());
        return file.getNamespace() + ":" + path;
    }
}
