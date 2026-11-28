package com.y271727uy.shopcore.core.shop.opening.rule;

import com.y271727uy.shopcore.core.menu.MenuItemCandidates;
import com.y271727uy.shopcore.core.order.ShopListing;
import com.y271727uy.shopcore.core.shop.opening.AbstractShopOpeningRule;
import com.y271727uy.shopcore.core.shop.opening.ShopOpeningContext;
import com.y271727uy.shopcore.core.shop.opening.ShopOpeningResult;
import com.y271727uy.shopcore.core.shop.opening.ShopOpeningRules;
import net.minecraft.world.item.ItemStack;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/** At least {@code minCount} enabled listings with a candidate item passing {@code item}. */
public class MinMatchingListingCountRule extends AbstractShopOpeningRule {
    private final int minCount;
    private final Predicate<ItemStack> item;

    public MinMatchingListingCountRule(int minCount, Predicate<ItemStack> item) {
        super(ShopOpeningRules.MIN_MATCHING_LISTING_COUNT, ShopOpeningRules.REASON_NOT_ENOUGH_MATCHING_LISTINGS);
        if (minCount < 0) {
            throw new IllegalArgumentException("minCount cannot be negative");
        }
        this.minCount = minCount;
        this.item = Objects.requireNonNull(item, "item");
    }

    @Override
    public ShopOpeningResult validate(ShopOpeningContext context) {
        int count = 0;
        for (ShopListing listing : context.listings()) {
            if (listing.enabled() && hasMatchingCandidate(listing)) {
                count++;
            }
        }
        return count >= minCount ? pass() : fail(minCount, count);
    }

    private boolean hasMatchingCandidate(ShopListing listing) {
        List<ItemStack> candidates;
        try {
            candidates = MenuItemCandidates.resolve(listing.menuId());
        } catch (IllegalArgumentException ignored) {
            return false;
        }
        for (ItemStack candidate : candidates) {
            if (!candidate.isEmpty() && item.test(candidate)) {
                return true;
            }
        }
        return false;
    }
}
