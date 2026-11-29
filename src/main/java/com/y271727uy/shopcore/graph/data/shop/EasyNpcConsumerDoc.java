package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;

import java.util.ArrayList;
import java.util.List;

/** Easy NPC consumers of the given kinds ({@code ConsumerSources.easyNpc(...)}). */
public class EasyNpcConsumerDoc extends ConsumerDoc {
    @Persisted
    public final List<EasyNpcConsumer> types = new ArrayList<>(List.of(EasyNpcConsumer.HUMANOID));
}
