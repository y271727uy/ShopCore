package com.y271727uy.shopcore.core.factory.counter;

import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.menu.MenuSource;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.core.consumer.common.layout.ConsumerLayoutRole;
import com.y271727uy.shopcore.core.consumer.common.layout.ConsumerLayoutSlot;
import com.y271727uy.shopcore.core.consumer.common.layout.ConsumerLayoutTransform;
import com.y271727uy.shopcore.core.consumer.common.movement.ConsumerMovement;
import com.y271727uy.shopcore.core.consumer.common.movement.ConsumerMovements;
import com.y271727uy.shopcore.core.consumer.common.movement.queue.CounterQueueLayout;
import com.y271727uy.shopcore.core.factory.ShopFactory;
import com.y271727uy.shopcore.core.factory.linear.LinearQueueShopFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Counter-queue shops: consumers line up on fixed spots and are served one at a time at the counter.
 * Pre-wired like the linear-queue shop (same consumers, order taking, order timing and runtime checks); only the
 * queue differs.
 */
public final class CounterQueueShopFactory implements ShopFactory<CounterQueue> {
    public static final CounterQueueShopFactory INSTANCE = new CounterQueueShopFactory();

    /** Nobody within this horizontal distance of the spawn: the next consumer may appear. */
    private static final double ENTRANCE_CLEAR_DISTANCE = 1.0D;

    private CounterQueueShopFactory() {
    }

    @Override
    public Class<CounterQueue> mode() {
        return CounterQueue.class;
    }

    @Override
    public ConsumerMovement movement(CounterQueue queue, BlockPos origin, Direction facing) {
        ConsumerLayoutTransform transform = new ConsumerLayoutTransform(origin, facing);
        List<ConsumerLayoutSlot> queueSlots = new ArrayList<>();
        for (int i = 0; i < queue.queueSpots().size(); i++) {
            queueSlots.add(new ConsumerLayoutSlot(ConsumerLayoutRole.QUEUE, i, queue.queueSpots().get(i)));
        }
        CounterQueueLayout layout = new CounterQueueLayout(transform,
                new ConsumerLayoutSlot(ConsumerLayoutRole.SERVICE, 0, queue.serviceSpot()), queueSlots,
                new ConsumerLayoutSlot(ConsumerLayoutRole.EXIT, 0, queue.spawn()), facing,
                queue.moveSpeed(), queue.arrivalDistance());
        Vec3 spawn = transform.toWorldGroundCenter(queue.spawn());
        double clearSq = ENTRANCE_CLEAR_DISTANCE * ENTRANCE_CLEAR_DISTANCE;
        return ConsumerMovements.counterQueue(layout, spawn, actors -> actors.stream().noneMatch(actor -> {
            Vec3 at = actor.position();
            double dx = at.x - spawn.x;
            double dz = at.z - spawn.z;
            return dx * dx + dz * dz < clearSq;
        }));
    }

    /** A complete counter-queue shop: the linear-queue shop's setup with {@link CounterQueue#standard()}. */
    @Override
    public ShopDefinition create(ResourceLocation id, MenuSource menu) {
        return LinearQueueShopFactory.INSTANCE.create(id, menu).withQueue(CounterQueue.standard());
    }
}
