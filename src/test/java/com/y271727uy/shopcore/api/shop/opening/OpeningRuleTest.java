package com.y271727uy.shopcore.api.shop.opening;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;

class OpeningRuleTest {
    @Test
    void factoriesBuildTheMatchingRule() {
        assertEquals(new OpeningRule.MinListings(2), OpeningRule.minListings(2));
        assertEquals(new OpeningRule.MinNonSauceListings(1), OpeningRule.minNonSauceListings(1));
        OpeningRule matching = OpeningRule.minListingsMatching(3, stack -> true);
        assertInstanceOf(OpeningRule.MinMatchingListings.class, matching);
        assertEquals(3, ((OpeningRule.MinMatchingListings) matching).count());
    }

    @Test
    void negativeCountsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> OpeningRule.minListings(-1));
        assertThrows(IllegalArgumentException.class, () -> OpeningRule.minNonSauceListings(-1));
        assertThrows(IllegalArgumentException.class, () -> OpeningRule.minListingsMatching(-1, stack -> true));
        assertThrows(NullPointerException.class, () -> OpeningRule.minListingsMatching(1, null));
    }
}
