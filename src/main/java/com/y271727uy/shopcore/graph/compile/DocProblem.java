package com.y271727uy.shopcore.graph.compile;

import java.util.List;
import java.util.Objects;

/**
 * A problem with a {@link com.y271727uy.shopcore.graph.data.shop.ShopDoc}.
 *
 * @param path where in the doc: {@code id}, {@code block.texture}, {@code menu[2]}, {@code queue}, {@code rules[0]}, ...
 *             (the graph compiler maps it back to the node that produced that part)
 * @param key  translation key of the message, {@code shopcore.graph.problem.<name>}
 * @param args message arguments
 */
public record DocProblem(Severity severity, String path, String key, List<Object> args) {
    public static final String KEY_PREFIX = "shopcore.graph.problem.";

    public DocProblem {
        Objects.requireNonNull(severity, "severity");
        Objects.requireNonNull(path, "path");
        Objects.requireNonNull(key, "key");
        args = List.copyOf(args);
    }

    public static DocProblem error(String path, String name, Object... args) {
        return new DocProblem(Severity.ERROR, path, KEY_PREFIX + name, List.of(args));
    }

    public static DocProblem warning(String path, String name, Object... args) {
        return new DocProblem(Severity.WARNING, path, KEY_PREFIX + name, List.of(args));
    }

    public boolean isError() {
        return severity == Severity.ERROR;
    }
}
