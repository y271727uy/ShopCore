package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.data.IProject;
import com.lowdragmc.lowdraglib.gui.editor.ui.ConfigPanel;
import com.lowdragmc.lowdraglib.gui.editor.ui.Editor;
import com.lowdragmc.lowdraglib.gui.widget.DialogWidget;
import com.y271727uy.shopcore.graph.compile.GraphProblem;
import com.y271727uy.shopcore.graph.compile.ShopGraphCompiler;
import com.y271727uy.shopcore.graph.editor.ui.ResizableConfigPanel;
import com.y271727uy.shopcore.graph.editor.ui.SplitterWidget;
import com.y271727uy.shopcore.graph.emit.KubeJsShopEmitter;
import com.y271727uy.shopcore.graph.emit.ShopScriptExport;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.function.IntConsumer;

/**
 * ShopCore's node-graph editor. All editing UI (menu bar, tabs, inspector, resources panel) comes from LDLib's
 * {@link Editor}; projects of type {@link ShopGraphProject} open in it (LDLib pairs a project with the editor whose
 * name equals the project's register group). Files live in {@code <game dir>/shopcore/graphs}.
 * <p>
 * Unlike LDLib's fixed layout, the configurator panel on the right can be resized by dragging its left edge.
 */
@LDLRegister(name = ShopGraphEditor.NAME, group = "editor")
public class ShopGraphEditor extends Editor {
    public static final String NAME = "editor.shopcore.graph";
    private static final int MIN_CONFIG_WIDTH = 120;
    private static final int MIN_MAIN_WIDTH = 200;

    /** Configurator width, kept while the game runs so reopening the editor keeps the layout. */
    private static int configWidth = ConfigPanel.WIDTH;

    private SplitterWidget splitter;
    @Nullable
    private IntConsumer mainAreaListener;

    public ShopGraphEditor() {
        this(new ShopGraphProject());
    }

    /** An editor that opens {@code project} as soon as it is laid out. */
    public ShopGraphEditor(IProject project) {
        super(workspace());
        this.currentProject = project;
    }

    public static File workspace() {
        return FMLPaths.GAMEDIR.get().resolve("shopcore").resolve("graphs").toFile();
    }

    @Override
    public void initEditorViews() {
        super.initEditorViews();
        int index = widgets.indexOf(configPanel);
        removeWidget(configPanel);
        configPanel = new ResizableConfigPanel(this);
        if (index >= 0 && index <= widgets.size()) addWidget(index, configPanel);
        else addWidget(configPanel);
        splitter = new SplitterWidget(0, 0, getSize().height, this::dragSplitterTo, this::relayoutResources);
        addWidget(splitter);
        // The project's page registers its listener again when the project is (re)loaded after this.
        mainAreaListener = null;
        applyConfigWidth(configWidth);
        relayoutResources();
    }

    /** Width of the area left of the configurator panel (tabs, graph, resources). */
    public int mainAreaWidth() {
        return getSize().width - configWidth;
    }

    /** Called with the new {@link #mainAreaWidth()} whenever the panels are resized; one listener per project. */
    public void setMainAreaListener(@Nullable IntConsumer listener) {
        this.mainAreaListener = listener;
    }

    private void dragSplitterTo(int mouseX) {
        applyConfigWidth(getPosition().x + getSize().width - mouseX);
    }

    private void applyConfigWidth(int requested) {
        int max = Math.max(MIN_CONFIG_WIDTH, getSize().width - MIN_MAIN_WIDTH);
        configWidth = Mth.clamp(requested, MIN_CONFIG_WIDTH, max);
        ((ResizableConfigPanel) configPanel).setPanelWidth(configWidth);
        int main = mainAreaWidth();
        splitter.setSelfPosition(main - SplitterWidget.THICKNESS / 2, 0);
        tabPages.setSizeWidth(main);
        // LDLib divides the strip by the tab count; with no project open there are no tabs.
        if (!tabPages.getTabGroups().isEmpty()) tabPages.calculateTabSize();
        if (mainAreaListener != null) mainAreaListener.accept(main);
    }

    /**
     * Compiles the open shop graph and writes its KubeJS startup script, or explains why it cannot. Startup scripts
     * register blocks, so the new shop appears after the game restarts.
     */
    public void exportScript() {
        if (!(currentProject instanceof ShopGraphProject project) || project.page() == null) return;
        ShopGraphPage page = project.page();
        ShopGraphCompiler.Result result = page.compile();
        if (!result.exportable()) {
            StringBuilder message = new StringBuilder();
            result.problems().stream().filter(GraphProblem::isError).limit(6)
                    .forEach(problem -> message.append("• ").append(problem.message().getString()).append('\n'));
            DialogWidget.showNotification(this, "shopcore.graph.export.failed", message.toString().trim());
            return;
        }
        try {
            Path file = ShopScriptExport.write(FMLPaths.GAMEDIR.get(), result.shop().id,
                    KubeJsShopEmitter.emit(result.shop(), page.sourceName()));
            Path shown = FMLPaths.GAMEDIR.get().relativize(file);
            DialogWidget.showNotification(this, "shopcore.graph.export.done",
                    Component.translatable("shopcore.graph.export.done.message", shown.toString()).getString());
        } catch (IOException e) {
            DialogWidget.showNotification(this, "shopcore.graph.export.failed", String.valueOf(e.getMessage()));
        }
    }

    /** Rebuilds the resources panel at the main area's width (costly, so only when a drag ends). */
    private void relayoutResources() {
        resourcePanel.setSizeWidth(mainAreaWidth());
        var resources = resourcePanel.getResources();
        resourcePanel.clearAllWidgets();
        resourcePanel.initWidget();
        if (resources != null) resourcePanel.loadResource(resources, false);
    }
}
