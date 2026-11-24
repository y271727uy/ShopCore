package com.y271727uy.shopcore.core.consumer.touhoulittlemaid;

import com.github.tartaricacid.touhoulittlemaid.entity.passive.EntityMaid;
import com.github.tartaricacid.touhoulittlemaid.init.InitEntities;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerPopulation;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerSetup;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityPersistentConsumerMemory;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.Optional;

/** Touhou Little Maid consumers. */
public final class TouhouLittleMaidConsumers {
    private TouhouLittleMaidConsumers() {
    }

    public static EntityConsumerPopulation<EntityConsumerActor> population(
            ServerLevel level, BlockPos shopPos, EntityPersistentConsumerMemory memory) {
        return new EntityConsumerPopulation<>(level, shopPos, memory, EntityMaid.class,
                EntityConsumerActor::new, TouhouLittleMaidConsumers::spawn);
    }

    public static Optional<EntityConsumerActor> spawn(ServerLevel level, Vec3 position) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(position, "position");
        EntityMaid maid = InitEntities.MAID.get().create(level);
        if (maid == null) {
            return Optional.empty();
        }
        EntityConsumerSetup.spawnScriptControlled(level, maid, position);
        return Optional.of(new EntityConsumerActor(maid));
    }
}
