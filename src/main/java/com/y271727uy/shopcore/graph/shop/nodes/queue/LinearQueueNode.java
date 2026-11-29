package com.y271727uy.shopcore.graph.shop.nodes.queue;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;

/** A single-line queue behind the shop; defaults equal {@code LinearQueue.standard()}. */
@LDLRegister(name = "shopcore_linear_queue", group = "shopcore.graph.queue")
public class LinearQueueNode extends ShopGraphNode {
    @OutputPort(name = "队列")
    public QueueDoc out;

    @Configurable(name = "服务位")
    @NumberRange(range = {1, 16})
    public int serviceSlots = 1;
    @Configurable(name = "出生点 X")
    public double spawnX = 8.0D;
    @Configurable(name = "离开点 X")
    public double exitX = -10.0D;
    @Configurable(name = "队列深度 Z")
    public double lineZ = 1.5D;

    @Override
    public void process() {
        LinearQueueDoc queue = new LinearQueueDoc();
        queue.serviceSlots = serviceSlots;
        queue.spawnX = spawnX;
        queue.exitX = exitX;
        queue.lineZ = lineZ;
        out = queue;
    }
}
