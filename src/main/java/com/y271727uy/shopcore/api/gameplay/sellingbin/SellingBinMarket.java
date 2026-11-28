package com.y271727uy.shopcore.api.gameplay.sellingbin;

import com.y271727uy.shopcore.event.SellingBinEvents;
import com.y271727uy.shopcore.gameplay.sellingbin.SellingBinGroupManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

import java.util.Map;
import java.util.Objects;

/**
 * The selling-bin market: the world-wide price movement that selling bins, villager trades and the agriculture
 * daily share. Prices move per item; read them to price your own goods with the market, and record your own sales
 * so they push the market like selling-bin sales do. Server side only.
 */
public final class SellingBinMarket {
    private SellingBinMarket() {
    }

    /** {@code itemId}'s current market bonus (the sum of {@link #breakdown}); 0 when the item has no market. */
    public static int priceBonus(ServerLevel level, ResourceLocation itemId) {
        return breakdown(level, itemId).total();
    }

    /** {@code itemId}'s current market bonus split into its layers. */
    public static MarketPriceBonus breakdown(ServerLevel level, ResourceLocation itemId) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(itemId, "itemId");
        int[] layers = SellingBinGroupManager.priceBonusLayers(level, itemId);
        return new MarketPriceBonus(itemId, layers[0], layers[1], layers[2], layers[3]);
    }

    /** Every item with a non-zero market bonus and that bonus; unmodifiable. */
    public static Map<ResourceLocation, Integer> priceBonuses(ServerLevel level) {
        Objects.requireNonNull(level, "level");
        return Map.copyOf(SellingBinGroupManager.snapshotPriceBonuses(level));
    }

    /**
     * Records {@code count} units of {@code itemId} sold outside a selling bin, e.g. delivered at a shop, so the
     * sale lowers the market price like a selling-bin sale. Only items a trade-balanced selling bin recipe sells
     * have a market; for any other item nothing happens. Clients are re-synced when the market changed.
     *
     * @return whether the market changed
     */
    public static boolean recordSale(ServerLevel level, ResourceLocation itemId, int count) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(itemId, "itemId");
        boolean changed = SellingBinGroupManager.recordSale(level, itemId, count);
        if (changed) {
            SellingBinEvents.syncAllPlayers(level);
        }
        return changed;
    }
}
