package com.y271727uy.shopcore.api.consumer;

import net.minecraft.network.chat.Component;

import java.util.Objects;
import com.y271727uy.shopcore.api.consumer.queue.ConsumerQueue;
import com.y271727uy.shopcore.api.consumer.queue.LinearQueue;

/**
 * Consumers that walk a queue and take orders after a delay, shown overhead.
 *
 * @param source where consumers come from; see {@link ConsumerSources}
 * @param queue  how they line up (pathing mode); see {@link ConsumerQueue}
 */
public record QueueConsumers(ConsumerSource source, ConsumerQueue queue, long orderWaitTicks, Component waitingText,
                             String storageKey) {
    /** Easy NPC humanoids (vanilla villagers without Easy NPC) on the standard queue: the test-shop consumers. */
    public QueueConsumers(long orderWaitTicks, Component waitingText, String storageKey) {
        this(ConsumerSources.easyNpc(EasyNpcConsumer.HUMANOID), orderWaitTicks, waitingText, storageKey);
    }

    /** The given consumers on the standard queue. */
    public QueueConsumers(ConsumerSource source, long orderWaitTicks, Component waitingText, String storageKey) {
        this(source, LinearQueue.standard(), orderWaitTicks, waitingText, storageKey);
    }

    public QueueConsumers {
        Objects.requireNonNull(source, "source");
        Objects.requireNonNull(queue, "queue");
        if (orderWaitTicks < 0) throw new IllegalArgumentException("orderWaitTicks cannot be negative");
        waitingText = Objects.requireNonNull(waitingText, "waitingText").copy();
        storageKey = Objects.requireNonNull(storageKey, "storageKey").trim();
        if (storageKey.isEmpty()) throw new IllegalArgumentException("storageKey cannot be blank");
        if (storageKey.equals("ShopRuntime") || storageKey.equals("RecordedMenu") || storageKey.equals("id")
                || storageKey.equals("x") || storageKey.equals("y") || storageKey.equals("z")) {
            throw new IllegalArgumentException("storageKey conflicts with block entity storage");
        }
    }

    public QueueConsumers withSource(ConsumerSource source) {
        return new QueueConsumers(source, queue, orderWaitTicks, waitingText, storageKey);
    }

    public QueueConsumers withQueue(ConsumerQueue queue) {
        return new QueueConsumers(source, queue, orderWaitTicks, waitingText, storageKey);
    }

    public QueueConsumers withStorageKey(String storageKey) {
        return new QueueConsumers(source, queue, orderWaitTicks, waitingText, storageKey);
    }

    @Override
    public Component waitingText() {
        return waitingText.copy();
    }
}
