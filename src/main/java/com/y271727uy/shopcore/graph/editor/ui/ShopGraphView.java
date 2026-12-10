package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.GraphViewWidget;
import com.y271727uy.shopcore.graph.data.GraphClipboard;
import net.minecraft.client.Minecraft;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.function.Consumer;

/**
 * LDLib's graph view with copy and paste through the system clipboard. LDLib keeps copied nodes in the view itself, so
 * they are gone in another project; here copying also puts them on the clipboard as text ({@link GraphClipboard}),
 * and pasting takes nodes from the clipboard when it holds others than the view's own copy. That works across
 * projects, game sessions, and with nodes someone sent as text.
 */
public class ShopGraphView extends GraphViewWidget {
    /** The clipboard text of this view's own last copy, to tell it from text copied elsewhere. */
    @Nullable
    private String ownCopy;

    public ShopGraphView(BaseGraph graph, int x, int y, int width, int height, Consumer<List<String>> nodeGroups) {
        super(graph, x, y, width, height, nodeGroups);
    }

    @Override
    public void setCopy(Collection<BaseNode> nodes) {
        super.setCopy(nodes);
        if (nodes.isEmpty()) return;
        try {
            ownCopy = GraphClipboard.write(nodes);
            Minecraft.getInstance().keyboardHandler.setClipboard(ownCopy);
        } catch (RuntimeException e) {
            // The nodes are still copied inside this view.
            ownCopy = null;
        }
    }

    @Override
    public void pasteTo(double x, double y) {
        String text = Minecraft.getInstance().keyboardHandler.getClipboard();
        if (text != null && !text.equals(ownCopy)) {
            BaseGraph copied = GraphClipboard.read(text);
            if (copied != null && !copied.nodes.isEmpty()) {
                super.setCopy(copied.nodes);
                ownCopy = text;
            }
        }
        super.pasteTo(x, y);
    }
}
