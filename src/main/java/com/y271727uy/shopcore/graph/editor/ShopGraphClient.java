package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.Icons;
import com.lowdragmc.lowdraglib.gui.editor.ui.Editor;
import com.lowdragmc.lowdraglib.gui.editor.ui.menu.MenuTab;
import com.lowdragmc.lowdraglib.gui.modular.IUIHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.modular.ModularUIGuiContainer;
import com.lowdragmc.lowdraglib.gui.util.TreeBuilder;
import com.mojang.brigadier.Command;
import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.graph.emit.ShopScriptTarget;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.MinecraftForge;

import java.util.List;

/**
 * Client entry of the shop graph editor: the client command {@code /shopcore graph} opens it. The editor is purely
 * client-side (it only reads and writes local files). Call {@link #register()} on the client, only when LDLib is
 * loaded.
 */
public final class ShopGraphClient {
    private ShopGraphClient() {
    }

    public static void register() {
        MinecraftForge.EVENT_BUS.addListener(ShopGraphClient::registerCommands);
        // LDLib menu hooks are global; only the shop graph editor gets the export entry.
        MenuTab.registerMenuHook("file", (tab, menu) -> {
            if (Editor.INSTANCE instanceof ShopGraphEditor editor) {
                menu.crossLine();
                menu.branch(Icons.IMPORT, "shopcore.graph.menu.import", branch -> importMenu(editor, branch));
                menu.leaf(Icons.EXPORT, "shopcore.graph.menu.export", () -> editor.export(ShopScriptTarget.KUBEJS));
                menu.leaf(Icons.EXPORT, "shopcore.graph.menu.export_crafttweaker",
                        () -> editor.export(ShopScriptTarget.CRAFTTWEAKER));
            }
        });
    }

    /** One entry per registered shop, plus one for all of them. */
    private static void importMenu(ShopGraphEditor editor, TreeBuilder.Menu menu) {
        List<ShopCatalog.Entry> shops = ShopCatalog.all();
        if (shops.isEmpty()) {
            menu.leaf("shopcore.graph.menu.import_none", () -> { });
            return;
        }
        menu.leaf("shopcore.graph.menu.import_all", () -> editor.importShops(shops));
        menu.crossLine();
        for (ShopCatalog.Entry shop : shops) {
            menu.leaf(label(shop), () -> editor.importShops(List.of(shop)));
        }
    }

    private static String label(ShopCatalog.Entry shop) {
        String id = shop.definition().id().toString();
        try {
            return shop.block().get().getName().getString() + " (" + id + ")";
        } catch (RuntimeException e) {
            return id;
        }
    }

    private static void registerCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("shopcore").then(Commands.literal("graph").executes(context -> {
            // Defer to the next client tick: the chat screen is still closing while the command runs.
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.tell(ShopGraphClient::open);
            return Command.SINGLE_SUCCESS;
        })));
    }

    /** Opens a new editor with an empty shop graph. */
    public static void open() {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        if (player == null) return;
        ModularUI ui = new ModularUI(IUIHolder.EMPTY, player).widget(new ShopGraphEditor());
        ui.initWidgets();
        minecraft.setScreen(new ModularUIGuiContainer(ui, player.containerMenu.containerId));
    }
}
