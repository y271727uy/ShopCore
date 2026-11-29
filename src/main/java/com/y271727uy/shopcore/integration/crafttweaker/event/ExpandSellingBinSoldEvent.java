package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.blamejared.crafttweaker.api.event.ZenEvent;
import com.blamejared.crafttweaker.api.event.bus.ForgeEventBusWire;
import com.blamejared.crafttweaker.api.event.bus.IEventBus;
import com.y271727uy.shopcore.api.gameplay.sellingbin.event.SellingBinSoldEvent;
import com.blamejared.crafttweaker.api.item.IItemStack;
import com.y271727uy.shopcore.api.economic.tax.TaxQuote;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

/** A selling bin sold one slot's goods. Register with {@code events.register<mods.shopcore.event.SellingBinSoldEvent>(event => { ... });} */
@ZenRegister
@ZenEvent
@NativeTypeRegistration(value = SellingBinSoldEvent.class, zenCodeName = "mods.shopcore.event.SellingBinSoldEvent")
public final class ExpandSellingBinSoldEvent {
    @ZenEvent.Bus
    public static final IEventBus<SellingBinSoldEvent> BUS = IEventBus.direct(SellingBinSoldEvent.class, ForgeEventBusWire.of());

    private ExpandSellingBinSoldEvent() {
    }

    @ZenCodeType.Getter("level")
    public static ServerLevel getLevel(SellingBinSoldEvent internal) {
        return internal.level();
    }

    @ZenCodeType.Getter("pos")
    public static BlockPos getPos(SellingBinSoldEvent internal) {
        return internal.pos();
    }

    @ZenCodeType.Getter("recipeId")
    public static ResourceLocation getRecipeId(SellingBinSoldEvent internal) {
        return internal.recipeId();
    }

    /** The goods consumed, with the consumed count. */
    @ZenCodeType.Getter("sold")
    public static IItemStack getSold(SellingBinSoldEvent internal) {
        return IItemStack.of(internal.sold());
    }

    @ZenCodeType.Getter("batches")
    public static int getBatches(SellingBinSoldEvent internal) {
        return internal.batches();
    }

    /** The currency produced, before tax. */
    @ZenCodeType.Getter("output")
    public static IItemStack getOutput(SellingBinSoldEvent internal) {
        return IItemStack.of(internal.output());
    }

    /** Whether the revenue went to a bound account (otherwise the output went into the bin, untaxed). */
    @ZenCodeType.Getter("bound")
    public static boolean isBound(SellingBinSoldEvent internal) {
        return internal.boundAccount().isPresent();
    }

    /** The bound account's UUID, or null. */
    @ZenCodeType.Getter("boundAccount")
    @ZenCodeType.Nullable
    public static String getBoundAccount(SellingBinSoldEvent internal) {
        return internal.boundAccount().map(Object::toString).orElse(null);
    }

    /** Revenue before tax; 0 when unbound. */
    @ZenCodeType.Getter("grossAmount")
    public static long getGrossAmount(SellingBinSoldEvent internal) {
        return internal.tax().map(TaxQuote::grossAmount).orElse(0L);
    }

    /** Tax withheld; 0 when unbound or below the first threshold. */
    @ZenCodeType.Getter("taxAmount")
    public static long getTaxAmount(SellingBinSoldEvent internal) {
        return internal.tax().map(TaxQuote::taxAmount).orElse(0L);
    }

    /** What reached the account; 0 when unbound. */
    @ZenCodeType.Getter("netAmount")
    public static long getNetAmount(SellingBinSoldEvent internal) {
        return internal.tax().map(TaxQuote::netAmount).orElse(0L);
    }
}
