package com.y271727uy.shopcore.integration.list;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.component.economic.CurrencyDenomination;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.MissingMappingsEvent;

/**
 * Keeps currency in saves when List is added or removed: missing currency ids from the inactive namespace
 * are remapped to the same path in the active namespace ({@code shopcore:x <-> list:x}).
 */
@Mod.EventBusSubscriber(modid = ShopcoreMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ListCurrencyMigration {
    private ListCurrencyMigration() {
    }

    @SubscribeEvent
    public static void onMissingMappings(MissingMappingsEvent event) {
        String from = ListCurrencyCompat.inactiveNamespace();
        String to = ListCurrencyCompat.activeNamespace();
        for (MissingMappingsEvent.Mapping<Item> mapping : event.getMappings(ForgeRegistries.Keys.ITEMS, from)) {
            String path = mapping.getKey().getPath();
            if (!isCurrencyPath(path)) {
                continue;
            }
            ResourceLocation targetId = ResourceLocation.fromNamespaceAndPath(to, path);
            // The item registry is defaulted: getValue returns AIR, not null, for unknown ids.
            if (ForgeRegistries.ITEMS.containsKey(targetId)) {
                mapping.remap(ForgeRegistries.ITEMS.getValue(targetId));
            }
        }
    }

    private static boolean isCurrencyPath(String path) {
        for (CurrencyDenomination denomination : CurrencyDenomination.values()) {
            if (denomination.itemPath().equals(path)) {
                return true;
            }
        }
        return false;
    }
}
