package com.y271727uy.shopcore.all;

import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.shop.RegisteredShop;
import com.y271727uy.shopcore.api.shop.ShopRegistrar;
import com.y271727uy.shopcore.core.shop.scripted.ScriptedShops;
import com.y271727uy.shopcore.integration.list.ListCreativeTabCompat;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;

/**
 * 如果安装了list则shopcore不会注册自己的tab，如果安装了就会直接使用list的货币与tab
 */
@Mod.EventBusSubscriber(modid = ShopcoreMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ModCreativeTab {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, ShopcoreMod.MODID);

    private ModCreativeTab() {
    }

    public static void register(IEventBus modBus) {
        if (ListCreativeTabCompat.hostsShopcoreItems()) {
            return;
        }
        TABS.register(ShopcoreMod.MODID, () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup." + ShopcoreMod.MODID))
                .icon(() -> new ItemStack(ModItem.BANK_CARD.get()))
                .displayItems((parameters, output) -> acceptAll(output))
                .build());
        TABS.register(modBus);
    }

    @SubscribeEvent
    public static void onBuildCreativeTabContents(BuildCreativeModeTabContentsEvent event) {
        if (ListCreativeTabCompat.isHostTab(event.getTabKey())) {
            acceptAll(event);
        }
    }

    private static void acceptAll(CreativeModeTab.Output output) {
        output.accept(ModItem.BANK_CARD.get());
        output.accept(ModItem.PREMIUM_BANK_CARD.get());
        output.accept(ModItem.SELLING_BIN.get());
        output.accept(ModItem.IRON_SELLING_BIN.get());
        output.accept(ModItem.GOLD_SELLING_BIN.get());
        output.accept(ModItem.DIAMOND_SELLING_BIN.get());
        output.accept(ModItem.NETHERITE_SELLING_BIN.get());
        output.accept(ModItem.AGRICULTURE_DAILY.get());
        output.accept(ModItem.TEST_SHOP_DAILY.get());
        // Shops declared by scripts (CraftTweaker '#loader shopcore'), whatever their namespace.
        for (ScriptedShops.Entry shop : ScriptedShops.all()) {
            if (shop.item() != null) {
                output.accept(shop.item());
                output.accept(shop.daily());
            }
        }
        // Every shop ShopCore registers through ShopRegistrar, with its daily report; no shop is named here.
        for (RegisteredShop shop : ShopRegistrar.allShops()) {
            if (ShopcoreMod.MODID.equals(shop.item().getId().getNamespace())) {
                output.accept(shop.item().get());
                output.accept(shop.daily().get());
            }
        }
        // Present only when ShopCore registered its own currency (List not installed).
        ModCurrencyItem.acceptAll(output);
    }
}
