package com.y271727uy.shopcore.api.component.consumer;

/**
 * A single-line queue behind the shop block (the test shop's queue).
 * <p>
 * Coordinates are shop-local and follow the shop's facing: the shop block occupies x/z 0..1, +x runs along the
 * line and +z points away from the shop's front. Consumers spawn at {@code spawnX}, walk toward decreasing x,
 * stand at the service spots {@code serviceStartX, serviceStartX + 1, ...}, queue behind them every
 * {@code queueSpacing} blocks and leave to {@code exitX}. The entrance counts as clear once nobody stands within
 * one block of the spawn. {@link #standard()} puts the service spot in the block directly behind the counter.
 *
 * @param serviceSlots    consumers served side by side, at least one
 * @param lineZ           depth of the line; 1.5 is the middle of the row of blocks behind the shop block
 * @param moveSpeed       walking speed multiplier
 * @param arrivalDistance per-axis tolerance for reaching a spot or the exit
 */
public record LinearQueue(int serviceSlots, double spawnX, double serviceStartX, double exitX, double lineZ,
                          double queueSpacing, double moveSpeed, double arrivalDistance) implements ConsumerQueue {
    private static final LinearQueue STANDARD = new LinearQueue(1, 8.0D, 0.5D, -10.0D, 1.5D, 1.0D, 1.0D, 0.08D);

    public LinearQueue {
        if (serviceSlots < 1) throw new IllegalArgumentException("serviceSlots must be at least 1");
        requireFinite(spawnX, "spawnX");
        requireFinite(serviceStartX, "serviceStartX");
        requireFinite(exitX, "exitX");
        requireFinite(lineZ, "lineZ");
        requirePositive(queueSpacing, "queueSpacing");
        requirePositive(moveSpeed, "moveSpeed");
        requirePositive(arrivalDistance, "arrivalDistance");
    }

    /** The test shop's queue: one service spot behind the counter, spawn 8 blocks to one side, exit 10 to the other. */
    public static LinearQueue standard() {
        return STANDARD;
    }

    public LinearQueue withServiceSlots(int serviceSlots) {
        return new LinearQueue(serviceSlots, spawnX, serviceStartX, exitX, lineZ, queueSpacing, moveSpeed, arrivalDistance);
    }

    public LinearQueue withSpawnX(double spawnX) {
        return new LinearQueue(serviceSlots, spawnX, serviceStartX, exitX, lineZ, queueSpacing, moveSpeed, arrivalDistance);
    }

    public LinearQueue withExitX(double exitX) {
        return new LinearQueue(serviceSlots, spawnX, serviceStartX, exitX, lineZ, queueSpacing, moveSpeed, arrivalDistance);
    }

    public LinearQueue withLineZ(double lineZ) {
        return new LinearQueue(serviceSlots, spawnX, serviceStartX, exitX, lineZ, queueSpacing, moveSpeed, arrivalDistance);
    }

    public LinearQueue withQueueSpacing(double queueSpacing) {
        return new LinearQueue(serviceSlots, spawnX, serviceStartX, exitX, lineZ, queueSpacing, moveSpeed, arrivalDistance);
    }

    public LinearQueue withMoveSpeed(double moveSpeed) {
        return new LinearQueue(serviceSlots, spawnX, serviceStartX, exitX, lineZ, queueSpacing, moveSpeed, arrivalDistance);
    }

    private static void requireFinite(double value, String name) {
        if (!Double.isFinite(value)) throw new IllegalArgumentException(name + " must be finite");
    }

    private static void requirePositive(double value, String name) {
        if (!Double.isFinite(value) || value <= 0.0D) throw new IllegalArgumentException(name + " must be positive");
    }
}
