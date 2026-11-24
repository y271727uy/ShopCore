package com.y271727uy.shopcore.api.shop.event;

import com.y271727uy.shopcore.api.component.order.DeliveryReceipt;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.eventbus.api.Event;

import java.util.Objects;

/**
 * Posted on {@link net.minecraftforge.common.MinecraftForge#EVENT_BUS} (server side) after a player
 * successfully delivers items to a consumer of any shop.
 * <p>
 * Use this for cross-shop features such as market statistics or daily reports, instead of hooking each
 * shop's {@link com.y271727uy.shopcore.api.shop.ShopFeedback#delivered}. Order state has already been
 * committed when this fires; listeners observe it and must not change it.
 */
public final class ShopDeliveredEvent extends Event {
    private final BlockEntity shop;
    private final ResourceLocation shopId;
    private final ServerPlayer player;
    private final DeliveryReceipt receipt;

    public ShopDeliveredEvent(BlockEntity shop, ResourceLocation shopId, ServerPlayer player, DeliveryReceipt receipt) {
        this.shop = Objects.requireNonNull(shop, "shop");
        this.shopId = Objects.requireNonNull(shopId, "shopId");
        this.player = Objects.requireNonNull(player, "player");
        this.receipt = Objects.requireNonNull(receipt, "receipt");
    }

    /** The shop's host block entity. */
    public BlockEntity shop() {
        return shop;
    }

    /** The {@link com.y271727uy.shopcore.api.shop.ShopDefinition#id()} of the shop. */
    public ResourceLocation shopId() {
        return shopId;
    }

    public ServerPlayer player() {
        return player;
    }

    public DeliveryReceipt receipt() {
        return receipt;
    }
}
