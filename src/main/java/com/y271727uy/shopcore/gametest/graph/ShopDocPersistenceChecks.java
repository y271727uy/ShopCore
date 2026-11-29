package com.y271727uy.shopcore.gametest.graph;

import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.graph.data.DocTypes;
import com.y271727uy.shopcore.graph.data.ShopGraphDocument;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.EasyNpcConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinNonSauceRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.data.shop.VillagerConsumerDoc;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * Checks of the LDLib-persisted shop docs. They need a booted game with LDLib (its field persistence touches the
 * registries), so they run as game tests through {@code GraphDataGameTest}, which only calls them when LDLib is
 * loaded. Each check throws on failure.
 */
public final class ShopDocPersistenceChecks {
    private ShopDocPersistenceChecks() {
    }

    static ShopDoc fruitStall() {
        ShopDoc shop = new ShopDoc();
        shop.id = "kubejs:fruit_stall";
        shop.block.displayName = "水果摊";
        shop.block.texture = "minecraft:block/barrel_side";
        shop.menu.add(new PricedItemDoc("minecraft:apple", 4, 0, 1));
        shop.menu.add(new PricedItemDoc("minecraft:sweet_berries", 3, 0, 0));
        shop.menu.add(new PricedItemDoc("#forge:fruits", 2, 1, 0));
        EasyNpcConsumerDoc npc = new EasyNpcConsumerDoc();
        npc.types.add(EasyNpcConsumer.ZOMBIE);
        shop.consumers.set(npc);
        CounterQueueDoc counter = new CounterQueueDoc();
        counter.length = 5;
        shop.queue.set(counter);
        shop.hours = OpeningHours.DAY;
        shop.minimumListings = 2;
        shop.rules.add(new MinNonSauceRuleDoc());
        MinWithoutTagRuleDoc without = new MinWithoutTagRuleDoc();
        without.count = 2;
        without.tag = "forge:drinks";
        shop.rules.add(without);
        return shop;
    }

    private static ShopDoc roundTrip(ShopDoc shop) {
        ShopDoc read = new ShopDoc();
        read.deserializeNBT(shop.serializeNBT());
        return read;
    }

    /** Every field of a filled shop doc survives NBT. */
    public static void roundTrip() {
        ShopDoc read = roundTrip(fruitStall());
        equal("kubejs:fruit_stall", read.id, "id");
        equal("水果摊", read.block.displayName, "block.displayName");
        equal("minecraft:block/barrel_side", read.block.texture, "block.texture");
        equal(List.of("minecraft:apple", "minecraft:sweet_berries", "#forge:fruits"),
                read.menu.stream().map(item -> item.item).toList(), "menu order");
        equal(4, read.menu.get(0).basic, "menu[0].basic");
        equal(1, read.menu.get(0).reputation, "menu[0].reputation");
        equal(1, read.menu.get(2).add, "menu[2].add");
        EasyNpcConsumerDoc npc = instance(EasyNpcConsumerDoc.class, read.consumers.get(), "consumers");
        equal(List.of(EasyNpcConsumer.HUMANOID, EasyNpcConsumer.ZOMBIE), npc.types, "easy npc types");
        equal(5, instance(CounterQueueDoc.class, read.queue.get(), "queue").length, "counter length");
        equal(OpeningHours.DAY, read.hours, "hours");
        equal(2, read.minimumListings, "minimumListings");
        instance(MinNonSauceRuleDoc.class, read.rules.get(0), "rules[0]");
        MinWithoutTagRuleDoc without = instance(MinWithoutTagRuleDoc.class, read.rules.get(1), "rules[1]");
        equal(2, without.count, "rules[1].count");
        equal("forge:drinks", without.tag, "rules[1].tag");
    }

    /** Polymorphic docs carry their type id; the stored shape is the save format. */
    public static void storedShape() {
        CompoundTag tag = fruitStall().serializeNBT();
        equal("easy_npc", tag.getCompound("consumers").getString(DocTypes.TYPE_KEY), "consumers type");
        equal("counter", tag.getCompound("queue").getString(DocTypes.TYPE_KEY), "queue type");
        ListTag rules = tag.getList("rules", Tag.TAG_COMPOUND);
        equal("min_non_sauce", rules.getCompound(0).getString(DocTypes.TYPE_KEY), "rules[0] type");
        equal("min_without_tag", rules.getCompound(1).getString(DocTypes.TYPE_KEY), "rules[1] type");
        equal(3, tag.getList("menu", Tag.TAG_COMPOUND).size(), "menu size");
    }

