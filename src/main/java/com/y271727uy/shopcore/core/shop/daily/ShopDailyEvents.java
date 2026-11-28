package com.y271727uy.shopcore.core.shop.daily;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.order.delivery.FoodFreshness;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopDeliveredEvent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Feeds every shop's daily report from its deliveries, keyed by the shop definition id. */
@Mod.EventBusSubscriber(modid = ShopcoreMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ShopDailyEvents {
    private ShopDailyEvents() {
    }

    @SubscribeEvent
    public static void onShopDelivered(ShopDeliveredEvent event) {
        ServerLevel level = event.player().serverLevel();
        ItemStack delivered = event.receipt().inputBefore();
        boolean spoiled = FoodFreshness.getFreshness(delivered, level.getGameTime()) == FoodFreshness.Freshness.ROTTEN;
        ShopDailySavedData.recordDelivery(level, event.shopId(), delivered, event.receipt().deliveredCount(), spoiled);
    }
}
