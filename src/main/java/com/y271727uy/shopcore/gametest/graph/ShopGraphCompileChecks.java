package com.y271727uy.shopcore.gametest.graph;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.PortEdge;
import com.lowdragmc.lowdraglib.utils.Position;
import com.y271727uy.shopcore.api.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.consumer.queue.LinearQueue;
import com.y271727uy.shopcore.api.factory.ShopPresets;
import com.y271727uy.shopcore.api.menu.AcceptedItems;
import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import com.y271727uy.shopcore.graph.compile.GraphProblem;
import com.y271727uy.shopcore.graph.compile.ShopGraphCompiler;
import com.y271727uy.shopcore.graph.data.GraphClipboard;
import com.y271727uy.shopcore.graph.data.ShopGraphDocument;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.data.shop.VillagerConsumerDoc;
import com.y271727uy.shopcore.graph.emit.KubeJsShopEmitter;
import com.y271727uy.shopcore.graph.importer.BlockFactsReader;
import com.y271727uy.shopcore.graph.importer.ShopDefinitionReader;
import com.y271727uy.shopcore.graph.importer.ShopGraphBuilder;
import com.y271727uy.shopcore.graph.shop.nodes.ShopNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.VillagerConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.menu.PricedItemNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.CounterQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.LinearQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinWithoutTagRuleNode;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import java.util.ArrayList;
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

        BaseNode node(String guid) {
            return graph.nodes.stream().filter(node -> node.getGUID().equals(guid)).findFirst()
                    .orElseThrow(() -> new IllegalStateException("no node " + guid));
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

        // A wired queue node's problem is on the queue node, found through the live wire.
        TestGraph graph = new TestGraph(new BaseGraph());
        ShopNode shop = graph.add(ShopNode.class);
        graph.wire(graph.add(PricedItemNode.class), "out", shop, "menu");
        graph.wire(graph.add(VillagerConsumerNode.class), "out", shop, "consumers");
        LinearQueueNode queue = graph.add(LinearQueueNode.class);
        queue.serviceSlots = 0;
        graph.wire(queue, "out", shop, "queue");
        result = graph.compile();
        check(hasProblem(result, queue.getGUID(), "service_slots_invalid"), "queue problem on the queue: " + describe(result));
        equal(queue.getGUID(), shop.upstreamGuid("queue"), "upstream of a live wire");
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

    /** No shop node; several shops sharing nodes; two shops with one id. */
    public static void multipleShops() {
        ShopGraphCompiler.Result empty = ShopGraphCompiler.compile(new BaseGraph(), null);
        check(empty.shops().isEmpty() && hasProblem(empty, null, "no_shop"), "no_shop: " + describe(empty));

        FruitStall stall = fruitStall(new BaseGraph());
        TestGraph graph = stall.graph();
        ShopNode bakery = graph.add(ShopNode.class);
        bakery.id = "kubejs:bakery";
        PricedItemNode bread = graph.add(PricedItemNode.class);
        bread.item = Items.BREAD;
        graph.wire(bread, "out", bakery, "menu");
        // The bakery shares the fruit stall's consumer and queue nodes.
        String consumers = Objects.requireNonNull(stall.shop().upstreamGuid("consumers"), "consumers wire");
        String queue = Objects.requireNonNull(stall.shop().upstreamGuid("queue"), "queue wire");
        graph.wire(graph.node(consumers), "out", bakery, "consumers");
        graph.wire(graph.node(queue), "out", bakery, "queue");

        ShopGraphCompiler.Result result = graph.compile();
        check(result.exportable(), "two shops exportable: " + describe(result));
        equal(List.of("kubejs:fruit_stall", "kubejs:bakery"), result.docs().stream().map(shop -> shop.id).toList(),
                "shops in graph order");
        equal(List.of("minecraft:bread"), result.docs().get(1).menu.stream().map(item -> item.item).toList(),
                "bakery menu");
        String script = KubeJsShopEmitter.emit(result.docs(), "check");
        check(script.contains("event.create('fruit_stall'") && script.contains("event.create('bakery'"), script);

        bakery.id = "kubejs:fruit_stall";
        result = graph.compile();
        check(hasProblem(result, bakery.getGUID(), "shop_id_duplicate"), "shop_id_duplicate: " + describe(result));
        check(!hasProblem(result, stall.shop().getGUID(), "shop_id_duplicate"), "first shop keeps its id");
    }

    /** A shop definition read back and laid out as nodes compiles to the same script. */
    public static void importedShopsCompileTheSame() {
        List<ShopDefinition> definitions = new ArrayList<>();
        definitions.add(ShopPresets.linearQueue(ResourceLocation.fromNamespaceAndPath("kubejs", "check_fruit"),
                        AcceptedItems.priced().add("minecraft:apple", 4, 0, 1).add("#forge:fruits", 3).build())
                .withQueue(LinearQueue.standard().withServiceSlots(2))
                .withOpeningHours(OpeningHours.DAY)
                .withOpeningRule(OpeningRule.minListings(2)));
        definitions.add(ShopPresets.counterQueue(ResourceLocation.fromNamespaceAndPath("kubejs", "check_bar"),
                        AcceptedItems.priced().add("minecraft:potion", 5).build())
                .withConsumerSource(ConsumerSources.easyNpc(EasyNpcConsumer.ZOMBIE, EasyNpcConsumer.ZOMBIE_VILLAGER))
                .withQueue(CounterQueue.straight(4))
                .withOpeningRule(OpeningRule.minListingsWithout(1, ResourceLocation.fromNamespaceAndPath("forge", "drinks"))));
        for (ShopDefinition definition : definitions) {
            checkImport(definition, new ShopDefinitionReader.BlockFacts("Check", "", 3, "stone"));
        }
        // Every shop registered in this game, including ShopCore's own.
        for (ShopCatalog.Entry entry : ShopCatalog.all()) {
            checkImport(entry.definition(), BlockFactsReader.of(entry));
        }
    }

    /** Copied nodes survive the clipboard text with the wires among them; wires to nodes left behind are dropped. */
    public static void clipboardRoundTrip() {
        FruitStall stall = fruitStall(new BaseGraph());
        BaseGraph graph = stall.graph().graph;

        String menuOnly = GraphClipboard.write(List.of(stall.apple(), stall.berries(), stall.shop()));
        BaseGraph pasted = Objects.requireNonNull(GraphClipboard.read(menuOnly), "clipboard text reads back");
        equal(3, pasted.nodes.size(), "copied nodes");
        equal(2, pasted.edges.size(), "wires among the copied nodes (apple → berries → shop)");

        String everything = GraphClipboard.write(graph.nodes);
        ShopGraphCompiler.Result before = ShopGraphCompiler.compile(graph, BuiltInRegistries.ITEM::containsKey);
        ShopGraphCompiler.Result after = ShopGraphCompiler.compile(
                Objects.requireNonNull(GraphClipboard.read(everything)), BuiltInRegistries.ITEM::containsKey);
        check(after.exportable(), "pasted graph exportable: " + describe(after));
        equal(KubeJsShopEmitter.emit(before.docs(), "check"), KubeJsShopEmitter.emit(after.docs(), "check"),
                "script of the pasted graph");

        check(GraphClipboard.read("not graph nodes") == null, "other text is not read");
        check(GraphClipboard.read("{shopcore_graph_clipboard:99,graph:{}}") == null, "newer formats are not read");
    }

    private static void checkImport(ShopDefinition definition, ShopDefinitionReader.BlockFacts block) {
        ShopDoc read = ShopDefinitionReader.read(definition, block).shop();
        BaseGraph graph = new BaseGraph();
        ShopGraphBuilder.Built built = ShopGraphBuilder.build(graph, read, 0, 0);
        ShopGraphCompiler.Result result = ShopGraphCompiler.compile(graph, BuiltInRegistries.ITEM::containsKey);
        String what = "import of " + definition.id();
        equal(1, result.shops().size(), what + ": one shop");
        equal(built.shopNode().getGUID(), result.shops().get(0).nodeGuid(), what + ": the built shop node");
        equal(KubeJsShopEmitter.emit(read, "check"), KubeJsShopEmitter.emit(result.docs(), "check"),
                what + ": script after laying out as nodes");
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
