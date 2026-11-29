package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopReputationChangedEvent;

/** A shop's reputation changed. Register with {@code events.register<mods.shopcore.event.ShopReputationChangedEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopReputationChangedEvent.class, zenCodeName = "mods.shopcore.event.ShopReputationChangedEvent")
public final class ExpandShopReputationChangedEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopReputationChangedEvent> BUS = IEventBus.direct(ShopReputationChangedEvent.class, ForgeEventBusWire.of());

    private ExpandShopReputationChangedEvent() {
    }

    @ZenCodeType.Getter("before")
    public static double getBefore(ShopReputationChangedEvent internal) {
        return internal.before();
    }

    @ZenCodeType.Getter("after")
    public static double getAfter(ShopReputationChangedEvent internal) {
        return internal.after();
    }

    @ZenCodeType.Getter("change")
    public static double getChange(ShopReputationChangedEvent internal) {
        return internal.change();
    }
}
