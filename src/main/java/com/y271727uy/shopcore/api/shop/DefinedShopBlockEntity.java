package com.y271727uy.shopcore.api.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/** The block entity of shops registered by {@link ShopRegistrar}: a plain host of the shop's definition. */
final class DefinedShopBlockEntity extends ShopBlockEntity {
    DefinedShopBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state, ShopDefinition definition) {
        super(type, pos, state, definition);
    }
}
