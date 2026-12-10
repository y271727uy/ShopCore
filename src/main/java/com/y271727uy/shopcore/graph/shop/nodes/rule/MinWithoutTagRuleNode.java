package com.y271727uy.shopcore.graph.shop.nodes.rule;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.configurator.ConfiguratorGroup;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.RuleDoc;
import com.y271727uy.shopcore.graph.editor.ui.Pickers;

/** Opening rule: at least {@code count} menu entries offering an item outside an item tag. */
@LDLRegister(name = MinWithoutTagRuleNode.NAME, group = GraphLang.GROUP + "rule")
public class MinWithoutTagRuleNode extends RuleNode {
    public static final String NAME = GraphLang.NODE + "min_without_tag_rule";

    /** Item tag id without {@code #}. */
    @Persisted
    public String tag = "";

    @Override
    public int defaultWidth() {
        return 140;
    }

    @Override
    public void buildConfigurator(ConfiguratorGroup father) {
        super.buildConfigurator(father);
        father.addConfigurators(Pickers.itemTag(GraphLang.FIELD + "tag", () -> tag, value -> tag = value.trim()));
    }

    @Override
    protected RuleDoc createRule() {
        MinWithoutTagRuleDoc rule = new MinWithoutTagRuleDoc();
        rule.tag = tag.trim();
        return rule;
    }
}
