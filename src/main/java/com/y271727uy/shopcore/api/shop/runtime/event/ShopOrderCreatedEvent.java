package com.y271727uy.shopcore.api.shop.runtime.event;

import com.y271727uy.shopcore.api.order.book.OrderSnapshot;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

/** A shop generated a new order. */
public final class ShopOrderCreatedEvent extends ShopEvent {
    private final OrderSnapshot order;

    public ShopOrderCreatedEvent(BlockEntity shop, ResourceLocation shopId, OrderSnapshot order) {
        super(shop, shopId);
        this.order = Objects.requireNonNull(order, "order");
    }

    /** The new order as created. */
    public OrderSnapshot order() {
        return order;
    }
}
