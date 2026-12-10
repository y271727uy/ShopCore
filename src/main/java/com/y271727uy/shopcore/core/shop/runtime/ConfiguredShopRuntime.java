package com.y271727uy.shopcore.core.shop.runtime;

import com.y271727uy.shopcore.api.economic.price.ShopcorePrices;
import com.y271727uy.shopcore.api.menu.PlayerConfiguredMenu;
import com.y271727uy.shopcore.api.order.interaction.DeliveryReceipt;
import com.y271727uy.shopcore.api.shop.runtime.ShopAccountBindingResult;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.api.shop.runtime.ShopFeedback;
import com.y271727uy.shopcore.api.shop.runtime.ShopRuntime;
import com.y271727uy.shopcore.api.shop.runtime.ShopSnapshot;
import com.y271727uy.shopcore.api.shop.runtime.ShopStatus;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopDeliveredEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopReputationChangedEvent;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import com.y271727uy.shopcore.core.shop.opening.ShopOpeningRule;
import com.y271727uy.shopcore.core.shop.opening.rule.MinMatchingListingCountRule;
import com.y271727uy.shopcore.core.shop.opening.rule.MinNonSauceListingCountRule;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopClosedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopConsumerArrivedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopConsumerDepartingEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOpenedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOrderCreatedEvent;
import com.y271727uy.shopcore.api.shop.runtime.event.ShopOrderEndedEvent;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerActor;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityConsumerPopulation;
import com.y271727uy.shopcore.core.consumer.common.entity.EntityPersistentConsumerMemory;
import com.y271727uy.shopcore.core.consumer.common.entity.ManualMobConsumerNavigator;
import com.y271727uy.shopcore.core.consumer.common.entity.OverheadConsumerLifecycle;
import com.y271727uy.shopcore.core.factory.ShopFactories;
import com.y271727uy.shopcore.core.consumer.common.runtime.ConsumerOrder;
import com.y271727uy.shopcore.core.consumer.common.runtime.ConsumerPopulation;
import com.y271727uy.shopcore.core.consumer.common.runtime.ShopConsumerRuntime;
import com.y271727uy.shopcore.core.market.demand.DemandCategoryKey;
import com.y271727uy.shopcore.core.market.demand.OrderComplexity;
import com.y271727uy.shopcore.core.menu.ListingMenuEntry;
import com.y271727uy.shopcore.core.menu.ShopMenuEntry;
import com.y271727uy.shopcore.core.menu.ShopMenuSnapshot;
import com.y271727uy.shopcore.core.menu.pool.DemandPoolCatalog;
import com.y271727uy.shopcore.core.order.CustomerProfiles;
import com.y271727uy.shopcore.core.order.ShopListing;
import com.y271727uy.shopcore.core.order.book.ShopOrderBook;
import com.y271727uy.shopcore.core.order.generation.FixedIntervalOrderGenerationSchedule;
import com.y271727uy.shopcore.core.order.interaction.CustomerOrderPresentation;
import com.y271727uy.shopcore.core.order.interaction.DeliveryMessages;
import com.y271727uy.shopcore.core.order.interaction.HeldItemDeliveryInteraction;
import com.y271727uy.shopcore.core.order.lifecycle.OrderBookLifecycleService;
import com.y271727uy.shopcore.core.order.lifecycle.OrderLifecycleCommit;
import com.y271727uy.shopcore.core.order.lifecycle.OrderStateChange;
import com.y271727uy.shopcore.core.shop.instance.ShopInstance;
import com.y271727uy.shopcore.core.shop.opening.ShopOpeningRuleSet;
import com.y271727uy.shopcore.core.shop.opening.rule.MinListingCountRule;
import com.y271727uy.shopcore.core.shop.policy.OperatingPolicyContext;
import com.y271727uy.shopcore.core.shop.policy.OperatingPolicyEvaluator;
import com.y271727uy.shopcore.core.shop.policy.OperatingPolicyKey;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.ContainerHelper;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import com.y271727uy.shopcore.api.order.interaction.DeliveryResult;
import com.y271727uy.shopcore.api.order.book.OrderSnapshot;
import com.y271727uy.shopcore.core.order.interaction.OrderApiSnapshots;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.MinecraftForge;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.Set;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;
import java.util.stream.Collectors;

