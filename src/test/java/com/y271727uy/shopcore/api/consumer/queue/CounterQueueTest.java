package com.y271727uy.shopcore.api.consumer.queue;

import net.minecraft.core.BlockPos;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class CounterQueueTest {
    @Test
    void standardServesBehindTheCounterWithThreeWaiting() {
        CounterQueue queue = CounterQueue.standard();
        assertEquals(new BlockPos(0, 0, 1), queue.serviceSpot());
        assertEquals(List.of(new BlockPos(0, 0, 2), new BlockPos(0, 0, 3), new BlockPos(0, 0, 4)), queue.queueSpots());
        assertEquals(new BlockPos(0, 0, 7), queue.spawn());
    }

    @Test
    void straightLinesSpotsUpAndSpawnsBeyondThem() {
        CounterQueue queue = CounterQueue.straight(5);
        assertEquals(5, queue.queueSpots().size());
        assertEquals(new BlockPos(0, 0, 6), queue.queueSpots().get(4));
        assertEquals(new BlockPos(0, 0, 9), queue.spawn());
        assertEquals(0, CounterQueue.straight(0).queueSpots().size());
    }

    @Test
    void queueSpotsAreCopied() {
        List<BlockPos> spots = new ArrayList<>(List.of(new BlockPos(1, 0, 2)));
        CounterQueue queue = CounterQueue.standard().withQueueSpots(spots);
        spots.add(new BlockPos(9, 9, 9));
        assertEquals(1, queue.queueSpots().size());
        assertThrows(UnsupportedOperationException.class, () -> queue.queueSpots().add(BlockPos.ZERO));
    }

    @Test
    void rejectsInvalidValues() {
        assertThrows(IllegalArgumentException.class, () -> CounterQueue.straight(-1));
        assertThrows(IllegalArgumentException.class, () -> CounterQueue.standard().withMoveSpeed(0.0D));
        assertThrows(NullPointerException.class, () -> CounterQueue.standard().withSpawn(null));
    }
}
