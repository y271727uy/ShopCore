package com.y271727uy.shopcore.core.consumer.common.movement.queue;

import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.layout.ConsumerLayoutTransform;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

/**
 * Geometry of a {@link HorizontalQueueMovement} line, in shop-local coordinates
 * (see {@link ConsumerLayoutTransform}; +x runs along the line, z is the line's depth).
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
    /** The values the test shop has always used. */
    public static final int DEFAULT_SERVICE_SLOTS = 1;
    public static final double DEFAULT_SPAWN_X = 8.0D;
    public static final double DEFAULT_SERVICE_START_X = 0.5D;
    public static final double DEFAULT_EXIT_X = -10.0D;
    public static final double DEFAULT_LINE_Z = 0.5D;
    public static final double DEFAULT_QUEUE_SPACING = 1.0D;
    public static final double DEFAULT_MOVE_SPEED = 1.0D;
    public static final double DEFAULT_ARRIVAL_DISTANCE = 0.08D;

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

    /** Default line in front of a shop at {@code origin} facing {@code facing}. */
    public static HorizontalQueueLayout standard(BlockPos origin, Direction facing) {
        return new HorizontalQueueLayout(new ConsumerLayoutTransform(origin, facing), facing,
                DEFAULT_SERVICE_SLOTS, DEFAULT_SPAWN_X, DEFAULT_SERVICE_START_X, DEFAULT_EXIT_X, DEFAULT_LINE_Z,
                DEFAULT_QUEUE_SPACING, DEFAULT_MOVE_SPEED, DEFAULT_ARRIVAL_DISTANCE);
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