/** Internal assembly behind both public presets and public component configuration. */
public final class ConfiguredShopRuntime implements ShopRuntime, ShopBlockRuntimeHolder {
    private static final String RUNTIME_TAG = "ShopRuntime";
    private static final String RECORDED_MENU_TAG = "RecordedMenu";
    private final BlockEntity host;
    private final ShopDefinition definition;
    private final Supplier<Direction> facing;
    private final ShopBlockRuntimeBridge bridge = new ShopBlockRuntimeBridge();
    private final DemandPoolCatalog demandPools = new DemandPoolCatalog();
    private final EntityPersistentConsumerMemory memory = new EntityPersistentConsumerMemory();
    private final ShopConsumerRuntime<EntityConsumerActor> consumers;
    private final HeldItemDeliveryInteraction delivery;
    private final ShopLifecycleController<ServerLevel> lifecycle;
    private final ShopOpeningRuleSet openingRules;
    private ShopInstance shop;
    private ShopMenuSnapshot menu;
    private ShopOrderBook orders;
    private boolean openRequested;
    /**
     * Player-recorded menu items (one per record slot); used only with a PlayerConfiguredMenu.
     * Created lazily so shops with fixed menus never touch ItemStack (registries) during construction.
     */
    private NonNullList<ItemStack> recordedMenu;
    private boolean recordedMenuDirty = true;
    private ShopRuntimeTickResult lastTickResult;
    /** Open state last reported by shop events; null until the first tick after construction or load. */
    private Boolean observedOpen;
    /** Reputation last reported by {@link ShopReputationChangedEvent}; null until the first tick after load. */
    private Double observedReputation;

    public ConfiguredShopRuntime(BlockEntity host, ShopDefinition definition, Supplier<Direction> facing,
                                 ShopFeedback feedback) {
        this.host = Objects.requireNonNull(host, "host");
        this.definition = Objects.requireNonNull(definition, "definition");
        this.facing = Objects.requireNonNull(facing, "facing");
        Objects.requireNonNull(feedback, "feedback");
        openingRules = ShopOpeningRuleSet.of(definition.id(), openingRules(definition));
        consumers = new ShopConsumerRuntime<>(memory, new ManualMobConsumerNavigator(),
                new OverheadConsumerLifecycle<EntityConsumerActor>(definition.consumers().orderWaitTicks(),
                        definition.consumers().waitingText(), this::shopcore$orderBook, () -> {
                            if (host.getLevel() instanceof ServerLevel level) {
                                OverheadConsumerLifecycle.clearNearbyPlayerHud(level, host.getBlockPos());
                            }
                        }) {
                    @Override
                    public void arrived(EntityConsumerActor actor) {
                        feedback.arrived(actor.entity());
                        MinecraftForge.EVENT_BUS.post(new ShopConsumerArrivedEvent(host, definition.id(), actor.entity()));
                    }
                    @Override
                    public void departing(EntityConsumerActor actor) {
                        feedback.departing(actor.entity());
                        MinecraftForge.EVENT_BUS.post(new ShopConsumerDepartingEvent(host, definition.id(), actor.entity()));
                    }
                }, host::setChanged);
        delivery = new HeldItemDeliveryInteraction(this, memory, this::initialize, this::changedAndSync,
                CustomerOrderPresentation.OVERHEAD, definition.debugDeliveryMessages()
                        ? new DeliveryMessages(definition.deliveryMessagePrefix()) : result -> Component.empty(),
                (player, receipt) -> {
                    var apiReceipt = new DeliveryReceipt(receipt.inputBefore(), receipt.deliveredCount());
                    feedback.delivered(player, apiReceipt);
                    MinecraftForge.EVENT_BUS.post(new ShopDeliveredEvent(host, definition.id(), player, apiReceipt));
                });
        lifecycle = new ShopLifecycleController<>(definition.runtimeIntervalTicks(),
                new ShopLifecycleController.Hooks<ServerLevel>() {
                    public void initialize() { ConfiguredShopRuntime.this.initialize(); }
                    public boolean openRequested() { return openRequested; }
                    public void setOpenRequested(boolean value) { openRequested = value; }
                    public void tickRuntime(ServerLevel level) { updateRuntime(level); }
                    public void tickComponents(ServerLevel level) {
                        consumers.tick(population(level), ConsumerOrder.activeOrders(orders), shop != null && shop.isOpen(),
                                ShopFactories.movement(definition.consumers().queue(), host.getBlockPos(), facing.get()),
                                level.getGameTime(), ConfiguredShopRuntime.this::changedAndSync);
                    }
                    public void cancelActiveOrders() {
                        ConfiguredShopRuntime.this.initialize();
                        var result = OrderBookLifecycleService.cancelActive(shop, orders);
                        OrderLifecycleCommit.apply(ConfiguredShopRuntime.this, result.shop(), result.orderBook());
                    }
                    public void closeComponents(ServerLevel level) { consumers.close(population(level)); }
                    public void reopenComponents(ServerLevel level) { consumers.reopen(population(level)); }
                    public void detachComponents(ServerLevel level) { consumers.detach(population(level)); }
                    public void changed() { changedAndSync(); }
                });
    }

