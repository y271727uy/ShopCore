package com.y271727uy.shopcore.api.shop;

import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.registries.RegistryObject;

/** A shop registered by {@link ShopRegistrar}: its block, block item, block entity type and definition. */
public final class RegisteredShop {
    private final ShopDefinition definition;
    RegistryObject<Block> block;
    RegistryObject<Item> item;
    RegistryObject<BlockEntityType<ShopBlockEntity>> blockEntityType;

    RegisteredShop(ShopDefinition definition) {
        this.definition = definition;
    }

    public ShopDefinition definition() {
        return definition;
    }

    public RegistryObject<Block> block() {
        return block;
    }

    public RegistryObject<Item> item() {
        return item;
    }

    public RegistryObject<BlockEntityType<ShopBlockEntity>> blockEntityType() {
        return blockEntityType;
    }

    ShopBlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new DefinedShopBlockEntity(blockEntityType.get(), pos, state, definition);
    }
}
