package com.y271727uy.shopcore.graph.importer;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseNode;
import com.lowdragmc.lowdraglib.utils.Position;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.graph.data.shop.BlockSound;
import com.y271727uy.shopcore.graph.data.shop.ConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.CounterQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.EasyNpcConsumerDoc;
import com.y271727uy.shopcore.graph.data.shop.LinearQueueDoc;
import com.y271727uy.shopcore.graph.data.shop.MinNonSauceRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.MinWithoutTagRuleDoc;
import com.y271727uy.shopcore.graph.data.shop.PricedItemDoc;
import com.y271727uy.shopcore.graph.data.shop.QueueDoc;
import com.y271727uy.shopcore.graph.data.shop.RuleDoc;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.data.shop.TouhouMaidConsumerDoc;
import com.y271727uy.shopcore.graph.shop.nodes.ShopNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.EasyNpcConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.TouhouMaidConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.consumer.VillagerConsumerNode;
import com.y271727uy.shopcore.graph.shop.nodes.menu.PricedItemNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.CounterQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.queue.LinearQueueNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinListingsRuleNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinNonSauceRuleNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.MinWithoutTagRuleNode;
import com.y271727uy.shopcore.graph.shop.nodes.rule.RuleNode;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

/**
 * Lays out the nodes of a {@link ShopDoc} in a graph, wired so that compiling them gives the doc back: the menu
 * chain on the left, consumers, queue and rules in the middle, the shop node on the right.
 */
public final class ShopGraphBuilder {
    private static final int COLUMN = 200;
    private static final int ITEM_STEP = 120;
    private static final int GAP = 20;
    /** Room left below the last node when placing more nodes under a graph. */
    private static final int NODE_HEIGHT = 200;

    private ShopGraphBuilder() {
    }

    /**
     * @param shopNode the new shop node
     * @param height   how far down the new nodes reach from the top, to place the next shop below
     */
    public record Built(ShopNode shopNode, int height) {
    }

    /** Adds the nodes of {@code shop} with their top left corner at ({@code x}, {@code y}). */
    public static Built build(BaseGraph graph, ShopDoc shop, int x, int y) {
        int itemY = y;
        BaseNode previousItem = null;
        for (PricedItemDoc item : shop.menu) {
            PricedItemNode node = add(graph, PricedItemNode.class, x, itemY);
            if (item.item.startsWith("#")) {
                node.tag = item.item.substring(1);
                node.item = Items.AIR;
            } else {
                ResourceLocation id = ResourceLocation.tryParse(item.item);
                node.item = id == null ? Items.AIR : BuiltInRegistries.ITEM.get(id);
            }
            node.basic = item.basic;
            node.add = item.add;
            node.reputation = item.reputation;
            if (previousItem != null) wire(graph, previousItem, "out", node, "previous");
            previousItem = node;
            itemY += ITEM_STEP;
        }

        int middleX = x + COLUMN;
        int middleY = y;
        BaseNode consumers = consumerNode(graph, shop.consumers.get(), middleX, middleY);
        middleY += (consumers instanceof EasyNpcConsumerNode ? 120 : 60) + GAP;
        BaseNode queue = queueNode(graph, shop.queue.get(), middleX, middleY);
        middleY += (queue instanceof LinearQueueNode ? 160 : 60) + GAP;
        BaseNode previousRule = null;
        for (RuleDoc rule : shop.rules) {
            RuleNode node = ruleNode(graph, rule, middleX, middleY);
            if (previousRule != null) wire(graph, previousRule, "out", node, "previous");
            previousRule = node;
            middleY += (rule instanceof MinWithoutTagRuleDoc ? 90 : 70) + GAP;
        }

        ShopNode shopNode = add(graph, ShopNode.class, x + 2 * COLUMN, y);
        shopNode.id = shop.id;
        shopNode.displayName = shop.block.displayName;
        shopNode.texture = shop.block.texture;
        BlockSound sound = BlockSound.byId(shop.block.sound);
        shopNode.sound = sound == null ? BlockSound.WOOD : sound;
        shopNode.hardness = shop.block.hardness;
        shopNode.hours = shop.hours;
        shopNode.minimumListings = shop.minimumListings;
        shopNode.debugDeliveryMessages = shop.debugDeliveryMessages;
        if (previousItem != null) wire(graph, previousItem, "out", shopNode, "menu");
        wire(graph, consumers, "out", shopNode, "consumers");
        wire(graph, queue, "out", shopNode, "queue");
        if (previousRule != null) wire(graph, previousRule, "out", shopNode, "rules");

        int height = Math.max(Math.max(itemY - y, middleY - y), NODE_HEIGHT + GAP);
        return new Built(shopNode, height);
    }

