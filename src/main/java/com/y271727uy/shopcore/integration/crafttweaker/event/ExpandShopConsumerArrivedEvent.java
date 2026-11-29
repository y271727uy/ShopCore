package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopConsumerArrivedEvent;
import net.minecraft.world.entity.Entity;

/** A consumer reached a shop. Register with {@code events.register<mods.shopcore.event.ShopConsumerArrivedEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopConsumerArrivedEvent.class, zenCodeName = "mods.shopcore.event.ShopConsumerArrivedEvent")
public final class ExpandShopConsumerArrivedEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopConsumerArrivedEvent> BUS = IEventBus.direct(ShopConsumerArrivedEvent.class, ForgeEventBusWire.of());

    private ExpandShopConsumerArrivedEvent() {
    }

    @ZenCodeType.Getter("consumer")
    public static Entity getConsumer(ShopConsumerArrivedEvent internal) {
        return internal.consumer();
    }
}
