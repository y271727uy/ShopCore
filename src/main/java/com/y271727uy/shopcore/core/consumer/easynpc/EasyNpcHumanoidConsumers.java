package com.y271727uy.shopcore.core.consumer.easynpc;

import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerPopulation;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerSetup;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityPersistentConsumerMemory;
import de.markusbordihn.easynpc.entity.ModEntityType;
import de.markusbordihn.easynpc.entity.easynpc.npc.Humanoid;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;
import java.util.Optional;

/** Easy NPC humanoid consumers. */
public final class EasyNpcHumanoidConsumers {
    private EasyNpcHumanoidConsumers() {
    }

    public static EntityConsumerPopulation<EntityConsumerActor> population(
            ServerLevel level, BlockPos shopPos, EntityPersistentConsumerMemory memory) {
        return new EntityConsumerPopulation<>(level, shopPos, memory, Humanoid.class,
                EntityConsumerActor::new, EasyNpcHumanoidConsumers::spawn);
    }

    public static Optional<EntityConsumerActor> spawn(ServerLevel level, Vec3 position) {
        Objects.requireNonNull(level, "level");
        Objects.requireNonNull(position, "position");
        Humanoid humanoid = ModEntityType.HUMANOID.get().spawn(level, ItemStack.EMPTY, null,
                BlockPos.containing(position), MobSpawnType.MOB_SUMMONED, true, false);
        if (humanoid == null) {
            return Optional.empty();
        }
        EntityConsumerSetup.prepareScriptControlled(humanoid, position);
        Entity entity = humanoid.getEntity();
        if (entity == null || entity.isRemoved() || !entity.isAlive()) {
            humanoid.discard();
            return Optional.empty();
        }
        return Optional.of(new EntityConsumerActor(entity));
    }
}
