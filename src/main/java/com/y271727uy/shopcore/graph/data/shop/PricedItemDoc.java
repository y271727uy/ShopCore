package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;

/** One accepted item with its price: {@code AcceptedItems.priced().add(item, basic, add, reputation)}. */
public class PricedItemDoc implements IPersistedSerializable {
    /** Item id, or item tag id starting with {@code #}. */
    @Persisted
    public String item = "";
    @Persisted
    public int basic = 1;
    @Persisted
    public int add = 0;
    /** Reputation the shop gains per unit sold. */
    @Persisted
    public int reputation = 0;

    public PricedItemDoc() {
    }

    public PricedItemDoc(String item, int basic, int add, int reputation) {
        this.item = item;
        this.basic = basic;
        this.add = add;
        this.reputation = reputation;
    }
}
