package com.y271727uy.shopcore.core.economic.bootstrap;

import com.y271727uy.shopcore.core.economic.price.DeclaredPrices;
import com.y271727uy.shopcore.core.economic.price.QuickPriceTags;
import com.y271727uy.shopcore.core.economic.pricesetting.PriceSetting;
import com.y271727uy.shopcore.core.economic.pricesetting.PriceSettingRegistry;

/**
 * Initializes the economic module and applies the maintained price setting DSL.
 */
public final class ShopcoreEconomicBootstrap {
	private static boolean bootstrapped;

	private ShopcoreEconomicBootstrap() {
	}

	public static void bootstrap() {
		if (bootstrapped) {
			return;
		}
		bootstrapped = true;

		PriceSettingRegistry.clear();
		PriceSetting.registerAll();
		applyGameplayPrices();
	}

	/** Rebuilds the runtime price registry (DSL, then declarations, then quick tags) after a declared price changed. */
	public static synchronized void rebuildPrices() {
		if (!bootstrapped) {
			return;
		}
		PriceSettingRegistry.rebuildRuntimeRegistries();
		applyGameplayPrices();
	}

	private static void applyGameplayPrices() {
		// Gameplay prices declared through the API, after the hand-maintained settings.
		DeclaredPrices.applyAll();
		// Coarse fallback prices from the #shopcore:price_1..10 item tags (lowest priority).
		QuickPriceTags.registerAll();
	}
}
