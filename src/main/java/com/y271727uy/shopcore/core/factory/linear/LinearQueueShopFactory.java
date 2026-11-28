package com.y271727uy.shopcore.core.factory.linear;

import com.y271727uy.shopcore.api.component.consumer.ConsumerSource;
import com.y271727uy.shopcore.api.component.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.component.consumer.LinearQueue;
import com.y271727uy.shopcore.api.component.consumer.QueueConsumers;
import com.y271727uy.shopcore.api.component.menu.MenuSource;
import com.y271727uy.shopcore.api.component.order.OrderSettings;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.core.consumer.common.movement.ConsumerMovement;
import com.y271727uy.shopcore.core.consumer.common.movement.ConsumerMovements;
import com.y271727uy.shopcore.core.factory.ShopFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/**
 * Linear-queue shops (the test shop's setup): consumers walk the single line behind the counter.
 * Pre-wired: vanilla villager consumers, the standard line, 40-tick order taking,
 * 20-tick order generation, one-minute orders, 100-tick runtime checks, at least one listing to open.
 */
public final class LinearQueueShopFactory implements ShopFactory<LinearQueue> {
    public static final LinearQueueShopFactory INSTANCE = new LinearQueueShopFactory();

    public static final String DEFAULT_CONSUMER_STORAGE_KEY = "ShopConsumers";
    private static final long ORDER_WAIT_TICKS = 40L;
    private static final long ORDER_GENERATION_TICKS = 20L;
    private static final long ORDER_LIFETIME_TICKS = 1200L;
    private static final long RUNTIME_INTERVAL_TICKS = 100L;
    private static final int MINIMUM_LISTINGS = 1;

    private LinearQueueShopFactory() {
    }

    @Override
    public Class<LinearQueue> mode() {
        return LinearQueue.class;
    }

    @Override
    public ConsumerMovement movement(LinearQueue queue, BlockPos origin, Direction facing) {
        return ConsumerMovements.horizontalQueue(origin, facing, queue);
    }

    /** A complete linear-queue shop; only the menu is the caller's. */
    @Override
    public ShopDefinition create(ResourceLocation id, MenuSource menu) {
        return create(id, menu, ConsumerSources.villager(), LinearQueue.standard(),
                DEFAULT_CONSUMER_STORAGE_KEY, ShopDefinition.DEFAULT_DELIVERY_MESSAGES);
    }

    /** The same shop with every assembly choice explicit. */
    public ShopDefinition create(ResourceLocation id, MenuSource menu, ConsumerSource consumers, LinearQueue queue,
                                 String consumerStorageKey, String deliveryMessagePrefix) {
        return new ShopDefinition(id, menu,
                new QueueConsumers(consumers, queue, ORDER_WAIT_TICKS, Component.literal("等待中..."), consumerStorageKey),
                new OrderSettings(ORDER_GENERATION_TICKS, ORDER_LIFETIME_TICKS),
                RUNTIME_INTERVAL_TICKS, MINIMUM_LISTINGS, deliveryMessagePrefix);
    }
}
