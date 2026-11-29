package com.y271727uy.shopcore.gametest.graph;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.PortEdge;
import com.lowdragmc.lowdraglib.utils.Position;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.graph.compile.GraphProblem;
import com.y271727uy.shopcore.graph.compile.ShopGraphCompiler;
import com.y271727uy.shopcore.graph.data.ShopGraphDocument;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.data.shop.VillagerConsumerDoc;
import com.y271727uy.shopcore.graph.emit.KubeJsShopEmitter;
import com.y271727uy.shopcore.graph.shop.nodes.ShopNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.VillagerConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.menu.PricedItemNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.CounterQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.LinearQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinWithoutTagRuleNode;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Items;

import java.util.List;
import java.util.Objects;

/**
 * Checks of graph → {@link ShopDoc} compilation on real LDLib graphs (the node graph classes need a booted game).
 * Run through {@code GraphDataGameTest}; each check throws on failure.
 */
public final class ShopGraphCompileChecks {
    private ShopGraphCompileChecks() {
    }

    /** A small graph builder for the checks. */
    static final class TestGraph {
        final BaseGraph graph;

        TestGraph(BaseGraph graph) {
            this.graph = graph;
        }

        <T extends BaseNode> T add(Class<T> type) {
            T node = BaseNode.createFromType(type, new Position(0, 0));
            graph.addNode(node);
            return node;
        }

        PortEdge wire(BaseNode from, String outField, BaseNode to, String inField) {
            return graph.connect(to.getPort(inField), from.getPort(outField));
        }

        ShopGraphCompiler.Result compile() {
            return ShopGraphCompiler.compile(graph, BuiltInRegistries.ITEM::containsKey);
        }
    }

    record FruitStall(TestGraph graph, ShopNode shop, PricedItemNode apple, PricedItemNode berries) {
    }

    /** The fruit stall: apple → berries → shop, villagers, standard linear queue, day hours. */
    static FruitStall fruitStall(BaseGraph target) {
        TestGraph graph = new TestGraph(target);
        ShopNode shop = graph.add(ShopNode.class);
        shop.id = "kubejs:fruit_stall";
        shop.displayName = "水果摊";
        shop.hours = OpeningHours.DAY;
        PricedItemNode apple = graph.add(PricedItemNode.class);
        apple.item = Items.APPLE;
        apple.basic = 4;
        apple.reputation = 1;
        PricedItemNode berries = graph.add(PricedItemNode.class);
        berries.item = Items.SWEET_BERRIES;
        berries.basic = 3;
        graph.wire(apple, "out", berries, "previous");
        graph.wire(berries, "out", shop, "menu");
        graph.wire(graph.add(VillagerConsumerNode.class), "out", shop, "consumers");
        graph.wire(graph.add(LinearQueueNode.class), "out", shop, "queue");
        return new FruitStall(graph, shop, apple, berries);
    }

    /** A complete graph compiles to the expected shop and can be exported. */
    public static void fruitStallCompiles() {
        ShopGraphCompiler.Result result = fruitStall(new BaseGraph()).graph().compile();
        check(result.exportable(), "exportable, problems: " + messages(result.problems()));
        ShopDoc shop = Objects.requireNonNull(result.shop());
        equal("kubejs:fruit_stall", shop.id, "id");
        equal(List.of("minecraft:apple", "minecraft:sweet_berries"), shop.menu.stream().map(item -> item.item).toList(),
                "menu in chain order");
        equal(1, shop.menu.get(0).reputation, "apple reputation");
        equal(OpeningHours.DAY, shop.hours, "hours");
        check(shop.consumers.get() instanceof VillagerConsumerDoc, "villagers");
        String script = KubeJsShopEmitter.emit(shop, "check");
        check(script.contains(".add('minecraft:apple', 4, 0, 1)"), "script has the apple: " + script);
        check(script.contains("ShopPresets.linearQueue('kubejs:fruit_stall',"), "script uses the linear preset");
    }

    /** Problems are attached to the node that caused them; a missing wire to the shop node. */
    public static void problemsPointAtTheirNodes() {
        TestGraph graph = new TestGraph(new BaseGraph());
        ShopNode shop = graph.add(ShopNode.class);
        PricedItemNode item = graph.add(PricedItemNode.class);
        item.tag = "not a tag";
        graph.wire(item, "out", shop, "menu");
        graph.wire(graph.add(VillagerConsumerNode.class), "out", shop, "consumers");
        ShopGraphCompiler.Result result = graph.compile();

        check(!result.exportable(), "not exportable");
        check(hasProblem(result, shop.getGUID(), "queue_missing"), "queue_missing on the shop: " + describe(result));
        check(hasProblem(result, item.getGUID(), "item_invalid"), "item_invalid on the item: " + describe(result));
    }

