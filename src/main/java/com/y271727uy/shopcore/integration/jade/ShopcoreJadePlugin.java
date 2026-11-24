package com.y271727uy.shopcore.integration.jade;

import com.y271727uy.shopcore.block.SellingBinBlock;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class ShopcoreJadePlugin implements IWailaPlugin {
    public void register(IWailaCommonRegistration registration) {
    }

    public void registerClient(IWailaClientRegistration registration) {
        // SellingBin provider
        registration.registerBlockComponent(SellingBinTooltipProvider.INSTANCE, SellingBinBlock.class);

        // Shop reputation: registered for every block; the provider itself filters with ShopcoreShops.isShop,
        // so any block whose entity is a ShopRuntimeHost gets it without per-shop registration.
        registration.registerBlockComponent(ShopReputationTooltipProvider.INSTANCE, Block.class);
    }
}
