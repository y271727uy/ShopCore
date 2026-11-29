package com.y271727uy.shopcore.integration.crafttweaker.shop;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.zencode.scriptrun.ScriptRunConfiguration;
import com.mojang.logging.LogUtils;
import com.y271727uy.shopcore.core.shop.scripted.ScriptedShopPack;
import com.y271727uy.shopcore.core.shop.scripted.ScriptedShops;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

/**
 * Runs the {@code #loader shopcore} scripts inside the block registry event (after CraftTweaker set itself up in
 * its constructor, before any registry froze) and registers the shops they declared. Only touched when
 * CraftTweaker is loaded.
 */
public final class CraftTweakerShops {
    public static final String LOADER = "shopcore";
    public static final ResourceLocation LOAD_SOURCE = new ResourceLocation("shopcore", "registry");

    private static final Logger LOGGER = LogUtils.getLogger();
    private static boolean scriptsRan;

    private CraftTweakerShops() {
    }

    /** Hooks registration (and, on the client, the generated asset pack) to the mod bus. */
    public static void register(IEventBus modBus) {
        modBus.addListener(CraftTweakerShops::onRegister);
        if (FMLEnvironment.dist == Dist.CLIENT) {
            modBus.addListener(ScriptedShopPack::addPackFinder);
        }
    }

    private static void onRegister(RegisterEvent event) {
        event.register(Registries.BLOCK, helper -> {
            runScripts();
            ScriptedShops.registerBlocks(helper);
        });
        event.register(Registries.ITEM, ScriptedShops::registerItems);
        event.register(Registries.BLOCK_ENTITY_TYPE, ScriptedShops::registerBlockEntityTypes);
    }

    private static void runScripts() {
        if (scriptsRan) {
            return;
        }
        scriptsRan = true;
        try {
            CraftTweakerAPI.getScriptRunManager()
                    .createScriptRun(new ScriptRunConfiguration(LOADER, LOAD_SOURCE, ScriptRunConfiguration.RunKind.EXECUTE))
                    .execute();
        } catch (Throwable throwable) {
            LOGGER.error("ShopCore could not run the '#loader {}' CraftTweaker scripts", LOADER, throwable);
        }
        LOGGER.info("ShopCore registered {} shops from CraftTweaker scripts", ScriptedShops.all().size());
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ScriptedShopPack.generate();
        }
    }
}
