package com.y271727uy.shopcore.api.economic.tax;

/**
 * The tax on one settlement.
 *
 * @param grossAmount    the amount before tax, never negative
 * @param taxRatePercent the rate applied, in whole percent (0 when exempt or below the first threshold)
 * @param taxAmount      the tax withheld, rounded down
 * @param netAmount      what the seller receives: {@code grossAmount - taxAmount}
 * @param exempt         whether the seller was tax exempt (e.g. a premium bank card)
 */
public record TaxQuote(long grossAmount, int taxRatePercent, long taxAmount, long netAmount, boolean exempt) {
}
