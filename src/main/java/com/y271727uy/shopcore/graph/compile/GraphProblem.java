package com.y271727uy.shopcore.graph.compile;

import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * A problem found while compiling a shop graph, attached to the node it is about.
 *
 * @param nodeGuid the node to mark, or {@code null} for the graph as a whole
 */
public record GraphProblem(DocProblem problem, @Nullable String nodeGuid) {
    public static GraphProblem graphError(String name, Object... args) {
        return new GraphProblem(DocProblem.error("", name, args), null);
    }

    public static GraphProblem nodeError(String nodeGuid, String name, Object... args) {
        return new GraphProblem(DocProblem.error("", name, args), nodeGuid);
    }

    public boolean isError() {
        return problem.isError();
    }

    public Component message() {
        return Component.translatable(problem.key(), problem.args().toArray());
    }

    public static boolean hasErrors(List<GraphProblem> problems) {
        return problems.stream().anyMatch(GraphProblem::isError);
    }
}
