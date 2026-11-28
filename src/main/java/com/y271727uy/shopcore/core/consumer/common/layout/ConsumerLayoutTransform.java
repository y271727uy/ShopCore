package com.y271727uy.shopcore.core.consumer.common.layout;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.Objects;

public record ConsumerLayoutTransform(
        BlockPos origin,
        Direction facing
) {
    public ConsumerLayoutTransform {
        Objects.requireNonNull(origin, "origin");
        Objects.requireNonNull(facing, "facing");
        if (facing.getAxis().isVertical()) {
            throw new IllegalArgumentException("facing must be horizontal");
        }
    }

    public BlockPos toWorldBlock(BlockPos localOffset) {
        Objects.requireNonNull(localOffset, "localOffset");
        int x = localOffset.getX();
        int y = localOffset.getY();
        int z = localOffset.getZ();
        return switch (facing) {
            case NORTH -> origin.offset(x, y, z);
            case SOUTH -> origin.offset(-x, y, -z);
            case EAST -> origin.offset(-z, y, x);
            case WEST -> origin.offset(z, y, -x);
            default -> throw new IllegalStateException("Unsupported horizontal facing: " + facing);
        };
    }

    public Vec3 toWorldCenter(BlockPos localOffset) {
        return Vec3.atCenterOf(toWorldBlock(localOffset));
    }

    public Vec3 toWorldGroundCenter(BlockPos localOffset) {
        BlockPos blockPos = toWorldBlock(localOffset);
        return new Vec3(blockPos.getX() + 0.5D, blockPos.getY(), blockPos.getZ() + 0.5D);
    }

    /**
     * Local frame: the origin block occupies local x/z 0..1 and +z points away from {@code facing}
     * (behind a shop block whose front faces {@code facing}). Rotation happens around the origin block's
     * center, so a local position keeps the same place relative to the block for every facing; this matches
     * {@link #toWorldBlock}. (Rotating around the block corner used to shift layouts depending on facing.)
     */
    public Vec3 toWorldPosition(Vec3 localOffset) {
        Objects.requireNonNull(localOffset, "localOffset");
        double x = localOffset.x - 0.5D;
        double z = localOffset.z - 0.5D;
        double centerX = origin.getX() + 0.5D;
        double centerZ = origin.getZ() + 0.5D;
        double y = origin.getY() + localOffset.y;
        return switch (facing) {
            case NORTH -> new Vec3(centerX + x, y, centerZ + z);
            case SOUTH -> new Vec3(centerX - x, y, centerZ - z);
            case EAST -> new Vec3(centerX - z, y, centerZ + x);
            case WEST -> new Vec3(centerX + z, y, centerZ - x);
            default -> throw new IllegalStateException("Unsupported horizontal facing: " + facing);
        };
    }

    public Vec3 toLocalPosition(Vec3 worldPosition) {
        Objects.requireNonNull(worldPosition, "worldPosition");
        double x = worldPosition.x - (origin.getX() + 0.5D);
        double y = worldPosition.y - origin.getY();
        double z = worldPosition.z - (origin.getZ() + 0.5D);
        return switch (facing) {
            case NORTH -> new Vec3(x + 0.5D, y, z + 0.5D);
            case SOUTH -> new Vec3(-x + 0.5D, y, -z + 0.5D);
            case EAST -> new Vec3(z + 0.5D, y, -x + 0.5D);
            case WEST -> new Vec3(-z + 0.5D, y, x + 0.5D);
            default -> throw new IllegalStateException("Unsupported horizontal facing: " + facing);
        };
    }
}
