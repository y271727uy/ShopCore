package com.y271727uy.shopcore.graph.core;

import com.y271727uy.shopcore.graph.shop.nodes.ShopNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.EasyNpcConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.TouhouMaidConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.VillagerConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.menu.PricedItemNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.CounterQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.LinearQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinListingsRuleNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinNonSauceRuleNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinWithoutTagRuleNode;

import java.util.List;

/**
 * Every ShopCore graph node class. LDLib finds nodes by annotation scanning on its own; this list exists so tests
 * can check every node (translations, register names) without the scan.
 */
public final class ShopGraphNodes {
    public static final List<Class<? extends ShopGraphNode>> ALL = List.of(
            ShopNode.class,
            PricedItemNode.class,
            VillagerConsumerNode.class,
            EasyNpcConsumerNode.class,
            TouhouMaidConsumerNode.class,
            LinearQueueNode.class,
            CounterQueueNode.class,
            MinListingsRuleNode.class,
            MinNonSauceRuleNode.class,
            MinWithoutTagRuleNode.class);

    private ShopGraphNodes() {
    }
}
