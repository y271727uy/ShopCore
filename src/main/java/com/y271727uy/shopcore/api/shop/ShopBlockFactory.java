package com.y271727uy.shopcore.api.shop;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Creates the block of a shop registered by {@link ShopRegistrar}; usually a {@link RegisteredShopBlock} constructor. */
@FunctionalInterface
public interface ShopBlockFactory {
    ShopBlock create(BlockBehaviour.Properties properties,
                     BlockEntityType.BlockEntitySupplier<? extends ShopBlockEntity> blockEntities);
}
