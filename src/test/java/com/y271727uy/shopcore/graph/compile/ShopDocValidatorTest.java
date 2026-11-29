package com.y271727uy.shopcore.graph.compile;

import com.y271727uy.shopcore.graph.data.shop.EasyNpcConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopDocValidatorTest {
    private static ShopDoc valid() {
        ShopDoc shop = new ShopDoc();
        shop.id = "kubejs:fruit_stall";
        shop.menu.add(new PricedItemDoc("minecraft:apple", 4, 0, 1));
        return shop;
    }

    private static List<String> names(ShopDoc shop) {
        return ShopDocValidator.validate(shop, null).stream()
                .map(problem -> problem.path() + " " + problem.key().substring(DocProblem.KEY_PREFIX.length()))
                .toList();
    }

    @Test
    void validShopHasNoProblems() {
        assertEquals(List.of(), names(valid()));
    }

    @Test
    void idMustBeANamespacedResourceLocation() {
        ShopDoc shop = valid();
        shop.id = "";
        assertEquals(List.of("id id_missing"), names(shop));
        shop.id = "fruit_stall";
        assertEquals(List.of("id id_invalid"), names(shop));
        shop.id = "kubejs:Fruit Stall";
        assertEquals(List.of("id id_invalid"), names(shop));
    }

    @Test
    void menuProblemsPointAtTheEntry() {
        ShopDoc shop = valid();
        shop.menu.add(new PricedItemDoc("", 1, 0, 0));
        shop.menu.add(new PricedItemDoc("#not a tag", 1, 0, 0));
        shop.menu.add(new PricedItemDoc("minecraft:apple", 1, 0, 0));
        assertEquals(List.of("menu[1] item_missing", "menu[2] item_invalid", "menu[3] item_duplicate"), names(shop));
        assertTrue(ShopDocValidator.validate(shop, null).stream()
                .filter(problem -> problem.path().equals("menu[3]")).noneMatch(DocProblem::isError), "duplicates warn");
    }

    @Test
    void unknownItemsNeedTheRegistryCheck() {
        ShopDoc shop = valid();
        shop.menu.add(new PricedItemDoc("example:missing", 1, 0, 0));
        shop.menu.add(new PricedItemDoc("#example:any_tag", 1, 0, 0));
        assertEquals(List.of("menu[1] item_unknown"), ShopDocValidator.validate(shop,
                id -> id.getPath().equals("apple")).stream()
                .map(problem -> problem.path() + " " + problem.key().substring(DocProblem.KEY_PREFIX.length())).toList());
    }

    @Test
    void emptyMenuMissingWiresAndBadValues() {
        ShopDoc shop = valid();
        shop.menu.clear();
        shop.consumers.set(null);
        shop.queue.set(null);
        assertEquals(List.of("menu menu_empty", "consumers consumers_missing", "queue queue_missing"), names(shop));

        shop = valid();
        EasyNpcConsumerDoc npc = new EasyNpcConsumerDoc();
        npc.types.clear();
        shop.consumers.set(npc);
        LinearQueueDoc linear = new LinearQueueDoc();
        linear.serviceSlots = 0;
        linear.moveSpeed = 0;
        shop.queue.set(linear);
        assertEquals(List.of("consumers easy_npc_no_type", "queue service_slots_invalid", "queue queue_values_invalid"),
                names(shop));
    }

    @Test
    void rulesAndOpeningSettings() {
        ShopDoc shop = valid();
        shop.minimumListings = 3;
        MinWithoutTagRuleDoc noTag = new MinWithoutTagRuleDoc();
        shop.rules.add(noTag);
        MinWithoutTagRuleDoc badTag = new MinWithoutTagRuleDoc();
        badTag.tag = "drinks";
        badTag.count = -1;
        shop.rules.add(badTag);
        assertEquals(List.of("minimumListings min_listings_unreachable", "rules[0] tag_missing",
                "rules[1] count_negative", "rules[1] tag_invalid"), names(shop));
    }

    @Test
    void blockSettings() {
        ShopDoc shop = valid();
        shop.block.texture = "barrel side";
        shop.block.sound = "squeaky";
        assertEquals(List.of("block.texture texture_invalid", "block.sound sound_unknown"), names(shop));
        assertTrue(ShopDocValidator.hasErrors(ShopDocValidator.validate(shop, null)));
        assertFalse(ShopDocValidator.hasErrors(ShopDocValidator.validate(valid(), null)));
    }
}
