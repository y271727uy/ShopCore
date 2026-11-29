package com.y271727uy.shopcore.graph.shop.port;

import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;

import java.util.ArrayList;
import java.util.List;

/**
 * The accepted-items list as it flows along a chain of item nodes ({@code AcceptedItems.priced().add(...).add(...)}):
 * each item node takes the chain so far and passes it on with its own entry appended.
 */
public final class MenuChain {
    private final List<PricedItemDoc> items;

    public MenuChain() {
        this(List.of());
    }

    private MenuChain(List<PricedItemDoc> items) {
        this.items = List.copyOf(items);
    }

    /** This chain with {@code item} appended. */
    public MenuChain with(PricedItemDoc item) {
        List<PricedItemDoc> next = new ArrayList<>(items);
        next.add(item);
        return new MenuChain(next);
    }

    public List<PricedItemDoc> items() {
        return items;
    }
}
