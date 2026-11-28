package com.y271727uy.shopcore.integration.jei.sdmshop;

import com.y271727uy.shopcore.api.component.economic.CurrencyDenomination;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;

public final class SdmShopCurrencyItems {
    private SdmShopCurrencyItems() {
    }

    public static ItemStack copperCoin() {
        ResourceLocation location = CurrencyDenomination.COPPER_GT_CREDIT.itemId();
        return ForgeRegistries.ITEMS.containsKey(location)
                ? new ItemStack(ForgeRegistries.ITEMS.getValue(location)) : ItemStack.EMPTY;
    }

    public static String copperCoinLabel() {
        ItemStack stack = copperCoin();
        return stack.isEmpty() ? CurrencyDenomination.COPPER_GT_CREDIT.itemId().toString() : stack.getDescriptionId();
    }

    public static ItemStack resolve(String itemId) {
        if (itemId == null || itemId.isBlank()) {
            return copperCoin();
        }

        ResourceLocation location = ResourceLocation.tryParse(itemId);
        if (location == null || !ForgeRegistries.ITEMS.containsKey(location)) {
            return copperCoin();
        }
        return new ItemStack(ForgeRegistries.ITEMS.getValue(location));
    }
}




