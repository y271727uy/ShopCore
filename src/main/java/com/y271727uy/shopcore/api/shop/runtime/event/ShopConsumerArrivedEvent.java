package com.y271727uy.shopcore.api.shop.runtime.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

/** A consumer reached a shop and joined its queue. Fires alongside {@link com.y271727uy.shopcore.api.shop.runtime.ShopFeedback#arrived}. */
public final class ShopConsumerArrivedEvent extends ShopEvent {
    private final Entity consumer;

    public ShopConsumerArrivedEvent(BlockEntity shop, ResourceLocation shopId, Entity consumer) {
        super(shop, shopId);
        this.consumer = Objects.requireNonNull(consumer, "consumer");
    }

    /** The consumer entity. */
    public Entity consumer() {
        return consumer;
    }
}
