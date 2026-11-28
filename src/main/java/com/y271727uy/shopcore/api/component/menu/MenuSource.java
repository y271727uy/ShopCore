package com.y271727uy.shopcore.api.component.menu;

import java.util.List;

/** Supplies offers when a shop has no enabled menu entries, including the existing empty-save fallback. */
@FunctionalInterface
public interface MenuSource {
    List<MenuListing> listings();

    static MenuSource fixed(MenuListing... listings) {
        List<MenuListing> copy = List.of(listings);
        return () -> copy;
    }

    /** A menu the player records in game, limited to what the consumers accept. See {@link PlayerConfiguredMenu}. */
    static MenuSource playerConfigured(AcceptedItems accepted, int maxPerOrder) {
        return new PlayerConfiguredMenu(accepted, maxPerOrder);
    }

    /** The default shop menu: player-recorded, up to {@link PlayerConfiguredMenu#DEFAULT_MAX_PER_ORDER} per item. */
    static MenuSource playerConfigured(AcceptedItems accepted) {
        return playerConfigured(accepted, PlayerConfiguredMenu.DEFAULT_MAX_PER_ORDER);
    }
}
