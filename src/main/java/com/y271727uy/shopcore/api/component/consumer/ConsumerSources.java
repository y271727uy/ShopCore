package com.y271727uy.shopcore.api.component.consumer;

import com.mojang.logging.LogUtils;
import com.y271727uy.shopcore.integration.ModIntegration;
import com.y271727uy.shopcore.integration.easynpc.EasyNpcConsumerSources;
import com.y271727uy.shopcore.integration.touhoulittlemaid.TouhouLittleMaidConsumerSources;
import net.minecraft.world.entity.EntityType;
import org.slf4j.Logger;

import java.util.Objects;

/**
 * Built-in consumer presets. A preset for an optional mod falls back to vanilla villagers when that mod is
 * missing, so a shop always has consumers; the fallback is logged.
 */
public final class ConsumerSources {
    private static final Logger LOGGER = LogUtils.getLogger();

    private ConsumerSources() {
    }

    /** Vanilla villagers. */
    public static ConsumerSource villager() {
        return ConsumerSource.of(() -> EntityType.VILLAGER);
    }

    /** Easy NPC entities, mixed at random when several are given. Falls back to villagers without Easy NPC. */
    public static ConsumerSource easyNpc(EasyNpcConsumer... types) {
        Objects.requireNonNull(types, "types");
        if (types.length == 0) {
            throw new IllegalArgumentException("types cannot be empty");
        }
        if (!ModIntegration.EASY_NPC.isLoaded()) {
            return fallback(ModIntegration.EASY_NPC);
        }
        return EasyNpcConsumerSources.of(types);
    }

    /** Touhou Little Maid maids. Falls back to villagers without Touhou Little Maid. */
    public static ConsumerSource touhouLittleMaid() {
        if (!ModIntegration.TOUHOU_LITTLE_MAID.isLoaded()) {
            return fallback(ModIntegration.TOUHOU_LITTLE_MAID);
        }
        return TouhouLittleMaidConsumerSources.maid();
    }

    private static ConsumerSource fallback(ModIntegration missing) {
        LOGGER.warn("Consumer preset requires mod '{}', which is not installed; using vanilla villagers instead",
                missing.modId());
        return villager();
    }
}
