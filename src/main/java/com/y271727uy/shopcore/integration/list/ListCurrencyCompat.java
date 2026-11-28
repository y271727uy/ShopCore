package com.y271727uy.shopcore.integration.list;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.integration.ModIntegration;

/**
 * Decides who provides the currency items.
 * <p>
 * With List installed, its {@code list:*} items are the currency and ShopCore registers none. Without it,
 * ShopCore registers the same items under its own namespace ({@link com.y271727uy.shopcore.all.ModCurrencyItem}).
 * Item paths are identical in both namespaces.
 */
public final class ListCurrencyCompat {
    public static final String LIST_NAMESPACE = ModIntegration.LIST.modId();

    private ListCurrencyCompat() {
    }

    /** True when List provides the currency items. */
    public static boolean providesCurrency() {
        return ModIntegration.LIST.isLoaded();
    }

    /** Namespace of the currency items that actually exist in this game. */
    public static String activeNamespace() {
        return providesCurrency() ? LIST_NAMESPACE : ShopcoreMod.MODID;
    }

    /** Namespace of the currency items that do not exist in this game (used for save migration). */
    public static String inactiveNamespace() {
        return providesCurrency() ? ShopcoreMod.MODID : LIST_NAMESPACE;
    }

    /** Either namespace may hold currency; only one of them is registered at a time. */
    public static boolean isCurrencyNamespace(String namespace) {
        return LIST_NAMESPACE.equals(namespace) || ShopcoreMod.MODID.equals(namespace);
    }
}
