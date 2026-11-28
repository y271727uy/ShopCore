package com.y271727uy.shopcore.core.economic.currency;

import com.y271727uy.shopcore.api.component.economic.CurrencyDenomination;
import com.y271727uy.shopcore.api.component.economic.CurrencyStackFactory;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.util.Objects;

/**
 * Default mapping from logical currency denominations to the active currency items
 * ({@code list:*} with List installed, otherwise ShopCore's own {@code shopcore:*}).
 */
public final class DefaultCurrencyStackFactory implements CurrencyStackFactory {
    public static final DefaultCurrencyStackFactory INSTANCE = new DefaultCurrencyStackFactory();

    private static final Logger LOGGER = LogUtils.getLogger();

    private DefaultCurrencyStackFactory() {
    }

    @Override
    public ItemStack createStack(CurrencyDenomination denomination, int amount) {
        Objects.requireNonNull(denomination, "denomination");
        if (amount < 1) {
            throw new IllegalArgumentException("amount must be at least 1");
        }

        ResourceLocation itemId = denomination.itemId();
        // The item registry is defaulted: getValue returns AIR, not null, for unknown ids.
        if (!ForgeRegistries.ITEMS.containsKey(itemId)) {
            LOGGER.warn("Missing currency item for denomination {} at id {}", denomination, itemId);
            return ItemStack.EMPTY;
        }

        return new ItemStack(ForgeRegistries.ITEMS.getValue(itemId), amount);
    }
}


