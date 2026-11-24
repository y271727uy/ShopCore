package com.y271727uy.shopcore.core.consumer.minecraft;

import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerPopulation;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerSetup;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityPersistentConsumerMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.npc.Villager;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.Optional;

/** Vanilla villager consumers. */
public final class MinecraftVillagerConsumers {
    private MinecraftVillagerConsumers() {
    }

    public static EntityConsumerPopulation<EntityConsumerActor> population(
            ServerLevel level, BlockPos shopPos, EntityPersistentConsumerMemory memory) {
        return new EntityConsumerPopulation<>(level, shopPos, memory, Villager.class,
                EntityConsumerActor::new, MinecraftVillagerConsumers::spawn);
    }

    public static Optional<EntityConsumerActor> spawn(ServerLevel level, Vec3 position) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(position, "position");
        Villager villager = EntityType.VILLAGER.create(level);
        if (villager == null) {
            return Optional.empty();
        }
        EntityConsumerSetup.spawnScriptControlled(level, villager, position);
        return Optional.of(new EntityConsumerActor(villager));
    }
}