    /** Where new nodes go so they stay clear of the nodes already in {@code graph}: below the lowest one. */
    public static int bottomOf(BaseGraph graph) {
        int bottom = 0;
        for (BaseNode node : graph.nodes) bottom = Math.max(bottom, node.getPosition().y + NODE_HEIGHT);
        return bottom;
    }

    /** The left edge of the nodes in {@code graph}; 0 when empty. */
    public static int leftOf(BaseGraph graph) {
        return graph.nodes.stream().mapToInt(node -> node.getPosition().x).min().orElse(0);
    }

    private static BaseNode consumerNode(BaseGraph graph, ConsumerDoc consumers, int x, int y) {
        if (consumers instanceof EasyNpcConsumerDoc npc) {
            EasyNpcConsumerNode node = add(graph, EasyNpcConsumerNode.class, x, y);
            node.humanoid = npc.types.contains(EasyNpcConsumer.HUMANOID);
            node.zombie = npc.types.contains(EasyNpcConsumer.ZOMBIE);
            node.skeleton = npc.types.contains(EasyNpcConsumer.SKELETON);
            node.zombieVillager = npc.types.contains(EasyNpcConsumer.ZOMBIE_VILLAGER);
            return node;
        }
        if (consumers instanceof TouhouMaidConsumerDoc) return add(graph, TouhouMaidConsumerNode.class, x, y);
        return add(graph, VillagerConsumerNode.class, x, y);
    }

    private static BaseNode queueNode(BaseGraph graph, QueueDoc queue, int x, int y) {
        if (queue instanceof CounterQueueDoc counter) {
            CounterQueueNode node = add(graph, CounterQueueNode.class, x, y);
            node.length = counter.length;
            return node;
        }
        LinearQueueNode node = add(graph, LinearQueueNode.class, x, y);
        if (queue instanceof LinearQueueDoc linear) {
            node.serviceSlots = linear.serviceSlots;
            node.spawnX = linear.spawnX;
            node.exitX = linear.exitX;
            node.lineZ = linear.lineZ;
            node.queueSpacing = linear.queueSpacing;
            node.moveSpeed = linear.moveSpeed;
        }
        return node;
    }

    private static RuleNode ruleNode(BaseGraph graph, RuleDoc rule, int x, int y) {
        RuleNode node;
        if (rule instanceof MinWithoutTagRuleDoc without) {
            MinWithoutTagRuleNode tagged = add(graph, MinWithoutTagRuleNode.class, x, y);
            tagged.tag = without.tag;
            node = tagged;
        } else if (rule instanceof MinNonSauceRuleDoc) {
            node = add(graph, MinNonSauceRuleNode.class, x, y);
        } else {
            node = add(graph, MinListingsRuleNode.class, x, y);
        }
        node.count = rule.count;
        return node;
    }

    private static <T extends BaseNode> T add(BaseGraph graph, Class<T> type, int x, int y) {
        T node = BaseNode.createFromType(type, new Position(x, y));
        graph.addNode(node);
        return node;
    }

    private static void wire(BaseGraph graph, BaseNode from, String outField, BaseNode to, String inField) {
        graph.connect(to.getPort(inField), from.getPort(outField));
    }
}