    private ConsumerPopulation<EntityConsumerActor> population(ServerLevel level) {
        return EntityConsumerPopulation.of(level, host.getBlockPos(), memory, definition.consumers().source());
    }

    private void initialize() {
        ShopRuntimePersistence.initializeIfMissing(this, host.getBlockPos());
        OperatingPolicyKey hours = operatingPolicy(definition.openingHours());
        if (!shop.operatingPolicy().equals(hours)) {
            shop = shop.withOperatingPolicy(hours);
        }
        if (definition.menu() instanceof PlayerConfiguredMenu configured) {
            if (recordedMenuDirty) {
                recordedMenuDirty = false;
                menu = menu.withEntries(effectiveMenu(configured));
            }
            return;
        }
        // Preserve the existing shop's empty-menu fallback, including old saves.
        if (menu.isEmpty()) {
            var entries = new ArrayList<ShopMenuEntry>();
            var listings = List.copyOf(definition.menu().listings());
            for (int slot = 0; slot < listings.size(); slot++) {
                var listing = listings.get(slot);
                entries.add(ListingMenuEntry.of(ShopListing.manual(slot, listing.reference(),
                        DemandCategoryKey.BASIC_GOODS, OrderComplexity.SINGLE_ITEM,
                        listing.unitPrice(), listing.maxPerOrder(), ShopListing.UNKNOWN_STOCK)));
            }
            menu = menu.withEntries(entries);
        }
    }

    /** Recorded items the consumers accept and that have a global price, once per item, AUTO-priced. */
    private List<ShopMenuEntry> effectiveMenu(PlayerConfiguredMenu configured) {
        var entries = new ArrayList<ShopMenuEntry>();
        Set<ResourceLocation> seen = new HashSet<>();
        NonNullList<ItemStack> records = records();
        for (int slot = 0; slot < records.size(); slot++) {
            ItemStack stack = records.get(slot);
            if (stack.isEmpty() || !configured.accepted().accepts(stack)
                    || ShopcorePrices.findPrice(stack).map(quote -> quote.totalValue() <= 0).orElse(true)) {
                continue;
            }
            ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(stack.getItem());
            if (itemId == null || !seen.add(itemId)) {
                continue;
            }
            entries.add(ListingMenuEntry.of(ShopListing.auto(slot, itemId.toString(),
                    DemandCategoryKey.BASIC_GOODS, OrderComplexity.SINGLE_ITEM,
                    configured.maxPerOrder(), ShopListing.UNKNOWN_STOCK)));
        }
        return entries;
    }

