package com.y271727uy.shopcore.core.consumer.common.movement.queue;

public record QueueTickResult(int activeCount, int leavingCount, int doneCount) {
    public QueueTickResult {
        if (activeCount < 0 || leavingCount < 0 || doneCount < 0) {
            throw new IllegalArgumentException("queue counts cannot be negative");
        }
    }
}
