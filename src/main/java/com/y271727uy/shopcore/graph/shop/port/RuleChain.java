package com.y271727uy.shopcore.graph.shop.port;

import com.y271727uy.shopcore.graph.data.shop.RuleDoc;

import java.util.ArrayList;
import java.util.List;

/** Opening rules as they flow along a chain of rule nodes, like {@link MenuChain}. */
public final class RuleChain {
    private final List<RuleDoc> rules;
    private final List<String> sources;

    public RuleChain() {
        this(List.of(), List.of());
    }

    private RuleChain(List<RuleDoc> rules, List<String> sources) {
        this.rules = List.copyOf(rules);
        this.sources = List.copyOf(sources);
    }

    public RuleChain with(RuleDoc rule, String sourceGuid) {
        List<RuleDoc> nextRules = new ArrayList<>(rules);
        nextRules.add(rule);
        List<String> nextSources = new ArrayList<>(sources);
        nextSources.add(sourceGuid);
        return new RuleChain(nextRules, nextSources);
    }

    public List<RuleDoc> rules() {
        return rules;
    }

    public List<String> sources() {
        return sources;
    }
}
