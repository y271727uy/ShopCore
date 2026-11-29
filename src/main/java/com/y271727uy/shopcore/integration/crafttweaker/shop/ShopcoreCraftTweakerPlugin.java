package com.y271727uy.shopcore.integration.crafttweaker.shop;

import com.blamejared.crafttweaker.api.plugin.CraftTweakerPlugin;
import com.blamejared.crafttweaker.api.plugin.ICraftTweakerPlugin;
import com.blamejared.crafttweaker.api.plugin.ILoaderRegistrationHandler;
import com.blamejared.crafttweaker.api.plugin.IScriptLoadSourceRegistrationHandler;
import com.blamejared.crafttweaker.api.plugin.IScriptRunModuleConfiguratorRegistrationHandler;
import com.blamejared.crafttweaker.api.zencode.scriptrun.IScriptRunModuleConfigurator;

/**
 * Adds the {@code shopcore} script loader: files starting with {@code #loader shopcore} run while blocks are
 * registered, so they can declare shops (see {@link CtShops}).
 */
@CraftTweakerPlugin("shopcore:shops")
public class ShopcoreCraftTweakerPlugin implements ICraftTweakerPlugin {
    @Override
    public void registerLoaders(ILoaderRegistrationHandler handler) {
        handler.registerLoader(CraftTweakerShops.LOADER);
    }

    /** Every loader needs a module configurator; use the default one CraftTweaker uses for its own loaders. */
    @Override
    public void registerModuleConfigurators(IScriptRunModuleConfiguratorRegistrationHandler handler) {
        handler.registerConfigurator(CraftTweakerShops.LOADER, IScriptRunModuleConfigurator.createDefault("crafttweaker"));
    }

    @Override
    public void registerLoadSource(IScriptLoadSourceRegistrationHandler handler) {
        handler.registerLoadSource(CraftTweakerShops.LOAD_SOURCE);
    }
}
