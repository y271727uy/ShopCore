package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.shop.runtime.event.ShopEvent;
import net.minecraft.world.entity.Entity;

/** {@code consumerArrived} / {@code consumerDeparting}: also {@code consumer}. */
public class ShopConsumerEventJS extends ShopEventJS {
    private final Entity consumer;

    public ShopConsumerEventJS(ShopEvent event, Entity consumer) {
        super(event);
        this.consumer = consumer;
    }

    public Entity getConsumer() {
        return consumer;
    }
}
