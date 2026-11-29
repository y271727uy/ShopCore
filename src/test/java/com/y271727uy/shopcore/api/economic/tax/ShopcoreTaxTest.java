package com.y271727uy.shopcore.api.economic.tax;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ShopcoreTaxTest {
    @Test
    void untaxedUpToOneThousand() {
        TaxQuote quote = ShopcoreTax.calculate(1_000L);
        assertEquals(0, quote.taxRatePercent());
        assertEquals(0L, quote.taxAmount());
        assertEquals(1_000L, quote.netAmount());
    }

    @Test
    void fivePercentUpToFiveThousand() {
        TaxQuote quote = ShopcoreTax.calculate(2_000L);
        assertEquals(5, quote.taxRatePercent());
        assertEquals(100L, quote.taxAmount());
        assertEquals(1_900L, quote.netAmount());
        assertEquals(5, ShopcoreTax.calculate(5_000L).taxRatePercent());
    }

    @Test
    void fifteenPercentAboveFiveThousand() {
        TaxQuote quote = ShopcoreTax.calculate(10_000L);
        assertEquals(15, quote.taxRatePercent());
        assertEquals(1_500L, quote.taxAmount());
        assertEquals(8_500L, quote.netAmount());
    }

    @Test
    void exemptSellersPayNothing() {
        TaxQuote quote = ShopcoreTax.calculate(10_000L, true);
        assertTrue(quote.exempt());
        assertEquals(0L, quote.taxAmount());
        assertEquals(10_000L, quote.netAmount());
    }

    @Test
    void negativeAmountsCountAsZero() {
        TaxQuote quote = ShopcoreTax.calculate(-50L);
        assertEquals(0L, quote.grossAmount());
        assertEquals(0L, quote.netAmount());
    }
}
