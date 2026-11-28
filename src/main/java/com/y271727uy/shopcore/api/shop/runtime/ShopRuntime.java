package com.y271727uy.shopcore.api.shop.runtime;

import net.minecraft.nbt.CompoundTag;
import com.y271727uy.shopcore.api.order.interaction.DeliveryResult;
import com.y271727uy.shopcore.api.order.book.OrderSnapshot;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;

/** One shop's runtime. Mutations run on the server thread; NBT sync may be applied on the client. */
public interface ShopRuntime {
    void tick(ServerLevel level);
    boolean toggleOpenRequested();
    void removed(ServerLevel level);
    ShopStatus status();
    Optional<ShopSnapshot> snapshot();

    /**
     * The shop's reputation, never negative. Every completed order adds the reputation values of its delivered
     * goods (their {@code PriceQuote#reputationValue()} times the count) plus any quality or freshness bonus.
     */
    default double reputation() {
        return snapshot().map(ShopSnapshot::reputation).orElse(0.0D);
    }

    /**
     * Adds {@code amount} to the reputation (negative to take some away; it stops at zero) and posts
     * {@code ShopReputationChangedEvent}. Server thread only.
     */
    default void addReputation(double amount) {
        throw new UnsupportedOperationException("This shop runtime does not track reputation");
    }
    /** Orders currently retained in the book, including inactive orders; not a permanent history. */
    List<OrderSnapshot> orders();
    default List<OrderSnapshot> activeOrders() { return orders().stream().filter(OrderSnapshot::active).toList(); }
    default Optional<OrderSnapshot> findOrder(UUID orderId) {
        java.util.Objects.requireNonNull(orderId, "orderId");
        return orders().stream().filter(order -> order.orderId().equals(orderId)).findFirst();
    }
    DeliveryResult deliver(ServerPlayer player, Entity consumer, ItemStack input);
    boolean ownsConsumer(UUID consumerId);
    void consumerRemoved(UUID consumerId);
    ShopAccountBindingResult bindSettlementAccount(UUID accountUuid, boolean taxExempt);
    ShopAccountBindingResult unbindSettlementAccount(UUID accountUuid);
    /** Whether this shop's menu is configured by the player ({@link com.y271727uy.shopcore.api.menu.PlayerConfiguredMenu}). */
    default boolean playerConfiguredMenu() { return false; }
    /** The recorded menu items, one per record slot (empty stacks for empty slots). Copies. */
    default List<ItemStack> recordedMenu() { return List.of(); }
    /** Replaces the recorded menu items and rebuilds the effective menu. Server side. */
    default void setRecordedMenu(List<ItemStack> items) {
        throw new UnsupportedOperationException("This shop's menu is not player-configured");
    }
    /** Whether the effective menu has at least one orderable item. */
    default boolean hasValidMenu() { return true; }
    /** Whether the current game time is within the shop's {@link OpeningHours}. */
    default boolean withinOpeningHours() { return true; }
    void load(CompoundTag tag);
    void save(CompoundTag tag);
    CompoundTag updateTag();
    void handleUpdateTag(CompoundTag tag);
}
