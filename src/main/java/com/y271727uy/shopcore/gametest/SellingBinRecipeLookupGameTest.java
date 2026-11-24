package com.y271727uy.shopcore.gametest;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.all.ModRecipes;
import com.y271727uy.shopcore.recipe.SellingBinRecipe;
import com.y271727uy.shopcore.recipe.SellingBinRecipeLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Verifies that {@link SellingBinRecipeLookup} (computatio multiset index) returns exactly what the vanilla
 * linear {@code RecipeManager#getRecipeFor} returns. Run with {@code gradlew runGameTestServer}.
 */
@GameTestHolder(ShopcoreMod.MODID)
@PrefixGameTestTemplate(false)
public final class SellingBinRecipeLookupGameTest {
    private static final String TEMPLATE = "empty";
    private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();

    private SellingBinRecipeLookupGameTest() {
    }

    /** Every registered item, at stack sizes 1 and max: indexed lookup must equal the vanilla lookup. */
    @GameTest(template = TEMPLATE)
    public static void indexMatchesVanillaForEveryItem(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        SellingBinRecipeLookup.invalidate();

        List<String> mismatches = new ArrayList<>();
        int checked = 0;
        int matched = 0;
        for (Item item : BuiltInRegistries.ITEM) {
            if (item == Items.AIR) {
                continue;
            }
            for (int count : new int[]{1, item.getMaxStackSize()}) {
                ItemStack stack = new ItemStack(item, count);
                Optional<ResourceLocation> expected = vanilla(level, stack).map(SellingBinRecipe::getId);
                Optional<ResourceLocation> actual = SellingBinRecipeLookup.find(level, stack).map(SellingBinRecipe::getId);
                checked++;
                if (expected.isPresent()) {
                    matched++;
                }
                if (!expected.equals(actual) && mismatches.size() < 10) {
                    mismatches.add(BuiltInRegistries.ITEM.getKey(item) + " x" + count
                            + ": vanilla=" + expected.orElse(null) + " index=" + actual.orElse(null));
                }
            }
        }

        int recipeCount = level.getRecipeManager().getAllRecipesFor(ModRecipes.SELLING_BIN_RECIPE_TYPE.get()).size();
        LOGGER.info("[gametest] selling-bin lookup: {} stacks checked, {} matched a recipe, {} recipes loaded",
                checked, matched, recipeCount);
        if (!mismatches.isEmpty()) {
            helper.fail("Indexed lookup differs from vanilla: " + String.join("; ", mismatches));
            return;
        }
        if (recipeCount > 0 && matched == 0) {
            helper.fail(recipeCount + " selling-bin recipes loaded but no item matched any of them");
            return;
        }
        helper.succeed();
    }

    /** Empty stack never matches; invalidate() followed by a rebuild gives the same answer. */
    @GameTest(template = TEMPLATE)
    public static void emptyStackAndRebuild(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        helper.assertTrue(SellingBinRecipeLookup.find(level, ItemStack.EMPTY).isEmpty(), "empty stack matched a recipe");

        for (SellingBinRecipe recipe : level.getRecipeManager().getAllRecipesFor(ModRecipes.SELLING_BIN_RECIPE_TYPE.get())) {
            for (ItemStack choice : recipe.input.getItems()) {
                if (choice.isEmpty()) {
                    continue;
                }
                Optional<ResourceLocation> before = SellingBinRecipeLookup.find(level, choice).map(SellingBinRecipe::getId);
                SellingBinRecipeLookup.invalidate();
                Optional<ResourceLocation> after = SellingBinRecipeLookup.find(level, choice).map(SellingBinRecipe::getId);
                helper.assertTrue(before.equals(after), "rebuild changed result for " + choice);
                helper.assertTrue(before.equals(vanilla(level, choice).map(SellingBinRecipe::getId)),
                        "input choice " + choice + " of " + recipe.getId() + " differs from vanilla");
            }
        }
        helper.succeed();
    }

    private static Optional<SellingBinRecipe> vanilla(ServerLevel level, ItemStack stack) {
        return level.getRecipeManager().getRecipeFor(
                ModRecipes.SELLING_BIN_RECIPE_TYPE.get(),
                new SellingBinRecipe.RecipeInput(List.of(stack)),
                level
        );
    }
}
