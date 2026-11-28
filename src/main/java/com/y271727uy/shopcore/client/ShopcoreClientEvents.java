package com.y271727uy.shopcore.client;

import com.mojang.datafixers.util.Either;
import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.all.ModBlockEntities;
import com.y271727uy.shopcore.all.ModMenus;
import com.y271727uy.shopcore.client.order.OrderPromptClientState;
import com.y271727uy.shopcore.client.order.OrderPromptHudRenderer;
import com.y271727uy.shopcore.client.sellingbin.SellingBinClientPriceCache;
import com.y271727uy.shopcore.client.sellingbin.SellingBinClientPriceHelper;
import com.y271727uy.shopcore.client.render.blockentity.SellingBinBlockEntityRenderer;
import com.y271727uy.shopcore.client.render.model.SellingBinModel;
import com.y271727uy.shopcore.client.screen.SellingBinScreen;
import com.y271727uy.shopcore.client.screen.ShopMenuConfigScreen;
import com.y271727uy.shopcore.integration.jei.tooltip.SellingBinClientTooltipComponent;
import com.y271727uy.shopcore.integration.jei.tooltip.SellingBinTooltipComponent;
import com.y271727uy.shopcore.core.shop.daily.ShopDailyItem;
import com.y271727uy.shopcore.recipe.SellingBinRecipeLookup;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.ModelEvent;
import net.minecraftforge.registries.ForgeRegistries;
import java.util.Map;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterClientTooltipComponentFactoriesEvent;
import net.minecraftforge.client.event.RenderGuiOverlayEvent;
import net.minecraftforge.client.event.RecipesUpdatedEvent;
import net.minecraftforge.client.event.RenderTooltipEvent;
import net.minecraftforge.client.gui.overlay.VanillaGuiOverlay;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;

public final class ShopcoreClientEvents {
    private ShopcoreClientEvents() {
    }

    @Mod.EventBusSubscriber(modid = ShopcoreMod.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> {
                MenuScreens.register(ModMenus.SELLING_BIN.get(), SellingBinScreen::new);
                MenuScreens.register(ModMenus.SHOP_MENU_CONFIG.get(), ShopMenuConfigScreen::new);
            });
        }

        @SubscribeEvent
        public static void registerLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
            event.registerLayerDefinition(SellingBinModel.LAYER_LOCATION, SellingBinModel::createBodyLayer);
        }

        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerBlockEntityRenderer(ModBlockEntities.SELLING_BIN.get(), SellingBinBlockEntityRenderer::new);
        }

        @SubscribeEvent
        public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
            event.register(SellingBinTooltipComponent.class, SellingBinClientTooltipComponent::new);
        }

        /** The shared daily report model, baked so shops without an item model of their own can use it. */
        private static final ResourceLocation SHOP_DAILY_MODEL =
                ResourceLocation.fromNamespaceAndPath(ShopcoreMod.MODID, "item/shop_daily");

        @SubscribeEvent
        public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
            event.register(SHOP_DAILY_MODEL);
        }

        /** Daily report items whose shop shipped no item model get the shared newspaper model. */
        @SubscribeEvent
        public static void useSharedDailyModel(ModelEvent.ModifyBakingResult event) {
            Map<ResourceLocation, BakedModel> models = event.getModels();
            BakedModel shared = models.get(SHOP_DAILY_MODEL);
            if (shared == null) {
                return;
            }
            BakedModel missing = models.get(ModelBakery.MISSING_MODEL_LOCATION);
            for (ShopDailyItem item : ShopDailyItem.all()) {
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(item);
                if (id == null) {
                    continue;
                }
                ModelResourceLocation location = new ModelResourceLocation(id, "inventory");
                BakedModel current = models.get(location);
                if (current == null || current == missing) {
                    models.put(location, shared);
                }
            }
        }
    }

    @Mod.EventBusSubscriber(modid = ShopcoreMod.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
    public static final class ForgeBusEvents {
        private ForgeBusEvents() {
        }

        @SubscribeEvent
        public static void onRenderTooltipPre(RenderTooltipEvent.GatherComponents event) {
            SellingBinClientPriceHelper.findRecipe(event.getItemStack()).ifPresent(recipe -> {
                event.getTooltipElements().add(Either.right(
                        new SellingBinTooltipComponent(
                                SellingBinClientPriceHelper.getDisplayInput(recipe, event.getItemStack()),
                                recipe.getInputCount(),
                                SellingBinClientPriceHelper.getDisplayOutput(recipe, event.getItemStack()),
                                SellingBinClientPriceHelper.getPriceText(recipe, event.getItemStack()),
                                SellingBinClientPriceHelper.getSeasonalBonusText(recipe, event.getItemStack())
                        )
                ));
                SellingBinClientPriceHelper.getMerchantInterestTooltip(recipe, event.getItemStack())
                        .ifPresent(tooltip -> event.getTooltipElements().add(Either.left(tooltip)));
            });
        }

        @SubscribeEvent
        public static void onRenderGuiOverlay(RenderGuiOverlayEvent.Post event) {
            OrderPromptHudRenderer.render(event.getGuiGraphics());
            if (event.getOverlay() == VanillaGuiOverlay.HOTBAR.type()) {
                BankBalanceHudRenderer.render(event.getGuiGraphics());
            }
        }

        @SubscribeEvent
        public static void onRecipesUpdated(RecipesUpdatedEvent event) {
            // The client RecipeManager instance is reused across resyncs, so the per-manager index must be dropped.
            SellingBinRecipeLookup.invalidate();
        }

        @SubscribeEvent
        public static void onClientLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
            SellingBinRecipeLookup.invalidate();
            SellingBinClientPriceCache.clear();
            OrderPromptClientState.clear();
        }
    }
}
