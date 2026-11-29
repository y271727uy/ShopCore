package com.y271727uy.shopcore.graph.emit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Where exported shop scripts go: {@code <game dir>/kubejs/startup_scripts/shopcore_graph/<namespace>_<path>.js}. */
public final class ShopScriptExport {
    public static final String FOLDER = "shopcore_graph";

    private ShopScriptExport() {
    }

    /** The script file for shop {@code shopId} under {@code gameDir}. */
    public static Path scriptFile(Path gameDir, String shopId) {
        String name = shopId.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
        return gameDir.resolve("kubejs").resolve("startup_scripts").resolve(FOLDER).resolve(name + ".js");
    }

    /** Writes {@code script} (UTF-8) to {@link #scriptFile}, creating folders; returns the file. */
    public static Path write(Path gameDir, String shopId, String script) throws IOException {
        Path file = scriptFile(gameDir, shopId);
        Files.createDirectories(file.getParent());
        Files.writeString(file, script, StandardCharsets.UTF_8);
        return file;
    }
}
