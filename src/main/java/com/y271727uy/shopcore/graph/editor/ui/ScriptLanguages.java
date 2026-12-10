package com.y271727uy.shopcore.graph.editor.ui;

import com.lowdragmc.lowdraglib.gui.widget.codeeditor.language.LanguageDefinition;
import com.lowdragmc.lowdraglib.gui.widget.codeeditor.language.StyleManager;
import com.lowdragmc.lowdraglib.gui.widget.codeeditor.language.TokenType;
import com.lowdragmc.lowdraglib.gui.widget.codeeditor.language.TokenTypes;
import com.y271727uy.shopcore.graph.emit.ShopScriptTarget;
import net.minecraft.network.chat.Style;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Highlighting for the script preview, colored like VS Code's Dark+ theme. LDLib's own JavaScript definition only
 * knows double-quoted strings, whole numbers and five colors; KubeJS scripts use single quotes and decimals, and
 * ZenScript has its own keywords and a {@code #loader} line. Besides keywords, strings, comments and numbers, the
 * definitions tell apart API types ({@code ShopPresets}), calls ({@code .add(}) and constants ({@code DAY}).
 */
public final class ScriptLanguages {
    /** Both quote styles, with backslash escapes. */
    private static final String STRING = "'(\\\\.|[^'\\\\\\n])*'|\"(\\\\.|[^\"\\\\\\n])*\"";
    private static final String NUMBER = "\\b\\d+(\\.\\d+)?\\b";
    private static final String COMMENT = "//.*$|/\\*(.|\\R)*?\\*/";
    /** A name followed by an opening parenthesis. */
    private static final String FUNCTION = "\\b[a-zA-Z_][a-zA-Z0-9_]*(?=\\s*\\()";
    private static final String CONSTANT = "\\b[A-Z][A-Z0-9_]+\\b";
    /** The script APIs the generated scripts use. */
    private static final List<String> TYPES = List.of("StartupEvents", "ShopPresets", "AcceptedItems",
            "ConsumerSources", "EasyNpcConsumer", "OpeningHours", "OpeningRule", "LinearQueue", "CounterQueue", "Shops");

    /** Token names → colors; LDLib's own names keep working, the others are added. */
    private static final Map<String, Integer> COLORS = Map.of(
            "KEYWORD", 0x569CD6,
            "STRING", 0xCE9178,
            "COMMENT", 0x6A9955,
            "NUMBER", 0xB5CEA8,
            "TYPE", 0x4EC9B0,
            "FUNCTION", 0xDCDCAA,
            "CONSTANT", 0x4FC1FF,
            "IDENTIFIER", 0x9CDCFE,
            "OPERATOR", 0xD4D4D4);
    private static final int DEFAULT_COLOR = 0xD4D4D4;

    public static final LanguageDefinition KUBEJS = language("KubeJS", List.of(
            "break", "case", "catch", "class", "const", "continue", "default", "delete", "do", "else", "export",
            "extends", "false", "finally", "for", "function", "if", "import", "in", "instanceof", "let", "new", "null",
            "return", "super", "switch", "this", "throw", "true", "try", "typeof", "undefined", "var", "void",
            "while", "yield"), null);

    public static final LanguageDefinition ZENSCRIPT = language("ZenScript", List.of(
            "as", "break", "case", "class", "continue", "default", "else", "false", "for", "function", "global",
            "if", "import", "in", "instanceof", "is", "new", "null", "private", "public", "return", "static",
            "switch", "this", "true", "val", "var", "void", "while", "zenClass"),
            // Preprocessor lines such as the loader line, colored like keywords.
            "#\\w+[^\\n]*");

    private ScriptLanguages() {
    }

    public static LanguageDefinition of(ShopScriptTarget target) {
        return switch (target) {
            case KUBEJS -> KUBEJS;
            case CRAFTTWEAKER -> ZENSCRIPT;
        };
    }

    /** Gives an editor's style manager the colors of these definitions. */
    public static void applyColors(StyleManager styles) {
        styles.setDefaultStyle(Style.EMPTY.withColor(DEFAULT_COLOR));
        COLORS.forEach((name, color) -> styles.getStyleMap().put(name, Style.EMPTY.withColor(color)));
    }

    /**
     * @param preprocessor a pattern colored like keywords, or {@code null}. LDLib joins the token patterns into one
     *                     regex with a named group per token, so it must be part of the one keyword token.
     */
    private static LanguageDefinition language(String name, List<String> keywords, @Nullable String preprocessor) {
        TokenType keyword = TokenTypes.KEYWORD.createTokenType(keywords);
        if (preprocessor != null) keyword = token(keyword.name, preprocessor + "|" + keyword.getPattern());
        // Earlier types win at the same position: comments and strings first, plain identifiers last of the words.
        List<TokenType> types = List.of(token("COMMENT", COMMENT), token("STRING", STRING), keyword,
                token("TYPE", "\\b(" + String.join("|", TYPES) + ")\\b"), token("FUNCTION", FUNCTION),
                token("CONSTANT", CONSTANT), TokenTypes.IDENTIFIER, token("NUMBER", NUMBER), TokenTypes.OPERATOR,
                TokenTypes.WHITESPACE, TokenTypes.OTHER);
        return new LanguageDefinition(name, types, Set.of("{")).compileTokenPattern();
    }

    private static TokenType token(String name, String pattern) {
        return new TokenType(name).setPattern(pattern);
    }
}
