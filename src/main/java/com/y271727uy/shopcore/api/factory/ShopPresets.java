package com.y271727uy.shopcore.api.factory;

import com.y271727uy.shopcore.api.menu.AcceptedItems;
import com.y271727uy.shopcore.api.menu.MenuSource;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.core.factory.counter.CounterQueueShopFactory;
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

    /**
     * A complete counter-queue shop ({@link CounterQueue#standard()}): consumers stand on fixed spots and are
     * served one at a time at the counter. Otherwise wired like {@link #linearQueue(ResourceLocation, AcceptedItems)};
     * change the spots with {@code withQueue(CounterQueue.straight(n))} or your own {@link CounterQueue}.
     */
    public static ShopDefinition counterQueue(ResourceLocation id, AcceptedItems accepted) {
        return CounterQueueShopFactory.INSTANCE.create(id, accepted);
    }

    /** The same counter-queue shop with a menu of your own instead of the default base. */
    public static ShopDefinition counterQueue(ResourceLocation id, MenuSource menu) {
        return CounterQueueShopFactory.INSTANCE.create(id, menu);
    }
}
