package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.order.book.OrderSnapshot;
import com.y271727uy.shopcore.api.order.book.OrderStatus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopEvent;

/** {@code orderCreated} / {@code orderEnded}: also {@code order} and its {@code status}. */
public class ShopOrderEventJS extends ShopEventJS {
    private final OrderSnapshot order;

    public ShopOrderEventJS(ShopEvent event, OrderSnapshot order) {
        super(event);
        this.order = order;
    }

    public OrderSnapshot getOrder() {
        return order;
    }

    /** PENDING for a new order; COMPLETED, EXPIRED or CANCELLED for an ended one. */
    public OrderStatus getStatus() {
        return order.status();
    }
}
