package com.y271727uy.shopcore.api.shop.runtime.event;

import com.y271727uy.shopcore.api.order.book.OrderSnapshot;
import com.y271727uy.shopcore.api.order.book.OrderStatus;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

/**
 * An active order ended: completed by deliveries ({@link OrderStatus#COMPLETED}, after the last
 * {@link ShopDeliveredEvent}), timed out ({@link OrderStatus#EXPIRED}) or cancelled because the shop closed or was
 * removed ({@link OrderStatus#CANCELLED}).
 */
public final class ShopOrderEndedEvent extends ShopEvent {
    private final OrderSnapshot order;

    public ShopOrderEndedEvent(BlockEntity shop, ResourceLocation shopId, OrderSnapshot order) {
        super(shop, shopId);
        this.order = Objects.requireNonNull(order, "order");
    }

    /** The order in its final state. */
    public OrderSnapshot order() {
        return order;
    }

    /** How it ended: {@code COMPLETED}, {@code EXPIRED} or {@code CANCELLED}. */
    public OrderStatus status() {
        return order.status();
    }
}
