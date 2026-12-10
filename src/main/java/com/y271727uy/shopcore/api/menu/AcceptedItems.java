package com.y271727uy.shopcore.api.menu;

import com.y271727uy.shopcore.api.economic.price.PriceQuote;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;

/**
 * What a shop's consumers are willing to order: listed item ids and/or item tags.
 * <p>
 * Entries use the same convention as price settings: {@code "minecraft:bread"} is an item,
 * {@code "#minecraft:fishes"} is an item tag. Ids are kept as ids and resolved on each check, so this can be
 * built before registries or tags are loaded.
 */
public final class AcceptedItems {
    private static final AcceptedItems ANY = new AcceptedItems(Set.of(), List.of(), true, List.of(), Map.of());

    private final Set<ResourceLocation> items;
    private final List<ResourceLocation> tagIds;
    /** The tag keys of {@link #tagIds}, made on first use so building needs no bootstrapped game. */
    private volatile List<TagKey<Item>> tags;
    private final boolean any;
    /** The entries as written, in order, for tools that show or rewrite the shop (e.g. the graph editor). */
    private final List<String> entries;
    /** The price each entry was registered with by {@link Priced}; empty for {@link #of}. */
    private final Map<String, PriceQuote> prices;

    private AcceptedItems(Set<ResourceLocation> items, List<ResourceLocation> tagIds, boolean any, List<String> entries,
                          Map<String, PriceQuote> prices) {
        this.items = items;
        this.tagIds = tagIds;
        this.any = any;
        this.entries = entries;
        this.prices = prices;
    }

    /** Listed items and tags, e.g. {@code of("minecraft:bread", "#minecraft:fishes")}. */
    public static AcceptedItems of(String... entries) {
        return create(entries, Map.of());
    }

    private static AcceptedItems create(String[] entries, Map<String, PriceQuote> prices) {
        Objects.requireNonNull(entries, "entries");
        Set<ResourceLocation> items = new HashSet<>();
        List<ResourceLocation> tags = new ArrayList<>();
        List<String> written = new ArrayList<>();
        for (String raw : entries) {
            String entry = Objects.requireNonNull(raw, "entry").trim();
            if (entry.startsWith("#")) {
                ResourceLocation tag = parse(entry.substring(1), raw);
                tags.add(tag);
                written.add("#" + tag);
            } else {
                ResourceLocation item = parse(entry, raw);
                items.add(item);
                written.add(item.toString());
            }
        }
        if (items.isEmpty() && tags.isEmpty()) {
            throw new IllegalArgumentException("entries cannot be empty");
        }
        return new AcceptedItems(Set.copyOf(items), List.copyOf(tags), false, List.copyOf(written), Map.copyOf(prices));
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
        private final Map<String, PriceQuote> prices = new LinkedHashMap<>();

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
            prices.put(normalize(itemOrTagId), new PriceQuote(basicPrice, addPrice, reputation));
            return this;
        }

        public AcceptedItems build() {
            return create(entries.toArray(String[]::new), prices);
        }
    }

    /** Accepts every item; the shop menu is limited only by what the player records and by prices. */
    public static AcceptedItems any() {
        return ANY;
    }

    /** Whether every item is accepted ({@link #any()}); {@link #entries()} is then empty. */
    public boolean isAny() {
        return any;
    }

    /**
     * The listed entries in the order they were given, normalized: {@code minecraft:apple}, {@code #forge:fruits}.
     */
    public List<String> entries() {
        return entries;
    }

    /**
     * The price {@code entry} (as in {@link #entries()}) was registered with here through {@link #priced()}. The
     * price in effect can differ when another gameplay declared a lower one or the price settings override it.
     */
    public Optional<PriceQuote> registeredPrice(String entry) {
        return Optional.ofNullable(prices.get(entry));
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
        for (TagKey<Item> tag : tagKeys()) {
            if (stack.is(tag)) {
                return true;
            }
        }
        return false;
    }

    private List<TagKey<Item>> tagKeys() {
        List<TagKey<Item>> keys = tags;
        if (keys == null) {
            keys = tagIds.stream().map(id -> TagKey.create(Registries.ITEM, id)).toList();
            tags = keys;
        }
        return keys;
    }

    private static String normalize(String raw) {
        String entry = Objects.requireNonNull(raw, "entry").trim();
        boolean tag = entry.startsWith("#");
        return (tag ? "#" : "") + parse(tag ? entry.substring(1) : entry, raw);
    }

    private static ResourceLocation parse(String id, String raw) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null) {
            throw new IllegalArgumentException("Invalid item or tag id: " + raw);
        }
        return location;
    }
}
