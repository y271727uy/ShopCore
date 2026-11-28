package com.y271727uy.shopcore.client.screen;

import com.y271727uy.shopcore.core.menu.config.ShopMenuConfigMenu;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;

/** Shop menu screen drawn with the vanilla chest texture (no custom art yet). */
public class ShopMenuConfigScreen extends AbstractContainerScreen<ShopMenuConfigMenu> {
    private static final ResourceLocation CHEST_TEXTURE =
            ResourceLocation.fromNamespaceAndPath("minecraft", "textures/gui/container/generic_54.png");
    private static final int ROWS = ShopMenuConfigMenu.ROWS;

    public ShopMenuConfigScreen(ShopMenuConfigMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        imageHeight = 114 + ROWS * 18;
        inventoryLabelY = imageHeight - 94;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        super.render(graphics, mouseX, mouseY, partialTick);
        renderTooltip(graphics, mouseX, mouseY);
    }

    @Override
    protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
        int x = (width - imageWidth) / 2;
        int y = (height - imageHeight) / 2;
        graphics.blit(CHEST_TEXTURE, x, y, 0, 0, imageWidth, ROWS * 18 + 17);
        graphics.blit(CHEST_TEXTURE, x, y + ROWS * 18 + 17, 0, 126, imageWidth, 96);
    }
}
