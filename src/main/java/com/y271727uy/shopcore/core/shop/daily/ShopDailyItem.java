package com.y271727uy.shopcore.core.shop.daily;

import net.minecraft.ChatFormatting;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

/**
 * The daily report of one shop definition, read by using the item. Every shop shares the same template: the
 * title and news lines are ShopCore's {@code shop_daily} translations with the shop's name
 * ({@code ShopDefinition#displayName()}) filled in, so a shop only needs its {@code shop.<namespace>.<path>} name
 * translation; no model or code of its own.
 */
@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public final class ShopDailyItem extends Item {
    private static final List<ShopDailyItem> ALL = new ArrayList<>();

    private final ResourceLocation shopId;
    private final Supplier<Component> shopName;

    public ShopDailyItem(Properties properties, ResourceLocation shopId, Supplier<Component> shopName) {
        super(properties);
        this.shopId = Objects.requireNonNull(shopId, "shopId");
        this.shopName = Objects.requireNonNull(shopName, "shopName");
        synchronized (ALL) {
            ALL.add(this);
        }
    }

    /** Every daily item created so far; the client gives the ones without a model of their own the shared one. */
    public static List<ShopDailyItem> all() {
        synchronized (ALL) {
            return List.copyOf(ALL);
        }
    }

    public ResourceLocation shopId() {
        return shopId;
    }

    private Component shopName() {
        return shopName.get();
    }

    @Override
    public Component getName(ItemStack stack) {
        return Component.translatable("item.shopcore.shop_daily", shopName());
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
        }
        long currentDay = ShopDailySavedData.currentDay(serverPlayer.serverLevel());
        ShopDailySavedData.DailyEdition edition = ShopDailySavedData.get(serverPlayer.serverLevel(), shopId)
                .getOrCreateEdition(currentDay, serverPlayer.getRandom());
        Component shop = shopName();
        serverPlayer.displayClientMessage(getName(stack).copy().withStyle(ChatFormatting.GOLD, ChatFormatting.BOLD), false);
        for (ShopDailySavedData.NewsEntry entry : edition.entries()) {
            serverPlayer.displayClientMessage(line(entry, shop), false);
        }
        return InteractionResultHolder.sidedSuccess(stack, false);
    }

    private static Component line(ShopDailySavedData.NewsEntry entry, Component shop) {
        String key = "message.shopcore.shop_daily.";
        return switch (entry.type()) {
            case POPULAR -> Component.translatable(key + "popular", itemName(entry.itemId()), shop).withStyle(ChatFormatting.GREEN);
            case OVERSUPPLIED -> Component.translatable(key + "oversupplied", itemName(entry.itemId()), shop).withStyle(ChatFormatting.RED);
            case STABLE -> Component.translatable(key + "stable").withStyle(ChatFormatting.DARK_GRAY);
            case SPOILED_FOOD -> Component.translatable(key + "spoiled_food", shop).withStyle(ChatFormatting.RED);
            case FILLER -> Component.translatable(key + "filler." + entry.count()).withStyle(ChatFormatting.GRAY);
        };
    }

    private static Component itemName(ResourceLocation itemId) {
        Item item = BuiltInRegistries.ITEM.get(itemId);
        return item == Items.AIR && !itemId.equals(BuiltInRegistries.ITEM.getKey(item))
                ? Component.literal(itemId.toString()) : item.getDescription();
    }
}
