package com.y271727uy.shopcore.api.shop.opening;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.function.Predicate;

/**
 * A condition a shop must meet to open, on top of its {@code minimumListings}; add with
 * {@code ShopDefinition#withOpeningRule}. A shop requested open that fails a rule stays closed (or closes on its
 * next runtime check) until the menu satisfies it again. Rules are configuration values; ShopCore checks them.
 */
public sealed interface OpeningRule permits OpeningRule.MinListings, OpeningRule.MinMatchingListings,
        OpeningRule.MinListingsWithoutTag, OpeningRule.MinNonSauceListings {

    /** At least {@code count} enabled menu entries. */
    static OpeningRule minListings(int count) {
        return new MinListings(count);
    }

    /** At least {@code count} enabled menu entries offering an item that passes {@code item}. */
    static OpeningRule minListingsMatching(int count, Predicate<ItemStack> item) {
        return new MinMatchingListings(count, item);
    }

    /** At least {@code count} enabled menu entries offering an item outside the item tag {@code tag}. */
    static OpeningRule minListingsWithout(int count, ResourceLocation tag) {
        return new MinListingsWithoutTag(count, tag);
    }

    /**
     * At least {@code count} enabled menu entries offering something besides sauce (items outside
     * {@code #shopcore:sauce}), so a menu of only condiments cannot open.
     */
    static OpeningRule minNonSauceListings(int count) {
        return new MinNonSauceListings(count);
    }

    /** @see #minListings */
    record MinListings(int count) implements OpeningRule {
        public MinListings {
            requireCount(count);
        }
    }

    /** @see #minListingsMatching */
    record MinMatchingListings(int count, Predicate<ItemStack> item) implements OpeningRule {
        public MinMatchingListings {
            requireCount(count);
            Objects.requireNonNull(item, "item");
        }
    }

    /** @see #minListingsWithout */
    record MinListingsWithoutTag(int count, ResourceLocation tag) implements OpeningRule {
        public MinListingsWithoutTag {
            requireCount(count);
            Objects.requireNonNull(tag, "tag");
        }

        /** Whether {@code stack} counts: it is outside the tag. */
        public boolean counts(ItemStack stack) {
            return !stack.is(TagKey.create(Registries.ITEM, tag));
        }
    }

    /** @see #minNonSauceListings */
    record MinNonSauceListings(int count) implements OpeningRule {
        public MinNonSauceListings {
            requireCount(count);
        }
    }

    private static void requireCount(int count) {
        if (count < 0) {
            throw new IllegalArgumentException("count cannot be negative");
        }
    }
}
