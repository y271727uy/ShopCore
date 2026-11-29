package com.y271727uy.shopcore.graph.shop.nodes.consumer;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.VillagerConsumerDoc;

/** Vanilla villagers as consumers. */
@LDLRegister(name = VillagerConsumerNode.NAME, group = GraphLang.GROUP + "consumer")
public class VillagerConsumerNode extends ShopGraphNode {
    public static final String NAME = GraphLang.NODE + "villager_consumer";

    @OutputPort(name = GraphLang.PORT + "consumers")
    public ConsumerDoc out;

    @Override
    public void process() {
        out = new VillagerConsumerDoc();
    }
}
