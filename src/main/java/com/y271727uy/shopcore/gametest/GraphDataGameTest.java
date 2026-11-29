package com.y271727uy.shopcore.gametest;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.gametest.graph.ShopDocPersistenceChecks;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

/**
 * Game tests of the node-graph data ({@code graph.data}). LDLib's field persistence needs a booted game, so these
 * cannot be plain unit tests. This class does not touch LDLib types itself; without LDLib the tests pass as
 * skipped. Run with {@code gradlew runGameTestServer}.
 */
@GameTestHolder(ShopcoreMod.MODID)
@PrefixGameTestTemplate(false)
public final class GraphDataGameTest {
    private static final String TEMPLATE = "empty";

    private GraphDataGameTest() {
    }

    @GameTest(template = TEMPLATE)
    public static void shopDocRoundTrip(GameTestHelper helper) {
        run(helper, ShopDocPersistenceChecks::roundTrip);
    }

    @GameTest(template = TEMPLATE)
    public static void shopDocStoredShape(GameTestHelper helper) {
        run(helper, ShopDocPersistenceChecks::storedShape);
    }

    @GameTest(template = TEMPLATE)
    public static void shopDocDefaults(GameTestHelper helper) {
        run(helper, ShopDocPersistenceChecks::defaults);
    }

    @GameTest(template = TEMPLATE)
    public static void shopDocUnknownTypesSurvive(GameTestHelper helper) {
        run(helper, ShopDocPersistenceChecks::unknownTypesSurvive);
    }

    @GameTest(template = TEMPLATE)
    public static void shopGraphDocumentFiles(GameTestHelper helper) {
        run(helper, ShopDocPersistenceChecks::documentFiles);
    }

    private interface Check {
        void run() throws Exception;
    }

    private static void run(GameTestHelper helper, Check check) {
        if (!ModList.get().isLoaded("ldlib")) {
            helper.succeed();
            return;
        }
        try {
            check.run();
        } catch (Exception e) {
            helper.fail(e.toString());
            return;
        }
        helper.succeed();
    }
}
