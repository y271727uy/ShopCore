package com.y271727uy.shopcore.graph.shop.nodes.queue;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;

/** A counter queue in a straight line ({@code CounterQueue.straight(length)}). */
@LDLRegister(name = CounterQueueNode.NAME, group = GraphLang.GROUP + "queue")
public class CounterQueueNode extends ShopGraphNode {
    public static final String NAME = GraphLang.NODE + "counter_queue";

    @OutputPort(name = GraphLang.PORT + "queue")
    public QueueDoc out;

    @Configurable(name = GraphLang.FIELD + "queue_length", tips = GraphLang.FIELD + "queue_length" + GraphLang.TIP_SUFFIX)
    @NumberRange(range = {0, 32})
    public int length = new CounterQueueDoc().length;

    @Override
    public void process() {
        CounterQueueDoc queue = new CounterQueueDoc();
        queue.length = length;
        out = queue;
    }
}
