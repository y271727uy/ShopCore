package com.y271727uy.shopcore.core.consumer.common.movement.queue;

import com.y271727uy.shopcore.api.component.consumer.LinearQueue;
import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.layout.ConsumerLayoutTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/**
 * Geometry of a {@link HorizontalQueueMovement} line, in shop-local coordinates
 * (see {@link ConsumerLayoutTransform}; +x runs along the line, +z points away from the shop's front).
 * The shop block occupies local x/z 0..1, so the default {@code lineZ} of 1.5 is the middle of the row of
 * blocks directly behind the counter.
 * <p>
 * Consumers spawn at {@code spawnX}, walk toward decreasing x, stand at the service positions
 * {@code serviceStartX, serviceStartX + 1, ...}, queue behind them every {@code queueSpacing} blocks,
 * and leave to {@code exitX}. The entrance counts as clear once nobody stands within one block of the spawn.
 *
 * @param serviceSlots    number of consumers served side by side, at least one
 * @param arrivalDistance per-axis tolerance for reaching a slot or the exit
 */
public record HorizontalQueueLayout(
        ConsumerLayoutTransform transform,
        Direction serviceFacing,
        int serviceSlots,
        double spawnX,
        double serviceStartX,
        double exitX,
        double lineZ,
        double queueSpacing,
        double moveSpeed,
        double arrivalDistance
) {
    public HorizontalQueueLayout {
        Objects.requireNonNull(transform, "transform");
        Objects.requireNonNull(serviceFacing, "serviceFacing");
        if (serviceFacing.getAxis().isVertical()) {
            throw new IllegalArgumentException("serviceFacing must be horizontal");
        }
        if (serviceSlots < 1) {
            throw new IllegalArgumentException("serviceSlots must be at least 1");
        }
        requireFinite(spawnX, "spawnX");
        requireFinite(serviceStartX, "serviceStartX");
        requireFinite(exitX, "exitX");
        requireFinite(lineZ, "lineZ");
        requirePositive(queueSpacing, "queueSpacing");
        requirePositive(moveSpeed, "moveSpeed");
        requirePositive(arrivalDistance, "arrivalDistance");
    }

    /** The line a shop configured with {@code queue}, for a shop at {@code origin} facing {@code facing}. */
    public static HorizontalQueueLayout of(BlockPos origin, Direction facing, LinearQueue queue) {
        return new HorizontalQueueLayout(new ConsumerLayoutTransform(origin, facing), facing,
                queue.serviceSlots(), queue.spawnX(), queue.serviceStartX(), queue.exitX(), queue.lineZ(),
                queue.queueSpacing(), queue.moveSpeed(), queue.arrivalDistance());
    }

    /** The test shop's line ({@link LinearQueue#standard()}). */
    public static HorizontalQueueLayout standard(BlockPos origin, Direction facing) {
        return of(origin, facing, LinearQueue.standard());
    }

    public Vec3 toLocal(ConsumerActor actor) {
        return transform.toLocalPosition(actor.position());
    }

    public Vec3 serviceLocalPosition(int serviceIndex) {
        return new Vec3(serviceStartX + serviceIndex, 0.0D, lineZ);
    }

    public Vec3 queueLocalPosition(int queueIndex) {
        return new Vec3(serviceStartX + serviceSlots + queueIndex * queueSpacing, 0.0D, lineZ);
    }

    public Vec3 spawnPosition() {
        return transform.toWorldPosition(new Vec3(spawnX, 0.0D, lineZ));
    }

    /** A consumer at or beyond this local x still blocks the entrance. */
    public double entranceClearX() {
        return spawnX - 1.0D;
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException(name + " must be finite");
        }
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0D) {
            throw new IllegalArgumentException(name + " must be positive");
        }
    }
}