    /** A blank doc reads back as villagers in the standard linear queue; missing keys keep defaults. */
    public static void defaults() {
        ShopDoc read = roundTrip(new ShopDoc());
        instance(VillagerConsumerDoc.class, read.consumers.get(), "default consumers");
        equal(8.0D, instance(LinearQueueDoc.class, read.queue.get(), "default queue").spawnX, "default spawnX");
        equal(OpeningHours.ALL_DAY, read.hours, "default hours");
        equal(false, read.debugDeliveryMessages, "debug delivery messages default");

        CompoundTag onlyId = new CompoundTag();
        onlyId.putString("id", "example:only_id");
        ShopDoc sparse = new ShopDoc();
        sparse.deserializeNBT(onlyId);
        equal("example:only_id", sparse.id, "sparse id");
        equal(1, sparse.minimumListings, "sparse minimumListings");
        instance(LinearQueueDoc.class, sparse.queue.get(), "sparse queue");
    }

    /** Docs of unknown type are kept and written back unchanged. */
    public static void unknownTypesSurvive() {
        CompoundTag tag = fruitStall().serializeNBT();
        CompoundTag futureQueue = new CompoundTag();
        futureQueue.putString(DocTypes.TYPE_KEY, "spiral");
        futureQueue.putInt("turns", 3);
        tag.put("queue", futureQueue);
        CompoundTag futureRule = new CompoundTag();
        futureRule.putString(DocTypes.TYPE_KEY, "min_reputation");
        tag.getList("rules", Tag.TAG_COMPOUND).add(futureRule);

        ShopDoc read = new ShopDoc();
        read.deserializeNBT(tag);
        check(read.queue.get() == null && read.queue.hasUnreadable(), "unknown queue kept as unreadable");
        equal(2, read.rules.size(), "readable rules");
        equal(1, read.rules.unreadableCount(), "unreadable rules");
        CompoundTag written = read.serializeNBT();
        equal(futureQueue, written.getCompound("queue"), "unknown queue written back");
        equal(3, written.getList("rules", Tag.TAG_COMPOUND).size(), "all rules written back");
    }

    /** The whole document survives SNBT text and binary NBT files; newer formats are refused. */
    public static void documentFiles() throws Exception {
        ShopGraphDocument document = new ShopGraphDocument();
        document.shop.deserializeNBT(fruitStall().serializeNBT());
        Path dir = Files.createTempDirectory("shopcore-graph");
        try {
            Path snbt = dir.resolve("graphs/fruit_stall.snbt");
            document.writeSnbt(snbt);
            equal("水果摊", ShopGraphDocument.readSnbt(snbt).shop.block.displayName, "snbt displayName");

            Path binary = dir.resolve("graphs/fruit_stall.nbt");
            document.write(binary);
            ShopGraphDocument read = ShopGraphDocument.read(binary);
            equal(5, instance(CounterQueueDoc.class, read.shop.queue.get(), "binary queue").length, "binary length");
            equal(ShopGraphDocument.FORMAT, read.format, "format");
        } finally {
            try (var files = Files.walk(dir)) {
                files.sorted(java.util.Comparator.reverseOrder()).forEach(path -> path.toFile().delete());
            }
        }

        CompoundTag newer = new ShopGraphDocument().serializeNBT();
        newer.putInt("format", ShopGraphDocument.FORMAT + 1);
        try {
            ShopGraphDocument.fromTag(newer);
            throw new IllegalStateException("a newer format was accepted");
        } catch (IllegalArgumentException expected) {
            // refused as intended
        }
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new IllegalStateException("failed: " + what);
    }

    private static void equal(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new IllegalStateException(what + ": expected " + expected + " but was " + actual);
        }
    }

    private static <T> T instance(Class<T> type, Object value, String what) {
        if (!type.isInstance(value)) {
            throw new IllegalStateException(what + ": expected " + type.getSimpleName() + " but was "
                    + (value == null ? "null" : value.getClass().getSimpleName()));
        }
        return type.cast(value);
    }
}
