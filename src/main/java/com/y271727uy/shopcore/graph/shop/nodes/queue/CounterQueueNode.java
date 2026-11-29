package com.y271727uy.shopcore.graph.shop.nodes.queue;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;

/** A counter queue in a straight line ({@code CounterQueue.straight(length)}). */
@LDLRegister(name = "shopcore_counter_queue", group = "shopcore.graph.queue")
public class CounterQueueNode extends ShopGraphNode {
    @OutputPort(name = "队列")
    public QueueDoc out;

    @Configurable(name = "队长")
    @NumberRange(range = {0, 32})
    public int length = 3;

    @Override
    public void process() {
        CounterQueueDoc queue = new CounterQueueDoc();
        queue.length = length;
        out = queue;
    }
}
