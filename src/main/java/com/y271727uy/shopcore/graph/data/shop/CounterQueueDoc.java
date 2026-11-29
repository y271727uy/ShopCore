package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;

/**
 * A {@code CounterQueue.straight(length)}. Free-form counter geometry is left out until the counter queue's look
 * is settled; it can be added later as more fields without breaking stored docs.
 */
public class CounterQueueDoc extends QueueDoc {
    /** Queue spots behind the service spot; 3 equals {@code CounterQueue.standard()}. */
    @Persisted
    public int length = 3;
}
