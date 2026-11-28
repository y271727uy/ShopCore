package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.shop.runtime.event.ShopReputationChangedEvent;

/** {@code reputationChanged}: also {@code before}, {@code after} and {@code change}. */
public class ShopReputationEventJS extends ShopEventJS {
    private final ShopReputationChangedEvent event;

    public ShopReputationEventJS(ShopReputationChangedEvent event) {
        super(event);
        this.event = event;
    }

    public double getBefore() {
        return event.before();
    }

    public double getAfter() {
        return event.after();
    }

    public double getChange() {
        return event.change();
    }
}
