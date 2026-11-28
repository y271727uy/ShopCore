package com.y271727uy.shopcore.gameplay.shop.monstercanteen;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.component.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.component.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.preset.ShopPresets;
import com.y271727uy.shopcore.api.shop.OpeningHours;
import com.y271727uy.shopcore.api.shop.RegisteredShop;
import com.y271727uy.shopcore.api.shop.ShopRegistrar;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;

public final class MonsterCanteenRegistry {
    public static final ResourceLocation SHOP_ID = ResourceLocation.fromNamespaceAndPath(ShopcoreMod.MODID, "monster_canteen");

    private static final ShopRegistrar SHOPS = new ShopRegistrar(ShopcoreMod.MODID);

    public static final RegisteredShop COUNTER = SHOPS.shop("monster_canteen_counter",
            ShopPresets.linearQueue(SHOP_ID, MonsterCanteenMenu.ACCEPTED)
                    .withConsumerSource(ConsumerSources.easyNpc(
                            EasyNpcConsumer.ZOMBIE, EasyNpcConsumer.SKELETON, EasyNpcConsumer.ZOMBIE_VILLAGER))
                    .withOpeningHours(OpeningHours.NIGHT)
                    .withoutDebugDeliveryMessages());

    private MonsterCanteenRegistry() {
    }

    public static void register(IEventBus modBus) {
        SHOPS.register(modBus);
    }
}
