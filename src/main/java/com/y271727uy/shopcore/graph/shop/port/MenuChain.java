package com.y271727uy.shopcore.graph.shop.port;

import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;

import java.util.ArrayList;
import java.util.List;

/**
 * The accepted-items list as it flows along a chain of item nodes ({@code AcceptedItems.priced().add(...).add(...)}):
 * each item node takes the chain so far and passes it on with its own entry appended. Each entry remembers the GUID of
 * the node that added it, so problems with an entry can be shown on that node.
 */
public final class MenuChain {
    private final List<PricedItemDoc> items;
    private final List<String> sources;

    public MenuChain() {
        this(List.of(), List.of());
    }

    private MenuChain(List<PricedItemDoc> items, List<String> sources) {
        this.items = List.copyOf(items);
        this.sources = List.copyOf(sources);
    }

    /** This chain with {@code item}, added by node {@code sourceGuid}, appended. */
    public MenuChain with(PricedItemDoc item, String sourceGuid) {
        List<PricedItemDoc> nextItems = new ArrayList<>(items);
        nextItems.add(item);
        List<String> nextSources = new ArrayList<>(sources);
        nextSources.add(sourceGuid);
        return new MenuChain(nextItems, nextSources);
    }

    public List<PricedItemDoc> items() {
        return items;
    }

    /** GUIDs of the nodes that added each entry of {@link #items()}, index for index. */
    public List<String> sources() {
        return sources;
    }
}
