package com.y271727uy.shopcore.api.consumer;

import com.mojang.logging.LogUtils;
import com.y271727uy.shopcore.integration.ModIntegration;
import com.y271727uy.shopcore.integration.easynpc.EasyNpcConsumerSources;
import com.y271727uy.shopcore.integration.touhoulittlemaid.TouhouLittleMaidConsumerSources;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import org.slf4j.Logger;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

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
        return new Preset(ConsumerPreset.of(ConsumerPreset.Kind.VILLAGER), ConsumerSource.of(() -> EntityType.VILLAGER));
    }

    /** Easy NPC entities, mixed at random when several are given. Falls back to villagers without Easy NPC. */
    public static ConsumerSource easyNpc(EasyNpcConsumer... types) {
        Objects.requireNonNull(types, "types");
        if (types.length == 0) {
            throw new IllegalArgumentException("types cannot be empty");
        }
        ConsumerPreset preset = new ConsumerPreset(ConsumerPreset.Kind.EASY_NPC, List.of(types));
        if (!ModIntegration.EASY_NPC.isLoaded()) {
            return new Preset(preset, fallback(ModIntegration.EASY_NPC));
        }
        return new Preset(preset, EasyNpcConsumerSources.of(types));
    }

    /** Touhou Little Maid maids. Falls back to villagers without Touhou Little Maid. */
    public static ConsumerSource touhouLittleMaid() {
        ConsumerPreset preset = ConsumerPreset.of(ConsumerPreset.Kind.TOUHOU_LITTLE_MAID);
        if (!ModIntegration.TOUHOU_LITTLE_MAID.isLoaded()) {
            return new Preset(preset, fallback(ModIntegration.TOUHOU_LITTLE_MAID));
        }
        return new Preset(preset, TouhouLittleMaidConsumerSources.maid());
    }

    private static ConsumerSource fallback(ModIntegration missing) {
        LOGGER.warn("Consumer preset requires mod '{}', which is not installed; using vanilla villagers instead",
                missing.modId());
        return ConsumerSource.of(() -> EntityType.VILLAGER);
    }

    /** A preset's source, remembering which preset it is. */
    private record Preset(ConsumerPreset description, ConsumerSource source) implements ConsumerSource {
        @Override
        public boolean accepts(Entity entity) {
            return source.accepts(entity);
        }

        @Override
        public Optional<Mob> create(ServerLevel level) {
            return source.create(level);
        }

        @Override
        public Optional<ConsumerPreset> preset() {
            return Optional.of(description);
        }
    }
}
