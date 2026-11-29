package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;

/** A further opening rule ({@code OpeningRule}). Concrete kinds are listed in {@link ShopDocTypes#RULES}. */
public abstract class RuleDoc implements IPersistedSerializable {
    /** The number of enabled menu entries the rule asks for. */
    @Persisted
    public int count = 1;
}
