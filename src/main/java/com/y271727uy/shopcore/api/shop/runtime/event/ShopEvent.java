package com.y271727uy.shopcore.api.shop.runtime.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.eventbus.api.Event;

import java.util.Objects;

/**
 * Base of every shop event. All are posted on {@link net.minecraftforge.common.MinecraftForge#EVENT_BUS} on the
 * server thread, after the change has been committed; they are informational and not cancellable.
 */
public abstract class ShopEvent extends Event {
    private final BlockEntity shop;
    private final ResourceLocation shopId;

    protected ShopEvent(BlockEntity shop, ResourceLocation shopId) {
        this.shop = Objects.requireNonNull(shop, "shop");
        this.shopId = Objects.requireNonNull(shopId, "shopId");
    }

    /** The shop's host block entity. */
    public BlockEntity shop() {
        return shop;
    }

    /** The {@link com.y271727uy.shopcore.api.shop.ShopDefinition#id()} of the shop. */
    public ResourceLocation shopId() {
        return shopId;
    }
}
