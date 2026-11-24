package com.y271727uy.shopcore.core.consumer.common.movement.queue;

import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.wait.QueueConsumerPhase;
import net.minecraft.world.phys.Vec3;

import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;

/**
 * Counter-style queue inspired by Skyblock Burgeria.
 * The first consumer moves to the service slot; later consumers occupy queue slots behind it.
 * Closing the shop sends everyone away at once.
 */
public final class CounterQueueMovement extends AbstractQueueMovement {
    private static final double DEPARTURE_DISTANCE = 5.0D;

    private final CounterQueueLayout layout;
    private final Vec3 spawnPosition;
    private final Predicate<List<ConsumerActor>> entranceClear;

    public CounterQueueMovement(CounterQueueLayout layout, Vec3 spawnPosition,
                                Predicate<List<ConsumerActor>> entranceClear) {
        super(Objects.requireNonNull(layout, "layout").moveSpeed());
        this.layout = layout;
        this.spawnPosition = Objects.requireNonNull(spawnPosition, "spawnPosition");
        this.entranceClear = Objects.requireNonNull(entranceClear, "entranceClear");
    }

    @Override
    public Vec3 spawnPosition() {
        return spawnPosition;
    }

    @Override
    public boolean entranceClear(List<ConsumerActor> actors) {
        return entranceClear.test(actors);
    }

    @Override
    protected void onShopClosed(QueueTick tick, List<ConsumerActor> alive) {
        for (ConsumerActor actor : alive) {
            if (phase(tick, actor) != QueueConsumerPhase.DONE) {
                tick.memory().setPhase(actor, QueueConsumerPhase.LEAVING);
            }
        }
    }

    @Override
    protected void tickActive(QueueTick tick, List<ConsumerActor> active) {
        for (int i = 0; i < active.size(); i++) {
            if (i == 0) {
                tickFront(tick, active.get(i));
            } else {
                tickQueued(tick, active.get(i), i - 1);
            }
        }
    }

    @Override
    protected Vec3 createDepartureTarget(QueueTick tick, ConsumerActor actor) {
        return tick.navigator().prepareDeparture(actor, DEPARTURE_DISTANCE);
    }

    @Override
    protected double departureArrivalDistance() {
        return layout.arrivalDistance();
    }

    private void tickFront(QueueTick tick, ConsumerActor actor) {
        if (isWaitingAtService(phase(tick, actor))) {
            waitAtService(tick, actor, layout.serviceFacing());
            return;
        }

        Vec3 serviceTarget = layout.transform().toWorldGroundCenter(layout.serviceSlot().localOffset());
        if (tick.navigator().isCloseTo(actor, serviceTarget, layout.arrivalDistance())) {
            tick.memory().setPhase(actor, QueueConsumerPhase.WAITING_FOR_ORDER);
            waitAtService(tick, actor, layout.serviceFacing());
            return;
        }

        tick.memory().setPhase(actor, QueueConsumerPhase.ENTERING);
        tick.navigator().moveTowards(actor, serviceTarget, moveSpeed());
    }

    private void tickQueued(QueueTick tick, ConsumerActor actor, int queueIndex) {
        Vec3 target = layout.transform().toWorldGroundCenter(layout.queueSlotForIndex(queueIndex).localOffset());
        tick.memory().setPhase(actor, QueueConsumerPhase.QUEUING);
        if (tick.navigator().isCloseTo(actor, target, layout.arrivalDistance())) {
            waitAtService(tick, actor, layout.serviceFacing());
            return;
        }
        tick.navigator().moveTowards(actor, target, moveSpeed());
    }
}
