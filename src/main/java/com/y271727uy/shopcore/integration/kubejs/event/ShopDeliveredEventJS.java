package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.order.interaction.DeliveryReceipt;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopDeliveredEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

/** {@code delivered}: also {@code player}, {@code receipt}, the {@code delivered} stack and {@code count}. */
public class ShopDeliveredEventJS extends ShopEventJS {
    private final ShopDeliveredEvent event;

    public ShopDeliveredEventJS(ShopDeliveredEvent event) {
        super(event);
        this.event = event;
    }

    public ServerPlayer getPlayer() {
        return event.player();
    }

    public DeliveryReceipt getReceipt() {
        return event.receipt();
    }

    /** The delivered stack as it was in hand before delivery (copy). */
    public ItemStack getDelivered() {
        return event.receipt().inputBefore();
    }

    /** Units the order took. */
    public int getCount() {
        return event.receipt().deliveredCount();
    }
}
