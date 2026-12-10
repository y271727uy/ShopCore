package com.y271727uy.shopcore.integration.crafttweaker.shop;

import com.blamejared.crafttweaker.api.annotation.ZenRegister;
import com.y271727uy.shopcore.ShopcoreMod;
import com.y271727uy.shopcore.api.consumer.ConsumerSource;
import com.y271727uy.shopcore.api.consumer.ConsumerSources;
import com.y271727uy.shopcore.api.consumer.EasyNpcConsumer;
import com.y271727uy.shopcore.api.consumer.queue.CounterQueue;
import com.y271727uy.shopcore.api.consumer.queue.LinearQueue;
import com.y271727uy.shopcore.api.factory.ShopPresets;
import com.y271727uy.shopcore.api.menu.AcceptedItems;
import com.y271727uy.shopcore.api.shop.ShopDefinition;
import com.y271727uy.shopcore.api.shop.opening.OpeningHours;
import com.y271727uy.shopcore.api.shop.opening.OpeningRule;
import com.y271727uy.shopcore.core.shop.scripted.ScriptedShops;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SoundType;
import org.openzen.zencode.java.ZenCodeType;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;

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
    private static final Map<String, SoundType> SOUNDS = Map.of(
            "wood", SoundType.WOOD, "stone", SoundType.STONE, "gravel", SoundType.GRAVEL, "grass", SoundType.GRASS,
            "sand", SoundType.SAND, "crop", SoundType.CROP, "glass", SoundType.GLASS, "none", SoundType.EMPTY);

    private ResourceLocation model = ScriptedShops.DEFAULT_MODEL;
    private ResourceLocation texture;
    private SoundType sound = SoundType.WOOD;
    private LinearQueue linearQueue = LinearQueue.standard();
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

    /**
     * Makes the block a full cube with this texture on every face, e.g. {@code "minecraft:block/barrel_side"};
     * replaces {@link #model}.
     */
    @ZenCodeType.Method
    public CtShopBuilder texture(String texture) {
        this.texture = new ResourceLocation(texture);
        return this;
    }

    /**
     * The block's sound: {@code "wood"} (default), {@code "stone"}, {@code "gravel"}, {@code "grass"},
     * {@code "sand"}, {@code "crop"}, {@code "glass"} or {@code "none"}.
     */
    @ZenCodeType.Method
    public CtShopBuilder sound(String sound) {
        SoundType type = SOUNDS.get(sound.trim().toLowerCase(Locale.ROOT));
        if (type == null) throw new IllegalArgumentException("Unknown shop block sound '" + sound + "'; use one of " + SOUNDS.keySet());
        this.sound = type;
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

    /** Also needs {@code count} enabled menu entries (an extra rule besides {@link #minimumListings}). */
    @ZenCodeType.Method
    public CtShopBuilder requireListings(int count) {
        openingRules.add(OpeningRule.minListings(count));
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

    /** Linear queue only: consumers served at once (default 1). */
    @ZenCodeType.Method
    public CtShopBuilder serviceSlots(int slots) {
        linearQueue = linearQueue.withServiceSlots(slots);
        return this;
    }

    /** Linear queue only: where consumers appear, blocks along the counter (default 8). */
    @ZenCodeType.Method
    public CtShopBuilder spawnX(double x) {
        linearQueue = linearQueue.withSpawnX(x);
        return this;
    }

    /** Linear queue only: where served consumers walk off to (default -10). */
    @ZenCodeType.Method
    public CtShopBuilder exitX(double x) {
        linearQueue = linearQueue.withExitX(x);
        return this;
    }

    /** Linear queue only: the line's distance in front of the counter (default 1.5). */
    @ZenCodeType.Method
    public CtShopBuilder lineZ(double z) {
        linearQueue = linearQueue.withLineZ(z);
        return this;
    }

    /** Linear queue only: the gap between waiting consumers (default 1). */
    @ZenCodeType.Method
    public CtShopBuilder queueSpacing(double spacing) {
        linearQueue = linearQueue.withQueueSpacing(spacing);
        return this;
    }

    /** Linear queue only: how fast consumers walk (default 1). */
    @ZenCodeType.Method
    public CtShopBuilder moveSpeed(double speed) {
        linearQueue = linearQueue.withMoveSpeed(speed);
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
                : ShopPresets.linearQueue(id, items).withQueue(linearQueue);
        definition = definition.withConsumerSource(consumers)
                .withOpeningHours(openingHours)
                .withMinimumListings(minimumListings)
                .withOpeningRules(openingRules.toArray(OpeningRule[]::new));
        definition = debugDeliveryMessages ? definition.withDebugDeliveryMessages()
                : definition.withoutDebugDeliveryMessages();
        ScriptedShops.declare(id, definition, name == null ? null : Component.literal(name), model, texture, hardness,
                sound);
        registered = true;
    }
}
