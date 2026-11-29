package com.y271727uy.shopcore.graph.shop.nodes.rule;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.data.shop.MinNonSauceRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.RuleDoc;

/** Opening rule: at least {@code count} menu entries besides sauce. */
@LDLRegister(name = MinNonSauceRuleNode.NAME, group = GraphLang.GROUP + "rule")
public class MinNonSauceRuleNode extends RuleNode {
    public static final String NAME = GraphLang.NODE + "min_non_sauce_rule";

    @Override
    protected RuleDoc createRule() {
        return new MinNonSauceRuleDoc();
    }
}
