package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.ColorPattern;
import com.lowdragmc.lowdraglib.gui.editor.ui.ConfigPanel;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.GraphViewWidget;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.NodeWidget;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.y271727uy.shopcore.graph.compile.GraphProblem;
import com.y271727uy.shopcore.graph.compile.ShopGraphCompiler;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.editor.ui.NodeInspector;
import com.y271727uy.shopcore.graph.editor.ui.ReadOnlyCodeView;
import com.y271727uy.shopcore.graph.editor.ui.ResizableConfigPanel;
import com.y271727uy.shopcore.graph.emit.KubeJsShopEmitter;
import com.y271727uy.shopcore.graph.data.ShopGraphDocument;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The editor's live side of one shop graph: the graph canvas, the script preview, and a compile pass about once a
 * second that marks faulty nodes (red title border for errors, yellow for warnings), puts each node's description
 * and problems in its title tooltip, and shows the selected node in the configurator panel.
 */
public class ShopGraphPage {
    private static final int REFRESH_TICKS = 20;
    private static final int STATUS_HEIGHT = 14;

    private final ShopGraphEditor editor;
    private final ShopGraphDocument document;
    private final WidgetGroup graphPage;
    private final GraphViewWidget graphView;
    private final WidgetGroup scriptPage;
    private final ReadOnlyCodeView scriptView;
    private final LabelWidget scriptStatus;
    /** Original title backgrounds, so marks can be removed again. */
    private final Map<WidgetGroup, IGuiTexture> titleBackgrounds = new IdentityHashMap<>();

    private ShopGraphCompiler.Result result = new ShopGraphCompiler.Result(null, List.of());
    private Component status = Component.empty();
    @Nullable
    private ShopGraphNode inspected;
    private int ticks = REFRESH_TICKS;

    public ShopGraphPage(ShopGraphEditor editor, ShopGraphDocument document, String nodeGroupPrefix) {
        this.editor = editor;
        this.document = document;
        int width = editor.mainAreaWidth();
        int height = editor.getSize().height;
        graphPage = new WidgetGroup(0, 0, width, height) {
            @Override
            public void updateScreen() {
                super.updateScreen();
                tick();
            }
        };
        graphView = new GraphViewWidget(document.graph, 0, 0, width, height, groups -> {
            groups.clear();
            groups.add(nodeGroupPrefix);
        });
        graphPage.addWidget(graphView);

        int top = editor.getMenuPanel().getSize().height + 16;
        scriptPage = new WidgetGroup(0, 0, width, height) {
            @Override
            public void updateScreen() {
                super.updateScreen();
                tick();
            }
        };
        scriptStatus = new LabelWidget(6, top, () -> status.getString());
        scriptPage.addWidget(scriptStatus);
        scriptView = new ReadOnlyCodeView(4, top + STATUS_HEIGHT, width - 8, height - top - STATUS_HEIGHT - 4);
        scriptPage.addWidget(scriptView);
    }

    public WidgetGroup graphPage() {
        return graphPage;
    }

    public WidgetGroup scriptPage() {
        return scriptPage;
    }

    /** Compiles now and returns the result. */
    public ShopGraphCompiler.Result compile() {
        result = ShopGraphCompiler.compile(document.graph, BuiltInRegistries.ITEM::containsKey);
        return result;
    }

    public void resize(int width) {
        graphPage.setSizeWidth(width);
        graphView.setSizeWidth(width);
        graphView.getFreeGraphView().setSizeWidth(width);
        scriptPage.setSizeWidth(width);
        scriptView.setSizeWidth(width - 8);
    }

    private void tick() {
        if (++ticks < REFRESH_TICKS) {
            updateInspector(false);
            return;
        }
        ticks = 0;
        compile();
        markNodes();
        updateScript();
        updateInspector(true);
    }

    private void markNodes() {
        for (Map.Entry<BaseNode, NodeWidget> entry : graphView.getNodeMap().entrySet()) {
            if (!(entry.getKey() instanceof ShopGraphNode node)) continue;
            WidgetGroup title = entry.getValue().getTitle();
            if (title == null) continue;
            // containsKey, not computeIfAbsent: a title without background must still be remembered (as null).
            if (!titleBackgrounds.containsKey(title)) titleBackgrounds.put(title, title.getBackgroundTexture());
            IGuiTexture original = titleBackgrounds.get(title);
            List<GraphProblem> problems = problemsOf(node);
            boolean error = problems.stream().anyMatch(GraphProblem::isError);
            IGuiTexture mark = problems.isEmpty() ? null
                    : (error ? ColorPattern.BRIGHT_RED : ColorPattern.YELLOW).borderTexture(1);
            if (mark == null) title.setBackground(original);
            else title.setBackground(original == null ? mark : new GuiTextureGroup(original, mark));
            List<Component> tooltip = new ArrayList<>();
            tooltip.add(Component.translatable(node.descriptionKey()));
            for (GraphProblem problem : problems) tooltip.add(Component.literal("• ").append(problem.message()));
            title.setHoverTooltips(tooltip);
        }
        titleBackgrounds.keySet().retainAll(graphView.getNodeMap().values().stream()
                .map(NodeWidget::getTitle).filter(Objects::nonNull).toList());
    }

    private void updateScript() {
        int errors = (int) result.problems().stream().filter(GraphProblem::isError).count();
        int warnings = result.problems().size() - errors;
        if (result.shop() == null) {
            status = Component.translatable("shopcore.graph.status.no_script", errors);
            scriptView.show(problemList());
            return;
        }
        status = errors > 0 ? Component.translatable("shopcore.graph.status.errors", errors, warnings)
                : Component.translatable("shopcore.graph.status.ready", warnings);
        String script = KubeJsShopEmitter.emit(result.shop(), sourceName());
        scriptView.show(result.problems().isEmpty() ? script : problemList() + "\n" + script);
    }

    /** The problems as script comments, listed above the preview. */
    private String problemList() {
        StringBuilder text = new StringBuilder();
        for (GraphProblem problem : result.problems()) {
            text.append("// ").append(problem.isError() ? "[!] " : "[?] ").append(problem.message().getString()).append('\n');
        }
        return text.toString();
    }

    String sourceName() {
        return editor.getCurrentProjectFile() == null ? "unsaved" : editor.getCurrentProjectFile().getName();
    }

    private void updateInspector(boolean refresh) {
        Set<BaseNode> selected = graphView.getSelectedNodes();
        ShopGraphNode node = selected.size() == 1 && selected.iterator().next() instanceof ShopGraphNode one ? one : null;
        if (node == null || (node == inspected && !refresh)) return;
        inspected = node;
        if (editor.getConfigPanel() instanceof ResizableConfigPanel panel) {
            panel.openConfigurator(ConfigPanel.Tab.WIDGET, new NodeInspector(node, problemsOf(node), panel.panelWidth()));
        }
    }

    private List<GraphProblem> problemsOf(ShopGraphNode node) {
        return result.problems().stream().filter(problem -> node.getGUID().equals(problem.nodeGuid())).toList();
    }
}
