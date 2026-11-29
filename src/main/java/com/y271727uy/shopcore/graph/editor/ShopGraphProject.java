package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.data.IProject;
import com.lowdragmc.lowdraglib.gui.editor.data.Resources;
import com.lowdragmc.lowdraglib.gui.editor.ui.Editor;
import com.lowdragmc.lowdraglib.gui.graphprocessor.widget.GraphViewWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import com.y271727uy.shopcore.graph.data.ShopGraphDocument;
import net.minecraft.nbt.CompoundTag;

/**
 * An editor project holding one {@link ShopGraphDocument}. The saved file is the document's own tag plus LDLib's
 * {@code resources} entry, so {@link ShopGraphDocument#fromTag} reads it directly.
 */
@LDLRegister(name = "shop_graph", group = ShopGraphEditor.NAME)
public class ShopGraphProject implements IProject {
    /** Node register groups shown in the node panel: ShopCore's own nodes only, not LDLib's built-in ones. */
    public static final String NODE_GROUP_PREFIX = "shopcore.";
    private static final String RESOURCES_KEY = "resources";

    /** Never empty: LDLib's resource panel divides its width by the resource count. */
    private Resources resources = Resources.defaultResource();
    private ShopGraphDocument document = new ShopGraphDocument();

    public ShopGraphProject() {
    }

    public ShopGraphDocument document() {
        return document;
    }

    @Override
    public Resources getResources() {
        return resources;
    }

    @Override
    public ShopGraphProject newEmptyProject() {
        return new ShopGraphProject();
    }

    @Override
    public CompoundTag serializeNBT() {
        CompoundTag tag = document.serializeNBT();
        tag.put(RESOURCES_KEY, resources.serializeNBT());
        return tag;
    }

    @Override
    public void deserializeNBT(CompoundTag tag) {
        document = ShopGraphDocument.fromTag(tag);
        resources = loadResources(tag);
    }

    /** The saved resources, or LDLib's defaults when there are none (an empty set crashes the resource panel). */
    @Override
    public Resources loadResources(CompoundTag tag) {
        Resources loaded = Resources.fromNBT(tag.contains(RESOURCES_KEY) ? tag.getCompound(RESOURCES_KEY) : tag);
        return loaded.resources.isEmpty() ? Resources.defaultResource() : loaded;
    }

    @Override
    public void onLoad(Editor editor) {
        IProject.super.onLoad(editor);
        int width = editor.getSize().width - editor.getConfigPanel().getSize().width;
        int height = editor.getSize().height;
        WidgetGroup page = new WidgetGroup(0, 0, width, height);
        GraphViewWidget graphView = new GraphViewWidget(document.graph, 0, 0, width, height, groups -> {
            groups.clear();
            groups.add(NODE_GROUP_PREFIX);
        });
        page.addWidget(graphView);
        editor.getTabPages().addTab("Shop", page);
        if (editor instanceof ShopGraphEditor shopEditor) {
            shopEditor.setMainAreaListener(mainWidth -> {
                page.setSizeWidth(mainWidth);
                graphView.setSizeWidth(mainWidth);
                graphView.getFreeGraphView().setSizeWidth(mainWidth);
            });
        }
    }
}
