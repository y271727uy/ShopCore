package com.y271727uy.shopcore.api.shop;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;

import javax.annotation.Nullable;
import com.y271727uy.shopcore.api.shop.runtime.ShopRuntimeHost;
import com.y271727uy.shopcore.api.shop.runtime.ShopStatus;
import com.y271727uy.shopcore.api.shop.runtime.ShopcoreShops;

/**
 * Public base block for shops whose block entity is a {@link ShopRuntimeHost} (usually a {@link ShopBlockEntity}).
 * <p>
 * Provides what every shop block needs: a horizontal {@link #FACING} that faces the placing player and
 * follows rotation/mirroring, a server ticker that drives the runtime, runtime cleanup when the block is
 * removed so consumers leave immediately, and the standard counter interaction:
 * <ul>
 *     <li>right-click: opens the menu screen (player-configured menus) and shows the status in the action bar;</li>
 *     <li>sneak + right-click: opens or closes the shop ({@link ShopcoreShops#toggleOpen}).</li>
 * </ul>
 * Subclasses only create their block entity; override {@link #use} for different interactions.
 * Subclasses adding block state properties must call {@code super.createBlockStateDefinition}.
 */
public abstract class ShopBlock extends BaseEntityBlock {
    public static final DirectionProperty FACING = HorizontalDirectionalBlock.FACING;

    protected ShopBlock(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @SuppressWarnings("deprecation")
    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @SuppressWarnings("deprecation")
    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @SuppressWarnings("deprecation")
    @Override
    public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
        if (state.getBlock() != newState.getBlock() && level instanceof ServerLevel serverLevel
                && level.getBlockEntity(pos) instanceof ShopRuntimeHost host) {
            host.shopRuntime().removed(serverLevel);
        }
        super.onRemove(state, level, pos, newState, isMoving);
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                  BlockEntityType<T> type) {
        if (level.isClientSide) {
            return null;
        }
        return (tickLevel, pos, tickState, blockEntity) -> {
            if (blockEntity instanceof ShopRuntimeHost host && tickLevel instanceof ServerLevel serverLevel) {
                host.shopRuntime().tick(serverLevel);
            }
        };
    }

    @SuppressWarnings("deprecation")
    @Override
    public InteractionResult use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand,
                                 BlockHitResult hit) {
        if (hand != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof ShopRuntimeHost host) || !(player instanceof ServerPlayer serverPlayer)) {
            return InteractionResult.PASS;
        }
        if (player.isShiftKeyDown()) {
            ShopcoreShops.toggleOpen(serverPlayer, blockEntity);
        } else {
            ShopcoreShops.openMenuConfig(serverPlayer, blockEntity, menuTitle(state));
            serverPlayer.displayClientMessage(statusText(state, host.shopRuntime().status()), true);
        }
        return InteractionResult.CONSUME;
    }

    /** Title of the menu screen: "{block name}菜单" by default. */
    protected Component menuTitle(BlockState state) {
        return Component.translatable("container.shopcore.shop_menu", getName());
    }

    /** Action-bar status: "{block name}：营业中 ｜ 顾客 N ｜ 进行中订单 N" by default. */
    protected Component statusText(BlockState state, ShopStatus status) {
        String stateKey = status.open() ? "message.shopcore.shop.opened"
                : status.openRequested() ? "message.shopcore.shop.outside_hours"
                : "message.shopcore.shop.closed";
        return Component.translatable("message.shopcore.shop.status", getName(), Component.translatable(stateKey),
                status.consumers(), status.activeOrders()).withStyle(ChatFormatting.GRAY);
    }

    @SuppressWarnings("deprecation")
    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }
}
