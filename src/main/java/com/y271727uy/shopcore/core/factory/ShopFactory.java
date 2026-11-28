package com.y271727uy.shopcore.core.factory;

import com.y271727uy.shopcore.api.component.consumer.ConsumerQueue;
import com.y271727uy.shopcore.api.component.menu.AcceptedItems;
import com.y271727uy.shopcore.api.component.menu.MenuSource;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.core.consumer.common.movement.ConsumerMovement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;

/**
 * Assembles shops for one pathing mode. Each mode lives in its own subpackage with one implementation;
 * {@link ShopFactories} dispatches to it by the mode's configuration type.
 * <p>
 * Every factory shares the same menu base: by default a shop's menu is the player-recorded one
 * ({@link MenuSource#playerConfigured(AcceptedItems)}), so a caller only says what the consumers accept.
 *
 * @param <Q> the mode's public configuration (a {@link ConsumerQueue})
 */
public interface ShopFactory<Q extends ConsumerQueue> {
    /** The configuration type this factory handles. */
    Class<Q> mode();

    /** The consumers' movement for a shop at {@code origin} facing {@code facing}. */
    ConsumerMovement movement(Q queue, BlockPos origin, Direction facing);

    /** A complete shop of this mode with the given menu. */
    ShopDefinition create(ResourceLocation id, MenuSource menu);

    /** A complete shop of this mode on the default menu base: player-recorded, limited to {@code accepted}. */
    default ShopDefinition create(ResourceLocation id, AcceptedItems accepted) {
        return create(id, MenuSource.playerConfigured(accepted));
    }
}
