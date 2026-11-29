package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOpenedEvent;

/** A shop started doing business. Register with {@code events.register<mods.shopcore.event.ShopOpenedEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopOpenedEvent.class, zenCodeName = "mods.shopcore.event.ShopOpenedEvent")
public final class ExpandShopOpenedEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopOpenedEvent> BUS = IEventBus.direct(ShopOpenedEvent.class, ForgeEventBusWire.of());

    private ExpandShopOpenedEvent() {
    }
}
