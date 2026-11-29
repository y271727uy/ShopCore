package com.y271727uy.shopcore.graph.shop.nodes.rule;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.InputPort;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.RuleDoc;
import com.y271727uy.shopcore.graph.shop.port.RuleChain;

/** An opening rule appended to the incoming rule chain. */
public abstract class RuleNode extends ShopGraphNode {
    @InputPort(name = GraphLang.PORT + "previous_rule")
    public RuleChain previous;
    @OutputPort(name = GraphLang.PORT + "rules")
    public RuleChain out;

    @Configurable(name = GraphLang.FIELD + "count")
    @NumberRange(range = {0, 64})
    public int count = 1;

    /** A fresh rule doc of this node's kind, without the count. */
    protected abstract RuleDoc createRule();

    @Override
    public void process() {
        RuleDoc rule = createRule();
        rule.count = count;
        RuleChain chain = input("previous", previous);
        out = (chain == null ? new RuleChain() : chain).with(rule, getGUID());
    }
}
