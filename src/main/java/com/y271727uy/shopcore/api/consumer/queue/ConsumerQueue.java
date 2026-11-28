package com.y271727uy.shopcore.api.consumer.queue;

/**
 * How consumers line up at a shop (its pathing mode). Each mode is a configuration value; ShopCore assembles the
 * matching movement internally (one factory per mode under {@code core.factory}).
 * <p>
 * Built-in modes: {@link LinearQueue}, {@link CounterQueue}.
 */
public interface ConsumerQueue {
}
