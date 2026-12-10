package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.NodeWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * A grip in a node's bottom right corner, like a window's: dragging it resizes the node. Width goes down to what the
 * title and ports need (LDLib's layout); height goes down to what the fields need, and extra height is blank space
 * at the bottom. Double-click it to go back to the natural size. The size is kept in
 * {@link ShopGraphNode#customWidth}/{@link ShopGraphNode#customHeight}, so it is saved with the graph.
 */
public class NodeResizeHandle extends Widget {
    public static final int SIZE = 8;
    private static final int MAX_HEIGHT = 800;
    private static final int DOUBLE_CLICK_MS = 300;
    private static final int IDLE_COLOR = 0x80FFFFFF;
    private static final int ACTIVE_COLOR = 0xFFFFFFFF;

    private final NodeWidget nodeWidget;
    private final ShopGraphNode node;
    private boolean dragging;
    private double lastMouseX;
    private double lastMouseY;
    /** The size being dragged to, unrounded so slow drags still add up. */
    private double dragWidth;
    private double dragHeight;
    private long lastClick;
    /** The height LDLib laid the node out at, before extra height was added. */
    private int naturalHeight;
    /** The height this handle last gave the node; any other height means LDLib laid it out again. */
    private int appliedHeight = -1;

    public NodeResizeHandle(NodeWidget nodeWidget, ShopGraphNode node) {
        super(0, 0, SIZE, SIZE);
        this.nodeWidget = nodeWidget;
        this.node = node;
        // Ports created before their names were translated were measured by the raw key: lay out again.
        if (node.translatePortNames()) nodeWidget.reloadWidget();
        follow();
    }

    public NodeWidget nodeWidget() {
        return nodeWidget;
    }

    /** Applies the custom height (LDLib's layouts reset it) and moves to the node's bottom right corner. */
    public void follow() {
        Size size = nodeWidget.getSize();
        if (size.height != appliedHeight) naturalHeight = size.height;
        int target = Math.max(naturalHeight, Math.min(node.customHeight, MAX_HEIGHT));
        if (target != size.height) {
            WidgetGroup filler = nodeWidget.getContent().isVisible() ? nodeWidget.getContent() : nodeWidget.getPorts();
            filler.setSizeHeight(filler.getSizeHeight() + target - size.height);
            nodeWidget.setSizeHeight(target);
        }
        appliedHeight = target;
        Position corner = new Position(nodeWidget.getSize().width - SIZE, target - SIZE);
        if (!corner.equals(getSelfPosition())) setSelfPosition(corner);
    }

    @Override
    public void drawInBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        follow();
        int color = dragging || isMouseOverElement(mouseX, mouseY) ? ACTIVE_COLOR : IDLE_COLOR;
        int x = getPosition().x;
        int y = getPosition().y;
        // Three diagonal rows of dots, like a window's size grip.
        for (int row = 0; row < 3; row++) {
            for (int dot = 0; dot <= row; dot++) {
                int dx = SIZE - 2 - (row - dot) * 3;
                int dy = SIZE - 2 - dot * 3;
                graphics.fill(x + dx - 1, y + dy - 1, x + dx + 1, y + dy + 1, color);
            }
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button != 0 || !isMouseOverElement(mouseX, mouseY)) return false;
        long now = System.currentTimeMillis();
        if (now - lastClick < DOUBLE_CLICK_MS) {
            node.customHeight = 0;
            setWidth(0);
            lastClick = 0;
            return true;
        }
        lastClick = now;
        dragging = true;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        dragWidth = nodeWidget.getSize().width;
        dragHeight = nodeWidget.getSize().height;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!dragging) return false;
        dragWidth = Mth.clamp(dragWidth + mouseX - lastMouseX, ShopGraphNode.MIN_WIDTH, ShopGraphNode.MAX_WIDTH);
        dragHeight = Mth.clamp(dragHeight + mouseY - lastMouseY, naturalHeight, MAX_HEIGHT);
        lastMouseX = mouseX;
        lastMouseY = mouseY;

        int width = (int) Math.round(dragWidth);
        if (width != node.getMinWidth()) {
            setWidth(width);
            // LDLib keeps the node wide enough for its title and ports; follow the width it really got.
            int actual = nodeWidget.getSize().width;
            if (actual > width) dragWidth = actual;
        }
        int height = (int) Math.round(dragHeight);
        if (height != node.customHeight) {
            node.customHeight = height;
            follow();
        }
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!dragging) return false;
        dragging = false;
        return true;
    }

    private void setWidth(int width) {
        node.customWidth = width;
        nodeWidget.reloadWidget();
        follow();
    }
}
