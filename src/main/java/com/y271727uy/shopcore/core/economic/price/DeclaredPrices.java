package com.y271727uy.shopcore.core.economic.price;

import com.mojang.logging.LogUtils;
import com.y271727uy.shopcore.core.economic.bootstrap.ShopcoreEconomicBootstrap;
import com.y271727uy.shopcore.core.economic.pricesetting.PriceSettingDefinition;
import com.y271727uy.shopcore.core.economic.pricesetting.PriceSettingRegistry;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Prices declared through the public API by gameplay code, kept apart from the hand-maintained
 * {@link com.y271727uy.shopcore.core.economic.pricesetting.PriceSetting} DSL.
 * <p>
 * Each item or tag has exactly one price, so price tooltips and checkout never disagree: when several
 * gameplays declare the same entry, the <b>lowest total price</b> wins (ties keep the earlier declaration), and
 * an entry in the price settings DSL overrides any declaration. Declarations may arrive before or after the
 * economic bootstrap; later ones that change a price rebuild the runtime price registry.
 */
public final class DeclaredPrices {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<String, Price> DECLARED = new LinkedHashMap<>();
    private static boolean applied;

    private DeclaredPrices() {
    }

    public static synchronized void declare(String itemOrTagId, Price price) {
        String id = normalize(itemOrTagId);
        Objects.requireNonNull(price, "price");
        Price existing = DECLARED.get(id);
        if (existing != null) {
            if (existing.equals(price) || price.totalPrice() >= existing.totalPrice()) {
                if (!existing.equals(price)) {
                    LOGGER.info("Price declarations for {} differ; keeping the lower {}, ignoring {}", id, existing, price);
                }
                return;
            }
            LOGGER.info("Price declarations for {} differ; using the lower {} instead of {}", id, price, existing);
            DECLARED.put(id, price);
            if (applied) {
                ShopcoreEconomicBootstrap.rebuildPrices();
            }
            return;
        }
        DECLARED.put(id, price);
        if (applied) {
            register(id, price);
        }
    }

    /** Registers every declaration into the runtime price registry. Called after the DSL during (re)builds. */
    public static synchronized void applyAll() {
        applied = true;
        for (Map.Entry<String, Price> entry : DECLARED.entrySet()) {
            register(entry.getKey(), entry.getValue());
        }
    }

    /** The declared price of {@code itemOrTagId} ({@code minecraft:apple} or {@code #forge:fruits}), if any. */
    public static synchronized Optional<Price> declared(String itemOrTagId) {
        return Optional.ofNullable(DECLARED.get(normalize(itemOrTagId)));
    }

    public static synchronized List<String> declaredIds() {
        return new ArrayList<>(DECLARED.keySet());
    }

    private static void register(String id, Price price) {
        for (PriceSettingDefinition definition : PriceSettingRegistry.definitions()) {
            if (definition.itemIdOrTagId().equals(id)) {
                if (!definition.price().equals(price)) {
                    LOGGER.warn("Price declaration for {} ({}) is overridden by the price setting ({})",
                            id, price, definition.price());
                }
                return;
            }
        }
        PriceRegistry.registerEntry(id, price.basicPrice(), price.addPrice(), price.reputation());
    }

    private static String normalize(String itemOrTagId) {
        String raw = Objects.requireNonNull(itemOrTagId, "itemOrTagId").trim();
        boolean tag = raw.startsWith("#");
        ResourceLocation location = ResourceLocation.tryParse(tag ? raw.substring(1) : raw);
        if (location == null) {
            throw new IllegalArgumentException("Invalid item or tag id: " + itemOrTagId);
        }
        return (tag ? "#" : "") + location;
    }
}
