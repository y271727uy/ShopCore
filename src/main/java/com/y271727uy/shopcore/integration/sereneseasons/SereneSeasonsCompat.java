package com.y271727uy.shopcore.integration.sereneseasons;

import com.y271727uy.shopcore.integration.ModIntegration;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

import java.util.Optional;

/**
 * Serene Seasons 集成入口。
 * <p>
 * 通过 {@link ModIntegration#SERENE_SEASONS} 判定模组是否存在，存在时才委托给
 * {@link SereneSeasonsApiBridge} 直接调用 API。
 */
public final class SereneSeasonsCompat {
    private SereneSeasonsCompat() {
    }

    public static Optional<String> getCurrentSeasonId(Level level) {
        if (level == null || !ModIntegration.SERENE_SEASONS.isLoaded()) {
            return Optional.empty();
        }
        return SereneSeasonsApiBridge.getCurrentSeasonId(level);
    }

    /**
     * Serene Seasons 的季节是按维度计算的，与坐标无关；保留此重载以兼容旧调用。
     */
    public static Optional<String> getCurrentSeasonId(Level level, BlockPos pos) {
        return getCurrentSeasonId(level);
    }
}
