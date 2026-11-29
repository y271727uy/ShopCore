package com.y271727uy.shopcore.graph.core;

/**
 * Translation keys of the shop graph. A node's register name <em>is</em> its translation key, because LDLib shows
 * the bare register name in the node panel and as the default node title, translating it when a key exists:
 * <ul>
 *     <li>node: {@code shopcore.graph.node.<id>} (its register name), description {@code <node key>.desc}</li>
 *     <li>node group: {@code shopcore.graph.group.<group>} (its register group)</li>
 *     <li>port: {@code shopcore.graph.port.<port>}</li>
 *     <li>parameter: {@code shopcore.graph.field.<field>}, optional hover tip {@code <field key>.tip}</li>
 * </ul>
 * Every key used by a node must exist in both {@code en_us} and {@code zh_cn}; {@code ShopGraphLangTest} checks it.
 */
public final class GraphLang {
    public static final String NODE = "shopcore.graph.node.";
    public static final String GROUP = "shopcore.graph.group.";
    public static final String PORT = "shopcore.graph.port.";
    public static final String FIELD = "shopcore.graph.field.";
    public static final String DESCRIPTION_SUFFIX = ".desc";
    public static final String TIP_SUFFIX = ".tip";

    private GraphLang() {
    }

    public static String description(String nodeKey) {
        return nodeKey + DESCRIPTION_SUFFIX;
    }
}
