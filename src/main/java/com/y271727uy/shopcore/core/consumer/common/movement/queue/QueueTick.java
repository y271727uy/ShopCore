package com.y271727uy.shopcore.core.consumer.common.movement.queue;

import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.ConsumerMemory;
import com.y271727uy.shopcore.core.consumer.common.ConsumerNavigator;

import java.util.List;
import java.util.Objects;

/** Per-tick inputs shared by every queue script. */
public record QueueTick(
        List<ConsumerActor> consumers,
        ConsumerNavigator navigator,
        ConsumerMemory memory,
        boolean shopOpen,
        long gameTime
) {
    public QueueTick {
        consumers = List.copyOf(Objects.requireNonNull(consumers, "consumers"));
        Objects.requireNonNull(navigator, "navigator");
        Objects.requireNonNull(memory, "memory");
        if (gameTime < 0L) {
            throw new IllegalArgumentException("gameTime cannot be negative");
        }
    }
}
