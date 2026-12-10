package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.DraggablePanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

/**
 * A window-style size grip for one of LDLib's floating graph panels (the node panel), kept at the panel's bottom right
 * corner. It lives beside the panel, not in it: {@link DraggablePanelWidget#updateSize} rebuilds the panel's children,
 * which would remove a grip inside it in the middle of a drag. Add it to the panel's parent after the panel, so it
 * is drawn on top and gets clicks first.
 */
public class PanelResizeHandle extends Widget {
    public static final int SIZE = 8;
    private static final int MIN_WIDTH = 80;
    private static final int MIN_HEIGHT = 40;
    private static final int IDLE_COLOR = 0x80FFFFFF;
    private static final int ACTIVE_COLOR = 0xFFFFFFFF;

    private final DraggablePanelWidget panel;
    private final WidgetGroup bounds;
    private boolean dragging;
    private double lastMouseX;
    private double lastMouseY;
    private double dragWidth;
    private double dragHeight;

    /** @param bounds the area the panel may grow to fill (its parent) */
    public PanelResizeHandle(DraggablePanelWidget panel, WidgetGroup bounds) {
        super(0, 0, SIZE, SIZE);
        this.panel = panel;
        this.bounds = bounds;
        follow();
    }

    /**
     * Whether the grip is usable: the panel is shown and not collapsed. The grip never hides itself, because LDLib
     * stops drawing hidden widgets and the grip follows the panel while it is drawn.
     */
    private boolean panelShown() {
        // Before the panel is initialized it has no content, and isCollapsed() would fail.
        return panel.getContent() != null && panel.isVisible() && panel.isActive() && !panel.isCollapsed();
    }

    /** Moves to the panel's bottom right corner. */
    public void follow() {
        Position at = panel.getSelfPosition();
        Size size = panel.getSize();
        Position corner = new Position(at.x + size.width - SIZE, at.y + size.height - SIZE);
        if (!corner.equals(getSelfPosition())) setSelfPosition(corner);
    }

    @Override
    public void drawInBackground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        follow();
        if (!panelShown()) return;
        int color = dragging || isMouseOverElement(mouseX, mouseY) ? ACTIVE_COLOR : IDLE_COLOR;
        int x = getPosition().x;
        int y = getPosition().y;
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
        if (button != 0 || !panelShown() || !isMouseOverElement(mouseX, mouseY)) return false;
        dragging = true;
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        dragWidth = panel.getSize().width;
        dragHeight = panel.getSize().height;
        return true;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!dragging) return false;
        Position at = panel.getSelfPosition();
        dragWidth = Mth.clamp(dragWidth + mouseX - lastMouseX, MIN_WIDTH, Math.max(MIN_WIDTH, bounds.getSize().width - at.x));
        dragHeight = Mth.clamp(dragHeight + mouseY - lastMouseY, MIN_HEIGHT,
                Math.max(MIN_HEIGHT, bounds.getSize().height - at.y));
        lastMouseX = mouseX;
        lastMouseY = mouseY;
        Size size = new Size((int) Math.round(dragWidth), (int) Math.round(dragHeight));
        if (!size.equals(panel.getSize())) {
            panel.updateSize(size);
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
}
