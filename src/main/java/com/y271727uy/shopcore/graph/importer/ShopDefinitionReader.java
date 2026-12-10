package com.y271727uy.shopcore.graph.importer;

import com.y271727uy.shopcore.api.consumer.ConsumerPreset;
import com.y271727uy.shopcore.api.consumer.QueueConsumers;
import com.y271727uy.shopcore.api.consumer.queue.ConsumerQueue;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.consumer.queue.LinearQueue;
import com.y271727uy.shopcore.api.economic.price.PriceQuote;
import com.y271727uy.shopcore.api.menu.AcceptedItems;
import com.y271727uy.shopcore.api.menu.PlayerConfiguredMenu;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import com.y271727uy.shopcore.core.economic.price.DeclaredPrices;
import com.y271727uy.shopcore.core.factory.linear.LinearQueueShopFactory;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.EasyNpcConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinListingsRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.MinNonSauceRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;
import com.y271727uy.shopcore.graph.data.shop.RuleDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.data.shop.TouhouMaidConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.VillagerConsumerDoc;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Reads a registered {@link ShopDefinition} back into a {@link ShopDoc}, so existing shops (Java, CraftTweaker or
 * KubeJS) can be opened in the graph editor. Whatever the doc cannot hold is reported as a {@link Note} and replaced
 * by the graph's default, never silently dropped.
 */
public final class ShopDefinitionReader {
    private ShopDefinitionReader() {
    }

    /**
     * What is known about the shop's block. The texture is usually unknown ({@code ""}): blocks do not keep it.
     *
     * @param sound a {@code BlockSound} id
     */
    public record BlockFacts(String displayName, String texture, float hardness, String sound) {
        public BlockFacts {
            Objects.requireNonNull(displayName, "displayName");
            Objects.requireNonNull(texture, "texture");
            Objects.requireNonNull(sound, "sound");
        }
    }

    /** Something that was not carried over; {@code key} is a translation key. */
    public record Note(String key, List<Object> args) {
        public Note {
            args = List.copyOf(args);
        }

        public Component message() {
            return Component.translatable(key, args.toArray());
        }
    }

    public record Result(ShopDoc shop, List<Note> notes) {
        public Result {
            notes = List.copyOf(notes);
        }
    }

    /** @param block the shop block's settings, or {@code null} when the block is not available */
    public static Result read(ShopDefinition definition, @Nullable BlockFacts block) {
        ShopDoc shop = new ShopDoc();
        List<Note> notes = new ArrayList<>();
        shop.id = definition.id().toString();
        if (block == null) {
            notes.add(note("shopcore.graph.import.block_unknown"));
        } else {
            shop.block.displayName = block.displayName();
            shop.block.texture = block.texture();
            shop.block.hardness = block.hardness();
            shop.block.sound = block.sound();
            if (block.texture().isBlank()) notes.add(note("shopcore.graph.import.texture_unknown"));
        }

        readMenu(definition, shop, notes);
        shop.consumers.set(consumers(definition.consumers(), notes));
        shop.queue.set(queue(definition.consumers().queue(), notes));
        shop.hours = definition.openingHours();
        shop.minimumListings = definition.minimumListings();
        shop.debugDeliveryMessages = definition.debugDeliveryMessages();
        for (OpeningRule rule : definition.openingRules()) {
            RuleDoc doc = rule(rule);
            if (doc == null) notes.add(note("shopcore.graph.import.rule_custom"));
            else shop.rules.add(doc);
        }

        List<String> advanced = advancedSettings(definition);
        if (!advanced.isEmpty()) notes.add(note("shopcore.graph.import.advanced_settings", String.join(", ", advanced)));
        return new Result(shop, notes);
    }

    private static void readMenu(ShopDefinition definition, ShopDoc shop, List<Note> notes) {
        if (!(definition.menu() instanceof PlayerConfiguredMenu configured)) {
            notes.add(note("shopcore.graph.import.menu_fixed"));
            return;
        }
        if (configured.maxPerOrder() != PlayerConfiguredMenu.DEFAULT_MAX_PER_ORDER) {
            notes.add(note("shopcore.graph.import.max_per_order", configured.maxPerOrder(),
                    PlayerConfiguredMenu.DEFAULT_MAX_PER_ORDER));
        }
        AcceptedItems accepted = configured.accepted();
        if (accepted.isAny()) {
            notes.add(note("shopcore.graph.import.menu_any"));
            return;
        }
        for (String entry : accepted.entries()) {
            Optional<PriceQuote> price = accepted.registeredPrice(entry).or(() -> DeclaredPrices.declared(entry)
                    .map(declared -> new PriceQuote(declared.basicPrice(), declared.addPrice(), declared.reputation())));
            if (price.isEmpty()) notes.add(note("shopcore.graph.import.price_unknown", entry));
            PriceQuote value = price.orElse(new PriceQuote(0, 0, 0));
            shop.menu.add(new PricedItemDoc(entry, value.baseValue(), value.additionalValue(), value.reputationValue()));
        }
    }

