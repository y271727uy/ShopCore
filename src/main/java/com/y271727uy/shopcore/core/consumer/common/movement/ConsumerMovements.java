package com.y271727uy.shopcore.core.consumer.common.movement;

import com.y271727uy.shopcore.api.component.consumer.LinearQueue;
import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.movement.queue.CounterQueueLayout;
import com.y271727uy.shopcore.core.consumer.common.movement.queue.CounterQueueMovement;
import com.y271727uy.shopcore.core.consumer.common.movement.queue.HorizontalQueueLayout;
import com.y271727uy.shopcore.core.consumer.common.movement.queue.HorizontalQueueMovement;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.function.Predicate;

/** Factory methods for the built-in queue scripts. */
public final class ConsumerMovements {
    private ConsumerMovements() {
    }

    /** The test-shop preset: {@link HorizontalQueueLayout#standard}. */
    public static ConsumerMovement horizontalQueue(BlockPos origin, Direction facing) {
        return horizontalQueue(HorizontalQueueLayout.standard(origin, facing));
    }

    /** The queue a shop configured through {@link LinearQueue}, for a shop at {@code origin} facing {@code facing}. */
    public static ConsumerMovement horizontalQueue(BlockPos origin, Direction facing, LinearQueue queue) {
        return horizontalQueue(HorizontalQueueLayout.of(origin, facing, queue));
    }

    public static ConsumerMovement horizontalQueue(HorizontalQueueLayout layout) {
        return new HorizontalQueueMovement(layout);
    }

    /** Counter queue with shop-selected spawning and admission rules. */
    public static ConsumerMovement counterQueue(CounterQueueLayout layout, Vec3 spawnPosition,
                                                Predicate<List<ConsumerActor>> entranceClear) {
        return new CounterQueueMovement(layout, spawnPosition, entranceClear);
    }
}
