package com.y271727uy.shopcore.all;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.component.economic.CurrencyDenomination;
import com.y271727uy.shopcore.integration.list.ListCurrencyCompat;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * ShopCore's own currency items, registered only when List does not provide them
 * ({@link ListCurrencyCompat#providesCurrency()}). Paths match List's items exactly.
 */
public final class ModCurrencyItem {
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, ShopcoreMod.MODID);
    private static final List<RegistryObject<Item>> ENTRIES = new ArrayList<>();

    private ModCurrencyItem() {
    }

    /** Call from the mod constructor. */
    public static void register(IEventBus modBus) {
        if (ListCurrencyCompat.providesCurrency()) {
            return;
        }
        // Lowest value first, which also reads naturally in the creative tab.
        List<CurrencyDenomination> ascending = new ArrayList<>(CurrencyDenomination.descendingValues());
        Collections.reverse(ascending);
        for (CurrencyDenomination denomination : ascending) {
            ENTRIES.add(ITEMS.register(denomination.itemPath(), () -> new Item(new Item.Properties())));
        }
        ITEMS.register(modBus);
    }

    /** Adds the registered currency items, if any, to a creative tab. */
    static void acceptAll(CreativeModeTab.Output output) {
        for (RegistryObject<Item> entry : ENTRIES) {
            output.accept(entry.get());
        }
    }
}
