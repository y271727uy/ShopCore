package com.y271727uy.shopcore.integration.kubejs;

import com.y271727uy.shopcore.api.ShopcoreApi;
import com.y271727uy.shopcore.api.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.consumer.QueueConsumers;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.consumer.queue.LinearQueue;
import com.y271727uy.shopcore.api.economic.checkout.CheckoutInput;
import com.y271727uy.shopcore.api.economic.checkout.ShopcoreCheckout;
import com.y271727uy.shopcore.api.economic.currency.ShopcoreCurrency;
import com.y271727uy.shopcore.api.economic.price.ShopcorePrices;
import com.y271727uy.shopcore.api.economic.tax.ShopcoreTax;
import com.y271727uy.shopcore.api.factory.ShopPresets;
import com.y271727uy.shopcore.api.gameplay.sellingbin.SellingBinMarket;
import com.y271727uy.shopcore.api.menu.AcceptedItems;
import com.y271727uy.shopcore.api.menu.MenuListing;
import com.y271727uy.shopcore.api.menu.MenuSource;
import com.y271727uy.shopcore.api.menu.ShopcoreMenus;
import com.y271727uy.shopcore.api.order.book.OrderStatus;
import com.y271727uy.shopcore.api.order.delivery.FoodFreshness;
import com.y271727uy.shopcore.api.order.generation.OrderSettings;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.shop.daily.ShopDailies;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import com.y271727uy.shopcore.api.shop.runtime.ShopcoreShops;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopClosedEvent;
import com.y271727uy.shopcore.integration.kubejs.block.ShopBlockBuilder;
import com.y271727uy.shopcore.integration.kubejs.event.ShopcoreKubeEventForwarder;
import com.y271727uy.shopcore.integration.kubejs.event.ShopcoreKubeEvents;
import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.registry.RegistryInfo;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import net.minecraft.core.BlockPos;
import net.minecraftforge.common.MinecraftForge;

/**
 * ShopCore's KubeJS plugin, loaded by KubeJS from {@code kubejs.plugins.txt}; never touched when KubeJS is absent.
 * <ul>
 *   <li>the public shop parts as script globals ({@link #registerBindings}),</li>
 *   <li>the {@code shopcore:shop} block type for startup scripts ({@link ShopBlockBuilder}),</li>
 *   <li>the {@code ShopCoreEvents} server events ({@link ShopcoreKubeEvents}).</li>
 * </ul>
 * Scripts see exactly the public API: whatever {@code api} offers, and nothing of {@code core}.
 */
public class ShopcoreKubeJSPlugin extends KubeJSPlugin {
    @Override
    public void init() {
        RegistryInfo.BLOCK.addType(ShopBlockBuilder.TYPE, ShopBlockBuilder.class, ShopBlockBuilder::new);
        MinecraftForge.EVENT_BUS.register(ShopcoreKubeEventForwarder.class);
    }

    @Override
    public void registerEvents() {
        ShopcoreKubeEvents.GROUP.register();
    }

    @Override
    public void registerBindings(BindingsEvent event) {
        event.add("ShopcoreApi", ShopcoreApi.class);
        // Building shops
        event.add("ShopPresets", ShopPresets.class);
        event.add("ShopDefinition", ShopDefinition.class);
        event.add("OpeningHours", OpeningHours.class);
        event.add("OpeningRule", OpeningRule.class);
        event.add("OrderSettings", OrderSettings.class);
        event.add("AcceptedItems", AcceptedItems.class);
        event.add("MenuSource", MenuSource.class);
        event.add("MenuListing", MenuListing.class);
        event.add("ConsumerSources", ConsumerSources.class);
        event.add("EasyNpcConsumer", EasyNpcConsumer.class);
        event.add("QueueConsumers", QueueConsumers.class);
        event.add("LinearQueue", LinearQueue.class);
        event.add("CounterQueue", CounterQueue.class);
        event.add("BlockPos", BlockPos.class);
        // Running shops and their numbers
        event.add("ShopcoreShops", ShopcoreShops.class);
        event.add("ShopDailies", ShopDailies.class);
        event.add("ShopClosedReason", ShopClosedEvent.Reason.class);
        event.add("OrderStatus", OrderStatus.class);
        event.add("FoodFreshness", FoodFreshness.class);
        // Economy
        event.add("ShopcorePrices", ShopcorePrices.class);
        event.add("ShopcoreMenus", ShopcoreMenus.class);
        event.add("ShopcoreCurrency", ShopcoreCurrency.class);
        event.add("ShopcoreCheckout", ShopcoreCheckout.class);
        event.add("CheckoutInput", CheckoutInput.class);
        event.add("ShopcoreTax", ShopcoreTax.class);
        event.add("SellingBinMarket", SellingBinMarket.class);
    }
}
