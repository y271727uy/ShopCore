package com.y271727uy.shopcore.core.order.interaction;

import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.ConsumerMemory;
import com.y271727uy.shopcore.core.consumer.common.wait.QueueConsumerPhase;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Goods are accepted only after the order is taken, never from consumers still walking in or queuing. */
class CustomerDeliveryEligibilityTest {
    private static final ConsumerActor ACTOR = new ConsumerActor() {
        private final UUID id = UUID.randomUUID();

        @Override
        public UUID consumerId() {
            return id;
        }

        @Override
        public Vec3 position() {
            return Vec3.ZERO;
        }

        @Override
        public boolean isAlive() {
            return true;
        }
    };

    /** Memory of one consumer that already carries an order (orders are attached at spawn). */
    private static ConsumerMemory memoryWithOrder(QueueConsumerPhase phase) {
        return new ConsumerMemory() {
            @Override
            public QueueConsumerPhase phase(ConsumerActor actor) {
                return phase;
            }

            @Override
            public void setPhase(ConsumerActor actor, QueueConsumerPhase phase) {
            }

            @Override
            public long joinedGameTime(ConsumerActor actor) {
                return 0;
            }

            @Override
            public void setJoinedGameTime(ConsumerActor actor, long gameTime) {
            }

            @Override
            public Optional<UUID> orderId(ConsumerActor actor) {
                return Optional.of(new UUID(0, 1));
            }

            @Override
            public void setOrderId(ConsumerActor actor, UUID orderId) {
            }

            @Override
            public void clearOrderId(ConsumerActor actor) {
            }

            @Override
            public Optional<Vec3> departureTarget(ConsumerActor actor) {
                return Optional.empty();
            }

            @Override
            public void setDepartureTarget(ConsumerActor actor, Vec3 target) {
            }

            @Override
            public void clearDepartureTarget(ConsumerActor actor) {
            }
        };
    }

    @ParameterizedTest
    @EnumSource(value = QueueConsumerPhase.class, names = {"ENTERING", "QUEUING", "WAITING_FOR_ORDER"})
    void consumersWhoseOrderIsNotTakenRejectGoods(QueueConsumerPhase phase) {
        assertEquals(Optional.of(OrderInteractionStatus.ORDER_NOT_RECORDED),
                CustomerDeliveryEligibility.rejection(false, ACTOR, memoryWithOrder(phase)));
    }

    @ParameterizedTest
    @EnumSource(value = QueueConsumerPhase.class, names = {"LEAVING", "DONE"})
    void departingConsumersRejectGoods(QueueConsumerPhase phase) {
        assertEquals(Optional.of(OrderInteractionStatus.ORDER_NOT_ACTIVE),
                CustomerDeliveryEligibility.rejection(false, ACTOR, memoryWithOrder(phase)));
    }

    @Test
    void consumersWaitingForDeliveryAcceptGoods() {
        assertTrue(CustomerDeliveryEligibility.rejection(false, ACTOR,
                memoryWithOrder(QueueConsumerPhase.WAITING_FOR_DELIVERY)).isEmpty());
    }

    @Test
    void unknownPhaseIsTreatedAsNotReady() {
        assertEquals(Optional.of(OrderInteractionStatus.ORDER_NOT_RECORDED),
                CustomerDeliveryEligibility.phaseRejection(null));
    }

    @Test
    void emptyHandIsReportedFirst() {
        assertEquals(Optional.of(OrderInteractionStatus.INPUT_EMPTY),
                CustomerDeliveryEligibility.rejection(true, ACTOR, memoryWithOrder(QueueConsumerPhase.ENTERING)));
    }
}
