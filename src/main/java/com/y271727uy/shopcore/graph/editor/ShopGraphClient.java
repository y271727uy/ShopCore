package com.y271727uy.shopcore.graph.editor;

import com.lowdragmc.lowdraglib.gui.editor.Icons;
import com.lowdragmc.lowdraglib.gui.editor.ui.Editor;
import com.lowdragmc.lowdraglib.gui.editor.ui.menu.MenuTab;
import com.lowdragmc.lowdraglib.gui.modular.IUIHolder;
import com.lowdragmc.lowdraglib.gui.modular.ModularUI;
import com.lowdragmc.lowdraglib.gui.modular.ModularUIGuiContainer;
import com.mojang.brigadier.Command;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.commands.Commands;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.common.MinecraftForge;

/**
 * Client entry of the shop graph editor: the client command {@code /shopcore_graph} opens it. The editor is purely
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
                menu.leaf(Icons.EXPORT, "shopcore.graph.menu.export", editor::exportScript);
            }
        });
    }

    private static void registerCommands(RegisterClientCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("shopcore_graph").executes(context -> {
            // Defer to the next client tick: the chat screen is still closing while the command runs.
            Minecraft minecraft = Minecraft.getInstance();
            minecraft.tell(ShopGraphClient::open);
            return Command.SINGLE_SUCCESS;
        }));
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
