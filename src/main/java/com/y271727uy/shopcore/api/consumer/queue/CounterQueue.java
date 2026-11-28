package com.y271727uy.shopcore.api.consumer.queue;

import net.minecraft.core.BlockPos;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * A counter queue: one service spot at the counter and fixed queue spots, each a block. The first consumer walks
 * to the service spot, the next ones fill the queue spots in order (extra consumers wait on the last one), and
 * closing the shop sends everyone away at once.
 * <p>
 * Spots are shop-local block offsets in the same frame as {@link LinearQueue}: the shop block is (0, 0, 0) and +z
 * points away from the shop's front, so (0, 0, 1) is the block directly behind the counter. Consumers spawn at
 * {@code spawn}; the entrance counts as clear once nobody stands within one block of it.
 * {@link #standard()} lines three consumers up straight behind the one being served.
 *
 * @param serviceSpot     where the consumer being served stands
 * @param queueSpots      where the waiting consumers stand, nearest the counter first; may be empty
 * @param spawn           where consumers appear
 * @param moveSpeed       walking speed multiplier
 * @param arrivalDistance per-axis tolerance for reaching a spot
 */
public record CounterQueue(BlockPos serviceSpot, List<BlockPos> queueSpots, BlockPos spawn, double moveSpeed,
                           double arrivalDistance) implements ConsumerQueue {
    private static final CounterQueue STANDARD = straight(3);

    public CounterQueue {
        serviceSpot = Objects.requireNonNull(serviceSpot, "serviceSpot").immutable();
        queueSpots = Objects.requireNonNull(queueSpots, "queueSpots").stream()
                .map(spot -> Objects.requireNonNull(spot, "queue spot").immutable()).toList();
        spawn = Objects.requireNonNull(spawn, "spawn").immutable();
        if (!Double.isFinite(moveSpeed) || moveSpeed <= 0.0D) {
            throw new IllegalArgumentException("moveSpeed must be positive");
        }
        if (!Double.isFinite(arrivalDistance) || arrivalDistance <= 0.0D) {
            throw new IllegalArgumentException("arrivalDistance must be positive");
        }
    }

    /** Service directly behind the counter, three queue spots straight behind it, spawn three blocks further. */
    public static CounterQueue standard() {
        return STANDARD;
    }

    /**
     * Service directly behind the counter and {@code queueLength} spots in a straight line behind it; consumers
     * spawn three blocks past the last spot.
     */
    public static CounterQueue straight(int queueLength) {
        if (queueLength < 0) {
            throw new IllegalArgumentException("queueLength cannot be negative");
        }
        List<BlockPos> queue = new ArrayList<>();
        for (int i = 0; i < queueLength; i++) {
            queue.add(new BlockPos(0, 0, 2 + i));
        }
        return new CounterQueue(new BlockPos(0, 0, 1), queue, new BlockPos(0, 0, 4 + queueLength), 1.0D, 0.08D);
    }

    public CounterQueue withServiceSpot(BlockPos serviceSpot) {
        return new CounterQueue(serviceSpot, queueSpots, spawn, moveSpeed, arrivalDistance);
    }

    public CounterQueue withQueueSpots(List<BlockPos> queueSpots) {
        return new CounterQueue(serviceSpot, queueSpots, spawn, moveSpeed, arrivalDistance);
    }

    public CounterQueue withSpawn(BlockPos spawn) {
        return new CounterQueue(serviceSpot, queueSpots, spawn, moveSpeed, arrivalDistance);
    }

    public CounterQueue withMoveSpeed(double moveSpeed) {
        return new CounterQueue(serviceSpot, queueSpots, spawn, moveSpeed, arrivalDistance);
    }
}
