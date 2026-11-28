package com.y271727uy.shopcore.integration.kubejs.block;

import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.core.shop.daily.ShopDailyItem;
import dev.latvian.mods.kubejs.registry.BuilderBase;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

/**
 * The daily report item of a {@link ShopBlockBuilder} shop ({@code <id>_daily}). Its name comes from the shared
 * template, and like every daily item it always shows ShopCore's newspaper model.
 */
public class ShopDailyItemBuilder extends BuilderBase<Item> {
    private final transient ShopDefinition definition;

    public ShopDailyItemBuilder(ResourceLocation id, ShopDefinition definition) {
        super(id);
        this.definition = definition;
    }

    @Override
    public RegistryInfo getRegistryType() {
        return RegistryInfo.ITEM;
    }

    @Override
    public Item createObject() {
        return new ShopDailyItem(new Item.Properties().stacksTo(1), definition.id(), definition::displayName);
    }
}
