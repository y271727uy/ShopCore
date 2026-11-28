package com.y271727uy.shopcore.api.economic.tax;

import com.y271727uy.shopcore.core.economic.tax.Tax;

/**
 * ShopCore's sale tax, the one selling bins withhold before paying a bound account. Progressive by settlement
 * size: up to 1000 untaxed, up to 5000 at 5%, above that 15%; exempt sellers pay nothing.
 */
public final class ShopcoreTax {
    private ShopcoreTax() {
    }

    /** The tax on a settlement of {@code grossAmount}; negative amounts count as zero. */
    public static TaxQuote calculate(long grossAmount, boolean exempt) {
        return quote(Tax.calculate(grossAmount, exempt));
    }

    /** The tax on a settlement of {@code grossAmount} for a seller who is not exempt. */
    public static TaxQuote calculate(long grossAmount) {
        return calculate(grossAmount, false);
    }

    private static TaxQuote quote(Tax.TaxResult result) {
        return new TaxQuote(result.grossAmount(), result.taxRatePercent(), result.taxAmount(), result.netAmount(),
                result.exempt());
    }
}
