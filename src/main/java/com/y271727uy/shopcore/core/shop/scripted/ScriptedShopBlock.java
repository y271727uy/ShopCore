package com.y271727uy.shopcore.core.shop.scripted;

import com.y271727uy.shopcore.api.shop.RegisteredShopBlock;
import com.y271727uy.shopcore.api.shop.ShopBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;

import java.util.List;
import java.util.function.Supplier;

/**
 * A script-declared shop block: named by the script (no translation file needed) and dropping itself (no loot
 * table needed).
 */
public class ScriptedShopBlock extends RegisteredShopBlock {
    private final Supplier<Component> name;

    public ScriptedShopBlock(Properties properties,
                             BlockEntityType.BlockEntitySupplier<? extends ShopBlockEntity> blockEntities,
                             Supplier<Component> name) {
        super(properties, blockEntities);
        this.name = name;
    }

    @Override
    public MutableComponent getName() {
        return name.get().copy();
    }

    @Override
    @SuppressWarnings("deprecation")
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return List.of(new ItemStack(this));
    }
}
