package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.Icons;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.editor.ui.menu.MenuTab;
import com.lowdragmc.lowdraglib.gui.texture.IGuiTexture;
import com.lowdragmc.lowdraglib.gui.util.TreeBuilder;

/**
 * The shop graph editor's "Tools" menu, after LDLib's File and View: shows or hides the node panel, the debug panel
 * and the configurator. LDLib shows a menu tab in every editor whose name starts with the tab's register group, so
 * this one only appears in {@link ShopGraphEditor}; the priority puts it after View (100).
 */
@LDLRegister(name = "tools", group = ShopGraphEditor.NAME, priority = 99)
public class ShopGraphToolsMenu extends MenuTab {
    @Override
    protected TreeBuilder.Menu createMenu() {
        TreeBuilder.Menu menu = TreeBuilder.Menu.start();
        if (editor instanceof ShopGraphEditor shopEditor) {
            panelEntry(menu, shopEditor, ShopGraphPage.GraphPanel.NODES, "shopcore.graph.menu.node_panel");
            panelEntry(menu, shopEditor, ShopGraphPage.GraphPanel.DEBUG, "shopcore.graph.menu.debug_panel");
            boolean config = ShopGraphEditor.configPanelShown();
            menu.leaf(check(config), "shopcore.graph.menu.config_panel", () -> shopEditor.showConfigPanel(!config));
        }
        return menu;
    }

    private static void panelEntry(TreeBuilder.Menu menu, ShopGraphEditor editor, ShopGraphPage.GraphPanel panel,
                                   String key) {
        boolean shown = ShopGraphPage.panelShown(panel);
        menu.leaf(check(shown), key, () -> editor.showPanel(panel, !shown));
    }

    private static IGuiTexture check(boolean shown) {
        return shown ? Icons.CHECKBOX_MARKED : Icons.CHECKBOX_BLANK;
    }
}
