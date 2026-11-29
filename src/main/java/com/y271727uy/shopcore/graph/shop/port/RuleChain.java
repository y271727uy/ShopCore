package com.y271727uy.shopcore.graph.shop.port;

import com.y271727uy.shopcore.graph.data.shop.RuleDoc;

import java.util.ArrayList;
import java.util.List;

/** Opening rules as they flow along a chain of rule nodes, like {@link MenuChain}. */
public final class RuleChain {
    private final List<RuleDoc> rules;

    public RuleChain() {
        this(List.of());
    }

    private RuleChain(List<RuleDoc> rules) {
        this.rules = List.copyOf(rules);
    }

    public RuleChain with(RuleDoc rule) {
        List<RuleDoc> next = new ArrayList<>(rules);
        next.add(rule);
        return new RuleChain(next);
    }

    public List<RuleDoc> rules() {
        return rules;
    }
}
