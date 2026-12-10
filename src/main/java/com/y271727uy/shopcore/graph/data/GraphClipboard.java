package com.y271727uy.shopcore.graph.data;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.NodePort;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.PortEdge;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.TagParser;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/**
 * Copied graph nodes as text, so they can be pasted into another project, another game session or sent to someone:
 * the nodes and the wires among them, as one line of SNBT marked {@value #MARKER}. Wires to nodes that were not copied
 * are dropped.
 */
public final class GraphClipboard {
    public static final String MARKER = "shopcore_graph_clipboard";
    /** Clipboard format version; texts of newer versions are not read. */
    public static final int VERSION = 1;
    private static final String GRAPH_KEY = "graph";

    private GraphClipboard() {
    }

    /** The clipboard text of {@code nodes} and the wires among them. */
    public static String write(Collection<? extends BaseNode> nodes) {
        BaseGraph copy = new BaseGraph();
        Map<String, BaseNode> copies = new HashMap<>();
        for (BaseNode node : nodes) {
            BaseNode clone = BaseNode.createFromTag(node.serializeNBT());
            if (clone == null) continue;
            copy.addNode(clone);
            copies.put(node.getGUID(), clone);
        }
        for (BaseNode node : nodes) {
            for (PortEdge edge : node.getAllEdges()) {
                String input = edge.inputNode != null ? edge.inputNode.getGUID() : edge.inputNodeGUID;
                // Each wire once, from the node it feeds into.
                if (!node.getGUID().equals(input)) continue;
                String output = edge.outputNode != null ? edge.outputNode.getGUID() : edge.outputNodeGUID;
                BaseNode to = copies.get(input);
                BaseNode from = copies.get(output);
                if (to == null || from == null) continue;
                NodePort inPort = to.getPort(edge.inputFieldName, edge.inputPortIdentifier);
                NodePort outPort = from.getPort(edge.outputFieldName, edge.outputPortIdentifier);
                if (inPort != null && outPort != null) copy.connect(inPort, outPort);
            }
        }
        CompoundTag tag = new CompoundTag();
        tag.putInt(MARKER, VERSION);
        tag.put(GRAPH_KEY, copy.serializeNBT());
        return tag.toString();
    }

    /** The nodes of a clipboard text, in a graph of their own; {@code null} when the text is not one. */
    @Nullable
    public static BaseGraph read(@Nullable String text) {
        if (text == null || !text.contains(MARKER)) return null;
        try {
            CompoundTag tag = TagParser.parseTag(text.trim());
            int version = tag.getInt(MARKER);
            if (version < 1 || version > VERSION || !tag.contains(GRAPH_KEY)) return null;
            BaseGraph graph = new BaseGraph();
            graph.deserializeNBT(tag.getCompound(GRAPH_KEY));
            return graph;
        } catch (CommandSyntaxException | RuntimeException e) {
            return null;
        }
    }
}
