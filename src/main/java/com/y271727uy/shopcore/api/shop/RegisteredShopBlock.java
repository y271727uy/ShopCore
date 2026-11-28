package com.y271727uy.shopcore.api.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Objects;

/**
 * The block of a shop registered by {@link ShopRegistrar}: a {@link ShopBlock} whose block entity comes from the
 * registration. Extend it (and pass the constructor as a {@link ShopBlockFactory}) to change shape or interaction.
 */
public class RegisteredShopBlock extends ShopBlock {
    private final BlockEntityType.BlockEntitySupplier<? extends ShopBlockEntity> blockEntities;

    public RegisteredShopBlock(Properties properties,
                               BlockEntityType.BlockEntitySupplier<? extends ShopBlockEntity> blockEntities) {
        super(properties);
        this.blockEntities = Objects.requireNonNull(blockEntities, "blockEntities");
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return blockEntities.create(pos, state);
    }
}
