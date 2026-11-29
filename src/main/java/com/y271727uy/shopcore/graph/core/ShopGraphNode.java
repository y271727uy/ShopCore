package com.y271727uy.shopcore.graph.core;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.NodePort;

/**
 * Base of ShopCore's graph nodes. Register each node with {@code @LDLRegister(name = "shopcore_<id>",
 * group = "shopcore.graph.<category>")}: the name is stored in saved graphs (never rename it), and the editor only
 * lists groups starting with {@code shopcore.}.
 */
public abstract class ShopGraphNode extends BaseNode {
    /**
     * LDLib names a node by its bare register name ({@code shopcore_priced_item}); use the register translation key
     * ({@code ldlib.gui.editor.register.<group>.<name>}) instead, which LDLib's text rendering translates.
     */
    protected ShopGraphNode() {
        setDisplayName(getTranslateKey());
    }

    /** Whether the input port of field {@code fieldName} has a wire. */
    protected boolean isConnected(String fieldName) {
        for (NodePort port : getInputPorts()) {
            if (port.fieldName.equals(fieldName)) return !port.getEdges().isEmpty();
        }
        return false;
    }
}
