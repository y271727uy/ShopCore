package com.y271727uy.shopcore.api;

import java.util.Set;

/**
 * Version and capability metadata for the component-based ShopCore API.
 */
public final class ShopcoreApi {
    public static final String API_VERSION = "3.0.0";
    public static final Set<String> CAPABILITIES = Set.of(
            "economic.currency",
            "economic.prices",
            "economic.checkout",
            "economic.tax",
            "gameplay.sellingbin.market",
            "gameplay.sellingbin.events",
            "menu.catalog",
            "shop.infrastructure",
            "shop.settlement_account",
            "shop.preset.linear_queue",
            "shop.preset.counter_queue",
            "shop.registrar",
            "shop.daily",
            "shop.opening_hours",
            "shop.opening_rules",
            "shop.reputation",
            "shop.components.menu",
            "shop.components.menu.player_configured",
            "shop.components.orders",
            "shop.orders.snapshots",
            "shop.delivery.results",
            "shop.events",
            "shop.components.queue_consumers",
            "shop.components.consumer_sources",
            "shop.components.food_freshness"
    );

    private ShopcoreApi() {
    }

    public static String version() {
        return API_VERSION;
    }

    public static boolean supports(String capability) {
        return capability != null && CAPABILITIES.contains(capability);
    }
}
