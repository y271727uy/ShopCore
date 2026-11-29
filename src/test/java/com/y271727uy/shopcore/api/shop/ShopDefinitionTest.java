package com.y271727uy.shopcore.api.shop;

import com.y271727uy.shopcore.api.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.consumer.QueueConsumers;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.consumer.queue.LinearQueue;
import com.y271727uy.shopcore.api.menu.MenuListing;
import com.y271727uy.shopcore.api.menu.MenuSource;
import com.y271727uy.shopcore.api.order.generation.OrderSettings;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopDefinitionTest {
    private static ShopDefinition definition() {
        return new ShopDefinition(ResourceLocation.fromNamespaceAndPath("example", "fruit_stall"),
                MenuSource.fixed(new MenuListing("minecraft:apple", 4, 4)),
                new QueueConsumers(ConsumerSources.villager(), LinearQueue.standard(), 40L,
                        Component.literal("..."), "ShopConsumers"),
                new OrderSettings(20L, 1200L), 100L, 1, ShopDefinition.DEFAULT_DELIVERY_MESSAGES);
    }

    @Test
    void displayNameComesFromTheIdTranslation() {
        ShopDefinition shop = definition();
        assertEquals("shop.example.fruit_stall", shop.displayNameKey());
        ShopDefinition nested = new ShopDefinition(ResourceLocation.fromNamespaceAndPath("example", "food/stall"),
                shop.menu(), shop.consumers(), shop.orders(), 100L, 1, ShopDefinition.DEFAULT_DELIVERY_MESSAGES);
        assertEquals("shop.example.food.stall", nested.displayNameKey());
    }

    @Test
    void shortConstructorsKeepTheirDefaults() {
        ShopDefinition shop = definition();
        assertEquals(OpeningHours.ALL_DAY, shop.openingHours());
        assertFalse(shop.debugDeliveryMessages(), "debug delivery messages are off by default");
        assertTrue(shop.openingRules().isEmpty());
    }

    @Test
    void openingRulesAppendAndReplace() {
        OpeningRule nonSauce = OpeningRule.minNonSauceListings(1);
        OpeningRule three = OpeningRule.minListings(3);
        ShopDefinition shop = definition().withOpeningRule(nonSauce).withOpeningRule(three);
        assertEquals(List.of(nonSauce, three), shop.openingRules());
        assertEquals(List.of(three), shop.withOpeningRules(three).openingRules());
        assertThrows(UnsupportedOperationException.class, () -> shop.openingRules().add(nonSauce));
    }

    @Test
    void withMethodsChangeOnlyTheirSetting() {
        ShopDefinition shop = definition().withOpeningRule(OpeningRule.minListings(2));
        ShopDefinition night = shop.withOpeningHours(OpeningHours.NIGHT);
        assertEquals(OpeningHours.NIGHT, night.openingHours());
        assertEquals(shop.openingRules(), night.openingRules());
        assertEquals(5, shop.withMinimumListings(5).minimumListings());
        assertTrue(shop.withDebugDeliveryMessages().debugDeliveryMessages());
        assertFalse(shop.withDebugDeliveryMessages().withoutDebugDeliveryMessages().debugDeliveryMessages());
        CounterQueue counter = CounterQueue.standard();
        assertSame(counter, shop.withQueue(counter).consumers().queue());
        assertEquals(shop.openingRules(), shop.withQueue(counter).openingRules());
    }

    @Test
    void rejectsInvalidSettings() {
        assertThrows(IllegalArgumentException.class, () -> definition().withMinimumListings(-1));
        assertThrows(IllegalArgumentException.class, () -> definition().withDeliveryMessages("  "));
        assertThrows(NullPointerException.class, () -> definition().withOpeningRule(null));
    }
}
