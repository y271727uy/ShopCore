package com.y271727uy.shopcore.text;

import com.y271727uy.shopcore.api.shop.ShopBlock;
import com.y271727uy.shopcore.item.card.BankCardItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;

/** Test shop: facing, ticking and removal come from {@link ShopBlock}; this class adds debug interactions. */
public class TestShopBlock extends ShopBlock {
    public TestShopBlock(Properties properties) {
        super(properties);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new TestShopBlockEntity(pos, state);
    }

    @SuppressWarnings("deprecation")
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(level.getBlockEntity(pos) instanceof TestShopBlockEntity testShop)
                || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (player.getItemInHand(hand).getItem() instanceof BankCardItem bankCard) {
            return bankCard.bindShopAccount(testShop, serverPlayer);
        }
        if (player.getItemInHand(hand).is(Items.FEATHER)) {
            serverPlayer.displayClientMessage(testShop.recordNextOrderText(serverPlayer).copy()
                    .withStyle(ChatFormatting.AQUA), false);
            return InteractionResult.CONSUME;
        }
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (!player.isShiftKeyDown()) {
            serverPlayer.displayClientMessage(testShop.statusText().copy().withStyle(ChatFormatting.GRAY), false);
            serverPlayer.displayClientMessage(testShop.activeOrdersText().copy()
                    .withStyle(ChatFormatting.DARK_GRAY), false);
            return InteractionResult.CONSUME;
        }
        boolean opening = testShop.toggleOpenRequested();
        serverPlayer.displayClientMessage(Component.translatable(
                opening ? "test.shopcore.open_requested" : "test.shopcore.close_requested"
        ).copy().withStyle(ChatFormatting.GREEN), false);
        return InteractionResult.CONSUME;
    }
}
