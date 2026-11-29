package com.y271727uy.shopcore.integration.crafttweaker.shop;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import org.openzen.zencode.java.ZenCodeType;

/**
 * {@code mods.shopcore.Shops}: declares shops from {@code #loader shopcore} scripts. Each shop gets a block, its
 * item and daily report, shows up in ShopCore's creative tab and needs no resource files.
 * <pre>{@code
 * #loader shopcore
 * import mods.shopcore.Shops;
 *
 * Shops.linearQueue("fruit_stall")
 *     .name("水果摊")
 *     .accept("minecraft:apple", 4)
 *     .register();
 * }</pre>
 * Ids without a namespace are ShopCore's ({@code shopcore:fruit_stall}). Use plain id strings for items, not
 * brackets: items are not registered yet when these scripts run.
 */
@ZenRegister(loaders = CraftTweakerShops.LOADER)
@ZenCodeType.Name("mods.shopcore.Shops")
public final class CtShops {
    private CtShops() {
    }

    /** A shop whose consumers queue in a line behind the counter (the test shop's setup). */
    @ZenCodeType.Method
    public static CtShopBuilder linearQueue(String id) {
        return new CtShopBuilder(id, false);
    }

    /** A shop whose consumers stand on fixed spots and are served one at a time at the counter. */
    @ZenCodeType.Method
    public static CtShopBuilder counterQueue(String id) {
        return new CtShopBuilder(id, true);
    }
}
