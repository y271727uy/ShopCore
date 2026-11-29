package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.minecraft.client.gui.GuiGraphics;

import java.util.function.IntConsumer;

/**
 * A thin vertical handle that can be dragged sideways, like a split-pane divider on a web page. It reports the
 * mouse x (screen coordinates) while dragging; the owner moves it and resizes the panes.
 */
public class SplitterWidget extends Widget {
    public static final int THICKNESS = 4;
    private static final int IDLE_COLOR = 0x30FFFFFF;
    private static final int ACTIVE_COLOR = 0xA0FFFFFF;

    private final IntConsumer onDrag;
    private final Runnable onRelease;
    private boolean dragging;

    /**
     * @param onDrag    called with the mouse x while dragging, for live updates
     * @param onRelease called once when the drag ends, for costly re-layouts
     */
    public SplitterWidget(int x, int y, int height, IntConsumer onDrag, Runnable onRelease) {
        super(x, y, THICKNESS, height);
        this.onDrag = onDrag;
        this.onRelease = onRelease;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isMouseOverElement(mouseX, mouseY)) {
            dragging = true;
            return true;
        }
        return false;
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (!dragging) return false;
        onDrag.accept((int) mouseX);
        return true;
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (!dragging) return false;
        dragging = false;
        onRelease.run();
        return true;
    }

    @Override
    public void drawInForeground(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
        int x = getPosition().x;
        int y = getPosition().y;
        boolean active = dragging || isMouseOverElement(mouseX, mouseY);
        graphics.fill(x + 1, y, x + THICKNESS - 1, y + getSize().height, active ? ACTIVE_COLOR : IDLE_COLOR);
    }
}
