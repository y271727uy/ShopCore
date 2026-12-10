package com.y271727uy.shopcore.graph.compile;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.gui.graphprocessor.processor.GraphProcessor;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.shop.nodes.ShopNode;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;

/**
 * Turns a shop graph into {@link ShopDoc}s, one per {@link ShopNode}: runs the nodes in dependency order (LDLib's
 * {@link GraphProcessor}), takes the shop each shop node assembled and validates it, attaching each problem to the
 * node that produced the faulty part. Nodes may feed several shops (one consumer node wired into two shop nodes).
 */
public final class ShopGraphCompiler {
    private ShopGraphCompiler() {
    }

    /** One shop of the graph and the shop node that assembled it. */
    public record CompiledShop(String nodeGuid, ShopDoc shop) {
    }

    /**
     * @param shops    the assembled shops in graph order; empty when the graph has no shop node or could not run
     * @param problems everything found, errors and warnings
     */
    public record Result(List<CompiledShop> shops, List<GraphProblem> problems) {
        public Result {
            shops = List.copyOf(shops);
            problems = List.copyOf(problems);
        }

        /** The first shop, or {@code null}. */
        @Nullable
        public ShopDoc shop() {
            return shops.isEmpty() ? null : shops.get(0).shop();
        }

        public List<ShopDoc> docs() {
            return shops.stream().map(CompiledShop::shop).toList();
        }

        /** Whether a script can be exported: there are shops and nothing is an error. */
        public boolean exportable() {
            return !shops.isEmpty() && !GraphProblem.hasErrors(problems);
        }
    }

    /** @param itemExists whether an item id is registered; {@code null} skips that check */
    public static Result compile(BaseGraph graph, @Nullable Predicate<ResourceLocation> itemExists) {
        return compile(graph, itemExists, null);
    }

    /**
     * @param itemExists   whether an item id is registered; {@code null} skips that check
     * @param registeredBy for a shop id already registered in the game, who registered it (shown in a warning);
     *                     {@code null} for a free id or to skip the check
     */
    public static Result compile(BaseGraph graph, @Nullable Predicate<ResourceLocation> itemExists,
                                 @Nullable Function<String, String> registeredBy) {
        Set<GraphProblem> problems = new LinkedHashSet<>();
        List<ShopNode> shopNodes = graph.nodes.stream()
                .filter(ShopNode.class::isInstance).map(ShopNode.class::cast).toList();
        if (shopNodes.isEmpty()) {
            problems.add(GraphProblem.graphError("no_shop"));
            return new Result(List.of(), List.copyOf(problems));
        }

        try {
            // GraphProcessor only sorts by each node's compute order; the graph must compute that order first
            // (as LDLib's graph view does), or a node can run before the nodes wired into it.
            graph.updateComputeOrder(BaseGraph.ComputeOrderType.DepthFirst);
            GraphProcessor processor = new GraphProcessor(graph);
            processor.updateComputeOrder();
            processor.run();
        } catch (RuntimeException e) {
            problems.add(GraphProblem.graphError("process_failed", String.valueOf(e.getMessage())));
            return new Result(List.of(), List.copyOf(problems));
        }

        List<CompiledShop> shops = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        for (ShopNode shopNode : shopNodes) {
            ShopDoc shop = shopNode.built;
            if (shop == null) {
                problems.add(GraphProblem.nodeError(shopNode.getGUID(), "process_failed", "no output"));
                continue;
            }
            shops.add(new CompiledShop(shopNode.getGUID(), shop));
            if (!shop.id.isBlank() && !ids.add(shop.id)) {
                problems.add(GraphProblem.nodeError(shopNode.getGUID(), "shop_id_duplicate", shop.id));
            }
            for (DocProblem problem : ShopDocValidator.validate(shop, itemExists)) {
                problems.add(new GraphProblem(problem, shopNode.sourceOf(problem.path())));
            }
            String owner = registeredBy == null || shop.id.isBlank() ? null : registeredBy.apply(shop.id);
            if (owner != null) {
                problems.add(new GraphProblem(DocProblem.warning("id", "id_registered", shop.id, owner),
                        shopNode.getGUID()));
            }
        }
        return new Result(shops, List.copyOf(problems));
    }
}
