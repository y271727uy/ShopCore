package com.y271727uy.shopcore.graph.compile;

import com.y271727uy.shopcore.graph.data.shop.BlockSound;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.EasyNpcConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;
import com.y271727uy.shopcore.graph.data.shop.RuleDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Checks a {@link ShopDoc} before it is written to a script. Errors would produce a script that fails or a shop
 * that cannot work; warnings are allowed but probably unintended.
 */
public final class ShopDocValidator {
    private ShopDocValidator() {
    }

    /**
     * @param itemExists whether an item id names a registered item; {@code null} skips that check (no game)
     */
    public static List<DocProblem> validate(ShopDoc shop, @Nullable Predicate<ResourceLocation> itemExists) {
        List<DocProblem> problems = new ArrayList<>();
        if (shop.id.isBlank()) {
            problems.add(DocProblem.error("id", "id_missing"));
        } else if (!validId(shop.id)) {
            problems.add(DocProblem.error("id", "id_invalid", shop.id));
        }
        if (!shop.block.texture.isBlank() && !validId(shop.block.texture)) {
            problems.add(DocProblem.error("block.texture", "texture_invalid", shop.block.texture));
        }
        if (BlockSound.byId(shop.block.sound) == null) {
            problems.add(DocProblem.error("block.sound", "sound_unknown", shop.block.sound));
        }

        validateMenu(shop, itemExists, problems);
        validateConsumers(shop.consumers.get(), problems);
        validateQueue(shop.queue.get(), problems);

        if (shop.minimumListings < 0) {
            problems.add(DocProblem.error("minimumListings", "count_negative"));
        } else if (!shop.menu.isEmpty() && shop.minimumListings > shop.menu.size()) {
            problems.add(DocProblem.warning("minimumListings", "min_listings_unreachable",
                    shop.minimumListings, shop.menu.size()));
        }
        for (int i = 0; i < shop.rules.size(); i++) {
            validateRule("rules[" + i + "]", shop.rules.get(i), problems);
        }
        return problems;
    }

    public static boolean hasErrors(List<DocProblem> problems) {
        return problems.stream().anyMatch(DocProblem::isError);
    }

    private static void validateMenu(ShopDoc shop, @Nullable Predicate<ResourceLocation> itemExists,
            List<DocProblem> problems) {
        if (shop.menu.isEmpty()) {
            problems.add(DocProblem.error("menu", "menu_empty"));
            return;
        }
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < shop.menu.size(); i++) {
            String path = "menu[" + i + "]";
            PricedItemDoc item = shop.menu.get(i);
            if (item.item.isBlank()) {
                problems.add(DocProblem.error(path, "item_missing"));
                continue;
            }
            boolean tag = item.item.startsWith("#");
            String id = tag ? item.item.substring(1) : item.item;
            if (!validId(id)) {
                problems.add(DocProblem.error(path, "item_invalid", item.item));
                continue;
            }
            if (!tag && itemExists != null && !itemExists.test(ResourceLocation.tryParse(id))) {
                problems.add(DocProblem.error(path, "item_unknown", item.item));
            }
            if (item.basic < 0 || item.add < 0 || item.reputation < 0) {
                problems.add(DocProblem.error(path, "price_negative", item.item));
            }
            if (!seen.add(item.item)) {
                problems.add(DocProblem.warning(path, "item_duplicate", item.item));
            }
        }
    }

    private static void validateConsumers(@Nullable ConsumerDoc consumers, List<DocProblem> problems) {
        if (consumers == null) {
            problems.add(DocProblem.error("consumers", "consumers_missing"));
        } else if (consumers instanceof EasyNpcConsumerDoc npc && npc.types.isEmpty()) {
            problems.add(DocProblem.error("consumers", "easy_npc_no_type"));
        }
    }

    private static void validateQueue(@Nullable QueueDoc queue, List<DocProblem> problems) {
        if (queue == null) {
            problems.add(DocProblem.error("queue", "queue_missing"));
        } else if (queue instanceof LinearQueueDoc linear) {
            if (linear.serviceSlots < 1) problems.add(DocProblem.error("queue", "service_slots_invalid"));
            if (!(linear.queueSpacing > 0) || !(linear.moveSpeed > 0)) {
                problems.add(DocProblem.error("queue", "queue_values_invalid"));
            }
        } else if (queue instanceof CounterQueueDoc counter && counter.length < 0) {
            problems.add(DocProblem.error("queue", "count_negative"));
        }
    }

    private static void validateRule(String path, RuleDoc rule, List<DocProblem> problems) {
        if (rule.count < 0) problems.add(DocProblem.error(path, "count_negative"));
        if (rule instanceof MinWithoutTagRuleDoc without) {
            if (without.tag.isBlank()) problems.add(DocProblem.error(path, "tag_missing"));
            else if (!validId(without.tag)) problems.add(DocProblem.error(path, "tag_invalid", without.tag));
        }
    }

    private static boolean validId(String id) {
        return id.indexOf(':') > 0 && ResourceLocation.isValidResourceLocation(id);
    }
}
