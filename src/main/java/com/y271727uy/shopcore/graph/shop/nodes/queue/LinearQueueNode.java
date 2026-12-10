package com.y271727uy.shopcore.graph.shop.nodes.queue;

import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.annotation.NumberRange;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import com.y271727uy.shopcore.graph.core.GraphLang;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;

/** A single-line queue behind the shop; defaults equal {@code LinearQueue.standard()}. */
@LDLRegister(name = LinearQueueNode.NAME, group = GraphLang.GROUP + "queue")
public class LinearQueueNode extends ShopGraphNode {
    public static final String NAME = GraphLang.NODE + "linear_queue";
    private static final LinearQueueDoc STANDARD = new LinearQueueDoc();

    @OutputPort(name = GraphLang.PORT + "queue")
    public QueueDoc out;

    @Configurable(name = GraphLang.FIELD + "service_slots")
    @NumberRange(range = {1, 16})
    public int serviceSlots = STANDARD.serviceSlots;
    @Configurable(name = GraphLang.FIELD + "spawn_x", tips = GraphLang.FIELD + "spawn_x" + GraphLang.TIP_SUFFIX)
    public double spawnX = STANDARD.spawnX;
    @Configurable(name = GraphLang.FIELD + "exit_x", tips = GraphLang.FIELD + "exit_x" + GraphLang.TIP_SUFFIX)
    public double exitX = STANDARD.exitX;
    @Configurable(name = GraphLang.FIELD + "line_z", tips = GraphLang.FIELD + "line_z" + GraphLang.TIP_SUFFIX)
    public double lineZ = STANDARD.lineZ;
    @Configurable(name = GraphLang.FIELD + "queue_spacing")
    @NumberRange(range = {0.1, 8})
    public double queueSpacing = STANDARD.queueSpacing;
    @Configurable(name = GraphLang.FIELD + "move_speed")
    @NumberRange(range = {0.1, 4})
    public double moveSpeed = STANDARD.moveSpeed;

    @Override
    public int defaultWidth() {
        return 130;
    }

    @Override
    public void process() {
        LinearQueueDoc queue = new LinearQueueDoc();
        queue.serviceSlots = serviceSlots;
        queue.spawnX = spawnX;
        queue.exitX = exitX;
        queue.lineZ = lineZ;
        queue.queueSpacing = queueSpacing;
        queue.moveSpeed = moveSpeed;
        out = queue;
    }
}