    /** Problems of a wired queue or rule land on that node. */
    public static void problemsOfWiredNodes() {
        FruitStall stall = fruitStall(new BaseGraph());
        MinWithoutTagRuleNode rule = stall.graph().add(MinWithoutTagRuleNode.class);
        stall.graph().wire(rule, "out", stall.shop(), "rules");
        ShopGraphCompiler.Result result = stall.graph().compile();
        check(hasProblem(result, rule.getGUID(), "tag_missing"), "tag_missing on the rule: " + describe(result));

        rule.tag = "forge:drinks";
        result = stall.graph().compile();
        check(result.exportable(), "exportable once the tag is set: " + describe(result));
        check(Objects.requireNonNull(result.shop()).rules.get(0) instanceof MinWithoutTagRuleDoc, "rule kept");
    }

    /** LDLib leaves a field's value behind when its wire is removed; the compiler must not use it. */
    public static void removedWiresAreNotRemembered() {
        FruitStall stall = fruitStall(new BaseGraph());
        check(stall.graph().compile().exportable(), "exportable before");
        PortEdge menuWire = stall.shop().getPort("menu").getEdges().get(0);
        stall.graph().graph.disconnect(menuWire);
        ShopGraphCompiler.Result result = stall.graph().compile();
        check(Objects.requireNonNull(result.shop()).menu.isEmpty(), "menu empty after unwiring");
        check(hasProblem(result, stall.shop().getGUID(), "menu_empty"), "menu_empty: " + describe(result));
    }

    /** No shop node, or more than one. */
    public static void shopNodeCount() {
        ShopGraphCompiler.Result empty = ShopGraphCompiler.compile(new BaseGraph(), null);
        check(empty.shop() == null && hasProblem(empty, null, "no_shop"), "no_shop: " + describe(empty));

        FruitStall stall = fruitStall(new BaseGraph());
        ShopNode extra = stall.graph().add(ShopNode.class);
        ShopGraphCompiler.Result result = stall.graph().compile();
        check(hasProblem(result, extra.getGUID(), "extra_shop"), "extra_shop: " + describe(result));
    }

    /** A saved graph loads back with its node settings and compiles to the same shop. */
    public static void savedGraphCompilesTheSame() {
        ShopGraphDocument document = new ShopGraphDocument();
        FruitStall stall = fruitStall(document.graph);
        stall.berries().tag = "forge:berries";
        CounterQueueNode counter = stall.graph().add(CounterQueueNode.class);
        counter.length = 5;
        stall.graph().wire(counter, "out", stall.shop(), "queue");
        ShopGraphCompiler.Result before = stall.graph().compile();

        ShopGraphDocument loaded = ShopGraphDocument.fromTag(document.serializeNBT());
        ShopGraphCompiler.Result after = ShopGraphCompiler.compile(loaded.graph, BuiltInRegistries.ITEM::containsKey);
        check(after.exportable(), "loaded graph exportable: " + describe(after));
        String expected = KubeJsShopEmitter.emit(Objects.requireNonNull(before.shop()), "check");
        String actual = KubeJsShopEmitter.emit(Objects.requireNonNull(after.shop()), "check");
        equal(expected, actual, "script after save and load");
        check(actual.contains(".add('#forge:berries', 3)"), "tag survived: " + actual);
        check(Objects.requireNonNull(after.shop()).queue.get() instanceof CounterQueueDoc, "rewired queue survived");
    }

    private static boolean hasProblem(ShopGraphCompiler.Result result, String nodeGuid, String name) {
        return result.problems().stream().anyMatch(problem -> Objects.equals(problem.nodeGuid(), nodeGuid)
                && problem.problem().key().equals("shopcore.graph.problem." + name));
    }

    private static String describe(ShopGraphCompiler.Result result) {
        return result.problems().stream()
                .map(problem -> problem.problem().key() + "@" + problem.nodeGuid()).toList().toString();
    }

    private static String messages(List<GraphProblem> problems) {
        return problems.stream().map(problem -> problem.problem().key()).toList().toString();
    }

    private static void check(boolean condition, String what) {
        if (!condition) throw new IllegalStateException("failed: " + what);
    }

    private static void equal(Object expected, Object actual, String what) {
        if (!Objects.equals(expected, actual)) {
            throw new IllegalStateException(what + ": expected " + expected + " but was " + actual);
        }
    }
}
