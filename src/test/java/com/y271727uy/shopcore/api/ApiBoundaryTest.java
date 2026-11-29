package com.y271727uy.shopcore.api;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.lang.reflect.Type;
import java.net.URISyntaxException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Building shops goes through the API only; core parts, integrations and mixins are implementation.
 * The public API must not expose implementation types, and the code that builds shops must not reach past it.
 */
class ApiBoundaryTest {
    private static final List<String> IMPLEMENTATION_PACKAGES = List.of(
            "com.y271727uy.shopcore.core.",
            "com.y271727uy.shopcore.integration.",
            "com.y271727uy.shopcore.gameplay.");

    /** Code that builds shops, as class files under the mod's root package. */
    private static final List<String> SHOP_BUILDERS = List.of(
            "text/TestShopBlock.class",
            "text/TestShopBlockEntity.class",
            "text/TestShopRegistry.class",
            "gameplay/shop/monstercanteen/MonsterCanteenRegistry.class",
            "gameplay/shop/monstercanteen/MonsterCanteenMenu.class",
            "item/card/BankCardItem.class",
            "client/PriceTooltipHandler.class");

    @Test
    void shopBuildingCodeUsesOnlyTheApi() throws IOException {
        for (String resource : SHOP_BUILDERS) {
            String bytecode = classBytes(resource);
            assertTrue(!bytecode.contains("com/y271727uy/shopcore/core/"), resource + " reaches into core");
            assertTrue(!bytecode.contains("com/y271727uy/shopcore/integration/"), resource + " reaches into an integration");
        }
    }

    @Test
    void publicApiExposesNoImplementationTypes() throws IOException, URISyntaxException, ClassNotFoundException {
        Path classes = Path.of(ShopcoreApi.class.getProtectionDomain().getCodeSource().getLocation().toURI());
        Path apiRoot = classes.resolve("com/y271727uy/shopcore/api");
        List<String> leaks = new ArrayList<>();
        List<Path> classFiles;
        try (Stream<Path> walk = Files.walk(apiRoot)) {
            classFiles = walk.filter(path -> path.toString().endsWith(".class")).toList();
        }
        assertTrue(classFiles.size() > 20, "API classes found under " + apiRoot);
        for (Path file : classFiles) {
            String name = classes.relativize(file).toString().replace('\\', '/').replace('/', '.');
            name = name.substring(0, name.length() - ".class".length());
            Class<?> type = Class.forName(name, false, ApiBoundaryTest.class.getClassLoader());
            if (!Modifier.isPublic(type.getModifiers()) || type.isSynthetic() || type.isAnonymousClass()) {
                continue;
            }
            for (Method method : type.getDeclaredMethods()) {
                if (exposed(method.getModifiers()) && !method.isSynthetic()) {
                    check(leaks, type, method.getName(), method.getGenericReturnType());
                    for (Type parameter : method.getGenericParameterTypes()) {
                        check(leaks, type, method.getName(), parameter);
                    }
                }
            }
            for (Constructor<?> constructor : type.getDeclaredConstructors()) {
                if (exposed(constructor.getModifiers())) {
                    for (Type parameter : constructor.getGenericParameterTypes()) {
                        check(leaks, type, "<init>", parameter);
                    }
                }
            }
            for (Field field : type.getDeclaredFields()) {
                if (exposed(field.getModifiers())) {
                    check(leaks, type, field.getName(), field.getGenericType());
                }
            }
        }
        assertTrue(leaks.isEmpty(), "Public API exposes implementation types:\n" + String.join("\n", leaks));
    }

    private static boolean exposed(int modifiers) {
        return Modifier.isPublic(modifiers) || Modifier.isProtected(modifiers);
    }

    private static void check(List<String> leaks, Class<?> owner, String member, Type type) {
        String typeName = type.getTypeName();
        for (String implementation : IMPLEMENTATION_PACKAGES) {
            if (typeName.contains(implementation)) {
                leaks.add(owner.getName() + "#" + member + " -> " + typeName);
                return;
            }
        }
    }

    private static String classBytes(String resource) throws IOException {
        try (InputStream stream = ApiBoundaryTest.class.getResourceAsStream("/com/y271727uy/shopcore/" + resource)) {
            assertNotNull(stream, "class file " + resource);
            return new String(stream.readAllBytes(), StandardCharsets.ISO_8859_1);
        }
    }
}
