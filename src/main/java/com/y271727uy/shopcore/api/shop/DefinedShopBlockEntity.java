package com.y271727uy.shopcore.api.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The block entity of shops registered by {@link ShopRegistrar} (and by script-defined shop blocks): a plain host
 * of the shop's definition, with no behavior of its own.
 */
public final class DefinedShopBlockEntity extends ShopBlockEntity {
    public DefinedShopBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ShopDefinition definition) {
        super(type, pos, state, definition);
    }
}
