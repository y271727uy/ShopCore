package com.y271727uy.shopcore.graph.importer;

import com.y271727uy.shopcore.api.consumer.ConsumerSource;
import com.y271727uy.shopcore.api.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.consumer.queue.LinearQueue;
import com.y271727uy.shopcore.api.factory.ShopPresets;
import com.y271727uy.shopcore.api.menu.AcceptedItems;
import com.y271727uy.shopcore.api.menu.MenuSource;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.EasyNpcConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinNonSauceRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.data.shop.VillagerConsumerDoc;
import com.y271727uy.shopcore.graph.emit.KubeJsShopEmitter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopDefinitionReaderTest {
    private static final ShopDefinitionReader.BlockFacts BLOCK =
            new ShopDefinitionReader.BlockFacts("Fruit Stall", "minecraft:block/barrel_side", 2.5F, "stone");

    private static ResourceLocation id(String id) {
        return ResourceLocation.tryParse(id);
    }

    private static List<String> keys(ShopDefinitionReader.Result result) {
        return result.notes().stream().map(ShopDefinitionReader.Note::key).toList();
    }

    @Test
    void presetShopIsReadCompletely() {
        ShopDefinition definition = ShopPresets.linearQueue(id("kubejs:fruit_stall"), AcceptedItems.priced()
                        .add("minecraft:apple", 4, 0, 1)
                        .add("#forge:fruits", 3)
                        .add("minecraft:melon_slice", 2)
                        .build())
                .withOpeningHours(OpeningHours.DAY)
                .withMinimumListings(2);
        ShopDefinitionReader.Result result = ShopDefinitionReader.read(definition, BLOCK);
        ShopDoc shop = result.shop();

        assertEquals(List.of(), keys(result));
        assertEquals("kubejs:fruit_stall", shop.id);
        assertEquals(List.of("minecraft:apple", "#forge:fruits", "minecraft:melon_slice"),
                shop.menu.stream().map(item -> item.item).toList(), "menu keeps the script order");
        assertEquals(1, shop.menu.get(0).reputation);
        assertEquals(3, shop.menu.get(1).basic);
        assertInstanceOf(VillagerConsumerDoc.class, shop.consumers.get());
        assertInstanceOf(LinearQueueDoc.class, shop.queue.get());
        assertEquals(OpeningHours.DAY, shop.hours);
        assertEquals(2, shop.minimumListings);
        assertEquals("Fruit Stall", shop.block.displayName);
        assertEquals("stone", shop.block.sound);
        assertEquals(2.5F, shop.block.hardness);
    }

    @Test
    void readShopWritesTheSameScriptCalls() {
        ShopDefinition definition = ShopPresets.linearQueue(id("kubejs:fruit_stall"), AcceptedItems.priced()
                .add("minecraft:apple", 4, 0, 1)
                .add("minecraft:sweet_berries", 3)
                .build()).withOpeningHours(OpeningHours.DAY);
        String script = KubeJsShopEmitter.emit(ShopDefinitionReader.read(definition, BLOCK).shop(), "test");
        assertTrue(script.contains("ShopPresets.linearQueue('kubejs:fruit_stall',"), script);
        assertTrue(script.contains(".add('minecraft:apple', 4, 0, 1)"), script);
        assertTrue(script.contains(".add('minecraft:sweet_berries', 3)"), script);
        assertTrue(script.contains(".withOpeningHours(OpeningHours.DAY)"), script);
        assertTrue(!script.contains(".withQueue("), "standard queue left out: " + script);
    }

    @Test
    void presetsQueuesAndRulesAreRecognized() {
        ShopDefinition definition = ShopPresets.counterQueue(id("kubejs:bar"),
                        AcceptedItems.priced().add("minecraft:potion", 5).build())
                .withConsumerSource(ConsumerSources.easyNpc(EasyNpcConsumer.HUMANOID, EasyNpcConsumer.ZOMBIE_VILLAGER))
                .withQueue(CounterQueue.straight(5))
                .withOpeningRule(OpeningRule.minListingsWithout(2, id("forge:drinks")))
                .withOpeningRule(OpeningRule.minNonSauceListings(1));
        ShopDefinitionReader.Result result = ShopDefinitionReader.read(definition, BLOCK);
        ShopDoc shop = result.shop();

        assertEquals(List.of(), keys(result));
        EasyNpcConsumerDoc npc = assertInstanceOf(EasyNpcConsumerDoc.class, shop.consumers.get());
        assertEquals(List.of(EasyNpcConsumer.HUMANOID, EasyNpcConsumer.ZOMBIE_VILLAGER), npc.types);
        assertEquals(5, assertInstanceOf(CounterQueueDoc.class, shop.queue.get()).length);
        MinWithoutTagRuleDoc without = assertInstanceOf(MinWithoutTagRuleDoc.class, shop.rules.get(0));
        assertEquals("forge:drinks", without.tag);
        assertEquals(2, without.count);
        assertInstanceOf(MinNonSauceRuleDoc.class, shop.rules.get(1));
    }

    @Test
    void linearQueueValuesAreKept() {
        ShopDefinition definition = ShopPresets.linearQueue(id("kubejs:line"),
                        AcceptedItems.priced().add("minecraft:bread", 2).build())
                .withQueue(LinearQueue.standard().withServiceSlots(2).withSpawnX(12));
        LinearQueueDoc queue = assertInstanceOf(LinearQueueDoc.class,
                ShopDefinitionReader.read(definition, BLOCK).shop().queue.get());
        assertEquals(2, queue.serviceSlots);
        assertEquals(12, queue.spawnX);
    }

    @Test
    void whatTheGraphCannotHoldIsReported() {
        ConsumerSource custom = new ConsumerSource() {
            @Override
            public boolean accepts(Entity entity) {
                return false;
            }

            @Override
            public Optional<Mob> create(ServerLevel level) {
                return Optional.empty();
            }
        };
        ShopDefinition definition = ShopPresets.counterQueue(id("kubejs:odd"), MenuSource.fixed())
                .withConsumerSource(custom)
                .withQueue(CounterQueue.straight(2).withMoveSpeed(2))
                .withOpeningRule(OpeningRule.minListingsMatching(1, stack -> true))
                .withDeliveryMessages("message.test.delivery");
        ShopDefinitionReader.Result result = ShopDefinitionReader.read(definition, null);

        assertEquals(List.of(
                "shopcore.graph.import.block_unknown",
                "shopcore.graph.import.menu_fixed",
                "shopcore.graph.import.consumers_custom",
                "shopcore.graph.import.counter_custom",
                "shopcore.graph.import.rule_custom",
                "shopcore.graph.import.advanced_settings"), keys(result));
        assertTrue(result.shop().menu.isEmpty());
        assertTrue(result.shop().rules.isEmpty());
        assertEquals(List.of("deliveryMessages"), result.notes().get(5).args());
    }

    @Test
    void unpricedAndOpenMenus() {
        ShopDefinition unpriced = ShopPresets.linearQueue(id("kubejs:unpriced"), AcceptedItems.of("test:unpriced"));
        ShopDefinitionReader.Result result = ShopDefinitionReader.read(unpriced,
                new ShopDefinitionReader.BlockFacts("", "", 2, "wood"));
        assertEquals(List.of("shopcore.graph.import.texture_unknown", "shopcore.graph.import.price_unknown"),
                keys(result));
        assertEquals(0, result.shop().menu.get(0).basic);

        ShopDefinition any = ShopPresets.linearQueue(id("kubejs:any"), AcceptedItems.any());
        assertEquals(List.of("shopcore.graph.import.menu_any"), keys(ShopDefinitionReader.read(any, BLOCK)));
    }
}
