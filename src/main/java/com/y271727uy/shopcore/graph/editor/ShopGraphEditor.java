package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.data.IProject;
import com.lowdragmc.lowdraglib.gui.editor.ui.ConfigPanel;
import com.lowdragmc.lowdraglib.gui.editor.ui.Editor;
import com.lowdragmc.lowdraglib.gui.widget.DialogWidget;
import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.graph.compile.GraphProblem;
import com.y271727uy.shopcore.graph.compile.ShopGraphCompiler;
import com.y271727uy.shopcore.graph.editor.ui.ResizableConfigPanel;
import com.y271727uy.shopcore.graph.editor.ui.SplitterWidget;
import com.y271727uy.shopcore.graph.emit.ShopScriptTarget;
import com.y271727uy.shopcore.graph.importer.ShopDefinitionReader;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraftforge.fml.loading.FMLPaths;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
    /** Notes shown after an import; the rest is cut off. */
    private static final int MAX_IMPORT_LINES = 8;

    /** Configurator width, kept while the game runs so reopening the editor keeps the layout. */
    private static int configWidth = ConfigPanel.WIDTH;
    /** Whether the configurator panel is shown, kept while the game runs. */
    private static boolean configShown = true;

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
        configPanel = new ResizableConfigPanel(this, () -> showConfigPanel(false));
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
        return configShown ? getSize().width - configWidth : getSize().width;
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
        configPanel.setVisible(configShown);
        configPanel.setActive(configShown);
        splitter.setVisible(configShown);
        splitter.setActive(configShown);
        int main = mainAreaWidth();
        splitter.setSelfPosition(main - SplitterWidget.THICKNESS / 2, 0);
        tabPages.setSizeWidth(main);
        // LDLib sizes the menu bar for its fixed layout; stretch it over the main area like the tab strip.
        menuPanel.setSizeWidth(main);
        // LDLib divides the strip by the tab count; with no project open there are no tabs.
        if (!tabPages.getTabGroups().isEmpty()) tabPages.calculateTabSize();
        if (mainAreaListener != null) mainAreaListener.accept(main);
    }

    /**
     * Compiles the open graph and writes it in {@code language}, or explains why it cannot. A script goes into the
     * game, named after the project file, replacing this project's script in the other script language (both would
     * register the same shops); startup scripts register blocks, so new shops appear after the game restarts.
     */
    public void export(ShopScriptTarget language) {
        ShopGraphPage page = page();
        if (page == null) return;
        String name = page.projectName();
        if (name == null) {
            DialogWidget.showNotification(this, "shopcore.graph.export.failed",
                    Component.translatable("shopcore.graph.export.unsaved").getString());
            return;
        }
        ShopGraphCompiler.Result result = page.compile();
        if (!result.exportable()) {
            DialogWidget.showNotification(this, "shopcore.graph.export.failed", problemLines(result));
            return;
        }
        String output = Objects.requireNonNull(page.output(language));
        Path gameDir = FMLPaths.GAMEDIR.get();
        try {
            Path file = language.file(gameDir, name);
            Files.createDirectories(file.getParent());
            Files.writeString(file, output, StandardCharsets.UTF_8);
            StringBuilder message = new StringBuilder(Component.translatable("shopcore.graph.export.done.message",
                    result.shops().size(), gameDir.relativize(file).toString()).getString());
            for (ShopScriptTarget other : ShopScriptTarget.values()) {
                if (other == language) continue;
                Path old = other.file(gameDir, name);
                if (Files.deleteIfExists(old)) {
                    message.append('\n').append(Component.translatable("shopcore.graph.export.replaced",
                            gameDir.relativize(old).toString()).getString());
                }
            }
            DialogWidget.showNotification(this, "shopcore.graph.export.done", message.toString());
        } catch (IOException e) {
            DialogWidget.showNotification(this, "shopcore.graph.export.failed", String.valueOf(e.getMessage()));
        }
    }

    /** The first errors as bullet lines. */
    private static String problemLines(ShopGraphCompiler.Result result) {
        StringBuilder message = new StringBuilder();
        result.problems().stream().filter(GraphProblem::isError).limit(6)
                .forEach(problem -> message.append("• ").append(problem.message().getString()).append('\n'));
        return message.toString().trim();
    }

    /** Adds the nodes of registered shops to the open graph and lists what could not be carried over. */
    public void importShops(List<ShopCatalog.Entry> entries) {
        ShopGraphPage page = page();
        if (page == null || entries.isEmpty()) return;
        Map<String, List<ShopDefinitionReader.Note>> notes = page.importShops(entries);
        StringBuilder message = new StringBuilder(Component.translatable("shopcore.graph.import.done.message",
                notes.size()).getString());
        List<String> lines = new ArrayList<>();
        notes.forEach((shop, shopNotes) -> shopNotes.forEach(
                note -> lines.add(shop + ": " + note.message().getString())));
        for (String line : lines.subList(0, Math.min(lines.size(), MAX_IMPORT_LINES))) {
            message.append("\n• ").append(line);
        }
        if (lines.size() > MAX_IMPORT_LINES) message.append("\n…");
        DialogWidget.showNotification(this, "shopcore.graph.import.done", message.toString());
    }

    /** Shows or hides one of LDLib's floating panels on the graph (Tools menu, or its close button). */
    public void showPanel(ShopGraphPage.GraphPanel panel, boolean shown) {
        ShopGraphPage.setPanelShown(panel, shown);
        ShopGraphPage page = page();
        if (page != null) page.applyPanels();
    }

    public static boolean configPanelShown() {
        return configShown;
    }

    /** Shows or hides the configurator panel; while hidden the graph takes the whole width. */
    public void showConfigPanel(boolean shown) {
        configShown = shown;
        applyConfigWidth(configWidth);
        relayoutResources();
    }

    @Nullable
    private ShopGraphPage page() {
        return currentProject instanceof ShopGraphProject project ? project.page() : null;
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
