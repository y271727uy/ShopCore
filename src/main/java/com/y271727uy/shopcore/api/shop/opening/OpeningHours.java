package com.y271727uy.shopcore.api.shop.opening;

/**
 * When a shop does business. The player's open request (toggled at the shop) is the will to do business;
 * the opening hours decide when the shop actually opens. A shop with its open request on opens automatically
 * when its hours begin and closes when they end (cancelling active orders, consumers leave), then reopens
 * the next time, until the player turns the request off.
 * <p>
 * Day is game time 0..11999 of each day, night is 12000..23999.
 */
public enum OpeningHours {
    /** Open whenever the player requests it. */
    ALL_DAY,
    /** Open during the day only. */
    DAY,
    /** Open during the night only. */
    NIGHT
}
