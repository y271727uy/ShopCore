package com.y271727uy.shopcore.graph.shop.nodes.consumer;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.EasyNpcConsumerDoc;

/** Easy NPC consumers of the ticked kinds. */
@LDLRegister(name = EasyNpcConsumerNode.NAME, group = GraphLang.GROUP + "consumer")
public class EasyNpcConsumerNode extends ShopGraphNode {
    public static final String NAME = GraphLang.NODE + "easy_npc_consumer";

    @OutputPort(name = GraphLang.PORT + "consumers")
    public ConsumerDoc out;

    @Configurable(name = GraphLang.FIELD + "humanoid")
    public boolean humanoid = true;
    @Configurable(name = GraphLang.FIELD + "zombie")
    public boolean zombie = false;
    @Configurable(name = GraphLang.FIELD + "skeleton")
    public boolean skeleton = false;
    @Configurable(name = GraphLang.FIELD + "zombie_villager")
    public boolean zombieVillager = false;

    @Override
    public void process() {
        EasyNpcConsumerDoc npc = new EasyNpcConsumerDoc();
        npc.types.clear();
        if (humanoid) npc.types.add(EasyNpcConsumer.HUMANOID);
        if (zombie) npc.types.add(EasyNpcConsumer.ZOMBIE);
        if (skeleton) npc.types.add(EasyNpcConsumer.SKELETON);
        if (zombieVillager) npc.types.add(EasyNpcConsumer.ZOMBIE_VILLAGER);
        out = npc;
    }
}
