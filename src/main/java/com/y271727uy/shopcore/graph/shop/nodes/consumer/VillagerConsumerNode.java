package com.y271727uy.shopcore.graph.shop.nodes.consumer;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.VillagerConsumerDoc;

/** Vanilla villagers as consumers. */
@LDLRegister(name = "shopcore_villager_consumer", group = "shopcore.graph.consumer")
public class VillagerConsumerNode extends ShopGraphNode {
    @OutputPort(name = "顾客")
    public ConsumerDoc out;

    @Override
    public void process() {
        out = new VillagerConsumerDoc();
    }
}
