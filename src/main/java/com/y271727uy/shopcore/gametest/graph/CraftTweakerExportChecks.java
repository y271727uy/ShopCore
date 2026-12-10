package com.y271727uy.shopcore.gametest.graph;

import com.y271727uy.shopcore.api.shop.ShopCatalog;
import com.y271727uy.shopcore.graph.data.shop.ShopDoc;
import com.y271727uy.shopcore.graph.emit.ZenScriptShopEmitter;
import com.y271727uy.shopcore.graph.importer.BlockFactsReader;
import com.y271727uy.shopcore.graph.importer.ShopDefinitionReader;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Checks the CraftTweaker side of the graph editor's ZenScript export against CraftTweaker itself: the fixture
 * {@code scripts/gametest/shopcore_graph_ct_check.zs} is written as the editor exports, CraftTweaker registers its
 * shops at startup, and reading them back and exporting again must give the same script. Without CraftTweaker or the
 * fixture there is nothing to check.
 */
public final class CraftTweakerExportChecks {
    static final Path FIXTURE = Path.of("scripts", "gametest", "shopcore_graph_ct_check.zs");
    private static final String SHOP_PREFIX = "graph_ct_";

    private CraftTweakerExportChecks() {
    }

    public static void shopsMatchTheirScript() throws IOException {
        Path fixture = FMLPaths.GAMEDIR.get().resolve(FIXTURE);
        List<ShopCatalog.Entry> shops = ShopCatalog.all().stream()
                .filter(entry -> entry.origin() == ShopCatalog.Origin.CRAFTTWEAKER)
                .filter(entry -> entry.blockId().getPath().startsWith(SHOP_PREFIX))
                .toList();
        if (!Files.isRegularFile(fixture) || shops.isEmpty()) return;

        List<ShopDoc> docs = new ArrayList<>();
        for (ShopCatalog.Entry shop : shops) {
            ShopDefinitionReader.Result read = ShopDefinitionReader.read(shop.definition(), BlockFactsReader.of(shop));
            // A shop with a model instead of a texture rightly reads back without one; the script check below still
            // catches a texture that was set but lost.
            List<String> lost = read.notes().stream().map(ShopDefinitionReader.Note::key)
                    .filter(key -> !key.equals("shopcore.graph.import.texture_unknown"))
                    .toList();
            if (!lost.isEmpty()) {
                throw new IllegalStateException(shop.blockId() + " did not read back completely: " + lost);
            }
            docs.add(read.shop());
        }
        String expected = shopsOf(Files.readString(fixture, StandardCharsets.UTF_8));
        String actual = shopsOf(ZenScriptShopEmitter.emit(docs, "check"));
        if (!expected.equals(actual)) {
            throw new IllegalStateException("CraftTweaker shops differ from their script.\nexpected:\n" + expected
                    + "\nactual:\n" + actual);
        }
    }

    /** The shop statements of a script, without its header; line endings normalized. */
    private static String shopsOf(String script) {
        String text = script.replace("\r\n", "\n");
        int start = text.indexOf("Shops.");
        return start < 0 ? "" : text.substring(start).trim();
    }
}
