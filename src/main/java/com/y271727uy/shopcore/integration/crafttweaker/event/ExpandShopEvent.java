package com.y271727uy.shopcore.integration.crafttweaker.event;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.blamejared.crafttweaker_annotations.annotations.NativeTypeRegistration;
import org.openzen.zencode.java.ZenCodeType;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopEvent;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;

/** Base of the shop events: {@code shop}, {@code shopId}, {@code level}, {@code pos}. */
@ZenRegister
@NativeTypeRegistration(value = ShopEvent.class, zenCodeName = "mods.shopcore.event.ShopEvent")
public final class ExpandShopEvent {
    private ExpandShopEvent() {
    }

    @ZenCodeType.Getter("shop")
    public static BlockEntity getShop(ShopEvent internal) {
        return internal.shop();
    }

    @ZenCodeType.Getter("shopId")
    public static ResourceLocation getShopId(ShopEvent internal) {
        return internal.shopId();
    }

    /** Shop events fire on the server only, so this is always the server level. */
    @ZenCodeType.Getter("level")
    public static ServerLevel getLevel(ShopEvent internal) {
        return (ServerLevel) internal.shop().getLevel();
    }

    @ZenCodeType.Getter("pos")
    public static BlockPos getPos(ShopEvent internal) {
        return internal.shop().getBlockPos();
    }
}
