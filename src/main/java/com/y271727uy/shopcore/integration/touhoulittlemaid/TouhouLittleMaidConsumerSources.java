package com.y271727uy.shopcore.integration.touhoulittlemaid;

import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.y271727uy.shopcore.api.component.consumer.ConsumerSource;

/**
 * Direct Touhou Little Maid references. Call only after {@code ModIntegration.TOUHOU_LITTLE_MAID.isLoaded()};
 * use {@link com.y271727uy.shopcore.api.component.consumer.ConsumerSources#touhouLittleMaid} instead.
 */
public final class TouhouLittleMaidConsumerSources {
    private TouhouLittleMaidConsumerSources() {
    }

    public static ConsumerSource maid() {
        return ConsumerSource.of(InitEntities.MAID);
    }
}
