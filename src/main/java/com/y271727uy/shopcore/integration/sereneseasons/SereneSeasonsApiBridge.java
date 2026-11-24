package com.y271727uy.shopcore.integration.sereneseasons;

import net.minecraft.world.level.Level;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonHelper;

import java.util.Locale;
import java.util.Optional;

/**
 * 直接引用 Serene Seasons API 的桥接类。
 * 只能经由 {@link SereneSeasonsCompat} 在确认模组已加载后调用。
 */
final class SereneSeasonsApiBridge {
    private SereneSeasonsApiBridge() {
    }

    static Optional<String> getCurrentSeasonId(Level level) {
        if (SeasonHelper.dataProvider == null) {
            return Optional.empty();
        }

        ISeasonState state = SeasonHelper.getSeasonState(level);
        if (state == null) {
            return Optional.empty();
        }

        Season season = state.getSeason();
        if (season == null) {
            return Optional.empty();
        }

        return Optional.of(season.name().toLowerCase(Locale.ROOT));
    }
}
