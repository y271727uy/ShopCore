package com.y271727uy.shopcore.gameplay.shop.monstercanteen;

import com.y271727uy.shopcore.api.component.menu.AcceptedItems;

public final class MonsterCanteenMenu {
    public static final AcceptedItems ACCEPTED = AcceptedItems.priced()
            .add("minecraft:rotten_flesh", 1)
            .add("minecraft:spider_eye", 1)
            .add("minecraft:pufferfish", 1)
            .add("minecraft:poisonous_potato", 1)
            .build();

    private MonsterCanteenMenu() {
    }
}