    private static ConsumerDoc consumers(QueueConsumers consumers, List<Note> notes) {
        Optional<ConsumerPreset> preset = consumers.source().preset();
        if (preset.isEmpty()) {
            notes.add(note("shopcore.graph.import.consumers_custom"));
            return new VillagerConsumerDoc();
        }
        return switch (preset.get().kind()) {
            case VILLAGER -> new VillagerConsumerDoc();
            case TOUHOU_LITTLE_MAID -> new TouhouMaidConsumerDoc();
            case EASY_NPC -> {
                EasyNpcConsumerDoc npc = new EasyNpcConsumerDoc();
                npc.types.clear();
                npc.types.addAll(preset.get().easyNpcTypes());
                yield npc;
            }
        };
    }

    private static QueueDoc queue(ConsumerQueue queue, List<Note> notes) {
        if (queue instanceof LinearQueue linear) {
            LinearQueueDoc doc = new LinearQueueDoc();
            doc.serviceSlots = linear.serviceSlots();
            doc.spawnX = linear.spawnX();
            doc.serviceStartX = linear.serviceStartX();
            doc.exitX = linear.exitX();
            doc.lineZ = linear.lineZ();
            doc.queueSpacing = linear.queueSpacing();
            doc.moveSpeed = linear.moveSpeed();
            doc.arrivalDistance = linear.arrivalDistance();
            LinearQueue standard = LinearQueue.standard();
            if (linear.serviceStartX() != standard.serviceStartX() || linear.arrivalDistance() != standard.arrivalDistance()) {
                notes.add(note("shopcore.graph.import.queue_hidden"));
            }
            return doc;
        }
        if (queue instanceof CounterQueue counter) {
            CounterQueueDoc doc = new CounterQueueDoc();
            doc.length = counter.queueSpots().size();
            if (!counter.equals(CounterQueue.straight(doc.length))) {
                notes.add(note("shopcore.graph.import.counter_custom", doc.length));
            }
            return doc;
        }
        notes.add(note("shopcore.graph.import.queue_custom"));
        return new LinearQueueDoc();
    }

    @Nullable
    private static RuleDoc rule(OpeningRule rule) {
        RuleDoc doc;
        int count;
        if (rule instanceof OpeningRule.MinListings min) {
            doc = new MinListingsRuleDoc();
            count = min.count();
        } else if (rule instanceof OpeningRule.MinNonSauceListings nonSauce) {
            doc = new MinNonSauceRuleDoc();
            count = nonSauce.count();
        } else if (rule instanceof OpeningRule.MinListingsWithoutTag without) {
            MinWithoutTagRuleDoc tagged = new MinWithoutTagRuleDoc();
            tagged.tag = without.tag().toString();
            doc = tagged;
            count = without.count();
        } else {
            return null;
        }
        doc.count = count;
        return doc;
    }

    /** Settings the graph has no node for, where they differ from the presets the exported script uses. */
    private static List<String> advancedSettings(ShopDefinition definition) {
        ShopDefinition preset = LinearQueueShopFactory.INSTANCE.create(definition.id(), definition.menu());
        QueueConsumers consumers = definition.consumers();
        QueueConsumers presetConsumers = preset.consumers();
        List<String> differing = new ArrayList<>();
        if (!definition.orders().equals(preset.orders())) differing.add("orders");
        if (definition.runtimeIntervalTicks() != preset.runtimeIntervalTicks()) differing.add("runtimeIntervalTicks");
        if (!definition.deliveryMessagePrefix().equals(preset.deliveryMessagePrefix())) differing.add("deliveryMessages");
        if (consumers.orderWaitTicks() != presetConsumers.orderWaitTicks()) differing.add("orderWaitTicks");
        if (!consumers.storageKey().equals(presetConsumers.storageKey())) differing.add("consumerStorageKey");
        if (!consumers.waitingText().getString().equals(presetConsumers.waitingText().getString())) {
            differing.add("waitingText");
        }
        return differing;
    }

    private static Note note(String key, Object... args) {
        return new Note(key, List.of(args));
    }
}
