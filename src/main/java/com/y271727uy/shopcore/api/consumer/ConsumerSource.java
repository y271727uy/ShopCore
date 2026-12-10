package com.y271727uy.shopcore.api.consumer;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * Where a shop's consumers come from: which entities count as its consumers and how new ones are created.
 * <p>
 * Use a preset from {@link ConsumerSources}, build one from an entity type with {@link #of}, combine several with
 * {@link #anyOf}, or implement this interface directly. ShopCore positions the created mob, disables its AI,
 * makes it persistent, finalizes its spawn and adds it to the level; implementations only create it.
 */
public interface ConsumerSource {
    /** Whether an existing entity belongs to this source. Used to find and clean up this shop's consumers. */
    boolean accepts(Entity entity);

    /** Creates a new mob that is not yet added to the level, or empty if none can be created. */
    Optional<Mob> create(ServerLevel level);

    /** The {@link ConsumerSources} preset this source was made from; empty for custom sources. */
    default Optional<ConsumerPreset> preset() {
        return Optional.empty();
    }

    /** Consumers of exactly one entity type. */
    static ConsumerSource of(Supplier<? extends EntityType<? extends Mob>> type) {
        Objects.requireNonNull(type, "type");
        return new ConsumerSource() {
            @Override
            public boolean accepts(Entity entity) {
                return entity != null && entity.getType() == type.get();
            }

            @Override
            public Optional<Mob> create(ServerLevel level) {
                return Optional.ofNullable(type.get().create(level));
            }
        };
    }

    /** Accepts any of the given sources; each new consumer comes from one of them chosen at random. */
    static ConsumerSource anyOf(ConsumerSource... sources) {
        List<ConsumerSource> all = List.of(sources);
        if (all.isEmpty()) {
            throw new IllegalArgumentException("sources cannot be empty");
        }
        if (all.size() == 1) {
            return all.get(0);
        }
        return new ConsumerSource() {
            @Override
            public boolean accepts(Entity entity) {
                for (ConsumerSource source : all) {
                    if (source.accepts(entity)) {
                        return true;
                    }
                }
                return false;
            }

            @Override
            public Optional<Mob> create(ServerLevel level) {
                return all.get(level.random.nextInt(all.size())).create(level);
            }
        };
    }
}
