package com.y271727uy.shopcore.text;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.shop.event.ShopDeliveredEvent;
import com.y271727uy.shopcore.integration.farmerstales.FarmersTalesFoodExpiryCompat;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Feeds the daily report from shop deliveries.
 * Currently limited to the test shop; drop the shop-id filter to count every shop.
 */
@Mod.EventBusSubscriber(modid = ShopcoreMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TestShopDailyEvents {
    private TestShopDailyEvents() {
    }

    @SubscribeEvent
    public static void onShopDelivered(ShopDeliveredEvent event) {
        if (!TestShopBlockEntity.SHOP_ID.equals(event.shopId())) {
            return;
        }
        ServerLevel level = event.player().serverLevel();
        ItemStack delivered = event.receipt().inputBefore();
        boolean spoiled = FarmersTalesFoodExpiryCompat.getFreshness(delivered, level.getGameTime())
                == FarmersTalesFoodExpiryCompat.Freshness.ROTTEN;
        TestShopDailySavedData.recordDelivery(level, delivered, event.receipt().deliveredCount(), spoiled);
    }
}
