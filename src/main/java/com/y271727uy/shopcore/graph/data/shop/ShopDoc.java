package com.y271727uy.shopcore.graph.data.shop;

import com.lowdragmc.lowdraglib.syncdata.IPersistedSerializable;
import com.lowdragmc.lowdraglib.syncdata.annotation.Persisted;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.graph.data.DocList;
import com.y271727uy.shopcore.graph.data.DocSlot;

/**
 * What a shop is, independent of any script language: the data every script backend (KubeJS, CraftTweaker, ...)
 * writes out. It mirrors the shop-building API one to one; the node graph is only one way to fill it.
 * <p>
 * Saved by LDLib's {@code @Persisted} fields. Field names are the save format: renaming one loses that value in
 * existing files (missing keys keep their defaults), so rename only together with a format migration.
 */
public class ShopDoc implements IPersistedSerializable {
    /** Shop and block id, for example {@code kubejs:fruit_stall}. */
    @Persisted
    public String id = "";
    @Persisted(subPersisted = true)
    public final BlockDoc block = new BlockDoc();
    /** Accepted items with prices, in script order. */
    @Persisted(subPersisted = true)
    public final DocList<PricedItemDoc> menu = DocList.of(PricedItemDoc::new);
    @Persisted(subPersisted = true)
    public final DocSlot<ConsumerDoc> consumers = new DocSlot<>(ShopDocTypes.CONSUMERS, new VillagerConsumerDoc());
    @Persisted(subPersisted = true)
    public final DocSlot<QueueDoc> queue = new DocSlot<>(ShopDocTypes.QUEUES, new LinearQueueDoc());
    @Persisted
    public OpeningHours hours = OpeningHours.ALL_DAY;
    /** Enabled menu entries needed to open (the basic opening rule). */
    @Persisted
    public int minimumListings = 1;
    /** Further opening rules, checked together with {@link #minimumListings}. */
    @Persisted(subPersisted = true)
    public final DocList<RuleDoc> rules = DocList.typed(ShopDocTypes.RULES);
    /** Debug chat line per delivery; off by default. */
    @Persisted
    public boolean debugDeliveryMessages = false;
}
