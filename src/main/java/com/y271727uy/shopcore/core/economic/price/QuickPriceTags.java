package com.y271727uy.shopcore.core.economic.price;

import com.y271727uy.shopcore.ShopcoreMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.util.ArrayList;
import java.util.List;

/**
 * Coarse prices by item tag: an item in {@code #shopcore:price_N} (N = 1..10) costs N, with no additional value
 * and no reputation.
 * <p>
 * These are a fallback: they have the lowest priority, so any price from the price settings or from
 * {@code ShopcorePrices.declare} wins. An item in several of these tags takes the lowest N; the others are ignored.
 */
public final class QuickPriceTags {
    public static final int MIN_PRICE = 1;
    public static final int MAX_PRICE = 10;
    /** Below item (200) and tag (100) price definitions, so explicit prices always take precedence. */
    private static final int PRIORITY = 50;
    private static final List<TagKey<Item>> TAGS = createTags();

    private QuickPriceTags() {
    }

    /** {@code #shopcore:price_N}. */
    public static TagKey<Item> tag(int price) {
        if (price < MIN_PRICE || price > MAX_PRICE) {
            throw new IllegalArgumentException("Quick price tags cover " + MIN_PRICE + ".." + MAX_PRICE + ": " + price);
        }
        return TAGS.get(price - MIN_PRICE);
    }

    /**
     * Registers the tags in ascending order. Price definitions of equal priority keep registration order
     * (the registry sorts stably), so the lowest N matches first.
     */
    public static void registerAll() {
        for (int price = MIN_PRICE; price <= MAX_PRICE; price++) {
            TagKey<Item> tag = tag(price);
            PriceRegistry.register(PriceDefinition.custom(stack -> stack.is(tag), Price.of(price, 0, 0),
                    "quick_tag:" + tag.location(), PRIORITY));
        }
    }

    private static List<TagKey<Item>> createTags() {
        List<TagKey<Item>> tags = new ArrayList<>();
        for (int price = MIN_PRICE; price <= MAX_PRICE; price++) {
            tags.add(TagKey.create(Registries.ITEM,
                    ResourceLocation.fromNamespaceAndPath(ShopcoreMod.MODID, "price_" + price)));
        }
        return List.copyOf(tags);
    }
}
