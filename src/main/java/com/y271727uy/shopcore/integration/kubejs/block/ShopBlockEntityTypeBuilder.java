package com.y271727uy.shopcore.integration.kubejs.block;

import com.y271727uy.shopcore.api.shop.ShopBlockEntity;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntityType;

/** The block entity type of a {@link ShopBlockBuilder} shop, under the block's id. Created by the block builder. */
public class ShopBlockEntityTypeBuilder extends BuilderBase<BlockEntityType<?>> {
    private final transient ShopBlockBuilder block;

    public ShopBlockEntityTypeBuilder(ResourceLocation id, ShopBlockBuilder block) {
        super(id);
        this.block = block;
    }

    @Override
    public RegistryInfo getRegistryType() {
        return RegistryInfo.BLOCK_ENTITY_TYPE;
    }

    @Override
    public BlockEntityType<?> createObject() {
        return BlockEntityType.Builder.<ShopBlockEntity>of(block::newBlockEntity, block.get()).build(null);
    }
}