    private NonNullList<ItemStack> records() {
        if (recordedMenu == null) {
            recordedMenu = NonNullList.withSize(PlayerConfiguredMenu.SLOTS, ItemStack.EMPTY);
        }
        return recordedMenu;
    }

    private void updateRuntime(ServerLevel level) {
        boolean missing = shop == null || menu == null || orders == null;
        initialize();
        boolean wasOpen = shop.isOpen();
        lastTickResult = bridge.tick(this, new ShopBlockRuntimeBridge.ShopBlockRuntimeTickInput(
                demandPools, openingRules, Optional.of(CustomerProfiles.COMMON), Optional.empty(),
                FixedIntervalOrderGenerationSchedule.every(definition.orders().generationIntervalTicks()),
                Map.of(), true, shop.reputation(), level.getDayTime(), level.getGameTime(),
                definition.orders().lifetimeTicks(), level.random));
        if (wasOpen && !shop.isOpen() && openRequested) {
            // Closed by the opening hours while the player still wants business: same cleanup as a manual close.
            // The open request stays on, so the shop reopens when its hours begin again.
            var result = OrderBookLifecycleService.cancelActive(shop, orders);
            OrderLifecycleCommit.apply(this, result.shop(), result.orderBook());
            consumers.close(population(level));
            changedAndSync();
        } else if (missing) {
            changedAndSync();
        }
    }

    private static OperatingPolicyKey operatingPolicy(OpeningHours hours) {
        return switch (hours) {
            case ALL_DAY -> OperatingPolicyKey.MANUAL;
            case DAY -> OperatingPolicyKey.DAY_OPEN;
            case NIGHT -> OperatingPolicyKey.NIGHT_OPEN;
        };
    }

