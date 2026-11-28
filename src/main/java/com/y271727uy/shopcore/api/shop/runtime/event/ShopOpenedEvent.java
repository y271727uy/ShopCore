package com.y271727uy.shopcore.api.shop.runtime.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A shop started doing business: it was requested open and its opening hours and rules allow it. Fires on the
 * runtime check that opens it, also when it reopens by itself as its opening hours begin.
 */
public final class ShopOpenedEvent extends ShopEvent {
    public ShopOpenedEvent(BlockEntity shop, ResourceLocation shopId) {
        super(shop, shopId);
    }
}
