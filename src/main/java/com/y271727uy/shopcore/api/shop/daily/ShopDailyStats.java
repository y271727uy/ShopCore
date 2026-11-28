package com.y271727uy.shopcore.api.shop.daily;

import net.minecraft.resources.ResourceLocation;

import java.util.Map;
import java.util.Objects;

/**
 * Today's business of one shop definition, summed over every placed shop sharing its id.
 *
 * @param shopId            the shop definition id
 * @param day               the in-game day ({@code dayTime / 24000}) the numbers belong to
 * @param sales             units delivered per item id today; unmodifiable, empty before the first delivery
 * @param spoiledFoodServed whether rotten food was delivered today (see {@code FoodFreshness})
 */
public record ShopDailyStats(ResourceLocation shopId, long day, Map<ResourceLocation, Integer> sales,
                             boolean spoiledFoodServed) {
    public ShopDailyStats {
        Objects.requireNonNull(shopId, "shopId");
        sales = Map.copyOf(Objects.requireNonNull(sales, "sales"));
    }

    /** Total units delivered today over all items. */
    public int totalSold() {
        return sales.values().stream().mapToInt(Integer::intValue).sum();
    }
}
