package com.y271727uy.shopcore.api.component.consumer;

/**
 * How consumers line up at a shop (its pathing mode). Each mode is a configuration value; ShopCore assembles the
 * matching movement internally (one factory per mode under {@code core.factory}).
 * <p>
 * Built-in modes: {@link LinearQueue}.
 */
public interface ConsumerQueue {
}
