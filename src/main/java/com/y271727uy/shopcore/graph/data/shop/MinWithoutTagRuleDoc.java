package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;

/** {@code OpeningRule.minListingsWithout(count, tag)}: entries offering an item outside the item tag. */
public class MinWithoutTagRuleDoc extends RuleDoc {
    /** Item tag id without {@code #}, for example {@code shopcore:sauce}. */
    @Persisted
    public String tag = "";
}
