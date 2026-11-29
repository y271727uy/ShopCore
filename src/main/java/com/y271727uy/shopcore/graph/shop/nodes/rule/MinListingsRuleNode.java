package com.y271727uy.shopcore.graph.shop.nodes.rule;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.data.shop.MinListingsRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.RuleDoc;

/** Opening rule: at least {@code count} enabled menu entries. */
@LDLRegister(name = MinListingsRuleNode.NAME, group = GraphLang.GROUP + "rule")
public class MinListingsRuleNode extends RuleNode {
    public static final String NAME = GraphLang.NODE + "min_listings_rule";

    @Override
    protected RuleDoc createRule() {
        return new MinListingsRuleDoc();
    }
}
