package com.y271727uy.shopcore.core.consumer.common.entity;

import com.y271727uy.shopcore.core.consumer.common.runtime.OrderTakingLifecycle;
import com.y271727uy.shopcore.core.order.book.ShopOrderBook;
import com.y271727uy.shopcore.core.order.prompt.overhead.OverheadOrderTakingPresentation;
import com.y271727uy.shopcore.core.order.prompt.screen.PlayerScreenOrderPromptService;
import com.y271727uy.shopcore.core.order.taking.AutomaticOrderTaking;
import com.y271727uy.shopcore.core.order.taking.EntityOrderTakingMemory;
import com.y271727uy.shopcore.core.order.taking.OrderTakingController;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.function.Supplier;

/** Compatibility preset: delayed automatic order taking plus overhead rendering. */
public class OverheadConsumerLifecycle<A extends EntityBackedConsumerActor> extends OrderTakingLifecycle<A> {
    private static final double HUD_CLEAR_RADIUS = 32.0D;

    public OverheadConsumerLifecycle(long waitTicks, Component waitingText,
                                     Supplier<ShopOrderBook> orders, Runnable clearShopPrompts) {
        super(new OrderTakingController<>(new AutomaticOrderTaking(waitTicks, new EntityOrderTakingMemory()),
                new OverheadOrderTakingPresentation<A>(waitingText)), orders, clearShopPrompts);
    }

    public static void clearNearbyPlayerHud(ServerLevel level, BlockPos shopPos) {
        Vec3 center = Vec3.atCenterOf(shopPos);
        for (ServerPlayer player : level.players()) {
            if (player.position().distanceToSqr(center) <= HUD_CLEAR_RADIUS * HUD_CLEAR_RADIUS) {
                PlayerScreenOrderPromptService.clear(player);
            }
        }
    }
}
