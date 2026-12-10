package com.y271727uy.shopcore.graph.emit;

import com.y271727uy.shopcore.graph.data.shop.ShopDoc;

import java.nio.file.Path;
import java.util.List;
import java.util.Locale;

/**
 * The script mods a shop graph can be exported for: KubeJS (JavaScript startup script) and CraftTweaker (ZenScript
 * with the {@code shopcore} loader). Export for one at a time: both would register the same shops. Both carry
 * everything a {@link ShopDoc} holds.
 */
public enum ShopScriptTarget {
    KUBEJS("shopcore.graph.target.kubejs"),
    CRAFTTWEAKER("shopcore.graph.target.crafttweaker");

    private final String nameKey;

    ShopScriptTarget(String nameKey) {
        this.nameKey = nameKey;
    }

    /** Translation key of the mod's name. */
    public String nameKey() {
        return nameKey;
    }

    public String emit(List<ShopDoc> shops, String source) {
        return switch (this) {
            case KUBEJS -> KubeJsShopEmitter.emit(shops, source);
            case CRAFTTWEAKER -> ZenScriptShopEmitter.emit(shops, source);
        };
    }

    /** The exported script of project {@code projectName} under {@code gameDir}. */
    public Path file(Path gameDir, String projectName) {
        return switch (this) {
            case KUBEJS -> ShopScriptExport.scriptFile(gameDir, projectName);
            case CRAFTTWEAKER -> gameDir.resolve("scripts").resolve(ShopScriptExport.FOLDER)
                    .resolve(projectName.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_") + ".zs");
        };
    }

    /** How a shop id appears in this language's output, to recognize shops of an exported script. */
    public String idLiteral(String shopId) {
        return this == KUBEJS ? KubeJsShopEmitter.shopIdLiteral(shopId) : ZenScriptShopEmitter.quote(shopId);
    }
}
