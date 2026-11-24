package com.y271727uy.shopcore.core.consumer.common.movement.queue;

import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.wait.QueueConsumerPhase;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;

/**
 * One-line counter queue used by the test shop.
 * Customers enter, wait, and leave on the same line; closing the shop releases them one at a time.
 */
public final class HorizontalQueueMovement extends AbstractQueueMovement {
    /** Movement granularity: consumers are steered toward a point at most this far ahead. */
    private static final double STEP_TARGET = 1.0D;

    private final HorizontalQueueLayout layout;

    public HorizontalQueueMovement(HorizontalQueueLayout layout) {
        super(Objects.requireNonNull(layout, "layout").moveSpeed());
        this.layout = layout;
    }

    @Override
    public Vec3 spawnPosition() {
        return layout.spawnPosition();
    }

    @Override
    public boolean entranceClear(List<ConsumerActor> actors) {
        return actors.stream().map(layout::toLocal).noneMatch(local -> local.x >= layout.entranceClearX());
    }

    /** Only one consumer leaves at a time; everyone else falls back into the queue. */
    @Override
    protected void onShopClosed(QueueTick tick, List<ConsumerActor> alive) {
        List<ConsumerActor> leaving = alive.stream()
                .filter(actor -> phase(tick, actor) == QueueConsumerPhase.LEAVING)
                .toList();
        if (leaving.isEmpty()) {
            alive.stream()
                    .filter(actor -> phase(tick, actor) != QueueConsumerPhase.DONE)
                    .min(joinOrder(tick.memory()))
                    .ifPresent(first -> {
                        tick.memory().setPhase(first, QueueConsumerPhase.LEAVING);
                        for (ConsumerActor other : alive) {
                            if (!other.consumerId().equals(first.consumerId())
                                    && phase(tick, other) != QueueConsumerPhase.DONE) {
                                requeue(tick, other);
                            }
                        }
                    });
        } else if (leaving.size() > 1) {
            ConsumerActor first = leaving.stream().min(joinOrder(tick.memory())).orElseThrow();
            for (ConsumerActor actor : leaving) {
                if (!actor.consumerId().equals(first.consumerId())) {
                    requeue(tick, actor);
                }
            }
        }
    }

    /** Consumers only advance along the line while the shop is open. */
    @Override
    protected void tickActive(QueueTick tick, List<ConsumerActor> active) {
        if (!tick.shopOpen()) {
            return;
        }
        int serviceSlots = layout.serviceSlots();
        for (int i = 0; i < active.size(); i++) {
            ConsumerActor actor = active.get(i);
            if (i < serviceSlots) {
                tickService(tick, actor, layout.serviceLocalPosition(i));
            } else {
                tickQueued(tick, actor, layout.queueLocalPosition(i - serviceSlots));
            }
        }
    }

    @Override
    protected Vec3 createDepartureTarget(QueueTick tick, ConsumerActor actor) {
        Vec3 local = layout.toLocal(actor);
        return layout.transform().toWorldPosition(new Vec3(layout.exitX(), local.y, local.z));
    }

    @Override
    protected double departureArrivalDistance() {
        return layout.arrivalDistance();
    }

    private static void requeue(QueueTick tick, ConsumerActor actor) {
        tick.memory().clearDepartureTarget(actor);
        tick.memory().setPhase(actor, QueueConsumerPhase.QUEUING);
    }

    private void tickService(QueueTick tick, ConsumerActor actor, Vec3 serviceLocal) {
        if (isWaitingAtService(phase(tick, actor))) {
            waitAtService(tick, actor, layout.serviceFacing());
            return;
        }

        Vec3 local = layout.toLocal(actor);
        if (isClose(local.x, serviceLocal.x) && isClose(local.z, serviceLocal.z)) {
            tick.memory().setPhase(actor, QueueConsumerPhase.WAITING_FOR_ORDER);
            waitAtService(tick, actor, layout.serviceFacing());
            return;
        }

        tick.memory().setPhase(actor, QueueConsumerPhase.ENTERING);
        moveAlongLine(tick, actor, serviceLocal.x);
    }

    private void tickQueued(QueueTick tick, ConsumerActor actor, Vec3 queueLocal) {
        tick.memory().setPhase(actor, QueueConsumerPhase.QUEUING);
        Vec3 local = layout.toLocal(actor);
        if (isClose(local.x, queueLocal.x) && isClose(local.z, queueLocal.z)) {
            tick.navigator().stop(actor);
            return;
        }
        moveAlongLine(tick, actor, queueLocal.x);
    }

    private void moveAlongLine(QueueTick tick, ConsumerActor actor, double targetX) {
        Vec3 local = layout.toLocal(actor);
        double nextX = stepToward(local.x, targetX);
        double nextZ = stepToward(local.z, layout.lineZ());
        Vec3 target = layout.transform().toWorldPosition(new Vec3(nextX, local.y, nextZ));
        tick.navigator().moveTowards(actor, target, moveSpeed());
    }

    private static double stepToward(double current, double target) {
        return current < target ? Math.min(target, current + STEP_TARGET) : Math.max(target, current - STEP_TARGET);
    }

    private boolean isClose(double current, double target) {
        return Math.abs(current - target) <= layout.arrivalDistance();
    }
}
