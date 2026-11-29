package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopDeliveredEvent;
import com.blamejared.crafttweaker.api.item.IItemStack;
import net.minecraft.server.level.ServerPlayer;

/** A player delivered goods to a consumer. Register with {@code events.register<mods.shopcore.event.ShopDeliveredEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = ShopDeliveredEvent.class, zenCodeName = "mods.shopcore.event.ShopDeliveredEvent")
public final class ExpandShopDeliveredEvent {
    @ZenEvent.Bus
    public static final IEventBus<ShopDeliveredEvent> BUS = IEventBus.direct(ShopDeliveredEvent.class, ForgeEventBusWire.of());

    private ExpandShopDeliveredEvent() {
    }

    @ZenCodeType.Getter("player")
    public static ServerPlayer getPlayer(ShopDeliveredEvent internal) {
        return internal.player();
    }

    /** The delivered stack as it was in hand before delivery. */
    @ZenCodeType.Getter("delivered")
    public static IItemStack getDelivered(ShopDeliveredEvent internal) {
        return IItemStack.of(internal.receipt().inputBefore());
    }

    /** Units the order took. */
    @ZenCodeType.Getter("count")
    public static int getCount(ShopDeliveredEvent internal) {
        return internal.receipt().deliveredCount();
    }
}