    private void changedAndSync() {
        host.setChanged();
        var level = host.getLevel();
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(host.getBlockPos(), host.getBlockState(), host.getBlockState(), 3);
        }
    }

    @Override
    public void tick(ServerLevel level) {
        if (observedOpen == null) {
            initialize();
            observedOpen = shop.isOpen();
            observedReputation = shop.reputation();
        }
        lifecycle.tick(level, level.getGameTime());
        boolean open = shop != null && shop.isOpen();
        if (open != observedOpen) {
            observedOpen = open;
            // Opening and closing happen on runtime checks; an open request still on means the shop closed itself.
            MinecraftForge.EVENT_BUS.post(open ? new ShopOpenedEvent(host, definition.id())
                    : new ShopClosedEvent(host, definition.id(),
                    openRequested ? ShopClosedEvent.Reason.AUTOMATIC : ShopClosedEvent.Reason.PLAYER));
        }
    }
    @Override
    public boolean toggleOpenRequested() {
        return lifecycle.toggleOpenRequested(host.getLevel() instanceof ServerLevel level ? level : null);
    }
    @Override
    public void removed(ServerLevel level) {
        boolean wasOpen = shop != null && shop.isOpen();
        lifecycle.removed(level);
        if (wasOpen) {
            observedOpen = false;
            MinecraftForge.EVENT_BUS.post(new ShopClosedEvent(host, definition.id(), ShopClosedEvent.Reason.REMOVED));
        }
    }
    @Override
    public ShopStatus status() {
        initialize();
        return new ShopStatus(openRequested, shop.isOpen(), orders.activeOrderCount(), orders.orders().size(),
                consumers.size(), lastTickResult == null ? "not_ticked" : lastTickResult.diagnostic().translationKey());
    }
    @Override
    public Optional<ShopSnapshot> snapshot() {
        if (shop == null) return Optional.empty();
        return Optional.of(new ShopSnapshot(shop.shopId().value(), shop.shopPos(), shop.shopTier().name(),
                shop.marketTier().name(), shop.operatingState().name(), shop.reputation(),
                shop.settlementAccountUuid(), shop.settlementTaxExempt(), orders == null ? 0 : orders.activeOrderCount()));
    }
    @Override
    public List<OrderSnapshot> orders() {
        initialize();
        return orders.orders().stream().map(OrderApiSnapshots::order).toList();
    }
    @Override
    public DeliveryResult deliver(ServerPlayer player, Entity consumer, ItemStack input) {
        return delivery.deliver(player, consumer, input);
    }
    @Override
    public boolean ownsConsumer(UUID consumerId) { return consumers.ownsConsumer(consumerId); }
    @Override
    public void consumerRemoved(UUID consumerId) { consumers.consumerRemoved(consumerId); }
    @Override
    public ShopAccountBindingResult bindSettlementAccount(UUID accountUuid, boolean taxExempt) {
        Objects.requireNonNull(accountUuid, "accountUuid");
        initialize();
        if (shop.isSettlementAccount(accountUuid)) return ShopAccountBindingResult.ALREADY_BOUND_TO_ACCOUNT;
        if (shop.hasSettlementAccount()) return ShopAccountBindingResult.BOUND_TO_OTHER_ACCOUNT;
        shop = shop.withSettlementAccount(accountUuid, taxExempt);
        changedAndSync();
        return ShopAccountBindingResult.BOUND;
    }
    @Override
    public ShopAccountBindingResult unbindSettlementAccount(UUID accountUuid) {
        Objects.requireNonNull(accountUuid, "accountUuid");
        initialize();
        if (!shop.hasSettlementAccount()) return ShopAccountBindingResult.NO_ACCOUNT_BOUND;
        if (!shop.isSettlementAccount(accountUuid)) return ShopAccountBindingResult.BOUND_TO_OTHER_ACCOUNT;
        shop = shop.withoutSettlementAccount();
        changedAndSync();
        return ShopAccountBindingResult.UNBOUND;
    }
    @Override
    public boolean playerConfiguredMenu() {
        return definition.menu() instanceof PlayerConfiguredMenu;
    }

    @Override
    public List<ItemStack> recordedMenu() {
        return playerConfiguredMenu() ? records().stream().map(ItemStack::copy).toList() : List.of();
    }

    @Override
    public void setRecordedMenu(List<ItemStack> items) {
        Objects.requireNonNull(items, "items");
        if (!playerConfiguredMenu()) {
            throw new UnsupportedOperationException("This shop's menu is not player-configured");
        }
        NonNullList<ItemStack> records = records();
        for (int slot = 0; slot < records.size(); slot++) {
            ItemStack stack = slot < items.size() ? items.get(slot) : ItemStack.EMPTY;
            records.set(slot, stack == null || stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
        }
        recordedMenuDirty = true;
        initialize();
        changedAndSync();
    }

    @Override
    public boolean withinOpeningHours() {
        var level = host.getLevel();
        if (level == null) {
            return true;
        }
        return OperatingPolicyEvaluator.evaluate(new OperatingPolicyContext(
                operatingPolicy(definition.openingHours()), Math.max(0L, level.getDayTime()), true)).shouldOpen();
    }

    @Override
    public boolean hasValidMenu() {
        initialize();
        return !menu.isEmpty();
    }

    @Override
    public void load(CompoundTag tag) {
        if (playerConfiguredMenu() && tag.contains(RECORDED_MENU_TAG)) {
            NonNullList<ItemStack> records = records();
            for (int slot = 0; slot < records.size(); slot++) {
                records.set(slot, ItemStack.EMPTY);
            }
            ContainerHelper.loadAllItems(tag.getCompound(RECORDED_MENU_TAG), records);
        }
        recordedMenuDirty = true;
        handleUpdateTag(tag);
        consumers.load(tag, definition.consumers().storageKey());
        lifecycle.requestRuntimeTick();
    }
    @Override
    public void save(CompoundTag tag) {
        tag.merge(updateTag());
        if (playerConfiguredMenu()) {
            tag.put(RECORDED_MENU_TAG, ContainerHelper.saveAllItems(new CompoundTag(), records(), false));
        }
        consumers.save(tag, definition.consumers().storageKey());
    }
    @Override
    public CompoundTag updateTag() {
        ShopRuntimePersistence.initializeIfMissing(this, host.getBlockPos());
        CompoundTag tag = new CompoundTag();
        tag.put(RUNTIME_TAG, ShopRuntimePersistence.save(this));
        return tag;
    }
    @Override
    public void handleUpdateTag(CompoundTag tag) {
        if (tag.contains(RUNTIME_TAG)) {
            ShopRuntimePersistence.load(this, tag.getCompound(RUNTIME_TAG), host.getBlockPos());
        }
    }
    @Override
    public ShopInstance shopcore$shopInstance() { return shop; }
    @Override
    public void shopcore$setShopInstance(ShopInstance value) { shop = value; }
    @Override
    public ShopMenuSnapshot shopcore$menuSnapshot() { return menu; }
    @Override
    public void shopcore$setMenuSnapshot(ShopMenuSnapshot value) { menu = value; }
    @Override
    public ShopOrderBook shopcore$orderBook() { return orders; }
    @Override
    public void shopcore$setOrderBook(ShopOrderBook value) { orders = value; }
    @Override
    public boolean shopcore$openRequested() { return openRequested; }
    @Override
    public void shopcore$setOpenRequested(boolean value) { openRequested = value; }
    @Override
    public void shopcore$runtimeChanged() { changedAndSync(); }
    @Override
    public void shopcore$ordersChanged(List<OrderStateChange> changes) {
        if (host.getLevel() instanceof ServerLevel level) {
            var ended = changes.stream().filter(OrderStateChange::endsOrder)
                    .map(OrderStateChange::orderId).collect(Collectors.toSet());
            if (!ended.isEmpty()) consumers.ordersEnded(population(level), ended);
            postOrderEvents(changes);
            postReputationChange();
        }
    }

    private void postReputationChange() {
        if (shop == null || observedReputation == null) {
            return;
        }
        double now = shop.reputation();
        if (Double.compare(now, observedReputation) != 0) {
            double before = observedReputation;
            observedReputation = now;
            MinecraftForge.EVENT_BUS.post(new ShopReputationChangedEvent(host, definition.id(), before, now));
        }
    }

    @Override
    public double reputation() {
        initialize();
        return shop.reputation();
    }

    @Override
    public void addReputation(double amount) {
        if (!Double.isFinite(amount)) {
            throw new IllegalArgumentException("amount must be finite");
        }
        initialize();
        if (amount == 0.0D) {
            return;
        }
        shop = shop.addReputation(amount);
        changedAndSync();
        postReputationChange();
    }

    /** The definition's minimum listings plus its further opening rules, as engine rules. */
    private static List<ShopOpeningRule> openingRules(ShopDefinition definition) {
        List<ShopOpeningRule> rules = new ArrayList<>();
        rules.add(new MinListingCountRule(definition.minimumListings()));
        for (OpeningRule rule : definition.openingRules()) {
            if (rule instanceof OpeningRule.MinListings min) {
                rules.add(new MinListingCountRule(min.count()));
            } else if (rule instanceof OpeningRule.MinMatchingListings matching) {
                rules.add(new MinMatchingListingCountRule(matching.count(), matching.item()));
            } else if (rule instanceof OpeningRule.MinListingsWithoutTag without) {
                rules.add(new MinMatchingListingCountRule(without.count(), without::counts));
            } else if (rule instanceof OpeningRule.MinNonSauceListings nonSauce) {
                rules.add(new MinNonSauceListingCountRule(nonSauce.count()));
            } else {
                throw new IllegalArgumentException("Unsupported opening rule " + rule);
            }
        }
        return rules;
    }

    /** New orders (no previous status) and orders leaving PENDING/PARTIAL; partial deliveries are not reported. */
    private void postOrderEvents(List<OrderStateChange> changes) {
        for (OrderStateChange change : changes) {
            boolean created = change.before() == null;
            if (!created && !change.endsOrder()) {
                continue;
            }
            orders.find(change.orderId()).map(OrderApiSnapshots::order).ifPresent(order ->
                    MinecraftForge.EVENT_BUS.post(created
                            ? new ShopOrderCreatedEvent(host, definition.id(), order)
                            : new ShopOrderEndedEvent(host, definition.id(), order)));
        }
    }
}
