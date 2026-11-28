package com.y271727uy.shopcore.integration.kubejs.event;

import com.y271727uy.shopcore.api.shop.runtime.event.ShopEvent;
import dev.latvian.mods.kubejs.event.EventJS;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

/** A shop event for scripts: {@code shop}, {@code shopId}, {@code level}, {@code pos}. Also used by {@code shopOpened}. */
public class ShopEventJS extends EventJS {
    private final ShopEvent event;

    public ShopEventJS(ShopEvent event) {
        this.event = event;
    }

    /** The shop's block entity. */
    public BlockEntity getShop() {
        return event.shop();
    }

    /** The shop definition id. */
    public ResourceLocation getShopId() {
        return event.shopId();
    }

    public Level getLevel() {
        return event.shop().getLevel();
    }

    public BlockPos getPos() {
        return event.shop().getBlockPos();
    }
}
