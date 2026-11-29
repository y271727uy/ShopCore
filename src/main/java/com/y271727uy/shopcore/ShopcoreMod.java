package com.y271727uy.shopcore;

import com.mojang.logging.LogUtils;
import com.y271727uy.shopcore.all.ModBlock;
import com.y271727uy.shopcore.all.ModBlockEntities;
import com.y271727uy.shopcore.all.ModCreativeTab;
import com.y271727uy.shopcore.all.ModCurrencyItem;
import com.y271727uy.shopcore.all.ModItem;
import com.y271727uy.shopcore.all.ModMenus;
import com.y271727uy.shopcore.all.ModRecipes;
import com.y271727uy.shopcore.core.economic.bootstrap.ShopcoreEconomicBootstrap;
import com.y271727uy.shopcore.gameplay.sellingbin.TradeBalanceMultiplierConfig;
import com.y271727uy.shopcore.gameplay.shop.monstercanteen.MonsterCanteenRegistry;
import com.y271727uy.shopcore.network.ModMessages;
import com.y271727uy.shopcore.core.menu.MenuCatalog;
import com.y271727uy.shopcore.core.capability.BlockBindingHooks;
import com.y271727uy.shopcore.text.TestShopRegistry;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.event.server.ServerStartingEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod.EventBusSubscriber;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.event.lifecycle.FMLConstructModEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@SuppressWarnings("removal")
@Mod(ShopcoreMod.MODID)
public class ShopcoreMod {
    public static final String MODID = "shopcore";
    private static final Logger LOGGER = LogUtils.getLogger();

    public ShopcoreMod() {
        var modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        ModBlock.BLOCKS.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        BlockBindingHooks.register(modEventBus);
        ModItem.register(modEventBus);
        ModCurrencyItem.register(modEventBus);
        ModCreativeTab.register(modEventBus);
        ModMenus.register(modEventBus);
        ModRecipes.register(modEventBus);
        TestShopRegistry.register(modEventBus);
        MonsterCanteenRegistry.register(modEventBus);
        if (ModList.get().isLoaded("crafttweaker")) {
            // Shops declared by '#loader shopcore' CraftTweaker scripts; the class is only loaded with CraftTweaker.
            com.y271727uy.shopcore.integration.crafttweaker.shop.CraftTweakerShops.register(modEventBus);
        }
        if (FMLEnvironment.dist == Dist.CLIENT && ModList.get().isLoaded("ldlib")) {
            // Shop graph editor (/shopcore_graph); the class is only loaded on the client with LDLib.
            com.y271727uy.shopcore.graph.editor.ShopGraphClient.register();
        }
        ModMessages.register();
        MinecraftForge.EVENT_BUS.register(this);
    }

    @EventBusSubscriber(modid = MODID, bus = EventBusSubscriber.Bus.MOD)
    public static final class ModLifecycleEvents {
        private ModLifecycleEvents() {
        }

        @SubscribeEvent
        public static void onConstruct(FMLConstructModEvent event) {
            LOGGER.debug("ShopCore mod construction complete");
        }

        @SubscribeEvent
        public static void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(ShopcoreEconomicBootstrap::bootstrap);
        event.enqueueWork(MenuCatalog::clear);
        LOGGER.info("ShopCore economic system initialized");
        }
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        TradeBalanceMultiplierConfig.load();
        LOGGER.info("ShopCore server bootstrap complete");
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        TradeBalanceMultiplierConfig.reset();
    }
}
