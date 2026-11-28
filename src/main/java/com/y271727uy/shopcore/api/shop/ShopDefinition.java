package com.y271727uy.shopcore.api.shop;

import com.y271727uy.shopcore.api.consumer.queue.ConsumerQueue;
import com.y271727uy.shopcore.api.consumer.ConsumerSource;
import com.y271727uy.shopcore.api.consumer.QueueConsumers;
import com.y271727uy.shopcore.api.menu.MenuSource;
import com.y271727uy.shopcore.api.order.generation.OrderSettings;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.Objects;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;

/**
 * Shareable assembly settings. Mutable runtime state is created separately for each host.
 *
 * @param openingHours          when the shop does business; see {@link OpeningHours}
 * @param debugDeliveryMessages whether each delivery posts a debug line (order id, status, line progress) to chat,
 *                              built from {@code deliveryMessagePrefix}; turn off for finished shops
 */
public record ShopDefinition(ResourceLocation id, MenuSource menu, QueueConsumers consumers,
                             OrderSettings orders, long runtimeIntervalTicks, int minimumListings,
                             String deliveryMessagePrefix, OpeningHours openingHours,
                             boolean debugDeliveryMessages) {
    /** Translation key prefix of ShopCore's shared delivery messages ({@code <prefix>.completed}, ...). */
    public static final String DEFAULT_DELIVERY_MESSAGES = "message.shopcore.shop.delivery";

    /** Open whenever the player requests it ({@link OpeningHours#ALL_DAY}), with debug delivery messages. */
    public ShopDefinition(ResourceLocation id, MenuSource menu, QueueConsumers consumers,
                          OrderSettings orders, long runtimeIntervalTicks, int minimumListings,
                          String deliveryMessagePrefix) {
        this(id, menu, consumers, orders, runtimeIntervalTicks, minimumListings, deliveryMessagePrefix,
                OpeningHours.ALL_DAY, true);
    }

    public ShopDefinition {
        Objects.requireNonNull(openingHours, "openingHours");
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(menu, "menu");
        Objects.requireNonNull(consumers, "consumers");
        Objects.requireNonNull(orders, "orders");
        if (runtimeIntervalTicks < 1) throw new IllegalArgumentException("runtimeIntervalTicks must be positive");
        if (minimumListings < 0) throw new IllegalArgumentException("minimumListings cannot be negative");
        deliveryMessagePrefix = Objects.requireNonNull(deliveryMessagePrefix, "deliveryMessagePrefix").trim();
        if (deliveryMessagePrefix.isEmpty()) throw new IllegalArgumentException("deliveryMessagePrefix cannot be blank");
    }

    /**
     * The shop's player-facing name, translated from {@code shop.<namespace>.<path>} of its id (for
     * {@code shopcore:monster_canteen}: {@code shop.shopcore.monster_canteen}). Used by the daily report title.
     */
    public Component displayName() {
        return Component.translatable("shop." + id.getNamespace() + "." + id.getPath().replace('/', '.'));
    }

    /** This definition with other consumers (where they come from). */
    public ShopDefinition withConsumerSource(ConsumerSource source) {
        return new ShopDefinition(id, menu, consumers.withSource(source), orders, runtimeIntervalTicks, minimumListings,
                deliveryMessagePrefix, openingHours, debugDeliveryMessages);
    }

    /** This definition with another queue (pathing mode or geometry). */
    public ShopDefinition withQueue(ConsumerQueue queue) {
        return new ShopDefinition(id, menu, consumers.withQueue(queue), orders, runtimeIntervalTicks, minimumListings,
                deliveryMessagePrefix, openingHours, debugDeliveryMessages);
    }

    /**
     * This definition saving its consumer roster under another block entity key. Changing the key of a shop that
     * is already in worlds orphans its current consumers once (they leave and new ones arrive).
     */
    public ShopDefinition withConsumerStorageKey(String storageKey) {
        return new ShopDefinition(id, menu, consumers.withStorageKey(storageKey), orders, runtimeIntervalTicks,
                minimumListings, deliveryMessagePrefix, openingHours, debugDeliveryMessages);
    }

    /** This definition with its own delivery messages ({@code <prefix>.completed}, ...) instead of the shared ones. */
    public ShopDefinition withDeliveryMessages(String deliveryMessagePrefix) {
        return new ShopDefinition(id, menu, consumers, orders, runtimeIntervalTicks, minimumListings,
                deliveryMessagePrefix, openingHours, debugDeliveryMessages);
    }

    /** This definition with other opening hours. */
    public ShopDefinition withOpeningHours(OpeningHours openingHours) {
        return new ShopDefinition(id, menu, consumers, orders, runtimeIntervalTicks, minimumListings,
                deliveryMessagePrefix, openingHours, debugDeliveryMessages);
    }

    /** This definition without the debug chat line on each delivery. */
    public ShopDefinition withoutDebugDeliveryMessages() {
        return new ShopDefinition(id, menu, consumers, orders, runtimeIntervalTicks, minimumListings,
                deliveryMessagePrefix, openingHours, false);
    }
}
