package com.y271727uy.shopcore.api.shop.runtime.event;

import com.y271727uy.shopcore.api.order.interaction.DeliveryReceipt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;

/**
 * Posted on {@link net.minecraftforge.common.MinecraftForge#EVENT_BUS} (server side) after a player
 * successfully delivers items to a consumer of any shop.
 * <p>
 * Use this for cross-shop features such as market statistics or daily reports, instead of hooking each
 * shop's {@link com.y271727uy.shopcore.api.shop.runtime.ShopFeedback#delivered}. Order state has already been
 * committed when this fires; listeners observe it and must not change it.
 */
public final class ShopDeliveredEvent extends ShopEvent {
    private final ServerPlayer player;
    private final DeliveryReceipt receipt;

    public ShopDeliveredEvent(BlockEntity shop, ResourceLocation shopId, ServerPlayer player, DeliveryReceipt receipt) {
        super(shop, shopId);
        this.player = Objects.requireNonNull(player, "player");
        this.receipt = Objects.requireNonNull(receipt, "receipt");
    }

    public ServerPlayer player() {
        return player;
    }

    public DeliveryReceipt receipt() {
        return receipt;
    }
}
