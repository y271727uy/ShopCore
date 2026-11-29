package com.y271727uy.shopcore.api.gameplay.sellingbin;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class MarketPriceBonusTest {
    private static final ResourceLocation APPLE = ResourceLocation.fromNamespaceAndPath("minecraft", "apple");

    @Test
    void totalIsTheSumOfTheLayers() {
        assertEquals(3, new MarketPriceBonus(APPLE, 2, 1, -1, 1).total());
        assertEquals(-4, new MarketPriceBonus(APPLE, -1, 0, -3, 0).total());
    }

    @Test
    void totalClampsInsteadOfOverflowing() {
        assertEquals(Integer.MAX_VALUE, new MarketPriceBonus(APPLE, Integer.MAX_VALUE, 1, 0, 0).total());
        assertEquals(Integer.MIN_VALUE, new MarketPriceBonus(APPLE, Integer.MIN_VALUE, -1, 0, 0).total());
    }

    @Test
    void itemIsRequired() {
        assertThrows(NullPointerException.class, () -> new MarketPriceBonus(null, 0, 0, 0, 0));
    }
}
