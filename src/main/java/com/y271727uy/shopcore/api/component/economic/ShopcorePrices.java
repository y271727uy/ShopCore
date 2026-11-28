package com.y271727uy.shopcore.api.component.economic;

import com.y271727uy.shopcore.core.economic.price.DeclaredPrices;
import com.y271727uy.shopcore.core.economic.price.Price;
import com.y271727uy.shopcore.core.economic.price.PriceRegistry;
import net.minecraft.world.item.ItemStack;

import java.util.Objects;
import java.util.Optional;

/** Price queries return API values; no internal price or registry objects escape this boundary. */
public final class ShopcorePrices {
    private ShopcorePrices() { }

    public static Optional<PriceQuote> findPrice(ItemStack stack) {
        Objects.requireNonNull(stack, "stack");
        return PriceRegistry.findPrice(stack).filter(price -> !price.isEmpty())
                .map(price -> new PriceQuote(price.basicPrice(), price.addPrice(), price.reputation()));
    }

    public static boolean hasPrice(ItemStack stack) {
        return findPrice(stack).isPresent();
    }

    /**
     * Declares the price of an item ({@code "minecraft:bread"}) or item tag ({@code "#minecraft:fishes"}) for the
     * whole mod, with no additional value or reputation. Gameplay code declares the prices of what its shops sell;
     * see {@link #declare(String, int, int, int)}.
     */
    public static void declare(String itemOrTagId, int price) {
        declare(itemOrTagId, price, 0, 0);
    }

    /**
     * Declares a price for the whole mod. Call at any time during mod loading (constructor or common setup):
     * declarations made before the economic bootstrap are applied once it runs. Each item or tag has one price:
     * among conflicting declarations the lowest total price wins, and ShopCore's own price settings take precedence.
     * Shops usually register prices together with their accepted items through
     * {@link com.y271727uy.shopcore.api.component.menu.AcceptedItems#priced()}.
     */
    public static void declare(String itemOrTagId, int basicPrice, int addPrice, int reputation) {
        DeclaredPrices.declare(itemOrTagId, Price.of(basicPrice, addPrice, reputation));
    }
}
