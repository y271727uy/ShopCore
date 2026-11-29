package com.y271727uy.shopcore.integration.crafttweaker.shop;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.consumer.ConsumerSource;
import com.y271727uy.shopcore.api.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.factory.ShopPresets;
import com.y271727uy.shopcore.api.menu.AcceptedItems;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import com.y271727uy.shopcore.core.shop.scripted.ScriptedShops;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.openzen.zencode.java.ZenCodeType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** {@code mods.shopcore.ShopBuilder}: one shop being declared; finish with {@link #register()}. */
@ZenRegister(loaders = CraftTweakerShops.LOADER)
@ZenCodeType.Name("mods.shopcore.ShopBuilder")
public final class CtShopBuilder {
    private final ResourceLocation id;
    private final boolean counterQueue;
    private final AcceptedItems.Priced accepted = AcceptedItems.priced();
    private final List<OpeningRule> openingRules = new ArrayList<>();
    private boolean anyAccepted;
    private String name;
    private ResourceLocation model = ScriptedShops.DEFAULT_MODEL;
    private float hardness = 2.0F;
    private ConsumerSource consumers = ConsumerSources.villager();
    private OpeningHours openingHours = OpeningHours.ALL_DAY;
    private int minimumListings = 1;
    private int queueLength = 3;
    private boolean debugDeliveryMessages;
    private boolean registered;

    CtShopBuilder(String id, boolean counterQueue) {
        this.id = id.indexOf(':') >= 0 ? new ResourceLocation(id) : new ResourceLocation(ShopcoreMod.MODID, id);
        this.counterQueue = counterQueue;
    }

    /** The shop's name, shown on the block, its item and its daily report. */
    @ZenCodeType.Method
    public CtShopBuilder name(String name) {
        this.name = name;
        return this;
    }

    /** The block model, e.g. {@code "minecraft:block/barrel"}; turned with the shop's facing. */
    @ZenCodeType.Method
    public CtShopBuilder model(String model) {
        this.model = new ResourceLocation(model);
        return this;
    }

    /** How long the block takes to break (default 2, about a log). */
    @ZenCodeType.Method
    public CtShopBuilder hardness(float hardness) {
        this.hardness = hardness;
        return this;
    }

    /** An item (or {@code #tag}) the consumers accept, at {@code price}. */
    @ZenCodeType.Method
    public CtShopBuilder accept(String item, int price) {
        accepted.add(item, price);
        anyAccepted = true;
        return this;
    }

    /** An accepted item with a basic price, an extra price and the reputation each sale earns the shop. */
    @ZenCodeType.Method
    public CtShopBuilder accept(String item, int basicPrice, int addPrice, int reputation) {
        accepted.add(item, basicPrice, addPrice, reputation);
        anyAccepted = true;
        return this;
    }

    /** Consumers are vanilla villagers (the default). */
    @ZenCodeType.Method
    public CtShopBuilder villagers() {
        consumers = ConsumerSources.villager();
        return this;
    }

    /** Consumers are Easy NPC entities of these types, e.g. {@code "zombie", "skeleton"}. */
    @ZenCodeType.Method
    public CtShopBuilder easyNpc(String... types) {
        EasyNpcConsumer[] parsed = new EasyNpcConsumer[types.length];
        for (int i = 0; i < types.length; i++) {
            parsed[i] = EasyNpcConsumer.valueOf(types[i].trim().toUpperCase(Locale.ROOT));
        }
        consumers = ConsumerSources.easyNpc(parsed);
        return this;
    }

    /** Consumers are Touhou Little Maid maids. */
    @ZenCodeType.Method
    public CtShopBuilder touhouLittleMaid() {
        consumers = ConsumerSources.touhouLittleMaid();
        return this;
    }

    /** {@code "ALL_DAY"} (default), {@code "DAY"} or {@code "NIGHT"}. */
    @ZenCodeType.Method
    public CtShopBuilder openingHours(String hours) {
        openingHours = OpeningHours.valueOf(hours.trim().toUpperCase(Locale.ROOT));
        return this;
    }

    /** Enabled menu entries needed to open (default 1). */
    @ZenCodeType.Method
    public CtShopBuilder minimumListings(int count) {
        minimumListings = count;
        return this;
    }

    /** Also needs {@code count} menu entries that are more than sauce. */
    @ZenCodeType.Method
    public CtShopBuilder requireNonSauce(int count) {
        openingRules.add(OpeningRule.minNonSauceListings(count));
        return this;
    }

    /** Also needs {@code count} menu entries offering an item outside the item tag {@code tag}. */
    @ZenCodeType.Method
    public CtShopBuilder requireListingsWithout(int count, String tag) {
        openingRules.add(OpeningRule.minListingsWithout(count, new ResourceLocation(tag)));
        return this;
    }

    /** Counter queue only: how many consumers wait behind the one being served (default 3). */
    @ZenCodeType.Method
    public CtShopBuilder queueLength(int length) {
        queueLength = length;
        return this;
    }

    /** Whether each delivery posts a debug line to chat (default off). */
    @ZenCodeType.Method
    public CtShopBuilder debugDeliveryMessages(boolean enabled) {
        debugDeliveryMessages = enabled;
        return this;
    }

    /** Declares the shop. */
    @ZenCodeType.Method
    public void register() {
        if (registered) {
            throw new IllegalStateException("Shop " + id + " is already registered");
        }
        if (!anyAccepted) {
            throw new IllegalStateException("Shop " + id + " accepts nothing: add at least one accept(...)");
        }
        AcceptedItems items = accepted.build();
        ShopDefinition definition = counterQueue
                ? ShopPresets.counterQueue(id, items).withQueue(CounterQueue.straight(queueLength))
                : ShopPresets.linearQueue(id, items);
        definition = definition.withConsumerSource(consumers)
                .withOpeningHours(openingHours)
                .withMinimumListings(minimumListings)
                .withOpeningRules(openingRules.toArray(OpeningRule[]::new));
        if (!debugDeliveryMessages) {
            definition = definition.withoutDebugDeliveryMessages();
        }
        ScriptedShops.declare(id, definition, name == null ? null : Component.literal(name), model, hardness);
        registered = true;
    }
}
