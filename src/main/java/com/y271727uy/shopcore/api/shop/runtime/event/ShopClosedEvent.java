package com.y271727uy.shopcore.api.shop.runtime.event;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

/** A shop stopped doing business. Its active orders have already been cancelled. */
public final class ShopClosedEvent extends ShopEvent {
    /** Why the shop closed. */
    public enum Reason {
        /** The open request was turned off (e.g. a player closed the shop). */
        PLAYER,
        /** The shop closed by itself while still requested open: its opening hours ended or a rule failed. */
        AUTOMATIC,
        /** The shop block was removed while open. */
        REMOVED
    }

    private final Reason reason;

    public ShopClosedEvent(BlockEntity shop, ResourceLocation shopId, Reason reason) {
        super(shop, shopId);
        this.reason = Objects.requireNonNull(reason, "reason");
    }

    public Reason reason() {
        return reason;
    }
}
