package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;

/**
 * A {@code LinearQueue}. Field defaults equal {@code LinearQueue.standard()}; a doc left at the defaults is written
 * to scripts as the plain preset.
 */
public class LinearQueueDoc extends QueueDoc {
    @Persisted
    public int serviceSlots = 1;
    @Persisted
    public double spawnX = 8.0D;
    @Persisted
    public double serviceStartX = 0.5D;
    @Persisted
    public double exitX = -10.0D;
    @Persisted
    public double lineZ = 1.5D;
    @Persisted
    public double queueSpacing = 1.0D;
    @Persisted
    public double moveSpeed = 1.0D;
    @Persisted
    public double arrivalDistance = 0.08D;
}
