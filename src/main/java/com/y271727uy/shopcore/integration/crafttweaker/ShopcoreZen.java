package com.y271727uy.shopcore.integration.crafttweaker;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.y271727uy.shopcore.api.ShopcoreApi;
import com.y271727uy.shopcore.api.economic.tax.ShopcoreTax;
import com.y271727uy.shopcore.api.gameplay.sellingbin.SellingBinMarket;
import com.y271727uy.shopcore.api.shop.daily.ShopDailies;
import com.y271727uy.shopcore.api.shop.runtime.ShopcoreShops;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.openzen.zencode.java.ZenCodeType;

/**
 * {@code mods.shopcore.ShopCore}: ShopCore for CraftTweaker scripts. Shops themselves cannot be registered from
 * CraftTweaker (its scripts run after registration); register them in Java or KubeJS and script them here.
 * <pre>{@code
 * import mods.shopcore.ShopCore;
 * ShopCore.addReputation(event.shop, 5);
 * }</pre>
 */
@ZenRegister
@ZenCodeType.Name("mods.shopcore.ShopCore")
public final class ShopcoreZen {
    private ShopcoreZen() {
    }

    /** The ShopCore API version. */
    @ZenCodeType.Method
    public static String apiVersion() {
        return ShopcoreApi.version();
    }

    /** Whether the block entity is a ShopCore shop. */
    @ZenCodeType.Method
    public static boolean isShop(BlockEntity blockEntity) {
        return ShopcoreShops.isShop(blockEntity);
    }

    /** The shop's reputation; 0 when the block entity is not a shop. */
    @ZenCodeType.Method
    public static double getReputation(BlockEntity blockEntity) {
        return ShopcoreShops.reputation(blockEntity).orElse(0.0D);
    }

    /** Adds to the shop's reputation (negative to take some away; it stops at zero). Whether it is a shop. */
    @ZenCodeType.Method
    public static boolean addReputation(BlockEntity blockEntity, double amount) {
        return ShopcoreShops.addReputation(blockEntity, amount);
    }

    /** Units the shop definition {@code shopId} sold today, all items. */
    @ZenCodeType.Method
    public static int todaySold(ServerLevel level, ResourceLocation shopId) {
        return ShopDailies.today(level, shopId).totalSold();
    }

    /** Units of {@code itemId} the shop definition {@code shopId} sold today. */
    @ZenCodeType.Method
    public static int todaySoldOf(ServerLevel level, ResourceLocation shopId, ResourceLocation itemId) {
        return ShopDailies.today(level, shopId).sales().getOrDefault(itemId, 0);
    }

    /** Whether the shop definition {@code shopId} delivered rotten food today. */
    @ZenCodeType.Method
    public static boolean servedRottenFoodToday(ServerLevel level, ResourceLocation shopId) {
        return ShopDailies.today(level, shopId).spoiledFoodServed();
    }

    /** {@code itemId}'s selling-bin market bonus. */
    @ZenCodeType.Method
    public static int marketPriceBonus(ServerLevel level, ResourceLocation itemId) {
        return SellingBinMarket.priceBonus(level, itemId);
    }

    /** Records a sale outside selling bins so it pushes the market. Whether the market changed. */
    @ZenCodeType.Method
    public static boolean recordMarketSale(ServerLevel level, ResourceLocation itemId, int count) {
        return SellingBinMarket.recordSale(level, itemId, count);
    }

    /** The sale tax on {@code grossAmount}. */
    @ZenCodeType.Method
    public static long taxAmount(long grossAmount, boolean exempt) {
        return ShopcoreTax.calculate(grossAmount, exempt).taxAmount();
    }

    /** What the seller keeps of {@code grossAmount} after the sale tax. */
    @ZenCodeType.Method
    public static long afterTax(long grossAmount, boolean exempt) {
        return ShopcoreTax.calculate(grossAmount, exempt).netAmount();
    }
}
