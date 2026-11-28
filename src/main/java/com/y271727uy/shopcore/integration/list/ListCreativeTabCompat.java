package com.y271727uy.shopcore.integration.list;

import com.y271727uy.shopcore.all.ModCreativeTab;
import com.y271727uy.shopcore.integration.ModIntegration;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

/**
 * Decides whether List's creative tab hosts ShopCore's items.
 * The tab contents themselves are owned by {@link ModCreativeTab}.
 */
public final class ListCreativeTabCompat {
    private static final ResourceLocation LIST_TAB_ID =
            ResourceLocation.fromNamespaceAndPath(ModIntegration.LIST.modId(), "list");

    private ListCreativeTabCompat() {
    }

    /** True when List is installed; ShopCore then skips its own tab. */
    public static boolean hostsShopcoreItems() {
        return ModIntegration.LIST.isLoaded();
    }

    /** True for List's tab while List hosts ShopCore's items. */
    public static boolean isHostTab(ResourceKey<CreativeModeTab> tab) {
        return hostsShopcoreItems() && tab.location().equals(LIST_TAB_ID);
    }
}
