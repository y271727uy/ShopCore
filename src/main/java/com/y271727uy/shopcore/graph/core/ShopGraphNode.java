package com.y271727uy.shopcore.graph.core;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.NodePort;
import org.jetbrains.annotations.Nullable;

/**
 * Base of ShopCore's graph nodes. Register each node with
 * {@code @LDLRegister(name = GraphLang.NODE + "<id>", group = GraphLang.GROUP + "<group>")}: the name is stored in
 * saved graphs (never rename it) and is the node's translation key (see {@link GraphLang}); the editor only lists
 * groups starting with {@code shopcore.}. List every node class in {@link ShopGraphNodes#ALL}.
 */
public abstract class ShopGraphNode extends BaseNode {
    /** The node's description translation key, shown as the title tooltip and in the inspector. */
    public String descriptionKey() {
        return GraphLang.description(name());
    }

    /** Whether the input port of field {@code fieldName} has a wire. */
    protected boolean isConnected(String fieldName) {
        NodePort port = inputPort(fieldName);
        return port != null && !port.getEdges().isEmpty();
    }

    /**
     * {@code value} if its input port is wired, else {@code null}. LDLib only writes wired inputs, so a field keeps a
     * stale value after its wire is removed; read inputs through this.
     */
    @Nullable
    protected <T> T input(String fieldName, @Nullable T value) {
        return isConnected(fieldName) ? value : null;
    }

    /** GUID of the node wired into input {@code fieldName}, or {@code null}. */
    @Nullable
    public String upstreamGuid(String fieldName) {
        NodePort port = inputPort(fieldName);
        if (port == null || port.getEdges().isEmpty()) return null;
        return port.getEdges().get(0).outputNodeGUID;
    }

    @Nullable
    private NodePort inputPort(String fieldName) {
        for (NodePort port : getInputPorts()) {
            if (port.fieldName.equals(fieldName)) return port;
        }
        return null;
    }
}
