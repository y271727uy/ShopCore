package com.y271727uy.shopcore.api.component.menu;

import com.y271727uy.shopcore.core.economic.price.DeclaredPrices;
import com.y271727uy.shopcore.core.economic.price.Price;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

/**
 * What a shop's consumers are willing to order: listed item ids and/or item tags.
 * <p>
 * Entries use the same convention as price settings: {@code "minecraft:bread"} is an item,
 * {@code "#minecraft:fishes"} is an item tag. Ids are kept as ids and resolved on each check, so this can be
 * built before registries or tags are loaded.
 */
public final class AcceptedItems {
    private static final AcceptedItems ANY = new AcceptedItems(Set.of(), List.of(), true);

    private final Set<ResourceLocation> items;
    private final List<TagKey<Item>> tags;
    private final boolean any;

    private AcceptedItems(Set<ResourceLocation> items, List<TagKey<Item>> tags, boolean any) {
        this.items = items;
        this.tags = tags;
        this.any = any;
    }

    /** Listed items and tags, e.g. {@code of("minecraft:bread", "#minecraft:fishes")}. */
    public static AcceptedItems of(String... entries) {
        Objects.requireNonNull(entries, "entries");
        Set<ResourceLocation> items = new HashSet<>();
        List<TagKey<Item>> tags = new ArrayList<>();
        for (String raw : entries) {
            String entry = Objects.requireNonNull(raw, "entry").trim();
            if (entry.startsWith("#")) {
                tags.add(TagKey.create(Registries.ITEM, parse(entry.substring(1), raw)));
            } else {
                items.add(parse(entry, raw));
            }
        }
        if (items.isEmpty() && tags.isEmpty()) {
            throw new IllegalArgumentException("entries cannot be empty");
        }
        return new AcceptedItems(Set.copyOf(items), List.copyOf(tags), false);
    }

    /**
     * Accepted items registered together with their mod-wide prices: one registration per item, e.g.
     * {@code AcceptedItems.priced().add("minecraft:rotten_flesh", 1).add("#minecraft:fishes", 3, 1, 2).build()}.
     * <p>
     * Each {@code add} also declares the price (see {@code ShopcorePrices.declare}). An item or tag keeps a single
     * price across the mod: if several gameplays register it with different prices, the lowest total price wins.
     */
    public static Priced priced() {
        return new Priced();
    }

    /** Builder for {@link #priced()}. */
    public static final class Priced {
        private final List<String> entries = new ArrayList<>();

        private Priced() {
        }

        /** Accepts the item or tag and prices it at {@code price}, with no additional value or reputation. */
        public Priced add(String itemOrTagId, int price) {
            return add(itemOrTagId, price, 0, 0);
        }

        /** Accepts the item or tag and declares its full price. */
        public Priced add(String itemOrTagId, int basicPrice, int addPrice, int reputation) {
            DeclaredPrices.declare(itemOrTagId, Price.of(basicPrice, addPrice, reputation));
            entries.add(itemOrTagId);
            return this;
        }

        public AcceptedItems build() {
            return of(entries.toArray(String[]::new));
        }
    }

    /** Accepts every item; the shop menu is limited only by what the player records and by prices. */
    public static AcceptedItems any() {
        return ANY;
    }

    public boolean accepts(ItemStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }
        if (any) {
            return true;
        }
        ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
        if (id != null && items.contains(id)) {
            return true;
        }
        for (TagKey<Item> tag : tags) {
            if (stack.is(tag)) {
                return true;
            }
        }
        return false;
    }

    private static ResourceLocation parse(String id, String raw) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            throw new IllegalArgumentException("Invalid item or tag id: " + raw);
        }
        return location;
    }
}
