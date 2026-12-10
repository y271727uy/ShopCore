package com.y271727uy.shopcore.graph.emit;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/**
 * Where exported shop scripts go: one script per graph project, all of its shops in it, at
 * {@code <game dir>/kubejs/startup_scripts/shopcore_graph/<project name>.js}.
 */
public final class ShopScriptExport {
    public static final String FOLDER = "shopcore_graph";

    private ShopScriptExport() {
    }

    /** The script file named {@code name} (a project name; unsafe characters become {@code _}) under {@code gameDir}. */
    public static Path scriptFile(Path gameDir, String name) {
        String safe = name.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_");
        return gameDir.resolve("kubejs").resolve("startup_scripts").resolve(FOLDER).resolve(safe + ".js");
    }

    /** The project name of a project file: its name without the extension. */
    public static String projectName(String fileName) {
        int dot = fileName.lastIndexOf('.');
        return dot > 0 ? fileName.substring(0, dot) : fileName;
    }

    /** Writes {@code script} (UTF-8) to {@link #scriptFile}, creating folders; returns the file. */
    public static Path write(Path gameDir, String name, String script) throws IOException {
        Path file = scriptFile(gameDir, name);
        Files.createDirectories(file.getParent());
        Files.writeString(file, script, StandardCharsets.UTF_8);
        return file;
    }
}
