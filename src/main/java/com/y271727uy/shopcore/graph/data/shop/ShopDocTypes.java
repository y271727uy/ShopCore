package com.y271727uy.shopcore.graph.data.shop;

import com.y271727uy.shopcore.graph.data.DocTypes;

/**
 * Type ids of the polymorphic shop docs. They are part of the save format: once released, never rename one.
 */
public final class ShopDocTypes {
    public static final DocTypes<ConsumerDoc> CONSUMERS = new DocTypes<ConsumerDoc>("consumer")
            .register("villager", VillagerConsumerDoc.class, VillagerConsumerDoc::new)
            .register("easy_npc", EasyNpcConsumerDoc.class, EasyNpcConsumerDoc::new)
            .register("touhou_little_maid", TouhouMaidConsumerDoc.class, TouhouMaidConsumerDoc::new);

    public static final DocTypes<QueueDoc> QUEUES = new DocTypes<QueueDoc>("queue")
            .register("linear", LinearQueueDoc.class, LinearQueueDoc::new)
            .register("counter", CounterQueueDoc.class, CounterQueueDoc::new);

    public static final DocTypes<RuleDoc> RULES = new DocTypes<RuleDoc>("opening_rule")
            .register("min_listings", MinListingsRuleDoc.class, MinListingsRuleDoc::new)
            .register("min_non_sauce", MinNonSauceRuleDoc.class, MinNonSauceRuleDoc::new)
            .register("min_without_tag", MinWithoutTagRuleDoc.class, MinWithoutTagRuleDoc::new);

    private ShopDocTypes() {
    }
}
