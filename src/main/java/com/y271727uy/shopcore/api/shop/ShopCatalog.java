package com.y271727uy.shopcore.api.shop;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Every shop block registered in this game, whichever way it was registered: {@link ShopRegistrar} (Java), a
 * CraftTweaker {@code #loader shopcore} script or a KubeJS {@code shopcore:shop} block. Read-only for addons; tools
 * such as the shop graph editor list it.
 */
public final class ShopCatalog {
    private static final List<Entry> ENTRIES = new ArrayList<>();

    private ShopCatalog() {
    }

    /** How a shop was registered. */
    public enum Origin {
        JAVA,
        CRAFTTWEAKER,
        KUBEJS
    }

    /**
     * One registered shop.
     *
     * @param blockId the shop block's registry id
     * @param owner   who registered it: the mod id for {@link Origin#JAVA}, else the script mod's id
     * @param block   the block, available once blocks are registered
     */
    public record Entry(ResourceLocation blockId, ShopDefinition definition, Origin origin, String owner,
                        Supplier<Block> block) {
        public Entry {
            Objects.requireNonNull(blockId, "blockId");
            Objects.requireNonNull(definition, "definition");
            Objects.requireNonNull(origin, "origin");
            Objects.requireNonNull(owner, "owner");
            Objects.requireNonNull(block, "block");
        }
    }

    /**
     * Records a registered shop; called by ShopCore's registration paths. A second entry for the same block id
     * replaces the first.
     */
    public static synchronized void add(Entry entry) {
        Objects.requireNonNull(entry, "entry");
        ENTRIES.removeIf(existing -> existing.blockId().equals(entry.blockId()));
        ENTRIES.add(entry);
    }

    /** All registered shops, in registration order. */
    public static synchronized List<Entry> all() {
        return List.copyOf(ENTRIES);
    }

    /** The shop whose definition id is {@code shopId}. */
    public static synchronized Optional<Entry> byShopId(ResourceLocation shopId) {
        return ENTRIES.stream().filter(entry -> entry.definition().id().equals(shopId)).findFirst();
    }
}
