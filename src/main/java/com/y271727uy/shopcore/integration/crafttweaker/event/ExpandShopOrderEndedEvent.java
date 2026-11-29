package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOrderEndedEvent;
import com.blamejared.crafttweaker.api.item.IItemStack;

/** An active order ended (completed, expired or cancelled). Register with {@code events.register<mods.shopcore.event.ShopOrderEndedEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopOrderEndedEvent.class, zenCodeName = "mods.shopcore.event.ShopOrderEndedEvent")
public final class ExpandShopOrderEndedEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopOrderEndedEvent> BUS = IEventBus.direct(ShopOrderEndedEvent.class, ForgeEventBusWire.of());

    private ExpandShopOrderEndedEvent() {
    }

    @ZenCodeType.Getter("orderId")
    public static String getOrderId(ShopOrderEndedEvent internal) {
        return internal.order().orderId().toString();
    }

    /** PENDING for a new order; COMPLETED, EXPIRED or CANCELLED for an ended one. */
    @ZenCodeType.Getter("status")
    public static String getStatus(ShopOrderEndedEvent internal) {
        return internal.order().status().name();
    }

    /** The requested items, each with its requested count. */
    @ZenCodeType.Getter("items")
    public static IItemStack[] getItems(ShopOrderEndedEvent internal) {
        return internal.order().lines().stream()
                .map(line -> IItemStack.of(line.requestedItem().copyWithCount(line.requestedCount())))
                .toArray(IItemStack[]::new);
    }

    @ZenCodeType.Getter("createdTime")
    public static long getCreatedTime(ShopOrderEndedEvent internal) {
        return internal.order().createdGameTime();
    }

    @ZenCodeType.Getter("expiresTime")
    public static long getExpiresTime(ShopOrderEndedEvent internal) {
        return internal.order().expiresGameTime();
    }
}
