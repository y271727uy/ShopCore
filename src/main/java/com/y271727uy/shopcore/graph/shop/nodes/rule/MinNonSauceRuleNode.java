package com.y271727uy.shopcore.graph.shop.nodes.rule;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.InputPort;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.MinNonSauceRuleDoc;
import com.y271727uy.shopcore.graph.shop.port.RuleChain;

/** Opening rule: at least {@code count} menu entries besides sauce. */
@LDLRegister(name = "shopcore_min_non_sauce_rule", group = "shopcore.graph.rule")
public class MinNonSauceRuleNode extends ShopGraphNode {
    @InputPort(name = "上一条")
    public RuleChain previous;
    @OutputPort(name = "规则")
    public RuleChain out;

    @Configurable(name = "数量")
    @NumberRange(range = {0, 64})
    public int count = 1;

    @Override
    public void process() {
        MinNonSauceRuleDoc rule = new MinNonSauceRuleDoc();
        rule.count = count;
        out = (previous == null ? new RuleChain() : previous).with(rule);
    }
}
