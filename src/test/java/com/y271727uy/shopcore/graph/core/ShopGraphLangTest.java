package com.y271727uy.shopcore.graph.core;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lowdragmc.lowdraglib.gui.editor.annotation.Configurable;
import com.lowdragmc.lowdraglib.gui.editor.annotation.LDLRegister;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.InputPort;
import com.lowdragmc.lowdraglib.gui.graphprocessor.annotation.OutputPort;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

/**
 * Every shop graph node is registered consistently and every translation key the graph uses exists in both
 * languages, so nothing shows up as a raw key in the editor.
 */
class ShopGraphLangTest {
    private static final Path LANG = Path.of("src/main/resources/assets/shopcore/lang");
    private static final Path GRAPH_SOURCES = Path.of("src/main/java/com/y271727uy/shopcore/graph");
    /** Complete {@code shopcore.graph.*} keys written as string literals (not prefixes ending with a dot). */
    private static final Pattern KEY_LITERAL = Pattern.compile("\"(shopcore\\.graph\\.[a-z0-9_.]*[a-z0-9_])\"");
    /** Problem names passed to {@code DocProblem.error/warning(path, name)} and {@code GraphProblem.*Error}. */
    private static final Pattern PROBLEM_NAME = Pattern.compile(
            "(?:DocProblem\\.(?:error|warning)\\(\"[^\"]*\",\\s*|graphError\\(|nodeError\\([^,]+,\\s*)\"([a-z_]+)\"");

    private static JsonObject lang(String name) throws IOException {
        return JsonParser.parseString(Files.readString(LANG.resolve(name + ".json"), StandardCharsets.UTF_8))
                .getAsJsonObject();
    }

    private static Set<String> nodeKeys() {
        Set<String> keys = new TreeSet<>();
        for (Class<? extends ShopGraphNode> node : ShopGraphNodes.ALL) {
            LDLRegister register = node.getAnnotation(LDLRegister.class);
            keys.add(register.name());
            keys.add(GraphLang.description(register.name()));
            keys.add(register.group());
            for (Class<?> type = node; type != null && ShopGraphNode.class.isAssignableFrom(type); type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    InputPort input = field.getAnnotation(InputPort.class);
                    if (input != null) keys.add(input.name());
                    OutputPort output = field.getAnnotation(OutputPort.class);
                    if (output != null) keys.add(output.name());
                    Configurable configurable = field.getAnnotation(Configurable.class);
                    if (configurable != null) {
                        keys.add(configurable.name());
                        keys.addAll(List.of(configurable.tips()));
                    }
                }
            }
        }
        return keys;
    }

    private static Set<String> sourceKeys() throws IOException {
        Set<String> keys = new TreeSet<>();
        try (Stream<Path> files = Files.walk(GRAPH_SOURCES)) {
            for (Path file : files.filter(path -> path.toString().endsWith(".java")).toList()) {
                String source = Files.readString(file, StandardCharsets.UTF_8);
                Matcher literal = KEY_LITERAL.matcher(source);
                while (literal.find()) keys.add(literal.group(1));
                Matcher problem = PROBLEM_NAME.matcher(source);
                while (problem.find()) keys.add("shopcore.graph.problem." + problem.group(1));
            }
        }
        return keys;
    }

    @Test
    void everyNodeIsRegisteredAsItsTranslationKey() {
        Set<String> names = new HashSet<>();
        for (Class<? extends ShopGraphNode> node : ShopGraphNodes.ALL) {
            LDLRegister register = node.getAnnotation(LDLRegister.class);
            if (register == null) fail(node.getSimpleName() + " has no @LDLRegister");
            assertTrue(register.name().startsWith(GraphLang.NODE), node.getSimpleName() + " name " + register.name());
            assertTrue(register.group().startsWith(GraphLang.GROUP), node.getSimpleName() + " group " + register.group());
            assertTrue(names.add(register.name()), "duplicate node name " + register.name());
            assertTrue(!Modifier.isAbstract(node.getModifiers()), node.getSimpleName() + " is abstract");
            try {
                node.getDeclaredConstructor();
            } catch (NoSuchMethodException e) {
                fail(node.getSimpleName() + " needs a no-argument constructor (LDLib creates nodes by reflection)");
            }
        }
    }

    @Test
    void everyGraphKeyIsTranslated() throws IOException {
        Set<String> used = new TreeSet<>(nodeKeys());
        used.addAll(sourceKeys());
        for (String language : List.of("en_us", "zh_cn")) {
            JsonObject entries = lang(language);
            List<String> missing = new ArrayList<>();
            for (String key : used) {
                if (!entries.has(key)) missing.add(key);
            }
            assertEquals(List.of(), missing, language + " is missing shop graph translations");
        }
    }

    @Test
    void problemKeysAreFound() throws IOException {
        assertTrue(sourceKeys().contains("shopcore.graph.problem.menu_empty"), "the source scan finds problem names");
        assertTrue(sourceKeys().contains("shopcore.graph.problem.no_shop"));
    }
}
