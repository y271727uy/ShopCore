package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.data.IProject;
import com.lowdragmc.lowdraglib.gui.editor.data.Resources;
import com.lowdragmc.lowdraglib.gui.editor.ui.Editor;
import com.y271727uy.shopcore.graph.data.ShopGraphDocument;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;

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
    @Nullable
    private ShopGraphPage page;

    public ShopGraphProject() {
    }

    public ShopGraphDocument document() {
        return document;
    }

    /** The open editor page, while this project is loaded in a {@link ShopGraphEditor}. */
    @Nullable
    public ShopGraphPage page() {
        return page;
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
        if (!(editor instanceof ShopGraphEditor shopEditor)) return;
        page = new ShopGraphPage(shopEditor, document, NODE_GROUP_PREFIX);
        editor.getTabPages().addTab("shopcore.graph.tab.graph", page.graphPage());
        editor.getTabPages().addTab("shopcore.graph.tab.script", page.scriptPage());
        shopEditor.setMainAreaListener(page::resize);
    }

    @Override
    public void onClosed(Editor editor) {
        IProject.super.onClosed(editor);
        page = null;
    }
}
