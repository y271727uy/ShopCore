package com.y271727uy.shopcore.core.order.interaction;

import com.y271727uy.shopcore.core.consumer.common.ConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.ConsumerMemory;
import com.y271727uy.shopcore.core.consumer.common.wait.QueueConsumerPhase;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;
import java.util.Optional;

/** Non-mutating interaction guards. Order validity and item matching are checked by the delivery service. */
public final class CustomerDeliveryEligibility {
    private CustomerDeliveryEligibility() { }

    public static Optional<OrderInteractionStatus> rejection(boolean inputEmpty, ConsumerActor actor, ConsumerMemory memory) {
        Objects.requireNonNull(actor, "actor");
        Objects.requireNonNull(memory, "memory");
        if (inputEmpty) {
            return Optional.of(OrderInteractionStatus.INPUT_EMPTY);
        }
        if (memory.orderId(actor).isEmpty()) {
            return Optional.of(OrderInteractionStatus.NO_ORDER);
        }
        return phaseRejection(memory.phase(actor));
    }

    /**
     * Why a consumer in {@code phase} cannot take a delivery, or empty when it can. Only a consumer whose order has
     * been taken ({@link QueueConsumerPhase#WAITING_FOR_DELIVERY}) accepts goods: the order is attached when the
     * consumer spawns, so consumers still entering, queuing or waiting to order must not accept goods early.
     */
    public static Optional<OrderInteractionStatus> phaseRejection(@Nullable QueueConsumerPhase phase) {
        if (phase == QueueConsumerPhase.WAITING_FOR_DELIVERY) {
            return Optional.empty();
        }
        if (phase == QueueConsumerPhase.LEAVING || phase == QueueConsumerPhase.DONE) {
            return Optional.of(OrderInteractionStatus.ORDER_NOT_ACTIVE);
        }
        return Optional.of(OrderInteractionStatus.ORDER_NOT_RECORDED);
    }
}
