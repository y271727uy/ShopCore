package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOrderCreatedEvent;
import com.blamejared.crafttweaker.api.item.IItemStack;

/** A shop generated a new order. Register with {@code events.register<mods.shopcore.event.ShopOrderCreatedEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopOrderCreatedEvent.class, zenCodeName = "mods.shopcore.event.ShopOrderCreatedEvent")
public final class ExpandShopOrderCreatedEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopOrderCreatedEvent> BUS = IEventBus.direct(ShopOrderCreatedEvent.class, ForgeEventBusWire.of());

    private ExpandShopOrderCreatedEvent() {
    }

    @ZenCodeType.Getter("orderId")
    public static String getOrderId(ShopOrderCreatedEvent internal) {
        return internal.order().orderId().toString();
    }

    /** PENDING for a new order; COMPLETED, EXPIRED or CANCELLED for an ended one. */
    @ZenCodeType.Getter("status")
    public static String getStatus(ShopOrderCreatedEvent internal) {
        return internal.order().status().name();
    }

    /** The requested items, each with its requested count. */
    @ZenCodeType.Getter("items")
    public static IItemStack[] getItems(ShopOrderCreatedEvent internal) {
        return internal.order().lines().stream()
                .map(line -> IItemStack.of(line.requestedItem().copyWithCount(line.requestedCount())))
                .toArray(IItemStack[]::new);
    }

    @ZenCodeType.Getter("createdTime")
    public static long getCreatedTime(ShopOrderCreatedEvent internal) {
        return internal.order().createdGameTime();
    }

    @ZenCodeType.Getter("expiresTime")
    public static long getExpiresTime(ShopOrderCreatedEvent internal) {
        return internal.order().expiresGameTime();
    }
}
