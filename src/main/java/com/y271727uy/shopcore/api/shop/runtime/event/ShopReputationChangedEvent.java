package com.y271727uy.shopcore.api.shop.runtime.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

/**
 * A shop's reputation changed: a completed order added the reputation values of its goods, or code called
 * {@code ShopRuntime#addReputation}. Reputation never drops below zero.
 */
public final class ShopReputationChangedEvent extends ShopEvent {
    private final double before;
    private final double after;

    public ShopReputationChangedEvent(BlockEntity shop, ResourceLocation shopId, double before, double after) {
        super(shop, shopId);
        this.before = before;
        this.after = after;
    }

    public double before() {
        return before;
    }

    public double after() {
        return after;
    }

    /** {@code after - before}. */
    public double change() {
        return after - before;
    }
}
