package com.y271727uy.shopcore.graph.compile;

import com.lowdragmc.lowdraglib.gui.graphprocessor.data.BaseGraph;
import com.lowdragmc.lowdraglib.gui.graphprocessor.processor.GraphProcessor;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.shop.nodes.ShopNode;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * Turns a shop graph into a {@link ShopDoc}: runs the nodes in dependency order (LDLib's {@link GraphProcessor}),
 * takes the shop the single {@link ShopNode} assembled and validates it, attaching each problem to the node that
 * produced the faulty part.
 */
public final class ShopGraphCompiler {
    private ShopGraphCompiler() {
    }

    /**
     * @param shop     the assembled shop, or {@code null} when the graph has no shop node or could not run
     * @param problems everything found, errors and warnings
     */
    public record Result(@Nullable ShopDoc shop, List<GraphProblem> problems) {
        public Result {
            problems = List.copyOf(problems);
        }

        /** Whether a script can be exported: a shop exists and nothing is an error. */
        public boolean exportable() {
            return shop != null && !GraphProblem.hasErrors(problems);
        }
    }

    /** @param itemExists whether an item id is registered; {@code null} skips that check */
    public static Result compile(BaseGraph graph, @Nullable Predicate<ResourceLocation> itemExists) {
        List<GraphProblem> problems = new ArrayList<>();
        List<ShopNode> shops = graph.nodes.stream()
                .filter(ShopNode.class::isInstance).map(ShopNode.class::cast).toList();
        if (shops.isEmpty()) {
            problems.add(GraphProblem.graphError("no_shop"));
            return new Result(null, problems);
        }
        for (ShopNode extra : shops.subList(1, shops.size())) {
            problems.add(GraphProblem.nodeError(extra.getGUID(), "extra_shop"));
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
            return new Result(null, problems);
        }

        ShopNode shopNode = shops.get(0);
        ShopDoc shop = shopNode.built;
        if (shop == null) {
            problems.add(GraphProblem.nodeError(shopNode.getGUID(), "process_failed", "no output"));
            return new Result(null, problems);
        }
        for (DocProblem problem : ShopDocValidator.validate(shop, itemExists)) {
            problems.add(new GraphProblem(problem, shopNode.sourceOf(problem.path())));
        }
        return new Result(shop, problems);
    }
}
