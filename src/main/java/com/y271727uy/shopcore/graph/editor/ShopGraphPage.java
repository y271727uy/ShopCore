package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.ColorPattern;
import com.lowdragmc.lowdraglib.gui.editor.Icons;
import com.lowdragmc.lowdraglib.gui.editor.ui.ConfigPanel;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.DraggablePanelWidget;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.GraphViewWidget;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.NodePanelWidget;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.NodeWidget;
import com.lowdragmc.lowdraglib.gui.texture.GuiTextureGroup;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.texture.TextTexture;
import com.lowdragmc.lowdraglib.gui.widget.ButtonWidget;
import com.lowdragmc.lowdraglib.gui.widget.LabelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.graph.compile.GraphProblem;
import com.y271727uy.shopcore.graph.compile.ShopGraphCompiler;
import com.y271727uy.shopcore.graph.core.ShopGraphNode;
import com.y271727uy.shopcore.graph.editor.ui.NodeInspector;
import com.y271727uy.shopcore.graph.editor.ui.NodeResizeHandle;
import com.y271727uy.shopcore.graph.editor.ui.PanelResizeHandle;
import com.y271727uy.shopcore.graph.editor.ui.ReadOnlyCodeView;
import com.y271727uy.shopcore.graph.editor.ui.ResizableConfigPanel;
import com.y271727uy.shopcore.graph.editor.ui.ScriptLanguages;
import com.y271727uy.shopcore.graph.editor.ui.ShopGraphView;
import com.y271727uy.shopcore.graph.emit.ShopScriptTarget;
import com.y271727uy.shopcore.graph.emit.ShopScriptExport;
import com.y271727uy.shopcore.graph.data.ShopGraphDocument;
import com.y271727uy.shopcore.graph.importer.BlockFactsReader;
import com.y271727uy.shopcore.graph.importer.ShopDefinitionReader;
import com.y271727uy.shopcore.graph.importer.ShopGraphBuilder;
import com.lowdragmc.lowdraglib.utils.Position;
import com.lowdragmc.lowdraglib.utils.Size;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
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
    /** Height of the page tab strip below the menu bar. */
    private static final int TAB_STRIP_HEIGHT = 16;
    private static final int PANEL_MARGIN = 5;
    private static final int TARGET_BUTTON_PADDING = 10;

    private final ShopGraphEditor editor;
    private final ShopGraphDocument document;
    private final WidgetGroup graphPage;
    private final GraphViewWidget graphView;
    private final WidgetGroup scriptPage;
    private final ReadOnlyCodeView scriptView;
    private final LabelWidget scriptStatus;
    /** Original title backgrounds, so marks can be removed again. */
    private final Map<WidgetGroup, IGuiTexture> titleBackgrounds = new IdentityHashMap<>();
    private final Map<ShopScriptTarget, ButtonWidget> targetButtons = new EnumMap<>(ShopScriptTarget.class);
    private final Map<NodeWidget, NodeResizeHandle> resizeHandles = new IdentityHashMap<>();
    private static ShopScriptTarget target = ShopScriptTarget.KUBEJS;
    /** LDLib's floating panels on the graph that can be closed and reopened from the Tools menu. */
    public enum GraphPanel {
        NODES,
        DEBUG
    }

    /** Which panels are shown, and where the node panel was; kept while the game runs. */
    private static final Map<GraphPanel, Boolean> PANELS_SHOWN = new EnumMap<>(GraphPanel.class);
    @Nullable
    private static Position nodePanelPosition;
    @Nullable
    private static Size nodePanelSize;
    private final Map<GraphPanel, ButtonWidget> closeButtons = new EnumMap<>(GraphPanel.class);
    private boolean nodePanelReady;

    private ShopGraphCompiler.Result result = new ShopGraphCompiler.Result(List.of(), List.of());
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
        graphView = new ShopGraphView(document.graph, 0, 0, width, height, groups -> {
            groups.clear();
            groups.add(nodeGroupPrefix);
        });
        graphPage.addWidget(graphView);

        int top = contentTop();
        scriptPage = new WidgetGroup(0, 0, width, height) {
            @Override
            public void updateScreen() {
                super.updateScreen();
                tick();
            }
        };
        int buttonX = 4;
        for (ShopScriptTarget language : ShopScriptTarget.values()) {
            // As wide as the translated name.
            int buttonWidth = Minecraft.getInstance().font.width(I18n.get(language.nameKey())) + TARGET_BUTTON_PADDING;
            ButtonWidget button = new ButtonWidget(buttonX, top - 2, buttonWidth, STATUS_HEIGHT - 2,
                    targetTexture(language), click -> selectTarget(language));
            targetButtons.put(language, button);
            scriptPage.addWidget(button);
            buttonX += buttonWidth + 2;
        }
        scriptStatus = new LabelWidget(buttonX + 4, top, () -> status.getString());
        scriptPage.addWidget(scriptStatus);
        scriptView = new ReadOnlyCodeView(4, top + STATUS_HEIGHT, width - 8, height - top - STATUS_HEIGHT - 4);
        scriptView.setLanguage(ScriptLanguages.of(target));
        scriptPage.addWidget(scriptView);
    }

    public WidgetGroup graphPage() {
        return graphPage;
    }

    public WidgetGroup scriptPage() {
        return scriptPage;
    }

    /** The language shown in the script preview (kept while the game runs). */
    public static ShopScriptTarget target() {
        return target;
    }

    /** Compiles now and returns the result. */
    public ShopGraphCompiler.Result compile() {
        String kubeJs = exportedScript(ShopScriptTarget.KUBEJS);
        String zenScript = exportedScript(ShopScriptTarget.CRAFTTWEAKER);
        result = ShopGraphCompiler.compile(document.graph, BuiltInRegistries.ITEM::containsKey,
                id -> registeredBy(id, kubeJs, zenScript));
        return result;
    }

    /**
     * Who registered shop {@code id} in this game, unless it is this project's own previous export (a shop in one
     * of its exported scripts); {@code null} when the id is free.
     */
    @Nullable
    private static String registeredBy(String id, String kubeJsScript, String zenScript) {
        ResourceLocation shopId = ResourceLocation.tryParse(id);
        if (shopId == null) return null;
        return ShopCatalog.byShopId(shopId)
                .filter(entry -> !switch (entry.origin()) {
                    case KUBEJS -> kubeJsScript.contains(ShopScriptTarget.KUBEJS.idLiteral(id));
                    case CRAFTTWEAKER -> zenScript.contains(ShopScriptTarget.CRAFTTWEAKER.idLiteral(id));
                    case JAVA -> false;
                })
                .map(ShopCatalog.Entry::owner)
                .orElse(null);
    }

    /** The project's exported script in {@code language}, or {@code ""} when unsaved or not exported. */
    private String exportedScript(ShopScriptTarget language) {
        String name = projectName();
        if (name == null) return "";
        Path file = language.file(FMLPaths.GAMEDIR.get(), name);
        try {
            return Files.isRegularFile(file) ? Files.readString(file, StandardCharsets.UTF_8) : "";
        } catch (IOException e) {
            return "";
        }
    }

    /** The output of the last compile in {@code language}, or {@code null} when nothing compiled. */
    @Nullable
    public String output(ShopScriptTarget language) {
        if (result.shops().isEmpty()) return null;
        return language.emit(result.docs(), sourceName());
    }

    private void selectTarget(ShopScriptTarget selected) {
        target = selected;
        for (Map.Entry<ShopScriptTarget, ButtonWidget> button : targetButtons.entrySet()) {
            button.getValue().setButtonTexture(targetTexture(button.getKey()));
        }
        scriptView.setLanguage(ScriptLanguages.of(selected));
        ticks = REFRESH_TICKS;
    }

    private static IGuiTexture targetTexture(ShopScriptTarget language) {
        IGuiTexture background = (language == target ? ColorPattern.T_GREEN : ColorPattern.T_GRAY).rectTexture();
        return new GuiTextureGroup(background, new TextTexture(language.nameKey()));
    }

    /** The project's name (its file name without extension), or {@code null} while it is unsaved. */
    @Nullable
    String projectName() {
        return editor.getCurrentProjectFile() == null ? null
                : ShopScriptExport.projectName(editor.getCurrentProjectFile().getName());
    }

    /**
     * Adds the nodes of each registered shop below the existing nodes and shows them.
     *
     * @return per imported shop, what was not carried over (empty lists for complete imports)
     */
    public Map<String, List<ShopDefinitionReader.Note>> importShops(List<ShopCatalog.Entry> entries) {
        Map<String, List<ShopDefinitionReader.Note>> notes = new LinkedHashMap<>();
        int x = ShopGraphBuilder.leftOf(document.graph);
        int y = ShopGraphBuilder.bottomOf(document.graph);
        for (ShopCatalog.Entry entry : entries) {
            ShopDefinitionReader.BlockFacts block = blockFacts(entry);
            ShopDefinitionReader.Result read = ShopDefinitionReader.read(entry.definition(), block);
            ShopGraphBuilder.Built built = ShopGraphBuilder.build(document.graph, read.shop(), x, y);
            y += built.height();
            notes.put(read.shop().id, read.notes());
        }
        graphView.loadGraph();
        titleBackgrounds.clear();
        ticks = REFRESH_TICKS;
        return notes;
    }

    @Nullable
    private static ShopDefinitionReader.BlockFacts blockFacts(ShopCatalog.Entry entry) {
        try {
            return BlockFactsReader.of(entry);
        } catch (RuntimeException e) {
            // Not registered (yet): read the shop without its block settings.
            return null;
        }
    }

    public void resize(int width) {
        graphPage.setSizeWidth(width);
        graphView.setSizeWidth(width);
        graphView.getFreeGraphView().setSizeWidth(width);
        scriptPage.setSizeWidth(width);
        scriptView.setSizeWidth(width - 8);
    }

    private void tick() {
        attachResizeHandles();
        tendPanels();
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

    public static boolean panelShown(GraphPanel panel) {
        return PANELS_SHOWN.getOrDefault(panel, true);
    }

    public static void setPanelShown(GraphPanel panel, boolean shown) {
        PANELS_SHOWN.put(panel, shown);
    }

    @Nullable
    private DraggablePanelWidget panelWidget(GraphPanel panel) {
        return switch (panel) {
            case NODES -> graphView.getNodePanel();
            case DEBUG -> graphView.getDebugPanel();
        };
    }

    /** Shows or hides the floating graph panels as {@link #panelShown} says. */
    public void applyPanels() {
        for (GraphPanel panel : GraphPanel.values()) {
            DraggablePanelWidget widget = panelWidget(panel);
            if (widget == null) continue;
            boolean shown = panelShown(panel);
            widget.setVisible(shown);
            widget.setActive(shown);
        }
    }

    /**
     * Keeps the floating panels in order each tick: a close button in each title bar (LDLib rebuilds titles, so it is
     * added again when gone), their visibility, and the node panel's place and size for the next editor.
     */
    private void tendPanels() {
        for (GraphPanel panel : GraphPanel.values()) {
            DraggablePanelWidget widget = panelWidget(panel);
            if (widget == null || widget.getTitle() == null) continue;
            WidgetGroup title = widget.getTitle();
            ButtonWidget close = closeButtons.get(panel);
            if (close == null || !title.widgets.contains(close)) {
                int size = Math.max(6, title.getSizeHeight() - 4);
                close = new ButtonWidget(title.getSizeWidth() - size - 2, (title.getSizeHeight() - size) / 2,
                        size, size, Icons.REMOVE, click -> editor.showPanel(panel, false));
                close.setHoverTooltips("shopcore.graph.menu.panel.close");
                title.addWidget(close);
                closeButtons.put(panel, close);
            }
            if (widget.isVisible() != panelShown(panel)) applyPanels();
            if (panel != GraphPanel.NODES || nodePanelReady) keepBelowTopBars(widget);
        }
        setUpNodePanel();
        NodePanelWidget nodes = graphView.getNodePanel();
        if (nodePanelReady && nodes != null) {
            nodePanelPosition = nodes.getSelfPosition();
            nodePanelSize = nodes.getSize();
        }
    }

    /**
     * Lets the node panel be dragged by its title and resized by a corner grip, where the last editor left it. Done
     * on the first tick: the panel builds its contents when LDLib initializes it, after this page is created.
     */
    private void setUpNodePanel() {
        NodePanelWidget nodes = graphView.getNodePanel();
        if (nodePanelReady || nodes == null || nodes.getContent() == null) return;
        nodePanelReady = true;
        nodes.setDraggable(true);
        if (nodePanelPosition != null && nodePanelSize != null) {
            nodes.setSelfPosition(nodePanelPosition);
            nodes.updateSize(nodePanelSize);
        } else {
            // LDLib puts it at the graph's top left, under the menu bar and the tab strip: start below them.
            nodes.setSelfPosition(PANEL_MARGIN, contentTop());
            nodes.updateSize(new Size(nodes.getSize().width,
                    Math.max(40, graphView.getSize().height - contentTop() - PANEL_MARGIN)));
        }
        graphView.addWidget(new PanelResizeHandle(nodes, graphView));
    }

    /** Where the graph is not covered by the editor's menu bar and the page tab strip. */
    private int contentTop() {
        return editor.getMenuPanel().getSize().height + TAB_STRIP_HEIGHT;
    }

    /** Keeps a dragged panel's title below the menu bar and tab strip, where it can still be grabbed. */
    private void keepBelowTopBars(DraggablePanelWidget panel) {
        Position at = panel.getSelfPosition();
        int x = Mth.clamp(at.x, 0, Math.max(0, graphView.getSize().width - panel.getSize().width));
        int y = Mth.clamp(at.y, contentTop(), Math.max(contentTop(), graphView.getSize().height - TAB_STRIP_HEIGHT));
        if (x != at.x || y != at.y) panel.setSelfPosition(x, y);
    }

    /** Gives every node widget a resize grip; LDLib creates node widgets itself (new nodes, pasting, reloads). */
    private void attachResizeHandles() {
        Map<BaseNode, NodeWidget> widgets = graphView.getNodeMap();
        resizeHandles.keySet().retainAll(widgets.values());
        for (Map.Entry<BaseNode, NodeWidget> entry : widgets.entrySet()) {
            if (entry.getKey() instanceof ShopGraphNode node && !resizeHandles.containsKey(entry.getValue())) {
                NodeResizeHandle handle = new NodeResizeHandle(entry.getValue(), node);
                entry.getValue().addWidget(handle);
                resizeHandles.put(entry.getValue(), handle);
            }
        }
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
        // The preview shows exactly the file an export writes; problems are marked on their nodes. Problems of the
        // graph as a whole (no shop node) have no node, so the status line shows them.
        if (result.shops().isEmpty()) {
            status = result.problems().stream().filter(problem -> problem.nodeGuid() == null).findFirst()
                    .map(GraphProblem::message)
                    .orElse(Component.translatable("shopcore.graph.status.no_script", errors));
            scriptView.show("");
            return;
        }
        int shops = result.shops().size();
        status = errors > 0 ? Component.translatable("shopcore.graph.status.errors", shops, errors, warnings)
                : Component.translatable("shopcore.graph.status.ready", shops, warnings);
        scriptView.show(Objects.requireNonNull(output(target)));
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
