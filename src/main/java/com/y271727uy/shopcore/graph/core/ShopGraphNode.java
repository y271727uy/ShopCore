package com.y271727uy.shopcore.graph.core;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.NodePort;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.PortEdge;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.lowdragmc.lowdraglib.utils.LocalizationUtils;
import org.jetbrains.annotations.Nullable;

/**
 * Base of ShopCore's graph nodes. Register each node with
 * {@code @LDLRegister(name = GraphLang.NODE + "<id>", group = GraphLang.GROUP + "<group>")}: the name is stored in
 * saved graphs (never rename it) and is the node's translation key (see {@link GraphLang}); the editor only lists
 * groups starting with {@code shopcore.}. List every node class in {@link ShopGraphNodes#ALL}.
 */
public abstract class ShopGraphNode extends BaseNode {
    /** Narrowest and widest a node can be dragged to (LDLib still keeps it wide enough for its title and ports). */
    public static final int MIN_WIDTH = 80;
    public static final int MAX_WIDTH = 600;

    /** The width the player dragged the node to; 0 for {@link #defaultWidth()}. Saved with the graph. */
    @Persisted
    public int customWidth = 0;

    /**
     * The height the player dragged the node to; 0 or anything below what its fields need keeps the natural height.
     * Saved with the graph.
     */
    @Persisted
    public int customHeight = 0;

    /**
     * LDLib measures and draws a port by its annotation name as is, which for ShopCore is a translation key; show
     * (and size) ports by the translated name instead.
     */
    @Override
    public void InitializePorts() {
        super.InitializePorts();
        translatePortNames();
    }

    @Override
    public boolean updatePortsForFieldLocal(String fieldName, boolean sendPortUpdatedEvent) {
        boolean changed = super.updatePortsForFieldLocal(fieldName, sendPortUpdatedEvent);
        translatePortNames();
        return changed;
    }

    /**
     * The translated name while the node is not renamed. LDLib sizes the node by {@code font.width(displayName)}
     * (its title texture translates, the measurement does not), so the raw key would make every node too wide.
     */
    @Override
    public String getDisplayName() {
        String name = super.getDisplayName();
        return name != null && name.startsWith(GraphLang.NODE) ? LocalizationUtils.format(name) : name;
    }

    /** Replaces port names that are still translation keys; returns whether any was. */
    public boolean translatePortNames() {
        boolean changed = false;
        for (NodePort port : getAllPorts()) {
            String name = port.portData.displayName;
            if (name != null && name.startsWith(GraphLang.PORT)) {
                port.portData.displayName = LocalizationUtils.format(name);
                changed = true;
            }
        }
        return changed;
    }

    /** The node's width before any resizing; override for nodes with long fields. */
    public int defaultWidth() {
        return super.getMinWidth();
    }

    /** LDLib lays the node out at least this wide: the dragged width, else the default. */
    @Override
    public final int getMinWidth() {
        return customWidth > 0 ? Math.max(MIN_WIDTH, Math.min(customWidth, MAX_WIDTH)) : defaultWidth();
    }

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
        // outputNodeGUID is only filled in for saving; a live edge holds the node itself.
        PortEdge edge = port.getEdges().get(0);
        return edge.outputNode != null ? edge.outputNode.getGUID() : edge.outputNodeGUID;
    }

    @Nullable
    private NodePort inputPort(String fieldName) {
        for (NodePort port : getInputPorts()) {
            if (port.fieldName.equals(fieldName)) return port;
        }
        return null;
    }
}
