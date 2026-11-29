package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopConsumerDepartingEvent;
import net.minecraft.world.entity.Entity;

/** A consumer started leaving. Register with {@code events.register<mods.shopcore.event.ShopConsumerDepartingEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopConsumerDepartingEvent.class, zenCodeName = "mods.shopcore.event.ShopConsumerDepartingEvent")
public final class ExpandShopConsumerDepartingEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopConsumerDepartingEvent> BUS = IEventBus.direct(ShopConsumerDepartingEvent.class, ForgeEventBusWire.of());

    private ExpandShopConsumerDepartingEvent() {
    }

    @ZenCodeType.Getter("consumer")
    public static Entity getConsumer(ShopConsumerDepartingEvent internal) {
        return internal.consumer();
    }
}
