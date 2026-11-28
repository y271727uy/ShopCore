package com.y271727uy.shopcore.api.gameplay.sellingbin;

import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

/**
 * An item's selling-bin market bonus split into its layers. Positive raises the price, negative lowers it; one
 * point is one step of the selling bin's output range and 10% of a villager trade price.
 *
 * @param itemId       the item (price key)
 * @param floating     today's random group movement, sometimes carried over from the previous days
 * @param seasonal     the current season's bonus from the selling bin recipes' {@code season} fields
 * @param virtualStock the pressure of recent sales: the more sold, the lower
 * @param longTerm     the long-term regression component
 */
public record MarketPriceBonus(ResourceLocation itemId, int floating, int seasonal, int virtualStock, int longTerm) {
    public MarketPriceBonus {
        Objects.requireNonNull(itemId, "itemId");
    }

    /** The bonus the market applies: the sum of all layers. */
    public int total() {
        long sum = (long) floating + seasonal + virtualStock + longTerm;
        return (int) Math.max(Integer.MIN_VALUE, Math.min(Integer.MAX_VALUE, sum));
    }
}
