package com.y271727uy.shopcore.integration.kubejs.event;

import dev.latvian.mods.kubejs.event.EventGroup;
import dev.latvian.mods.kubejs.event.EventHandler;

/**
 * {@code ShopCoreEvents}: ShopCore's server events for scripts, one per public Forge event. All fire after the
 * change is committed; they cannot cancel it.
 * <pre>{@code
 * ShopCoreEvents.orderEnded(e => {
 *   if (e.status == OrderStatus.EXPIRED) console.info(e.shopId + ' lost an order')
 * })
 * }</pre>
 */
public interface ShopcoreKubeEvents {
    EventGroup GROUP = EventGroup.of("ShopCoreEvents");

    EventHandler SHOP_OPENED = GROUP.server("shopOpened", () -> ShopEventJS.class);
    EventHandler SHOP_CLOSED = GROUP.server("shopClosed", () -> ShopClosedEventJS.class);
    EventHandler ORDER_CREATED = GROUP.server("orderCreated", () -> ShopOrderEventJS.class);
    EventHandler ORDER_ENDED = GROUP.server("orderEnded", () -> ShopOrderEventJS.class);
    EventHandler CONSUMER_ARRIVED = GROUP.server("consumerArrived", () -> ShopConsumerEventJS.class);
    EventHandler CONSUMER_DEPARTING = GROUP.server("consumerDeparting", () -> ShopConsumerEventJS.class);
    EventHandler DELIVERED = GROUP.server("delivered", () -> ShopDeliveredEventJS.class);
    EventHandler REPUTATION_CHANGED = GROUP.server("reputationChanged", () -> ShopReputationEventJS.class);
    EventHandler SELLING_BIN_SOLD = GROUP.server("sellingBinSold", () -> SellingBinSoldEventJS.class);
}
