package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.shop.runtime.event.ShopClosedEvent;

/** {@code shopClosed}: also {@code reason} (PLAYER, AUTOMATIC or REMOVED). */
public class ShopClosedEventJS extends ShopEventJS {
    private final ShopClosedEvent event;

    public ShopClosedEventJS(ShopClosedEvent event) {
        super(event);
        this.event = event;
    }

    public ShopClosedEvent.Reason getReason() {
        return event.reason();
    }
}
