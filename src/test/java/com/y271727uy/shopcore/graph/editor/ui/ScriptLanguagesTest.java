package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.widget.codeeditor.language.LanguageDefinition;
import com.lowdragmc.lowdraglib.gui.widget.codeeditor.language.TokenType;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** The preview highlighting splits generated script lines into the right token kinds. */
class ScriptLanguagesTest {
    /** The non-blank tokens of {@code line} as {@code KIND:text}. */
    private static List<String> tokens(LanguageDefinition language, String line) {
        List<String> tokens = new ArrayList<>();
        Matcher matcher = language.getTokenPattern().matcher(line);
        while (matcher.find()) {
            TokenType type = language.getTokenType(matcher);
            if (!type.name.equals("WHITESPACE")) tokens.add(type.name + ":" + matcher.group());
        }
        return tokens;
    }

    @Test
    void kubeJsSingleQuotedStringsAndDecimals() {
        assertEquals(List.of("OTHER:.", "FUNCTION:add", "OTHER:(", "STRING:'minecraft:apple'", "OTHER:,",
                        "NUMBER:4.5", "OTHER:)"),
                tokens(ScriptLanguages.KUBEJS, ".add('minecraft:apple', 4.5)"));
        assertEquals(List.of("STRING:'it\\'s // not a comment'"),
                tokens(ScriptLanguages.KUBEJS, "'it\\'s // not a comment'"));
        assertEquals(List.of("COMMENT:// Source: x.shop_graph"),
                tokens(ScriptLanguages.KUBEJS, "// Source: x.shop_graph"));
        assertEquals("KEYWORD:const", tokens(ScriptLanguages.KUBEJS, "const x").get(0));
        assertEquals(List.of("OTHER:.", "FUNCTION:withOpeningHours", "OTHER:(", "TYPE:OpeningHours", "OTHER:.",
                        "CONSTANT:DAY", "OTHER:)"),
                tokens(ScriptLanguages.KUBEJS, ".withOpeningHours(OpeningHours.DAY)"));
        assertEquals(List.of("IDENTIFIER:event", "OTHER:.", "FUNCTION:create", "OTHER:("),
                tokens(ScriptLanguages.KUBEJS, "event.create("));
        assertEquals(List.of("IDENTIFIER:event", "OTHER:.", "IDENTIFIER:create"),
                tokens(ScriptLanguages.KUBEJS, "event.create"), "a name without a call stays an identifier");
    }

    @Test
    void zenScriptLoaderLineAndKeywords() {
        assertEquals(List.of("KEYWORD:#loader shopcore"), tokens(ScriptLanguages.ZENSCRIPT, "#loader shopcore"));
        assertEquals(List.of("KEYWORD:import", "IDENTIFIER:mods", "OTHER:.", "IDENTIFIER:shopcore", "OTHER:.",
                "TYPE:Shops", "OTHER:;"), tokens(ScriptLanguages.ZENSCRIPT, "import mods.shopcore.Shops;"));
        assertEquals(List.of("OTHER:.", "FUNCTION:accept", "OTHER:(", "STRING:\"minecraft:bread\"", "OTHER:,",
                "NUMBER:5", "OTHER:)"), tokens(ScriptLanguages.ZENSCRIPT, ".accept(\"minecraft:bread\", 5)"));
    }
}
