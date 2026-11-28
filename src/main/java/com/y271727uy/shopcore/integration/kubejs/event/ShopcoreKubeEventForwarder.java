package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.gameplay.sellingbin.event.SellingBinSoldEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopClosedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopConsumerArrivedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopConsumerDepartingEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopDeliveredEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOpenedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOrderCreatedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOrderEndedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopReputationChangedEvent;
import dev.latvian.mods.kubejs.event.EventHandler;
import dev.latvian.mods.kubejs.event.EventJS;
import dev.latvian.mods.kubejs.script.ScriptType;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.function.Supplier;

/**
 * Re-posts ShopCore's Forge events to {@link ShopcoreKubeEvents}. Registered on the Forge bus by the plugin, so it
 * only exists when KubeJS is loaded; the script event is built only when a script listens.
 */
public final class ShopcoreKubeEventForwarder {
    private ShopcoreKubeEventForwarder() {
    }

    private static void post(EventHandler handler, Supplier<? extends EventJS> event) {
        if (handler.hasListeners()) {
            handler.post(ScriptType.SERVER, event.get());
        }
    }

    @SubscribeEvent
    public static void onOpened(ShopOpenedEvent event) {
        post(ShopcoreKubeEvents.SHOP_OPENED, () -> new ShopEventJS(event));
    }

    @SubscribeEvent
    public static void onClosed(ShopClosedEvent event) {
        post(ShopcoreKubeEvents.SHOP_CLOSED, () -> new ShopClosedEventJS(event));
    }

    @SubscribeEvent
    public static void onOrderCreated(ShopOrderCreatedEvent event) {
        post(ShopcoreKubeEvents.ORDER_CREATED, () -> new ShopOrderEventJS(event, event.order()));
    }

    @SubscribeEvent
    public static void onOrderEnded(ShopOrderEndedEvent event) {
        post(ShopcoreKubeEvents.ORDER_ENDED, () -> new ShopOrderEventJS(event, event.order()));
    }

    @SubscribeEvent
    public static void onConsumerArrived(ShopConsumerArrivedEvent event) {
        post(ShopcoreKubeEvents.CONSUMER_ARRIVED, () -> new ShopConsumerEventJS(event, event.consumer()));
    }

    @SubscribeEvent
    public static void onConsumerDeparting(ShopConsumerDepartingEvent event) {
        post(ShopcoreKubeEvents.CONSUMER_DEPARTING, () -> new ShopConsumerEventJS(event, event.consumer()));
    }

    @SubscribeEvent
    public static void onDelivered(ShopDeliveredEvent event) {
        post(ShopcoreKubeEvents.DELIVERED, () -> new ShopDeliveredEventJS(event));
    }

    @SubscribeEvent
    public static void onReputationChanged(ShopReputationChangedEvent event) {
        post(ShopcoreKubeEvents.REPUTATION_CHANGED, () -> new ShopReputationEventJS(event));
    }

    @SubscribeEvent
    public static void onSellingBinSold(SellingBinSoldEvent event) {
        post(ShopcoreKubeEvents.SELLING_BIN_SOLD, () -> new SellingBinSoldEventJS(event));
    }
}
