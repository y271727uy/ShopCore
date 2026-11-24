package com.y271727uy.shopcore.recipe;

import com.y271727uy.computatio.api.multisetindex.FeatureMultiset;
import com.y271727uy.computatio.api.multisetindex.MultisetIndex;
import com.y271727uy.shopcore.all.ModRecipes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraftforge.common.crafting.CompoundIngredient;
import net.minecraftforge.common.crafting.PartialNBTIngredient;
import net.minecraftforge.common.crafting.StrictNBTIngredient;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.WeakHashMap;

/**
 * Indexed replacement for {@code RecipeManager#getRecipeFor(SELLING_BIN_RECIPE_TYPE, ...)}.
 * <p>
 * Vanilla scans every selling-bin recipe and runs {@code Ingredient#test} on each one. Here every recipe is
 * indexed once per input choice by item raw id (computatio {@link MultisetIndex}), so a lookup only tests the
 * few recipes that can accept the stack's item. {@link SellingBinRecipe#matches} is still the final check, so
 * NBT/season rules are unchanged. When several recipes match, the one earliest in the manager's iteration
 * order wins, the same as vanilla's {@code findFirst}.
 * <p>
 * Indexes are cached per {@link RecipeManager} instance (the integrated server and the client keep separate
 * ones) and must be dropped via {@link #invalidate()} whenever recipes reload/resync or tags change.
 */
public final class SellingBinRecipeLookup {
    private static final Map<RecipeManager, Index> CACHE = new WeakHashMap<>();

    private SellingBinRecipeLookup() {
    }

    public static Optional<SellingBinRecipe> find(Level level, ItemStack stack) {
        return find(level.getRecipeManager(), level, stack);
    }

    public static Optional<SellingBinRecipe> find(RecipeManager manager, Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return Optional.empty();
        }
        return Optional.ofNullable(indexFor(manager).find(level, stack));
    }

    public static void invalidate() {
        synchronized (CACHE) {
            CACHE.clear();
        }
    }

    private static Index indexFor(RecipeManager manager) {
        synchronized (CACHE) {
            return CACHE.computeIfAbsent(manager, Index::build);
        }
    }

    /** One indexed input choice of a recipe; {@code order} is the recipe's position in the manager. */
    private record Entry(SellingBinRecipe recipe, int order, FeatureMultiset features) {
    }

    private static final class Index {
        private final MultisetIndex<Entry> byItem;
        /** Recipes with no resolvable input choices; tested linearly so they still behave as before. */
        private final List<Entry> unindexed;

        private Index(MultisetIndex<Entry> byItem, List<Entry> unindexed) {
            this.byItem = byItem;
            this.unindexed = unindexed;
        }

        static Index build(RecipeManager manager) {
            List<Entry> indexed = new ArrayList<>();
            List<Entry> unindexed = new ArrayList<>();
            int order = 0;
            for (SellingBinRecipe recipe : manager.getAllRecipesFor(ModRecipes.SELLING_BIN_RECIPE_TYPE.get())) {
                boolean any = false;
                // Live getItems(), not recipe.getInputChoices(): that array is snapshotted when the recipe is
                // parsed, before the reload's new tags are bound, so tag inputs would be empty/stale there.
                if (hasExhaustiveItems(recipe.input)) {
                    for (ItemStack choice : recipe.input.getItems()) {
                        if (choice.isEmpty()) {
                            continue;
                        }
                        indexed.add(new Entry(recipe, order, itemFeature(choice)));
                        any = true;
                    }
                }
                if (!any) {
                    unindexed.add(new Entry(recipe, order, new FeatureMultiset()));
                }
                order++;
            }
            return new Index(MultisetIndex.build(indexed, Entry::features), List.copyOf(unindexed));
        }

        SellingBinRecipe find(Level level, ItemStack stack) {
            SellingBinRecipe.RecipeInput input = new SellingBinRecipe.RecipeInput(List.of(stack));
            Entry best = null;
            for (Entry entry : byItem.findAll(itemFeature(stack), e -> e.recipe().matches(input, level))) {
                if (best == null || entry.order() < best.order()) {
                    best = entry;
                }
            }
            for (Entry entry : unindexed) {
                if ((best == null || entry.order() < best.order()) && entry.recipe().matches(input, level)) {
                    best = entry;
                }
            }
            return best == null ? null : best.recipe();
        }
    }

    /**
     * Whether every stack accepted by {@code ingredient.test} has its item listed in {@code getItems()}.
     * True for vanilla item/tag ingredients and Forge's NBT ingredients. Third-party ingredients may only
     * list sample items, so they are tested linearly instead of being indexed.
     */
    private static boolean hasExhaustiveItems(Ingredient ingredient) {
        if (ingredient.isVanilla()
                || ingredient instanceof StrictNBTIngredient
                || ingredient instanceof PartialNBTIngredient) {
            return true;
        }
        if (ingredient instanceof CompoundIngredient compound) {
            for (Ingredient child : compound.getChildren()) {
                if (!hasExhaustiveItems(child)) {
                    return false;
                }
            }
            return true;
        }
        return false;
    }

    private static FeatureMultiset itemFeature(ItemStack stack) {
        // Count 1: matching is by item only; the stack-size requirement (inputCount) stays in the caller,
        // exactly like the vanilla lookup this replaces.
        return new FeatureMultiset(1).set(BuiltInRegistries.ITEM.getId(stack.getItem()), 1L);
    }
}
