package com.y271727uy.shopcore.api.component.menu;

import java.util.List;
import java.util.Objects;

/**
 * A menu the player sets up in game by recording items in the shop's menu screen.
 * <p>
 * The effective menu is the recorded items that the consumers accept ({@link AcceptedItems}) and that have a
 * price in the global price system; their prices always come from that system. A shop with an empty effective
 * menu cannot open.
 *
 * @param accepted    what the consumers are willing to order
 * @param maxPerOrder upper bound of one item's quantity in a single order
 */
public record PlayerConfiguredMenu(AcceptedItems accepted, int maxPerOrder) implements MenuSource {
    /** Number of record slots in the menu screen (three chest rows). */
    public static final int SLOTS = 27;
    /** Default upper bound of one item's quantity in a single order. */
    public static final int DEFAULT_MAX_PER_ORDER = 4;

    public PlayerConfiguredMenu {
        Objects.requireNonNull(accepted, "accepted");
        if (maxPerOrder < 1) {
            throw new IllegalArgumentException("maxPerOrder must be at least 1");
        }
    }

    /** Player-configured menus have no fixed listings. */
    @Override
    public List<MenuListing> listings() {
        return List.of();
    }
}
