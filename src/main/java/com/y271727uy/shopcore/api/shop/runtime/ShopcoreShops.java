package com.y271727uy.shopcore.api.shop.runtime;

import com.y271727uy.shopcore.core.menu.config.ShopMenuConfigMenu;
import com.y271727uy.shopcore.core.shop.runtime.ConfiguredShopRuntime;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;

import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import com.y271727uy.shopcore.api.shop.ShopDefinition;

/** Public entry point for runtime creation, shop queries and settlement accounts. */
public final class ShopcoreShops {
    private ShopcoreShops() { }

    public static ShopRuntime createRuntime(BlockEntity host, ShopDefinition definition,
                                            Supplier<Direction> facing, ShopFeedback feedback) {
        return new ConfiguredShopRuntime(host, definition, facing, feedback);
    }

    /**
     * Opens the record-slot menu screen of a shop whose menu is player-configured.
     * Returns false (and opens nothing) for other block entities.
     */
    public static boolean openMenuConfig(ServerPlayer player, BlockEntity blockEntity, Component title) {
        Objects.requireNonNull(player, "player");
        Objects.requireNonNull(title, "title");
        return ShopMenuConfigMenu.open(player, blockEntity, title);
    }

    /**
     * Toggles a shop's open request from a player interaction and tells the player the outcome in the action bar.
     * Opening is refused while the effective menu is empty or outside the shop's opening hours.
     * Messages: "营业中", "店铺已打烊", "请设置有效菜单", "未在营业时间内".
     */
    public static ShopToggleResult toggleOpen(ServerPlayer player, BlockEntity blockEntity) {
        Objects.requireNonNull(player, "player");
        if (!(blockEntity instanceof ShopRuntimeHost host)) {
            return ShopToggleResult.NOT_A_SHOP;
        }
        ShopRuntime runtime = host.shopRuntime();
        ShopToggleResult result;
        if (!runtime.status().openRequested() && !runtime.hasValidMenu()) {
            result = ShopToggleResult.MENU_INVALID;
        } else if (!runtime.status().openRequested() && !runtime.withinOpeningHours()) {
            result = ShopToggleResult.OUTSIDE_HOURS;
        } else {
            result = runtime.toggleOpenRequested() ? ShopToggleResult.OPENED : ShopToggleResult.CLOSED;
        }
        player.displayClientMessage(switch (result) {
            case OPENED -> Component.translatable("message.shopcore.shop.opened").withStyle(ChatFormatting.GREEN);
            case CLOSED -> Component.translatable("message.shopcore.shop.closed").withStyle(ChatFormatting.YELLOW);
            case MENU_INVALID -> Component.translatable("message.shopcore.shop.menu_invalid").withStyle(ChatFormatting.RED);
            case OUTSIDE_HOURS -> Component.translatable("message.shopcore.shop.outside_hours").withStyle(ChatFormatting.RED);
            case NOT_A_SHOP -> Component.empty();
        }, true);
        return result;
    }

    public static boolean isShop(BlockEntity blockEntity) {
        return blockEntity instanceof ShopRuntimeHost;
    }

    /** Read-only: an uninitialized runtime has no snapshot yet. */
    public static Optional<ShopSnapshot> snapshot(BlockEntity blockEntity) {
        return blockEntity instanceof ShopRuntimeHost host ? host.shopRuntime().snapshot() : Optional.empty();
    }

    /** The shop's reputation; empty when {@code blockEntity} is not a shop. */
    public static Optional<Double> reputation(BlockEntity blockEntity) {
        return blockEntity instanceof ShopRuntimeHost host ? Optional.of(host.shopRuntime().reputation()) : Optional.empty();
    }

    /**
     * Adds {@code amount} to the shop's reputation (negative to take some away; it stops at zero).
     *
     * @return whether {@code blockEntity} is a shop
     */
    public static boolean addReputation(BlockEntity blockEntity, double amount) {
        if (!(blockEntity instanceof ShopRuntimeHost host)) {
            return false;
        }
        host.shopRuntime().addReputation(amount);
        return true;
    }

    public static ShopAccountBindingResult bindSettlementAccount(BlockEntity blockEntity, UUID accountUuid,
                                                                  boolean taxExempt) {
        Objects.requireNonNull(accountUuid, "accountUuid");
        return blockEntity instanceof ShopRuntimeHost host
                ? host.shopRuntime().bindSettlementAccount(accountUuid, taxExempt)
                : ShopAccountBindingResult.UNSUPPORTED_BLOCK_ENTITY;
    }

    public static ShopAccountBindingResult unbindSettlementAccount(BlockEntity blockEntity, UUID accountUuid) {
        Objects.requireNonNull(accountUuid, "accountUuid");
        return blockEntity instanceof ShopRuntimeHost host
                ? host.shopRuntime().unbindSettlementAccount(accountUuid)
                : ShopAccountBindingResult.UNSUPPORTED_BLOCK_ENTITY;
    }
}
