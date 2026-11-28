package com.y271727uy.shopcore.core.factory;

import com.y271727uy.shopcore.api.consumer.queue.ConsumerQueue;
import com.y271727uy.shopcore.core.consumer.common.movement.ConsumerMovement;
import com.y271727uy.shopcore.core.factory.counter.CounterQueueShopFactory;
import com.y271727uy.shopcore.core.factory.linear.LinearQueueShopFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

import java.util.List;
import java.util.Objects;

/** The built-in shop factories, one per pathing mode. Add a mode by adding its factory here. */
public final class ShopFactories {
    private static final List<ShopFactory<?>> FACTORIES = List.of(LinearQueueShopFactory.INSTANCE,
            CounterQueueShopFactory.INSTANCE);

    private ShopFactories() {
    }

    /** Movement for the shop's configured queue, built by the factory of that pathing mode. */
    public static ConsumerMovement movement(ConsumerQueue queue, BlockPos origin, Direction facing) {
        Objects.requireNonNull(queue, "queue");
        for (ShopFactory<?> factory : FACTORIES) {
            if (factory.mode().isInstance(queue)) {
                return movement(factory, queue, origin, facing);
            }
        }
        throw new IllegalArgumentException("No shop factory for queue mode " + queue.getClass().getName());
    }

    private static <Q extends ConsumerQueue> ConsumerMovement movement(ShopFactory<Q> factory, ConsumerQueue queue,
                                                                       BlockPos origin, Direction facing) {
        return factory.movement(factory.mode().cast(queue), origin, facing);
    }
}
