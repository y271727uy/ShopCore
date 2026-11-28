package com.y271727uy.shopcore.api.shop.runtime.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

/** A consumer started leaving a shop (served, order ended or shop closed). Fires alongside {@link com.y271727uy.shopcore.api.shop.runtime.ShopFeedback#departing}. */
public final class ShopConsumerDepartingEvent extends ShopEvent {
    private final Entity consumer;

    public ShopConsumerDepartingEvent(BlockEntity shop, ResourceLocation shopId, Entity consumer) {
        super(shop, shopId);
        this.consumer = Objects.requireNonNull(consumer, "consumer");
    }

    /** The consumer entity. */
    public Entity consumer() {
        return consumer;
    }
}
