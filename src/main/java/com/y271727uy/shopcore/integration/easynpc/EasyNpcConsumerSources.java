package com.y271727uy.shopcore.integration.easynpc;

import com.y271727uy.shopcore.api.component.consumer.ConsumerSource;
import com.y271727uy.shopcore.api.component.consumer.EasyNpcConsumer;
import de.markusbordihn.easynpc.entity.ModEntityType;

import java.util.Arrays;

/**
 * Direct Easy NPC references. Call only after {@code ModIntegration.EASY_NPC.isLoaded()};
 * use {@link com.y271727uy.shopcore.api.component.consumer.ConsumerSources#easyNpc} instead.
 */
public final class EasyNpcConsumerSources {
    private EasyNpcConsumerSources() {
    }

    public static ConsumerSource of(EasyNpcConsumer... types) {
        return ConsumerSource.anyOf(Arrays.stream(types)
                .distinct()
                .map(EasyNpcConsumerSources::source)
                .toArray(ConsumerSource[]::new));
    }

    private static ConsumerSource source(EasyNpcConsumer type) {
        return switch (type) {
            case HUMANOID -> ConsumerSource.of(ModEntityType.HUMANOID);
            case ZOMBIE -> ConsumerSource.of(ModEntityType.ZOMBIE);
            case SKELETON -> ConsumerSource.of(ModEntityType.SKELETON);
            case ZOMBIE_VILLAGER -> ConsumerSource.of(ModEntityType.ZOMBIE_VILLAGER);
        };
    }
}
