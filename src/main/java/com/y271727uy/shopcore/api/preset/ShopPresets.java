package com.y271727uy.shopcore.api.preset;

import com.y271727uy.shopcore.api.component.consumer.ConsumerSource;
import com.y271727uy.shopcore.api.component.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.component.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.component.consumer.LinearQueue;
import com.y271727uy.shopcore.api.component.menu.AcceptedItems;
import com.y271727uy.shopcore.api.component.menu.MenuSource;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.core.factory.linear.LinearQueueShopFactory;
import net.minecraft.resources.ResourceLocation;

/**
 * Ready-made shops. Each preset is assembled by the factory of one pathing mode ({@code core.factory}); the result
 * is a plain {@link ShopDefinition}, so it can be adjusted with its {@code with...} methods, e.g.
 * {@code ShopPresets.linearQueue(id, accepted).withConsumerSource(...).withOpeningHours(OpeningHours.NIGHT)}.
 * <p>
 * The default menu base is the player-recorded menu: pass {@link AcceptedItems} and players record the menu in
 * the shop's menu screen. Pass a {@link MenuSource} instead for a fixed or custom menu.
 */
public final class ShopPresets {
    private ShopPresets() { }

    /**
     * A complete linear-queue shop (the test shop's setup) on the default menu base; only what the consumers
     * accept is yours. Consumers, the standard line, order timing and the shared delivery messages are pre-wired.
     */
    public static ShopDefinition linearQueue(ResourceLocation id, AcceptedItems accepted) {
        return LinearQueueShopFactory.INSTANCE.create(id, accepted);
    }

    /** The same linear-queue shop with a menu of your own instead of the default base. */
    public static ShopDefinition linearQueue(ResourceLocation id, MenuSource menu) {
        return LinearQueueShopFactory.INSTANCE.create(id, menu);
    }

    /** @deprecated use {@link #linearQueue(ResourceLocation, MenuSource)} and its {@code with...} methods. */
    @Deprecated(forRemoval = true)
    public static ShopDefinition horizontalQueue(ResourceLocation id, MenuSource menu,
                                                 String consumerStorageKey, String deliveryMessagePrefix) {
        return horizontalQueue(id, menu, ConsumerSources.easyNpc(EasyNpcConsumer.HUMANOID),
                consumerStorageKey, deliveryMessagePrefix);
    }

    /** @deprecated use {@link #linearQueue(ResourceLocation, MenuSource)} and its {@code with...} methods. */
    @Deprecated(forRemoval = true)
    public static ShopDefinition horizontalQueue(ResourceLocation id, MenuSource menu, ConsumerSource consumers,
                                                 String consumerStorageKey, String deliveryMessagePrefix) {
        return horizontalQueue(id, menu, consumers, LinearQueue.standard(), consumerStorageKey, deliveryMessagePrefix);
    }

    /** @deprecated use {@link #linearQueue(ResourceLocation, MenuSource)} and its {@code with...} methods. */
    @Deprecated(forRemoval = true)
    public static ShopDefinition horizontalQueue(ResourceLocation id, MenuSource menu, ConsumerSource consumers,
                                                 LinearQueue queue, String consumerStorageKey) {
        return horizontalQueue(id, menu, consumers, queue, consumerStorageKey, ShopDefinition.DEFAULT_DELIVERY_MESSAGES);
    }

    /** @deprecated use {@link #linearQueue(ResourceLocation, MenuSource)} and its {@code with...} methods. */
    @Deprecated(forRemoval = true)
    public static ShopDefinition horizontalQueue(ResourceLocation id, MenuSource menu, ConsumerSource consumers,
                                                 LinearQueue queue, String consumerStorageKey,
                                                 String deliveryMessagePrefix) {
        return LinearQueueShopFactory.INSTANCE.create(id, menu, consumers, queue, consumerStorageKey,
                deliveryMessagePrefix);
    }
}
