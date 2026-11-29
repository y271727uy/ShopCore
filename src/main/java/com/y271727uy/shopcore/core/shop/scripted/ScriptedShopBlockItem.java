package com.y271727uy.shopcore.core.shop.scripted;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** The item of a {@link ScriptedShopBlock}: named like its block. */
public class ScriptedShopBlockItem extends BlockItem {
    public ScriptedShopBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        return getBlock().getName();
    }
}
