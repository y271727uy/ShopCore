package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopClosedEvent;

/** A shop stopped doing business; {@code reason} is PLAYER, AUTOMATIC or REMOVED. Register with {@code events.register<mods.shopcore.event.ShopClosedEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopClosedEvent.class, zenCodeName = "mods.shopcore.event.ShopClosedEvent")
public final class ExpandShopClosedEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopClosedEvent> BUS = IEventBus.direct(ShopClosedEvent.class, ForgeEventBusWire.of());

    private ExpandShopClosedEvent() {
    }

    @ZenCodeType.Getter("reason")
    public static String getReason(ShopClosedEvent internal) {
        return internal.reason().name();
    }
}
