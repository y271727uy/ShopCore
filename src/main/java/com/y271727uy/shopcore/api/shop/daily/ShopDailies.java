package com.y271727uy.shopcore.api.shop.daily;

import com.y271727uy.shopcore.core.shop.daily.ShopDailySavedData;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Objects;

/**
 * Business statistics behind the shop daily reports. Every shop's deliveries are recorded automatically under its
 * definition id; shops registered with {@code ShopRegistrar} also get a daily report item showing them. Server
 * side only.
 */
public final class ShopDailies {
    private ShopDailies() {
    }

    /** Today's statistics of the shop definition {@code shopId}. */
    public static ShopDailyStats today(ServerLevel level, ResourceLocation shopId) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(shopId, "shopId");
        long day = ShopDailySavedData.currentDay(level);
        ShopDailySavedData data = ShopDailySavedData.get(level, shopId);
        return new ShopDailyStats(shopId, day, data.salesOn(day), data.spoiledFoodOn(day));
    }
}
