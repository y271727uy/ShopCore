package com.y271727uy.shopcore.core.consumer.common.movement.queue;

import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.ConsumerMemory;
import com.y271727uy.shopcore.core.consumer.common.ConsumerNavigator;
import com.y271727uy.shopcore.core.consumer.common.movement.ConsumerMovement;
import com.y271727uy.shopcore.core.consumer.common.wait.QueueConsumerPhase;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.Vec3;

import java.util.Comparator;
import java.util.List;

/**
 * Shared skeleton for queue-style movement scripts.
 * <p>
 * Each tick: handle shop closing, order the active consumers by arrival, let the subclass place them,
 * then walk LEAVING consumers to their departure target and stop DONE ones. Subclasses only decide
 * where consumers stand, how they get there, and where they leave to.
 */
public abstract class AbstractQueueMovement implements ConsumerMovement {
    private final double moveSpeed;

    protected AbstractQueueMovement(double moveSpeed) {
        if (!Double.isFinite(moveSpeed) || moveSpeed <= 0.0D) {
            throw new IllegalArgumentException("moveSpeed must be positive");
        }
        this.moveSpeed = moveSpeed;
    }

    @Override
    public final void tick(List<ConsumerActor> actors, ConsumerNavigator navigator, ConsumerMemory memory,
                           boolean shopOpen, long gameTime) {
        tickQueue(new QueueTick(actors, navigator, memory, shopOpen, gameTime));
    }

    public final QueueTickResult tickQueue(QueueTick tick) {
        List<ConsumerActor> alive = tick.consumers().stream()
                .filter(ConsumerActor::isAlive)
                .toList();

        if (!tick.shopOpen()) {
            onShopClosed(tick, alive);
        }

        List<ConsumerActor> active = alive.stream()
                .filter(actor -> isActive(phase(tick, actor)))
                .sorted(joinOrder(tick.memory()))
                .toList();
        tickActive(tick, active);

        int leaving = 0;
        int done = 0;
        for (ConsumerActor actor : alive) {
            QueueConsumerPhase phase = phase(tick, actor);
            if (phase == QueueConsumerPhase.LEAVING) {
                leaving++;
                tickLeaving(tick, actor);
            } else if (phase == QueueConsumerPhase.DONE) {
                done++;
                tick.navigator().stop(actor);
            }
        }

        return new QueueTickResult(active.size(), leaving, done);
    }

    /** Called before positioning when the shop is closed; typically marks consumers LEAVING. */
    protected abstract void onShopClosed(QueueTick tick, List<ConsumerActor> alive);

    /** Places the non-leaving consumers, already sorted by arrival order. */
    protected abstract void tickActive(QueueTick tick, List<ConsumerActor> active);

    /** Where a consumer walks to once it starts leaving. Computed once and persisted. */
    protected abstract Vec3 createDepartureTarget(QueueTick tick, ConsumerActor actor);

    /** How close to the departure target counts as gone. */
    protected abstract double departureArrivalDistance();

    protected final double moveSpeed() {
        return moveSpeed;
    }

    /** Reads the phase, initializing new consumers as ENTERING at the current game time. */
    protected static QueueConsumerPhase phase(QueueTick tick, ConsumerActor actor) {
        ConsumerMemory memory = tick.memory();
        QueueConsumerPhase phase = memory.phase(actor);
        if (phase == null) {
            memory.setPhase(actor, QueueConsumerPhase.ENTERING);
            memory.setJoinedGameTime(actor, tick.gameTime());
            return QueueConsumerPhase.ENTERING;
        }
        return phase;
    }

    protected static boolean isActive(QueueConsumerPhase phase) {
        return phase != QueueConsumerPhase.LEAVING && phase != QueueConsumerPhase.DONE;
    }

    protected static boolean isWaitingAtService(QueueConsumerPhase phase) {
        return phase == QueueConsumerPhase.WAITING_FOR_ORDER || phase == QueueConsumerPhase.WAITING_FOR_DELIVERY;
    }

    protected static Comparator<ConsumerActor> joinOrder(ConsumerMemory memory) {
        return Comparator.comparingLong(memory::joinedGameTime).thenComparing(ConsumerActor::consumerId);
    }

    protected static void waitAtService(QueueTick tick, ConsumerActor actor, Direction facing) {
        tick.navigator().stop(actor);
        tick.navigator().face(actor, facing);
    }

    private void tickLeaving(QueueTick tick, ConsumerActor actor) {
        ConsumerMemory memory = tick.memory();
        Vec3 target = memory.departureTarget(actor).orElseGet(() -> {
            Vec3 created = createDepartureTarget(tick, actor);
            memory.setDepartureTarget(actor, created);
            return created;
        });
        if (tick.navigator().isCloseTo(actor, target, departureArrivalDistance())) {
            memory.setPhase(actor, QueueConsumerPhase.DONE);
            tick.navigator().stop(actor);
            return;
        }
        tick.navigator().moveTowards(actor, target, moveSpeed);
    }
}
