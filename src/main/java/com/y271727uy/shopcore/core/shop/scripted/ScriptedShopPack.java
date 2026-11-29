package com.y271727uy.shopcore.core.shop.scripted;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * The always-on client resource pack holding the generated assets of {@link ScriptedShops} (blockstates and item
 * models), kept in {@code <game dir>/shopcore/scripted_assets}. Rewritten whenever the shops are registered.
 */
public final class ScriptedShopPack {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PACK_ID = "shopcore_scripted_shops";

    private ScriptedShopPack() {
    }

    public static Path root() {
        return FMLPaths.GAMEDIR.get().resolve("shopcore").resolve("scripted_assets");
    }

    /** Generates the shops' assets; call after the scripts declared them. */
    public static void generate() {
        try {
            writeMeta();
            ScriptedShops.writeClientAssets(root().resolve("assets"));
        } catch (IOException exception) {
            LOGGER.error("Could not write the scripted shop assets to {}", root(), exception);
        }
    }

    /** Offers the pack to the client resource repository. */
    public static void addPackFinder(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.CLIENT_RESOURCES) {
            return;
        }
        try {
            writeMeta();
        } catch (IOException exception) {
            LOGGER.error("Could not prepare the scripted shop pack at {}", root(), exception);
            return;
        }
        Path root = root();
        event.addRepositorySource(consumer -> {
            Pack pack = Pack.readMetaAndCreate(PACK_ID, Component.literal("ShopCore scripted shops"), true,
                    id -> new PathPackResources(id, root, true), PackType.CLIENT_RESOURCES, Pack.Position.TOP,
                    PackSource.BUILT_IN);
            if (pack != null) {
                consumer.accept(pack);
            }
        });
    }

    private static void writeMeta() throws IOException {
        Path meta = root().resolve("pack.mcmeta");
        if (Files.notExists(meta)) {
            Files.createDirectories(meta.getParent());
            Files.writeString(meta, "{\"pack\":{\"pack_format\":15,\"description\":\"ShopCore scripted shops\"}}",
                    StandardCharsets.UTF_8);
        }
    }
}
