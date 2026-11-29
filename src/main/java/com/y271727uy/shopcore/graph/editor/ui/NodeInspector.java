package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.editor.configurator.ConfiguratorGroup;
import com.lowdragmc.lowdraglib.gui.editor.configurator.IConfigurable;
import com.lowdragmc.lowdraglib.gui.editor.configurator.WrapperConfigurator;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.y271727uy.shopcore.graph.compile.GraphProblem;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;

import java.util.List;

/**
 * The configurator panel's view of the selected node: its name, what it does and its current problems (the
 * node's parameters stay editable on the node itself).
 */
public class NodeInspector implements IConfigurable {
    private static final int LINE_HEIGHT = 10;
    private static final int ERROR_COLOR = 0xFF5555;
    private static final int WARNING_COLOR = 0xFFAA00;
    private static final int TEXT_COLOR = 0xDDDDDD;

    private final ShopGraphNode node;
    private final List<GraphProblem> problems;
    private final int width;

    public NodeInspector(ShopGraphNode node, List<GraphProblem> problems, int width) {
        this.node = node;
        this.problems = List.copyOf(problems);
        this.width = Math.max(60, width - 10);
    }

    public ShopGraphNode node() {
        return node;
    }

    @Override
    public void buildConfigurator(ConfiguratorGroup father) {
        WidgetGroup text = new WidgetGroup(0, 0, width, 0);
        int[] y = {2};
        addLines(text, y, Component.translatable(node.getDisplayName()), 0xFFFFFF);
        y[0] += 4;
        addLines(text, y, Component.translatable(node.descriptionKey()), TEXT_COLOR);
        if (!problems.isEmpty()) {
            y[0] += 4;
            for (GraphProblem problem : problems) {
                addLines(text, y, Component.literal("• ").append(problem.message()),
                        problem.isError() ? ERROR_COLOR : WARNING_COLOR);
            }
        }
        text.setSizeHeight(y[0] + 2);
        father.addConfigurators(new WrapperConfigurator(text));
    }

    private void addLines(WidgetGroup group, int[] y, Component text, int color) {
        List<FormattedText> lines = Minecraft.getInstance().font.getSplitter().splitLines(text, width, Style.EMPTY);
        for (FormattedText line : lines) {
            group.addWidget(new LabelWidget(2, y[0], Component.literal(line.getString())).setTextColor(color));
            y[0] += LINE_HEIGHT;
        }
    }

    @Override
    public boolean equals(Object other) {
        return other instanceof NodeInspector inspector && inspector.node == node
                && inspector.problems.equals(problems) && inspector.width == width;
    }

    @Override
    public int hashCode() {
        return System.identityHashCode(node);
    }
}
