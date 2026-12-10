package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.editor.Icons;
import com.lowdragmc.lowdraglib.gui.editor.configurator.Configurator;
import com.lowdragmc.lowdraglib.gui.editor.configurator.ConfiguratorGroup;
import com.lowdragmc.lowdraglib.gui.editor.configurator.IConfigurable;
import com.lowdragmc.lowdraglib.gui.editor.ui.ConfigPanel;
import com.lowdragmc.lowdraglib.gui.editor.ui.Editor;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.DraggableScrollableWidgetGroup;
import com.lowdragmc.lowdraglib.gui.widget.ImageWidget;
import com.lowdragmc.lowdraglib.gui.widget.Widget;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * LDLib's configurator panel with a variable width. LDLib lays the panel out at a fixed {@link #WIDTH}; this
 * subclass re-lays it out on {@link #setPanelWidth} and builds configurators at the current width.
 */
public class ResizableConfigPanel extends ConfigPanel {
    /** Left margin of the configurator area (the tab buttons hang outside the panel). */
    private static final int CONTENT_TOP = 25;
    private static final int CLOSE_SIZE = 10;
    private int panelWidth = WIDTH;
    private final ButtonWidget closeButton;

    /** @param onClose hides the panel (its close button in the title bar) */
    public ResizableConfigPanel(Editor editor, Runnable onClose) {
        super(editor);
        closeButton = new ButtonWidget(WIDTH - CLOSE_SIZE - 4, 5, CLOSE_SIZE, CLOSE_SIZE, Icons.REMOVE,
                click -> onClose.run());
        closeButton.setHoverTooltips("shopcore.graph.menu.panel.close");
        addWidget(closeButton);
    }

    public int panelWidth() {
        return panelWidth;
    }

    /** Moves the panel to the editor's right edge at {@code width} and rebuilds the open configurators. */
    public void setPanelWidth(int width) {
        panelWidth = width;
        int height = editor.getSize().height;
        setSelfPosition(editor.getSize().width - width, 0);
        setSize(width, height);
        for (Widget widget : widgets) {
            // The title bar; the other image is the tab strip outside the left edge.
            if (widget instanceof ImageWidget image && image != tabBackground) {
                image.setSizeWidth(width);
                if (image.getImage() instanceof TextTexture text) text.setWidth(Math.max(20, width - 50));
            }
        }
        closeButton.setSelfPosition(width - CLOSE_SIZE - 4, 5);
        tabContainer.setSize(width, height);
        for (DraggableScrollableWidgetGroup group : configuratorGroup.values()) {
            group.setSize(width, height - CONTENT_TOP);
        }
        for (Map.Entry<Tab, IConfigurable> open : new ArrayList<>(focus.entrySet())) {
            clearAllConfigurators(open.getKey());
            openConfigurator(open.getKey(), open.getValue());
        }
    }

    /** As LDLib's, but configurators are built at the current width instead of a fixed 250. */
    @Override
    public void openConfigurator(Tab tab, IConfigurable configurable) {
        switchTag(tab);
        if (Objects.equals(configurable, focus.get(tab))) return;
        clearAllConfigurators(tab);
        focus.put(tab, configurable);
        ConfiguratorGroup root = new ConfiguratorGroup("", false);
        tab.configurable.accept(root);
        configurable.buildConfigurator(root);
        List<Configurator> list = configurators.get(tab);
        DraggableScrollableWidgetGroup group = configuratorGroup.get(tab);
        for (Configurator configurator : root.getConfigurators()) {
            configurator.setConfigPanel(this, tab);
            configurator.init(panelWidth - 2);
            configurator.addListener(changed -> onConfiguratorChangeUpdate(tab, changed));
            list.add(configurator);
            group.addWidget(configurator);
        }
        computeLayout(tab);
        group.setScrollYOffset(0);
    }
}
