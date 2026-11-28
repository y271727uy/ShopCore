package com.y271727uy.shopcore.api.shop.runtime;

/** Outcome of {@link ShopcoreShops#toggleOpen}. */
public enum ShopToggleResult {
    /** The open request is now on ("营业中"). */
    OPENED,
    /** The open request is now off ("店铺已打烊"). */
    CLOSED,
    /** Refused: the effective menu is empty ("请设置有效菜单"). */
    MENU_INVALID,
    /** Refused: outside the shop's opening hours ("未在营业时间内"). */
    OUTSIDE_HOURS,
    /** The block entity is not a shop. */
    NOT_A_SHOP
}
